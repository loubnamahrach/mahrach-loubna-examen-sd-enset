package ma.enset.bank.transfer.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.bank.common.enums.TransferStatus;
import ma.enset.bank.common.queries.Queries.GetAllTransfersQuery;
import ma.enset.bank.common.queries.Queries.GetTransferByIdQuery;
import ma.enset.bank.common.queries.Queries.GetTransfersByBeneficiaryQuery;
import ma.enset.bank.common.queries.Queries.GetTransfersByStatusQuery;
import ma.enset.bank.transfer.query.entities.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Outils MCP exposant la partie lecture du service des virements.
 */
@Component
@RequiredArgsConstructor
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    @Tool(name = "listTransfers", description = "Retourne tous les virements, du plus récent au plus ancien")
    public Transfer[] listTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(),
                ResponseTypes.instanceOf(Transfer[].class)).join();
    }

    @Tool(name = "getTransfer", description = "Retourne le détail d'un virement à partir de son identifiant")
    public Transfer getTransfer(@ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(Transfer.class)).join();
    }

    @Tool(name = "listTransfersByBeneficiary", description = "Retourne les virements émis vers un bénéficiaire donné")
    public Transfer[] listTransfersByBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(Transfer[].class)).join();
    }

    @Tool(name = "listTransfersByStatus", description = "Retourne les virements ayant un état donné : PENDING, EXECUTED, REJECTED ou CANCELED")
    public Transfer[] listTransfersByStatus(@ToolParam(description = "État recherché") TransferStatus status) {
        return queryGateway.query(new GetTransfersByStatusQuery(status),
                ResponseTypes.instanceOf(Transfer[].class)).join();
    }
}
