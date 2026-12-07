package ma.enset.bank.transfer.query.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.common.queries.Queries.GetAllTransfersQuery;
import ma.enset.bank.common.queries.Queries.GetTransferByIdQuery;
import ma.enset.bank.common.queries.Queries.GetTransfersByBeneficiaryQuery;
import ma.enset.bank.common.queries.Queries.GetTransfersByStatusQuery;
import ma.enset.bank.transfer.query.entities.Transfer;
import ma.enset.bank.transfer.query.repositories.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferQueryHandler {

    private final TransferRepository repository;

    @QueryHandler
    public Transfer[] on(GetAllTransfersQuery query) {
        return repository.findAllByOrderByDateDesc().toArray(new Transfer[0]);
    }

    @QueryHandler
    public Transfer on(GetTransferByIdQuery query) {
        return repository.findById(query.id()).orElse(null);
    }

    @QueryHandler
    public Transfer[] on(GetTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryIdOrderByDateDesc(query.beneficiaryId()).toArray(new Transfer[0]);
    }

    @QueryHandler
    public Transfer[] on(GetTransfersByStatusQuery query) {
        return repository.findByStatusOrderByDateDesc(query.status()).toArray(new Transfer[0]);
    }
}
