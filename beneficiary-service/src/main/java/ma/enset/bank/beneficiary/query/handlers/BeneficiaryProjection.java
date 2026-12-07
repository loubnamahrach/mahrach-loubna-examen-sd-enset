package ma.enset.bank.beneficiary.query.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import ma.enset.bank.beneficiary.query.repositories.BeneficiaryRepository;
import ma.enset.bank.common.events.BeneficiaryCreatedEvent;
import ma.enset.bank.common.events.BeneficiaryDeletedEvent;
import ma.enset.bank.common.events.BeneficiaryUpdatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
@ProcessingGroup("beneficiary-projection")
@RequiredArgsConstructor
@Transactional
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event, @Timestamp Instant timestamp) {
        log.info("Projection : bénéficiaire créé {}", event.getId());
        repository.save(Beneficiary.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .type(event.getType())
                .createdAt(timestamp)
                .updatedAt(timestamp)
                .build());
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event, @Timestamp Instant timestamp) {
        repository.findById(event.getId()).ifPresent(b -> {
            b.setNom(event.getNom());
            b.setPrenom(event.getPrenom());
            b.setRib(event.getRib());
            b.setType(event.getType());
            b.setUpdatedAt(timestamp);
        });
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        repository.deleteById(event.getId());
    }
}
