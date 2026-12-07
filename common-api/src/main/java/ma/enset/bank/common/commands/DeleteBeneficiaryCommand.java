package ma.enset.bank.common.commands;


import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class DeleteBeneficiaryCommand extends BaseCommand<String> {


    public DeleteBeneficiaryCommand(String id) {
        super(id);

    }
}
