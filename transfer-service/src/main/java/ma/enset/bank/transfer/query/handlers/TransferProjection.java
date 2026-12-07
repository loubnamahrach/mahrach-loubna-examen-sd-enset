package ma.enset.bank.transfer.query.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.bank.common.enums.TransferStatus;
import ma.enset.bank.common.events.*;
import ma.enset.bank.transfer.query.entities.BeneficiaryRef;
import ma.enset.bank.transfer.query.entities.Transfer;
import ma.enset.bank.transfer.query.repositories.BeneficiaryRefRepository;
import ma.enset.bank.transfer.query.repositories.TransferRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
@ProcessingGroup("transfer-projection")
@RequiredArgsConstructor
@Transactional
public class TransferProjection {

    private final TransferRepository transfers;
    private final BeneficiaryRefRepository beneficiaries;

    @EventHandler
    public void on(TransferCreatedEvent event, @Timestamp Instant timestamp) {
        log.info("Projection : virement créé {}", event.getId());
        String name = beneficiaries.findById(event.getBeneficiaryId()).map(BeneficiaryRef::getFullName).orElse(null);
        transfers.save(Transfer.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .beneficiaryName(name)
                .sourceRib(event.getSourceRib())
                .amount(event.getAmount())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .status(event.getStatus())
                .lastUpdate(timestamp)
                .build());
    }

    @EventHandler
    public void on(TransferExecutedEvent event, @Timestamp Instant timestamp) {
        updateStatus(event.getId(), TransferStatus.EXECUTED, null, timestamp);
    }

    @EventHandler
    public void on(TransferRejectedEvent event, @Timestamp Instant timestamp) {
        updateStatus(event.getId(), TransferStatus.REJECTED, event.getReason(), timestamp);
    }

    @EventHandler
    public void on(TransferCanceledEvent event, @Timestamp Instant timestamp) {
        updateStatus(event.getId(), TransferStatus.CANCELED, event.getReason(), timestamp);
    }

    private void updateStatus(String id, TransferStatus status, String reason, Instant timestamp) {
        transfers.findById(id).ifPresent(t -> {
            t.setStatus(status);
            t.setStatusReason(reason);
            t.setLastUpdate(timestamp);
        });
    }

    // Événements publiés par beneficiary-service

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        beneficiaries.save(new BeneficiaryRef(event.getId(), fullName(event.getNom(), event.getPrenom()), event.getRib()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        beneficiaries.save(new BeneficiaryRef(event.getId(), fullName(event.getNom(), event.getPrenom()), event.getRib()));
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        beneficiaries.deleteById(event.getId());
    }

    private static String fullName(String nom, String prenom) {
        return prenom == null || prenom.isBlank() ? nom : prenom + " " + nom;
    }
}
