package ma.enset.bank.common.events;

import ma.enset.bank.common.enums.TransferStatus;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TransferExecutedEvent extends BaseEvent<String> {
    private TransferStatus previousStatus;
    private Instant date;


    public TransferExecutedEvent(String id, TransferStatus previousStatus, Instant date) {
        super(id);
        this.previousStatus = previousStatus;
        this.date = date;

    }
}
