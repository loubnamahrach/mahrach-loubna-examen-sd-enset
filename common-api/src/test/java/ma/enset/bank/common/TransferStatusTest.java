package ma.enset.bank.common;

import ma.enset.bank.common.enums.TransferStatus;
import org.junit.jupiter.api.Test;

import static ma.enset.bank.common.enums.TransferStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class TransferStatusTest {

    @Test
    void pendingCanMoveToAnyFinalState() {
        assertTrue(PENDING.canTransitionTo(EXECUTED));
        assertTrue(PENDING.canTransitionTo(REJECTED));
        assertTrue(PENDING.canTransitionTo(CANCELED));
        assertFalse(PENDING.canTransitionTo(PENDING));
    }

    @Test
    void finalStatesAreTerminal() {
        for (TransferStatus s : new TransferStatus[]{EXECUTED, REJECTED, CANCELED}) {
            assertTrue(s.isFinal());
            for (TransferStatus t : TransferStatus.values()) {
                assertFalse(s.canTransitionTo(t), s + " -> " + t);
            }
        }
    }
}
