package ma.enset.bank.beneficiary.query.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import ma.enset.bank.beneficiary.query.repositories.BeneficiaryRepository;
import ma.enset.bank.common.queries.Queries.GetAllBeneficiariesQuery;
import ma.enset.bank.common.queries.Queries.GetBeneficiaryByIdQuery;
import ma.enset.bank.common.queries.Queries.SearchBeneficiariesQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    @QueryHandler
    public Beneficiary[] on(GetAllBeneficiariesQuery query) {
        return repository.findAll().toArray(new Beneficiary[0]);
    }

    @QueryHandler
    public Beneficiary on(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id()).orElse(null);
    }

    @QueryHandler
    public Beneficiary[] on(SearchBeneficiariesQuery query) {
        return repository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(query.keyword(), query.keyword()).toArray(new Beneficiary[0]);
    }
}
