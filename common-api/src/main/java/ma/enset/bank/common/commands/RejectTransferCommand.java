package ma.enset.bank.common.commands;


import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RejectTransferCommand extends BaseCommand<String> {
    private String reason;

    public RejectTransferCommand(String id, String reason) {
        super(id);
        this.reason = reason;
    }
}
