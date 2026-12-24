package ru.crysmp.scp.ability;

public abstract class AbstractAbility implements Ability {
    private final String id;
    private final String displayName;
    private final String description;
    private final double energyCost;
    private final long cooldownTicks;
    private final AbilityType type;
    private final double range;

    protected AbstractAbility(String id, String displayName, String description, double energyCost, long cooldownTicks) {
        this(id, displayName, description, energyCost, cooldownTicks,
                AbilityType.infer(id), AbilityType.defaultRange(id));
    }

    protected AbstractAbility(String id, String displayName, String description, double energyCost,
                              long cooldownTicks, AbilityType type, double range) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Ability id cannot be blank");
        if (range < 0 || !Double.isFinite(range)) throw new IllegalArgumentException("Ability range must be finite and non-negative");
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.energyCost = Math.max(0.0, energyCost);
        this.cooldownTicks = Math.max(0L, cooldownTicks);
        this.type = type;
        this.range = range;
    }

    @Override public final String id() { return id; }
    @Override public final String displayName() { return displayName; }
    @Override public final String description() { return description; }
    @Override public final double energyCost() { return energyCost; }
    @Override public final long defaultCooldownTicks() { return cooldownTicks; }
    @Override public final AbilityType type() { return type; }
    @Override public final double range() { return range; }
    @Override public final String animationId() { return "scp.ability." + id; }
    @Override public final String soundId() { return "scp.ability." + id + ".sound"; }
}
