package ma.enset.bank.beneficiary.query.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import ma.enset.bank.common.queries.Queries.GetAllBeneficiariesQuery;
import ma.enset.bank.common.queries.Queries.GetBeneficiaryByIdQuery;
import ma.enset.bank.common.queries.Queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/queries/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public Beneficiary[] all(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return queryGateway.query(new SearchBeneficiariesQuery(keyword),
                    ResponseTypes.instanceOf(Beneficiary[].class)).join();
        }
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(Beneficiary[].class)).join();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Beneficiary> byId(@PathVariable String id) {
        Beneficiary b = queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)).join();
        return b == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(b);
    }
}
