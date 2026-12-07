package ma.enset.bank.transfer;

import ma.enset.bank.common.commands.CancelTransferCommand;
import ma.enset.bank.common.commands.CreateTransferCommand;
import ma.enset.bank.common.commands.ExecuteTransferCommand;
import ma.enset.bank.common.commands.RejectTransferCommand;
import ma.enset.bank.common.enums.TransferStatus;
import ma.enset.bank.common.enums.TransferType;
import ma.enset.bank.common.events.*;
import ma.enset.bank.transfer.commands.aggregates.TransferAggregate;
import ma.enset.bank.transfer.commands.exceptions.BusinessRuleException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.axonframework.test.matchers.Matchers.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferAggregateTest {

    private static final String ID = "t-1";
    private static final String BENEFICIARY = "b-1";
    private static final String SOURCE_RIB = "199351819093786579754346";
    private static final Instant DATE = Instant.parse("2026-12-07T10:00:00Z");

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private CreateTransferCommand create(String amount, TransferType type) {
        return new CreateTransferCommand(ID, BENEFICIARY, SOURCE_RIB, new BigDecimal(amount), "Loyer", DATE, type);
    }

    private TransferCreatedEvent created() {
        return new TransferCreatedEvent(ID, BENEFICIARY, SOURCE_RIB, new BigDecimal("1500"), "Loyer", DATE,
                TransferType.NORMAL, TransferStatus.PENDING);
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("Un virement normal est créé à l'état PENDING")
        void normalTransferIsPending() {
            fixture.givenNoPriorActivity()
                    .when(create("1500", TransferType.NORMAL))
                    .expectSuccessfulHandlerExecution()
                    .expectEventsMatching(payloadsMatching(exactSequenceOf(
                            matches((TransferCreatedEvent e) -> e.getStatus() == TransferStatus.PENDING),
                            andNoMore())))
                    .expectState(s -> assertEquals(TransferStatus.PENDING, s.getStatus()));
        }

        @Test
        @DisplayName("Un virement instantané est exécuté immédiatement")
        void instantTransferIsExecuted() {
            fixture.givenNoPriorActivity()
                    .when(create("1500", TransferType.INSTANTANE))
                    .expectEventsMatching(payloadsMatching(exactSequenceOf(
                            instanceOf(TransferCreatedEvent.class),
                            instanceOf(TransferExecutedEvent.class),
                            andNoMore())))
                    .expectState(s -> assertEquals(TransferStatus.EXECUTED, s.getStatus()));
        }

        @Test
        @DisplayName("Montant égal à 100 DH refusé")
        void amountEqualTo100IsRejected() {
            fixture.givenNoPriorActivity()
                    .when(create("100", TransferType.NORMAL))
                    .expectNoEvents()
                    .expectException(BusinessRuleException.class)
                    .expectExceptionMessage(equalTo("Le montant doit être strictement supérieur à 100 DH"));
        }

        @Test
        @DisplayName("Montant de 100,01 DH accepté")
        void amountJustAbove100IsAccepted() {
            fixture.givenNoPriorActivity()
                    .when(create("100.01", TransferType.NORMAL))
                    .expectSuccessfulHandlerExecution();
        }

        @Test
        @DisplayName("Solde insuffisant")
        void insufficientBalance() {
            fixture.givenNoPriorActivity()
                    .when(create("50000.01", TransferType.NORMAL))
                    .expectNoEvents()
                    .expectException(BusinessRuleException.class)
                    .expectExceptionMessage(equalTo("Solde insuffisant sur le compte " + SOURCE_RIB));
        }

        @Test
        @DisplayName("RIB du compte débité invalide")
        void invalidSourceRib() {
            fixture.givenNoPriorActivity()
                    .when(new CreateTransferCommand(ID, BENEFICIARY, "123", new BigDecimal("500"), "x", DATE, TransferType.NORMAL))
                    .expectException(BusinessRuleException.class);
        }
    }

    @Nested
    @DisplayName("Transitions d'état")
    class Transitions {

        @Test
        @DisplayName("PENDING -> EXECUTED")
        void pendingToExecuted() {
            fixture.given(created())
                    .when(new ExecuteTransferCommand(ID))
                    .expectEventsMatching(payloadsMatching(exactSequenceOf(
                            matches((TransferExecutedEvent e) -> e.getPreviousStatus() == TransferStatus.PENDING),
                            andNoMore())))
                    .expectState(s -> assertEquals(TransferStatus.EXECUTED, s.getStatus()));
        }

        @Test
        @DisplayName("PENDING -> REJECTED")
        void pendingToRejected() {
            fixture.given(created())
                    .when(new RejectTransferCommand(ID, "Compte bloqué"))
                    .expectEventsMatching(payloadsMatching(exactSequenceOf(
                            matches((TransferRejectedEvent e) -> "Compte bloqué".equals(e.getReason())),
                            andNoMore())))
                    .expectState(s -> assertEquals(TransferStatus.REJECTED, s.getStatus()));
        }

        @Test
        @DisplayName("PENDING -> CANCELED")
        void pendingToCanceled() {
            fixture.given(created())
                    .when(new CancelTransferCommand(ID, "Annulé par le client"))
                    .expectState(s -> assertEquals(TransferStatus.CANCELED, s.getStatus()));
        }

        @Test
        @DisplayName("EXECUTED -> CANCELED interdit")
        void executedCannotBeCanceled() {
            fixture.given(created(), new TransferExecutedEvent(ID, TransferStatus.PENDING, DATE))
                    .when(new CancelTransferCommand(ID, "trop tard"))
                    .expectNoEvents()
                    .expectException(BusinessRuleException.class)
                    .expectExceptionMessage(equalTo("Transition interdite : EXECUTED -> CANCELED"));
        }

        @Test
        @DisplayName("CANCELED -> EXECUTED interdit")
        void canceledCannotBeExecuted() {
            fixture.given(created(), new TransferCanceledEvent(ID, TransferStatus.PENDING, DATE, "x"))
                    .when(new ExecuteTransferCommand(ID))
                    .expectNoEvents()
                    .expectException(BusinessRuleException.class);
        }

        @Test
        @DisplayName("REJECTED -> EXECUTED interdit")
        void rejectedCannotBeExecuted() {
            fixture.given(created(), new TransferRejectedEvent(ID, TransferStatus.PENDING, DATE, "x"))
                    .when(new ExecuteTransferCommand(ID))
                    .expectException(BusinessRuleException.class);
        }

        @Test
        @DisplayName("Double exécution interdite")
        void executedTwice() {
            fixture.given(created(), new TransferExecutedEvent(ID, TransferStatus.PENDING, DATE))
                    .when(new ExecuteTransferCommand(ID))
                    .expectException(BusinessRuleException.class);
        }
    }
}
