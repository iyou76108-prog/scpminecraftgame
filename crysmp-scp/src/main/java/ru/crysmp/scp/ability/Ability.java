package ru.crysmp.scp.ability;

public interface Ability {
    String id();
    String displayName();
    String description();
    double energyCost();
    long defaultCooldownTicks();
    AbilityType type();
    double range();
    String animationId();
    String soundId();
    boolean execute(AbilityContext context);
}
