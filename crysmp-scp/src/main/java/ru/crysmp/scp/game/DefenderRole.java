package ru.crysmp.scp.game;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public enum DefenderRole {
    GUARD("Охранник", "foundation_guard"),
    MOG("Боец МОГ", "foundation_rally"),
    SCIENTIST("Учёный", "foundation_scan"),
    MEDIC("Медик", "foundation_medic"),
    ENGINEER("Инженер", "foundation_engineer"),
    COMMANDER("Командир МОГ", "foundation_rally"),
    CONTAINMENT("Специалист по содержанию", "foundation_contain");

    private final String displayName;
    private final String abilityId;

    DefenderRole(String displayName, String abilityId) {
        this.displayName = displayName;
        this.abilityId = abilityId;
    }

    public String displayName() { return displayName; }
    public String abilityId() { return abilityId; }

    public static DefenderRole random() {
        DefenderRole[] roles = values();
        return roles[ThreadLocalRandom.current().nextInt(roles.length)];
    }
}
