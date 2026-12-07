package ma.enset.bank.transfer.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.bank.common.enums.TransferStatus;
import ma.enset.bank.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String beneficiaryName;
    private String sourceRib;
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;
    private String description;
    private Instant date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private String statusReason;
    private Instant lastUpdate;
}
