package ma.enset.bank.transfer.commands.aggregates;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.bank.common.commands.CancelTransferCommand;
import ma.enset.bank.common.commands.CreateTransferCommand;
import ma.enset.bank.common.commands.ExecuteTransferCommand;
import ma.enset.bank.common.commands.RejectTransferCommand;
import ma.enset.bank.common.enums.TransferStatus;
import ma.enset.bank.common.enums.TransferType;
import ma.enset.bank.common.events.TransferCanceledEvent;
import ma.enset.bank.common.events.TransferCreatedEvent;
import ma.enset.bank.common.events.TransferExecutedEvent;
import ma.enset.bank.common.events.TransferRejectedEvent;
import ma.enset.bank.transfer.commands.exceptions.BusinessRuleException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.Instant;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@Getter
@NoArgsConstructor
public class TransferAggregate {

    public static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("100");
    /** Solde simulé des comptes source pour le POC. */
    public static final BigDecimal SIMULATED_BALANCE = new BigDecimal("50000");

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Instant date;
    private TransferType type;
    private TransferStatus status;

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank()) {
            throw new BusinessRuleException("Le bénéficiaire est obligatoire");
        }
        if (command.getSourceRib() == null || !command.getSourceRib().replaceAll("\\s", "").matches("\\d{24}")) {
            throw new BusinessRuleException("Le RIB du compte débité doit comporter 24 chiffres");
        }
        if (command.getAmount() == null || command.getAmount().compareTo(MINIMUM_AMOUNT) <= 0) {
            throw new BusinessRuleException("Le montant doit être strictement supérieur à 100 DH");
        }
        if (command.getType() == null) {
            throw new BusinessRuleException("Le type de virement est obligatoire (NORMAL ou INSTANTANE)");
        }
        if (!hasSufficientBalance(command.getSourceRib(), command.getAmount())) {
            throw new BusinessRuleException("Solde insuffisant sur le compte " + command.getSourceRib());
        }
        apply(new TransferCreatedEvent(command.getId(), command.getBeneficiaryId(),
                command.getSourceRib().replaceAll("\\s", ""), command.getAmount(), command.getDescription(),
                command.getDate(), command.getType(), TransferStatus.PENDING));
        if (command.getType() == TransferType.INSTANTANE) {
            // Un virement instantané est exécuté immédiatement après sa création.
            apply(new TransferExecutedEvent(command.getId(), TransferStatus.PENDING, command.getDate()));
        }
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.sourceRib = event.getSourceRib();
        this.amount = event.getAmount();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        checkTransition(TransferStatus.EXECUTED);
        apply(new TransferExecutedEvent(id, status, Instant.now()));
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        this.status = TransferStatus.EXECUTED;
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        checkTransition(TransferStatus.REJECTED);
        apply(new TransferRejectedEvent(id, status, Instant.now(), command.getReason()));
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        this.status = TransferStatus.REJECTED;
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        checkTransition(TransferStatus.CANCELED);
        apply(new TransferCanceledEvent(id, status, Instant.now(), command.getReason()));
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        this.status = TransferStatus.CANCELED;
    }

    private void checkTransition(TransferStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new BusinessRuleException("Transition interdite : " + status + " -> " + target);
        }
    }

    /**
     * Simule la vérification du solde auprès du système de tenue de comptes.
     */
    private boolean hasSufficientBalance(String rib, BigDecimal requestedAmount) {
        return SIMULATED_BALANCE.compareTo(requestedAmount) >= 0;
    }
}
