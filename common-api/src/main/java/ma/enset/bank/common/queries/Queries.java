package ma.enset.bank.common.queries;

import ma.enset.bank.common.enums.TransferStatus;

/**
 * Requêtes de la partie lecture (CQRS).
 */
public final class Queries {
    private Queries() {
    }

    public record GetAllBeneficiariesQuery() {
    }

    public record GetBeneficiaryByIdQuery(String id) {
    }

    public record SearchBeneficiariesQuery(String keyword) {
    }

    public record GetAllTransfersQuery() {
    }

    public record GetTransferByIdQuery(String id) {
    }

    public record GetTransfersByBeneficiaryQuery(String beneficiaryId) {
    }

    public record GetTransfersByStatusQuery(TransferStatus status) {
    }
}
