package ma.enset.bank.common.dtos;

import ma.enset.bank.common.enums.PersonType;
import ma.enset.bank.common.enums.TransferType;

import java.math.BigDecimal;

public final class Dtos {
    private Dtos() {
    }

    public record CreateBeneficiaryRequest(String nom, String prenom, String rib, PersonType type) {
    }

    public record CreateTransferRequest(String beneficiaryId, String sourceRib, BigDecimal amount,
                                        String description, TransferType type) {
    }

    public record ReasonRequest(String reason) {
    }
}
