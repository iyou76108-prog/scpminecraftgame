package ru.crysmp.scp.ability;

public abstract class AbstractAbility implements Ability {
    private final String id;
    private final String displayName;
    private final String description;
    private final double energyCost;
    private final long cooldownTicks;

    protected AbstractAbility(String id, String displayName, String description, double energyCost, long cooldownTicks) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.energyCost = energyCost;
        this.cooldownTicks = cooldownTicks;
    }

    @Override public final String id() { return id; }
    @Override public final String displayName() { return displayName; }
    @Override public final String description() { return description; }
    @Override public final double energyCost() { return energyCost; }
    @Override public final long defaultCooldownTicks() { return cooldownTicks; }
}
