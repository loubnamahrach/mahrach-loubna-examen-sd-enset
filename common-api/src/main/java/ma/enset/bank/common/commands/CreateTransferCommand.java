package ma.enset.bank.common.commands;

import ma.enset.bank.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateTransferCommand extends BaseCommand<String> {
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Instant date;
    private TransferType type;

    public CreateTransferCommand(String id, String beneficiaryId, String sourceRib, BigDecimal amount, String description, Instant date, TransferType type) {
        super(id);
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
    }
}
