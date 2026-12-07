package ma.enset.bank.common.commands;


import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ExecuteTransferCommand extends BaseCommand<String> {


    public ExecuteTransferCommand(String id) {
        super(id);

    }
}
