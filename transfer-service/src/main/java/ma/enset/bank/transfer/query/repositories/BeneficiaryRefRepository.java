package ma.enset.bank.transfer.query.repositories;

import ma.enset.bank.transfer.query.entities.BeneficiaryRef;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRefRepository extends JpaRepository<BeneficiaryRef, String> {
}
