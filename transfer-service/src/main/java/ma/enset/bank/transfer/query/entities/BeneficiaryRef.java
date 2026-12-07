package ma.enset.bank.transfer.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Copie locale minimale des bénéficiaires, alimentée par les événements
 * publiés par beneficiary-service via Axon Server.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryRef {
    @Id
    private String id;
    private String fullName;
    private String rib;
}
