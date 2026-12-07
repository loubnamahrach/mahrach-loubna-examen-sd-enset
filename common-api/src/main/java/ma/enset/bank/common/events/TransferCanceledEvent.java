package ma.enset.bank.common.events;

import ma.enset.bank.common.enums.TransferStatus;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TransferCanceledEvent extends BaseEvent<String> {
    private TransferStatus previousStatus;
    private Instant date;
    private String reason;

    public TransferCanceledEvent(String id, TransferStatus previousStatus, Instant date, String reason) {
        super(id);
        this.previousStatus = previousStatus;
        this.date = date;
        this.reason = reason;
    }
}
