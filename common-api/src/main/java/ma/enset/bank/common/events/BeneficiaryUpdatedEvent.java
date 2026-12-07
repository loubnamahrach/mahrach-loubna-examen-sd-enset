package ma.enset.bank.common.events;

import ma.enset.bank.common.enums.PersonType;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class BeneficiaryUpdatedEvent extends BaseEvent<String> {
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    public BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, PersonType type) {
        super(id);
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }
}
