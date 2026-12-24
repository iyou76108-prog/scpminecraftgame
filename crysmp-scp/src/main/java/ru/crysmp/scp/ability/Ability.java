package ru.crysmp.scp.ability;

public interface Ability {
    String id();
    String displayName();
    String description();
    double energyCost();
    long defaultCooldownTicks();
    boolean execute(AbilityContext context);
}
