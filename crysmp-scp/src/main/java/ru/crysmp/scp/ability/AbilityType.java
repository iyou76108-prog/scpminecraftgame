package ru.crysmp.scp.ability;

/** Ability categories supported by the framework. */
public enum AbilityType {
    ACTIVE,
    PASSIVE,
    TOGGLE,
    ULTIMATE,
    TRANSFORMATION,
    AREA,
    PROJECTILE,
    TELEPORT,
    CONTROL,
    SUPPORT;

    public static AbilityType infer(String id) {
        return switch (id) {
            case "gate_edict" -> ULTIMATE;
            case "stone_lunge", "pocket_rift", "reality_step" -> TELEPORT;
            case "shy_pursuit", "mask_whisper", "foundation_contain" -> CONTROL;
            case "echo_lure", "adaptive_roar", "foundation_rally" -> AREA;
            case "joy_wave", "scout_pulse", "foundation_medic", "foundation_scan" -> SUPPORT;
            default -> ACTIVE;
        };
    }

    public static double defaultRange(String id) {
        return switch (id) {
            case "stone_lunge" -> 18.0;
            case "shy_pursuit", "scout_pulse", "foundation_scan" -> 24.0;
            case "pocket_rift" -> 8.0;
            case "pestilent_touch" -> 3.2;
            case "echo_lure" -> 7.0;
            case "adaptive_roar", "joy_wave", "foundation_medic" -> 8.0;
            case "blade_storm", "foundation_guard" -> 4.5;
            case "mask_whisper" -> 9.0;
            case "reality_step" -> 8.0;
            case "gate_edict" -> 13.0;
            case "0492_hunt" -> 8.0;
            case "foundation_contain" -> 10.0;
            case "foundation_rally" -> 18.0;
            default -> 0.0;
        };
    }
}
