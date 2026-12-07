package ma.enset.bank.common.enums;

import java.util.Set;

/**
 * États d'un virement et transitions autorisées.
 * <pre>
 * PENDING  -> EXECUTED | REJECTED | CANCELED
 * EXECUTED -> (état final)
 * REJECTED -> (état final)
 * CANCELED -> (état final)
 * </pre>
 */
public enum TransferStatus {
    PENDING,
    EXECUTED,
    REJECTED,
    CANCELED;

    public Set<TransferStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> Set.of(EXECUTED, REJECTED, CANCELED);
            case EXECUTED, REJECTED, CANCELED -> Set.of();
        };
    }

    public boolean canTransitionTo(TransferStatus target) {
        return allowedTransitions().contains(target);
    }

    public boolean isFinal() {
        return allowedTransitions().isEmpty();
    }
}
