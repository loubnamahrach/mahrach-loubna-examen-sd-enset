package ma.enset.bank.transfer.query.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.common.enums.TransferStatus;
import ma.enset.bank.common.queries.Queries.GetAllTransfersQuery;
import ma.enset.bank.common.queries.Queries.GetTransferByIdQuery;
import ma.enset.bank.common.queries.Queries.GetTransfersByBeneficiaryQuery;
import ma.enset.bank.common.queries.Queries.GetTransfersByStatusQuery;
import ma.enset.bank.transfer.query.entities.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/queries/transfers")
@RequiredArgsConstructor
public class TransferQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public Transfer[] all(@RequestParam(required = false) TransferStatus status) {
        Object query = status == null ? new GetAllTransfersQuery() : new GetTransfersByStatusQuery(status);
        return queryGateway.query(query, ResponseTypes.instanceOf(Transfer[].class)).join();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transfer> byId(@PathVariable String id) {
        Transfer t = queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(Transfer.class)).join();
        return t == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(t);
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public Transfer[] byBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(Transfer[].class)).join();
    }
}
