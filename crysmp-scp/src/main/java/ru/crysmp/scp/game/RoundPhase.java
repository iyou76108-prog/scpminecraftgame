package ru.crysmp.scp.game;

import java.util.EnumSet;
import java.util.Set;

public enum RoundPhase {
    WAITING,
    COUNTDOWN,
    ROLLING_SCP,
    ROLLING_INCIDENT,
    ACTIVE,
    ENDING;

    public boolean canTransitionTo(RoundPhase next) {
        if (next == this) return true;
        return switch (this) {
            case WAITING -> next == COUNTDOWN;
            case COUNTDOWN -> next == WAITING || next == ROLLING_SCP;
            case ROLLING_SCP -> next == WAITING || next == ROLLING_INCIDENT;
            case ROLLING_INCIDENT -> next == WAITING || next == ACTIVE;
            case ACTIVE -> next == ENDING;
            case ENDING -> next == WAITING;
        };
    }

    public void requireTransition(RoundPhase next) {
        if (!canTransitionTo(next)) {
            throw new IllegalStateException("Illegal round transition: " + this + " -> " + next);
        }
    }
}
