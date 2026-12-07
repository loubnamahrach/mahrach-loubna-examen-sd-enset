package ma.enset.bank.transfer.commands.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.common.commands.CancelTransferCommand;
import ma.enset.bank.common.commands.CreateTransferCommand;
import ma.enset.bank.common.commands.ExecuteTransferCommand;
import ma.enset.bank.common.commands.RejectTransferCommand;
import ma.enset.bank.common.dtos.Dtos.CreateTransferRequest;
import ma.enset.bank.common.dtos.Dtos.ReasonRequest;
import ma.enset.bank.transfer.commands.exceptions.BusinessRuleException;
import ma.enset.bank.transfer.query.repositories.BeneficiaryRefRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
@RequiredArgsConstructor
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;
    private final BeneficiaryRefRepository beneficiaries;

    @PostMapping
    public CompletableFuture<String> create(@RequestBody CreateTransferRequest request) {
        if (request.beneficiaryId() != null && !beneficiaries.existsById(request.beneficiaryId())) {
            throw new BusinessRuleException("Bénéficiaire inconnu : " + request.beneficiaryId());
        }
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(), request.beneficiaryId(), request.sourceRib(),
                request.amount(), request.description(), Instant.now(), request.type()));
    }

    @PutMapping("/{id}/execute")
    public CompletableFuture<Void> execute(@PathVariable String id) {
        return commandGateway.send(new ExecuteTransferCommand(id));
    }

    @PutMapping("/{id}/reject")
    public CompletableFuture<Void> reject(@PathVariable String id, @RequestBody(required = false) ReasonRequest body) {
        return commandGateway.send(new RejectTransferCommand(id, body == null ? null : body.reason()));
    }

    @PutMapping("/{id}/cancel")
    public CompletableFuture<Void> cancel(@PathVariable String id, @RequestBody(required = false) ReasonRequest body) {
        return commandGateway.send(new CancelTransferCommand(id, body == null ? null : body.reason()));
    }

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
