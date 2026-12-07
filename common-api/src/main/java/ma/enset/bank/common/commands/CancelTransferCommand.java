package ma.enset.bank.common.commands;


import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CancelTransferCommand extends BaseCommand<String> {
    private String reason;

    public CancelTransferCommand(String id, String reason) {
        super(id);
        this.reason = reason;
    }
}
