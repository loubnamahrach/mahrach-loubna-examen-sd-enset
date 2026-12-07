package ma.enset.bank.beneficiary.commands.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.common.commands.CreateBeneficiaryCommand;
import ma.enset.bank.common.commands.DeleteBeneficiaryCommand;
import ma.enset.bank.common.commands.UpdateBeneficiaryCommand;
import ma.enset.bank.common.dtos.Dtos.CreateBeneficiaryRequest;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public CompletableFuture<String> create(@RequestBody CreateBeneficiaryRequest request) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                request.nom(), request.prenom(), request.rib(), request.type()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody CreateBeneficiaryRequest request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(id,
                request.nom(), request.prenom(), request.rib(), request.type()));
    }

    @DeleteMapping("/{id}")
    public CompletableFuture<Void> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id));
    }

    /**
     * Historique des événements d'un bénéficiaire lu directement dans l'Event Store.
     */
    @GetMapping("/{id}/events")
    public List<Map<String, Object>> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> Map.<String, Object>of(
                        "sequence", e.getSequenceNumber(),
                        "type", e.getPayloadType().getSimpleName(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload", e.getPayload()))
                .toList();
    }
}
