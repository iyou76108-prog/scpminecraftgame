package ru.crysmp.scp.events;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Door;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.arena.ZoneManager;
import ru.crysmp.scp.game.Faction;
import ru.crysmp.scp.game.PlayerSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class IncidentManager {
    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("acid-rain", "Ядовитый дождь"),
            Map.entry("flooding", "Затопление комплекса"),
            Map.entry("blackout", "Полное отключение электричества"),
            Map.entry("containment-breach", "Побег опасных SCP"),
            Map.entry("biohazard", "Биологическое заражение"),
            Map.entry("toxic-fog", "Токсичный туман"),
            Map.entry("ventilation-failure", "Поломка вентиляции"),
            Map.entry("lockdown", "Аварийное закрытие дверей"),
            Map.entry("reactor-failure", "Нарушение работы реактора"),
            Map.entry("containment-cascade", "Массовый отказ систем содержания"),
            Map.entry("quarantine", "Карантин комплекса"),
            Map.entry("lab-accident", "Авария лаборатории"),
            Map.entry("decompression", "Разгерметизация подземных секций"),
            Map.entry("evacuation", "Протокол эвакуации"),
            Map.entry("emergency-protocol", "Полный режим чрезвычайной ситуации")
    );

    private final SCPBreachPlugin plugin;
    private final Random random = new Random();
    private final Map<Block, BlockData> changedBlocks = new HashMap<>();
    private YamlConfiguration config;
    private String currentId;
    private int warningRemaining;
    private int remaining;
    private int ticks;
    private int floodLayer;
    private int floodBlocks;

    public IncidentManager(SCPBreachPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        config = YamlConfiguration.loadConfiguration(plugin.getDataFolder().toPath().resolve("events.yml").toFile());
    }

    public String currentId() { return currentId; }
    public String displayName() { return currentId == null ? "Без активной ситуации" : NAMES.getOrDefault(currentId, currentId); }

    public List<String> ids() {
        return NAMES.keySet().stream().sorted().toList();
    }

    public String displayNameFor(String id) {
        return NAMES.getOrDefault(id, id);
    }

    public String rollRandomId() {
        ConfigurationSection section = config.getConfigurationSection("incidents");
        if (section == null) return null;
        List<String> ids = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0.0;
        for (String id : section.getKeys(false)) {
            if (!NAMES.containsKey(id) || !section.getBoolean(id + ".enabled", true)) continue;
            double weight = section.getDouble(id + ".weight", 1.0);
            if (weight <= 0.0) continue;
            ids.add(id);
            weights.add(weight);
            total += weight;
        }
        if (ids.isEmpty()) return null;
        double roll = random.nextDouble() * total;
        for (int i = 0; i < ids.size(); i++) {
            roll -= weights.get(i);
            if (roll <= 0.0) return ids.get(i);
        }
        return ids.get(ids.size() - 1);
    }

    public boolean startRandom() {
        String id = rollRandomId();
        return id != null && start(id);
    }

    public boolean start(String id) {
        if (!NAMES.containsKey(id) || currentId != null) return false;
        if (!config.getBoolean("incidents." + id + ".enabled", true)) return false;
        currentId = id;
        remaining = config.getInt("incidents." + id + ".duration",
                plugin.getConfig().getInt("incidents.default-duration-seconds", 150));
        warningRemaining = plugin.getConfig().getInt("incidents.warning-seconds", 8);
        floodLayer = 0;
        floodBlocks = 0;
        plugin.hud().incidentWarning(displayName());
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.6f);
        }
        return true;
    }

    public void tick() {
        ticks++;
        if (ticks % 20 != 0 || currentId == null) return;
        if (warningRemaining > 0) {
            warningRemaining--;
            if (warningRemaining == 0) {
                plugin.hud().incidentStarted(displayName());
                applyInitial();
            }
            return;
        }
        remaining--;
        applyEffects();
        if (remaining <= 0) stop();
    }

    public void engineerRepair(Player player) {
        if (currentId == null) return;
        if (List.of("blackout", "ventilation-failure", "lockdown", "reactor-failure").contains(currentId)) {
            remaining = Math.max(0, remaining - 45);
            player.sendMessage("§aПрогресс восстановления: -" + 45 + " сек. до завершения инцидента.");
            if (remaining == 0) stop();
        }
    }

    private void applyInitial() {
        if ("blackout".equals(currentId)) {
            for (Player player : Bukkit.getOnlinePlayers()) player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, Math.max(40, remaining * 20), 0, false, false, false));
        }
        if ("lockdown".equals(currentId) || "containment-cascade".equals(currentId)) closeDoors();
        if ("flooding".equals(currentId)) floodStep();
        if ("containment-breach".equals(currentId)) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerSession session = plugin.rounds().session(player.getUniqueId());
                if (session != null && session.faction() == Faction.PREDATORS) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, remaining * 20, 0, false, false, false));
                }
            }
        }
    }

    private void applyEffects() {
        if ("flooding".equals(currentId) && remaining % 5 == 0) floodStep();
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerSession session = plugin.rounds().session(player.getUniqueId());
            if (session == null || !session.alive()) continue;
            boolean outside = plugin.zones().isInside(player.getLocation(), "outside")
                    || (!hasZone("outside") && !plugin.zones().isInside(player.getLocation(), "interior"));
            switch (currentId) {
                case "acid-rain" -> {
                    if (outside) {
                        player.damage(1.0);
                        player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 45, 0, false, false, false));
                        player.getWorld().spawnParticle(Particle.DRIPPING_DRIPSTONE_WATER, player.getLocation().add(0, 1, 0), 8, 0.35, 0.5, 0.35, 0.01);
                    }
                }
                case "blackout" -> player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 50, 0, false, false, false));
                case "biohazard" -> {
                    if (!plugin.zones().isInside(player.getLocation(), "interior") || session.scp() == null) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 0, false, false, false));
                    }
                }
                case "toxic-fog" -> {
                    if (plugin.zones().isInside(player.getLocation(), "lower")) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 45, 0, false, false, false));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 0, false, false, false));
                    }
                }
                case "ventilation-failure" -> {
                    if (plugin.zones().isInside(player.getLocation(), "interior")) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 60, 0, false, false, false));
                    }
                }
                case "reactor-failure" -> {
                    if (plugin.zones().isInside(player.getLocation(), "reactor")) {
                        player.damage(2.0);
                        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation(), 10, 0.5, 0.5, 0.5, 0.04);
                    }
                }
                case "quarantine" -> {
                    if (plugin.zones().isInside(player.getLocation(), "lower")) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 45, 1, false, false, false));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 45, 0, false, false, false));
                    }
                }
                case "lab-accident" -> {
                    if (plugin.zones().isInside(player.getLocation(), "laboratory")) {
                        player.damage(1.5);
                        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 0, false, false, false));
                    }
                }
                case "decompression" -> {
                    if (plugin.zones().isInside(player.getLocation(), "lower")) {
                        Vector pull = player.getLocation().getDirection().multiply(-0.15);
                        pull.setY(0.2);
                        player.setVelocity(player.getVelocity().add(pull));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 60, 0, false, false, false));
                    }
                }
                case "evacuation" -> {
                    if (session.faction() == Faction.DEFENDERS) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 0, false, false, false));
                    }
                }
                case "emergency-protocol" -> {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 45, 0, false, false, false));
                    if (session.faction() == Faction.PREDATORS) player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 0, false, false, false));
                }
                case "containment-breach" -> {
                    if (session.faction() == Faction.PREDATORS) player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 0, false, false, false));
                }
                case "containment-cascade" -> {
                    if (session.faction() == Faction.DEFENDERS) player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 45, 0, false, false, false));
                    else player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 0, false, false, false));
                }
                case "lockdown" -> {
                    if (plugin.zones().isInside(player.getLocation(), "lower")) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 45, 0, false, false, false));
                    }
                }
            }
        }
    }

    private boolean hasZone(String id) { return plugin.zones().region(id) != null; }

    private void floodStep() {
        ZoneManager.Region region = plugin.zones().region("flood");
        if (region == null) return;
        int maximum = plugin.getConfig().getInt("incidents.flood.max-blocks", 384);
        int perStep = plugin.getConfig().getInt("incidents.flood.blocks-per-step", 24);
        int y = region.minY() + 1 + floodLayer;
        if (y > region.maxY() || floodBlocks >= maximum) return;
        int changed = 0;
        outer:
        for (int x = region.minX(); x <= region.maxX(); x++) {
            for (int z = region.minZ(); z <= region.maxZ(); z++) {
                Block block = region.world().getBlockAt(x, y, z);
                if (!block.isPassable() || block.getType() == Material.WATER) continue;
                changedBlocks.putIfAbsent(block, block.getBlockData().clone());
                block.setType(Material.WATER, false);
                changed++;
                floodBlocks++;
                if (changed >= perStep || floodBlocks >= maximum) break outer;
            }
        }
        floodLayer++;
    }

    private void closeDoors() {
        ZoneManager.Region region = plugin.zones().region("lower");
        if (region == null) region = plugin.zones().region("interior");
        if (region == null) return;
        int changed = 0;
        for (int x = region.minX(); x <= region.maxX() && changed < 1200; x++) {
            for (int y = region.minY(); y <= region.maxY() && changed < 1200; y++) {
                for (int z = region.minZ(); z <= region.maxZ() && changed < 1200; z++) {
                    Block block = region.world().getBlockAt(x, y, z);
                    BlockData data = block.getBlockData();
                    if (data instanceof Door door && door.isOpen()) {
                        changedBlocks.putIfAbsent(block, data.clone());
                        door.setOpen(false);
                        block.setBlockData(door, false);
                        changed++;
                    }
                }
            }
        }
    }

    public void stop() {
        for (Map.Entry<Block, BlockData> entry : changedBlocks.entrySet()) {
            try { entry.getKey().setBlockData(entry.getValue(), false); }
            catch (RuntimeException exception) { plugin.getLogger().warning("Could not restore incident block: " + exception.getMessage()); }
        }
        changedBlocks.clear();
        currentId = null;
        warningRemaining = 0;
        remaining = 0;
        floodLayer = 0;
        floodBlocks = 0;
    }
}
