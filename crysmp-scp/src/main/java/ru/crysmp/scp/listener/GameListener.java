package ru.crysmp.scp.listener;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.game.PlayerSession;
import ru.crysmp.scp.scp.SCPType;

public final class GameListener implements Listener {
    private final SCPBreachPlugin plugin;

    public GameListener(SCPBreachPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_AIR
                && event.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) return;
        String ability = plugin.abilities().abilityFromItem(event.getItem());
        if (ability == null) return;
        event.setCancelled(true);
        plugin.abilities().cast(event.getPlayer(), ability);
    }

    @EventHandler
    public void onFriendlyFire(EntityDamageByEntityEvent event) {
        Player damager = null;
        if (event.getDamager() instanceof Player player) damager = player;
        else if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player player) damager = player;
        if (damager == null || !(event.getEntity() instanceof Player target)) return;
        if (plugin.rounds().isAlly(damager, target)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        PlayerSession session = plugin.rounds().session(player.getUniqueId());
        if (session == null || !session.alive()) return;
        if (session.scp() == SCPType.SCP_001_CLEF) {
            event.setCancelled(true);
            if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
                player.teleport(player.getWorld().getSpawnLocation());
                player.setFallDistance(0);
            }
            return;
        }
        if (session.scp() == SCPType.SCP_343 && event.getCause() != EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
            return;
        }
        if (session.scp() == SCPType.SCP_682) {
            double multiplier = plugin.rounds().recordDamage(player, event.getCause().name());
            event.setDamage(event.getDamage() * multiplier);
        }
        if (session.scp() == SCPType.SCP_001_CLEF && event.getCause() != EntityDamageEvent.DamageCause.VOID) {
            event.setDamage(event.getDamage() * 0.25);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        if (event.getFrom().getWorld() != null && event.getFrom().getWorld().equals(event.getTo().getWorld())
                && event.getFrom().distanceSquared(event.getTo()) > 0.02 && !event.getPlayer().isSneaking()) {
            plugin.rounds().recordNoise(event.getPlayer());
        }
        PlayerSession session = plugin.rounds().session(event.getPlayer().getUniqueId());
        if (session == null || !session.alive() || session.scp() != SCPType.SCP_173) return;
        if (plugin.rounds().isObserved(event.getPlayer())
                && (event.getFrom().getBlockX() != event.getTo().getBlockX()
                || event.getFrom().getBlockY() != event.getTo().getBlockY()
                || event.getFrom().getBlockZ() != event.getTo().getBlockZ())) {
            event.setTo(event.getFrom());
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (plugin.rounds().session(player.getUniqueId()) == null) return;
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
        event.setDroppedExp(0);
        event.setDeathMessage(null);
        plugin.rounds().handleDeath(player);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        plugin.rounds().handleRespawn(event);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getServer().getScheduler().runTask(plugin, () -> plugin.rounds().handleJoin(event.getPlayer()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.rounds().handleQuit(event.getPlayer());
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (plugin.abilities().abilityFromItem(event.getItemDrop().getItemStack()) != null) event.setCancelled(true);
        if (plugin.rounds().isActive() && plugin.rounds().session(event.getPlayer().getUniqueId()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        if (plugin.rounds().isActive() && plugin.rounds().session(event.getPlayer().getUniqueId()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventory(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (plugin.rounds().session(player.getUniqueId()) == null || !plugin.rounds().isActive()) return;
        if (plugin.abilities().abilityFromItem(event.getCurrentItem()) != null
                || plugin.abilities().abilityFromItem(event.getCursor()) != null) event.setCancelled(true);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (plugin.rounds().isActive() && !event.getPlayer().hasPermission("scp.admin")) event.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (plugin.rounds().isActive() && !event.getPlayer().hasPermission("scp.admin")) event.setCancelled(true);
    }
}
