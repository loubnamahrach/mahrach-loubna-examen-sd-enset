package ma.enset.bank.common.commands;

import ma.enset.bank.common.enums.PersonType;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateBeneficiaryCommand extends BaseCommand<String> {
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    public CreateBeneficiaryCommand(String id, String nom, String prenom, String rib, PersonType type) {
        super(id);
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }
}
