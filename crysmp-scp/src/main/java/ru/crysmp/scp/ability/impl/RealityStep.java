package ru.crysmp.scp.ability.impl;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class RealityStep extends AbstractAbility {
    public RealityStep() { super("reality_step", "Искажение реальности", "Переместиться в видимую точку и аномально создать предмет.", 35, 600); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        Location destination = player.getEyeLocation().add(player.getEyeLocation().getDirection().normalize().multiply(context.range(8.0)));
        destination.setPitch(player.getLocation().getPitch());
        destination.setYaw(player.getLocation().getYaw());
        if (!destination.getBlock().isPassable() || !destination.clone().add(0, 1, 0).getBlock().isPassable()) return false;
        destination.setY(destination.getBlockY());
        player.teleport(destination);
        if (player.getInventory().firstEmpty() >= 0) player.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 1));
        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 8.0));
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 80, 0.8, 1.0, 0.8, 0.2);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.5f, 1.4f);
        return true;
    }
}
