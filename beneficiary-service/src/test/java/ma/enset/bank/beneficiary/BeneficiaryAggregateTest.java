package ma.enset.bank.beneficiary;

import ma.enset.bank.beneficiary.commands.aggregates.BeneficiaryAggregate;
import ma.enset.bank.beneficiary.commands.exceptions.BusinessRuleException;
import ma.enset.bank.common.commands.CreateBeneficiaryCommand;
import ma.enset.bank.common.commands.DeleteBeneficiaryCommand;
import ma.enset.bank.common.commands.UpdateBeneficiaryCommand;
import ma.enset.bank.common.enums.PersonType;
import ma.enset.bank.common.events.BeneficiaryCreatedEvent;
import ma.enset.bank.common.events.BeneficiaryDeletedEvent;
import ma.enset.bank.common.events.BeneficiaryUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.axonframework.test.matchers.Matchers.*;
import static org.hamcrest.Matchers.equalTo;

class BeneficiaryAggregateTest {

    private static final String ID = "b-1";
    private static final String VALID_RIB = "526018159083016613186060";
    private static final String OTHER_VALID_RIB = "913909960308246281948211";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    @DisplayName("Création d'un bénéficiaire avec un RIB valide")
    void createWithValidRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Alaoui", "Sara", VALID_RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(payloadsMatching(exactSequenceOf(
                        matches((BeneficiaryCreatedEvent e) ->
                                e.getId().equals(ID) && e.getRib().equals(VALID_RIB)
                                        && e.getType() == PersonType.PHYSIQUE),
                        andNoMore())));
    }

    @Test
    @DisplayName("Le RIB est normalisé (espaces supprimés)")
    void ribIsNormalized() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Alaoui", "Sara", "526 018 1590830166131860 60", PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectState(state -> org.junit.jupiter.api.Assertions.assertEquals(VALID_RIB, state.getRib()));
    }

    @Test
    @DisplayName("Refus d'un RIB dont la clé est incorrecte")
    void rejectWrongRibKey() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Alaoui", "Sara", "526018159083016613186061", PersonType.PHYSIQUE))
                .expectNoEvents()
                .expectException(BusinessRuleException.class)
                .expectExceptionMessage(equalTo("RIB invalide : 526018159083016613186061"));
    }

    @Test
    @DisplayName("Refus d'un RIB qui ne comporte pas 24 chiffres")
    void rejectMalformedRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Alaoui", "Sara", "12345ABC", PersonType.PHYSIQUE))
                .expectNoEvents()
                .expectException(BusinessRuleException.class);
    }

    @Test
    @DisplayName("Le prénom est obligatoire pour une personne physique")
    void firstNameRequiredForNaturalPerson() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Alaoui", " ", VALID_RIB, PersonType.PHYSIQUE))
                .expectException(BusinessRuleException.class);
    }

    @Test
    @DisplayName("Une personne morale peut être créée sans prénom")
    void legalEntityWithoutFirstName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "OCP SA", null, VALID_RIB, PersonType.MORALE))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    @DisplayName("Mise à jour d'un bénéficiaire existant")
    void update() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Alaoui", "Sara", VALID_RIB, PersonType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Alaoui", "Sara", OTHER_VALID_RIB, PersonType.PHYSIQUE))
                .expectEventsMatching(payloadsMatching(exactSequenceOf(
                        matches((BeneficiaryUpdatedEvent e) -> e.getRib().equals(OTHER_VALID_RIB)),
                        andNoMore())));
    }

    @Test
    @DisplayName("Suppression puis refus de toute modification")
    void deleteThenUpdateIsRejected() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Alaoui", "Sara", VALID_RIB, PersonType.PHYSIQUE))
                .when(new DeleteBeneficiaryCommand(ID))
                .expectEvents(new BeneficiaryDeletedEvent(ID));

        fixture.given(new BeneficiaryCreatedEvent(ID, "Alaoui", "Sara", VALID_RIB, PersonType.PHYSIQUE),
                        new BeneficiaryDeletedEvent(ID))
                .when(new UpdateBeneficiaryCommand(ID, "Alaoui", "Sara", VALID_RIB, PersonType.PHYSIQUE))
                .expectNoEvents()
                .expectException(BusinessRuleException.class);
    }
}
