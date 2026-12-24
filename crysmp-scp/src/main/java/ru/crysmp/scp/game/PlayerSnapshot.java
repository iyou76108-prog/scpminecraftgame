package ru.crysmp.scp.game;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class PlayerSnapshot {
    private final Location location;
    private final ItemStack[] contents;
    private final ItemStack[] armor;
    private final ItemStack offhand;
    private final GameMode gameMode;
    private final double health;
    private final double maxHealth;
    private final int food;
    private final float saturation;
    private final int fireTicks;
    private final boolean allowFlight;
    private final boolean flying;
    private final float walkSpeed;
    private final float flySpeed;
    private final List<PotionEffect> effects;

    private PlayerSnapshot(Player player) {
        this.location = player.getLocation().clone();
        this.contents = cloneItems(player.getInventory().getContents());
        this.armor = cloneItems(player.getInventory().getArmorContents());
        this.offhand = cloneItem(player.getInventory().getItemInOffHand());
        this.gameMode = player.getGameMode();
        this.health = player.getHealth();
        this.maxHealth = player.getAttribute(Attribute.MAX_HEALTH) == null ? 20.0 : player.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
        this.food = player.getFoodLevel();
        this.saturation = player.getSaturation();
        this.fireTicks = player.getFireTicks();
        this.allowFlight = player.getAllowFlight();
        this.flying = player.isFlying();
        this.walkSpeed = player.getWalkSpeed();
        this.flySpeed = player.getFlySpeed();
        this.effects = new ArrayList<>(player.getActivePotionEffects());
    }

    public static PlayerSnapshot capture(Player player) {
        return new PlayerSnapshot(player);
    }

    public void restore(Player player) {
        player.setGameMode(gameMode);
        if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(maxHealth);
        }
        player.getInventory().clear();
        player.getInventory().setContents(cloneItems(contents));
        player.getInventory().setArmorContents(cloneItems(armor));
        player.getInventory().setItemInOffHand(cloneItem(offhand));
        player.setFoodLevel(food);
        player.setSaturation(saturation);
        player.setFireTicks(fireTicks);
        player.setWalkSpeed(walkSpeed);
        player.setFlySpeed(flySpeed);
        player.setAllowFlight(allowFlight);
        if (allowFlight) player.setFlying(flying);
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
        for (PotionEffect effect : effects) player.addPotionEffect(effect);
        player.teleport(location);
        double safeHealth = Math.max(1.0, Math.min(health, player.getMaxHealth()));
        player.setHealth(safeHealth);
    }

    private static ItemStack[] cloneItems(ItemStack[] items) {
        ItemStack[] result = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++) result[i] = cloneItem(items[i]);
        return result;
    }

    private static ItemStack cloneItem(ItemStack item) {
        return item == null ? null : item.clone();
    }
}
