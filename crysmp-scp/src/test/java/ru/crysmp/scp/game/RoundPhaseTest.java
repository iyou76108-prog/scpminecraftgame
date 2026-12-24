package ru.crysmp.scp.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoundPhaseTest {
    @Test
    void validRoundFlowTransitionsAreAllowed() {
        assertTrue(RoundPhase.WAITING.canTransitionTo(RoundPhase.COUNTDOWN));
        assertTrue(RoundPhase.COUNTDOWN.canTransitionTo(RoundPhase.ROLLING_SCP));
        assertTrue(RoundPhase.ROLLING_SCP.canTransitionTo(RoundPhase.ROLLING_INCIDENT));
        assertTrue(RoundPhase.ROLLING_INCIDENT.canTransitionTo(RoundPhase.ACTIVE));
        assertTrue(RoundPhase.ACTIVE.canTransitionTo(RoundPhase.ENDING));
        assertTrue(RoundPhase.ENDING.canTransitionTo(RoundPhase.WAITING));
    }

    @Test
    void illegalTransitionsAreRejected() {
        assertFalse(RoundPhase.WAITING.canTransitionTo(RoundPhase.ACTIVE));
        assertFalse(RoundPhase.COUNTDOWN.canTransitionTo(RoundPhase.ENDING));
        assertFalse(RoundPhase.ROLLING_SCP.canTransitionTo(RoundPhase.ENDING));
        assertThrows(IllegalStateException.class,
                () -> RoundPhase.WAITING.requireTransition(RoundPhase.ACTIVE));
    }
}
