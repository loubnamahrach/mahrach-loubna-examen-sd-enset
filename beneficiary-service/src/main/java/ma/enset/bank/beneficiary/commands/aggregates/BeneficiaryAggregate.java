package ma.enset.bank.beneficiary.commands.aggregates;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.bank.beneficiary.commands.exceptions.BusinessRuleException;
import ma.enset.bank.common.commands.CreateBeneficiaryCommand;
import ma.enset.bank.common.commands.DeleteBeneficiaryCommand;
import ma.enset.bank.common.commands.UpdateBeneficiaryCommand;
import ma.enset.bank.common.enums.PersonType;
import ma.enset.bank.common.events.BeneficiaryCreatedEvent;
import ma.enset.bank.common.events.BeneficiaryDeletedEvent;
import ma.enset.bank.common.events.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@Getter
@NoArgsConstructor
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;
    private boolean deleted;

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command.getNom(), command.getPrenom(), command.getRib(), command.getType());
        apply(new BeneficiaryCreatedEvent(command.getId(), command.getNom().trim(), trimToNull(command.getPrenom()),
                normalizeRib(command.getRib()), command.getType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
        this.deleted = false;
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        ensureNotDeleted();
        validate(command.getNom(), command.getPrenom(), command.getRib(), command.getType());
        apply(new BeneficiaryUpdatedEvent(command.getId(), command.getNom().trim(), trimToNull(command.getPrenom()),
                normalizeRib(command.getRib()), command.getType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        ensureNotDeleted();
        apply(new BeneficiaryDeletedEvent(command.getId()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        this.deleted = true;
    }

    private void ensureNotDeleted() {
        if (deleted) {
            throw new BusinessRuleException("Le bénéficiaire " + id + " a été supprimé");
        }
    }

    private void validate(String nom, String prenom, String rib, PersonType type) {
        if (nom == null || nom.isBlank()) {
            throw new BusinessRuleException("Le nom est obligatoire");
        }
        if (type == null) {
            throw new BusinessRuleException("Le type de personne est obligatoire (PHYSIQUE ou MORALE)");
        }
        if (type == PersonType.PHYSIQUE && (prenom == null || prenom.isBlank())) {
            throw new BusinessRuleException("Le prénom est obligatoire pour une personne physique");
        }
        if (!checkRibWithValidationService(rib)) {
            throw new BusinessRuleException("RIB invalide : " + rib);
        }
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String normalizeRib(String rib) {
        return rib.replaceAll("\\s", "");
    }

    /**
     * Simule l'appel au service REST de validation des RIB.
     * Un RIB marocain comporte 24 chiffres : code banque (3), code ville (3),
     * numéro de compte (16) et clé RIB (2). La clé est valide lorsque
     * le nombre formé par les 24 chiffres est divisible par 97.
     */
    private boolean checkRibWithValidationService(String rib) {
        if (rib == null) {
            return false;
        }
        String value = normalizeRib(rib);
        if (!value.matches("\\d{24}")) {
            return false;
        }
        return new BigInteger(value).mod(BigInteger.valueOf(97)).intValue() == 0;
    }
}
