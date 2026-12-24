package ru.crysmp.scp.scp;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.game.Faction;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class SCPRegistry {
    private final SCPBreachPlugin plugin;
    private final Random random = new Random();
    private YamlConfiguration config;

    public SCPRegistry(SCPBreachPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        config = YamlConfiguration.loadConfiguration(plugin.getDataFolder().toPath().resolve("scps.yml").toFile());
    }

    public List<SCPType> all() {
        return List.of(SCPType.values());
    }

    public SCPType byId(String id) {
        return SCPType.byId(id);
    }

    public List<SCPType> rouletteOptions(Faction faction, boolean allowApocalyptic) {
        List<SCPType> options = new ArrayList<>();
        for (SCPType type : SCPType.values()) {
            if (type.defaultFaction() != faction) continue;
            String path = "scps." + type.id().toLowerCase(java.util.Locale.ROOT);
            if (!config.getBoolean(path + ".enabled", true)) continue;
            if (config.getDouble(path + ".weight", type.defaultWeight()) <= 0.0) continue;
            if (config.getBoolean(path + ".scenario-only", false) && !allowApocalyptic) continue;
            if (type == SCPType.SCP_049_2) continue;
            options.add(type);
        }
        return List.copyOf(options);
    }

    public SCPType roll(Faction faction, Set<String> alreadySelected, boolean allowApocalyptic) {
        List<SCPType> candidates = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0.0;
        for (SCPType type : SCPType.values()) {
            if (type.defaultFaction() != faction) continue;
            String path = "scps." + type.id().toLowerCase(java.util.Locale.ROOT);
            if (!config.getBoolean(path + ".enabled", true)) continue;
            if (type.isClef001() && !allowApocalyptic) continue;
            if (config.getBoolean(path + ".scenario-only", false) && !allowApocalyptic) continue;
            int cap = config.getInt(path + ".max-per-round", type.defaultMaxPerRound());
            long used = alreadySelected.stream().filter(type.id()::equalsIgnoreCase).count();
            if (used >= cap) continue;
            double weight = config.getDouble(path + ".weight", type.defaultWeight());
            if (weight <= 0) continue;
            candidates.add(type);
            weights.add(weight);
            total += weight;
        }
        if (candidates.isEmpty()) return null;
        double roll = random.nextDouble() * total;
        for (int i = 0; i < candidates.size(); i++) {
            roll -= weights.get(i);
            if (roll <= 0) return candidates.get(i);
        }
        return candidates.get(candidates.size() - 1);
    }
}
