package ma.enset.bank.beneficiary.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import ma.enset.bank.common.queries.Queries.GetAllBeneficiariesQuery;
import ma.enset.bank.common.queries.Queries.GetBeneficiaryByIdQuery;
import ma.enset.bank.common.queries.Queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Outils MCP exposant la partie lecture du service des bénéficiaires.
 */
@Component
@RequiredArgsConstructor
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    @Tool(name = "listBeneficiaries", description = "Retourne la liste de tous les bénéficiaires du client (id, nom, prénom, RIB, type de personne)")
    public Beneficiary[] listBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(Beneficiary[].class)).join();
    }

    @Tool(name = "getBeneficiary", description = "Retourne le détail d'un bénéficiaire à partir de son identifiant")
    public Beneficiary getBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)).join();
    }

    @Tool(name = "searchBeneficiaries", description = "Recherche les bénéficiaires dont le nom ou le prénom contient le mot-clé")
    public Beneficiary[] searchBeneficiaries(@ToolParam(description = "Mot-clé recherché dans le nom ou le prénom") String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword),
                ResponseTypes.instanceOf(Beneficiary[].class)).join();
    }
}
