package ru.crysmp.scp.ability;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.ability.impl.*;
import ru.crysmp.scp.game.PlayerSession;
import ru.crysmp.scp.scp.SCPType;

import java.util.HashMap;
import java.util.Map;

public final class AbilityService {
    private final SCPBreachPlugin plugin;
    private final Map<String, Ability> abilities = new HashMap<>();
    private final NamespacedKey abilityKey;
    private long ticks;

    public AbilityService(SCPBreachPlugin plugin) {
        this.plugin = plugin;
        this.abilityKey = new NamespacedKey(plugin, "ability");
        register(new StoneLunge());
        register(new ShyPursuit());
        register(new PocketRift());
        register(new PestilentTouch());
        register(new InfectedHunt());
        register(new EchoLure());
        register(new AdaptiveRoar());
        register(new BladeStorm());
        register(new MaskWhisper());
        register(new JoyWave());
        register(new ScoutPulse());
        register(new RealityStep());
        register(new GateEdict());
        register(new FoundationAbility("foundation_guard"));
        register(new FoundationAbility("foundation_medic"));
        register(new FoundationAbility("foundation_engineer"));
        register(new FoundationAbility("foundation_rally"));
        register(new FoundationAbility("foundation_scan"));
        register(new FoundationAbility("foundation_contain"));
    }

    public void register(Ability ability) {
        if (abilities.putIfAbsent(ability.id(), ability) != null) {
            throw new IllegalStateException("Duplicate ability id: " + ability.id());
        }
    }

    public Ability get(String id) { return abilities.get(id); }
    public int size() { return abilities.size(); }

    public String abilityFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(abilityKey, PersistentDataType.STRING);
    }

    public void grantLoadout(Player player, PlayerSession session) {
        player.getInventory().clear();
        String id = session.scp() != null ? session.scp().abilityId() : session.role().abilityId();
        Ability ability = abilities.get(id);
        if (ability != null) player.getInventory().setItem(0, createAbilityItem(ability));
        if (session.scp() == SCPType.SCP_076_2 || session.scp() == SCPType.SCP_001_CLEF) {
            ItemStack weapon = new ItemStack(Material.NETHERITE_SWORD);
            ItemMeta weaponMeta = weapon.getItemMeta();
            if (session.scp() == SCPType.SCP_001_CLEF) {
                weaponMeta.setDisplayName(ChatColor.GOLD + "Меч священного пламени");
                weaponMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                weaponMeta.addEnchant(Enchantment.SHARPNESS, 8, true);
            } else {
                weaponMeta.setDisplayName(ChatColor.DARK_RED + "Клинок Able");
                weaponMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
            }
            weaponMeta.setUnbreakable(true);
            weapon.setItemMeta(weaponMeta);
            player.getInventory().setItem(1, weapon);
        }
        ItemStack identity = new ItemStack(Material.PAPER);
        ItemMeta meta = identity.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Протокол BREACH");
        meta.setLore(java.util.List.of(ChatColor.GRAY + session.displayRole(), ChatColor.DARK_GRAY + "Игрок остаётся реальным участником раунда."));
        identity.setItemMeta(meta);
        player.getInventory().setItem(8, identity);
    }

    private ItemStack createAbilityItem(Ability ability) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + ability.displayName());
        long cooldown = plugin.getConfig().getLong("abilities." + ability.id() + ".cooldown-seconds",
                Math.max(1, ability.defaultCooldownTicks() / 20));
        double energy = plugin.getConfig().getDouble("abilities." + ability.id() + ".energy", ability.energyCost());
        double range = plugin.getConfig().getDouble("abilities." + ability.id() + ".range", ability.range());
        meta.setLore(java.util.List.of(
                ChatColor.GRAY + ability.description(),
                ChatColor.YELLOW + "ПКМ — активировать",
                ChatColor.DARK_AQUA + "Тип: " + ability.type().name(),
                ChatColor.AQUA + "Радиус: " + range + " блоков",
                ChatColor.LIGHT_PURPLE + "Энергия: " + energy,
                ChatColor.GRAY + "Перезарядка: " + cooldown + " сек.",
                ChatColor.DARK_GRAY + "ID: " + ability.id()));
        meta.getPersistentDataContainer().set(abilityKey, PersistentDataType.STRING, ability.id());
        item.setItemMeta(meta);
        return item;
    }

    public boolean cast(Player player, String id) {
        PlayerSession session = plugin.rounds().session(player.getUniqueId());
        Ability ability = abilities.get(id);
        if (session == null || !session.alive() || ability == null || !plugin.rounds().isActive()) return false;
        if (!player.hasPermission("scp.ability")) {
            player.sendMessage("§cУ вас нет разрешения на использование способностей.");
            return false;
        }
        long now = System.currentTimeMillis();
        long nextUse = session.cooldowns().getOrDefault(id, 0L);
        if (now < nextUse) {
            player.sendMessage("§cПерезарядка: " + Math.max(1, (nextUse - now + 999) / 1000) + " сек.");
            return false;
        }
        double cost = plugin.getConfig().getDouble("abilities." + id + ".energy", ability.energyCost());
        if (session.energy() < cost) {
            player.sendMessage("§cНедостаточно энергии.");
            return false;
        }
        try {
            boolean success = ability.execute(new AbilityContext(plugin, player, session, id));
            if (!success) {
                player.sendMessage("§7Нет подходящей цели или условия способности не выполнены.");
                return false;
            }
            long cooldownSeconds = plugin.getConfig().getLong("abilities." + id + ".cooldown-seconds", Math.max(1, ability.defaultCooldownTicks() / 20));
            session.cooldowns().put(id, now + cooldownSeconds * 1000L);
            session.energy(session.energy() - cost);
            player.sendMessage("§d" + ability.displayName() + " §7активирована.");
            return true;
        } catch (RuntimeException exception) {
            plugin.getLogger().warning("Ability " + id + " failed for " + player.getName() + ": " + exception.getMessage());
            player.sendMessage("§cСпособность дала сбой. Администратор уведомлён.");
            return false;
        }
    }

    public void tick() {
        ticks++;
        if (ticks % 20 != 0 || !plugin.rounds().isActive()) return;
        double regen = plugin.getConfig().getDouble("game.energy.regeneration-per-second", 4.0);
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            PlayerSession session = plugin.rounds().session(player.getUniqueId());
            if (session != null && session.alive()) session.energy(session.energy() + regen);
        }
    }
}
