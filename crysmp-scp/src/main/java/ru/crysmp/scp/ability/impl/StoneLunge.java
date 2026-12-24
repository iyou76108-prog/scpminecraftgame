package ru.crysmp.scp.ability.impl;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class StoneLunge extends AbstractAbility {
    public StoneLunge() { super("stone_lunge", "Рывок Скульптуры", "Мгновенно сблизиться с целью, если никто не удерживает прямое наблюдение.", 20, 240); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        if (context.plugin().rounds().isObserved(player)) {
            player.sendMessage("§cНаблюдатели удерживают SCP-173 в поле зрения.");
            return false;
        }
        Player target = context.nearestEnemy(18).orElse(null);
        if (target == null) return false;
        if (player.getLocation().distanceSquared(target.getLocation()) > 9) {
            Location behind = target.getLocation().clone().subtract(target.getLocation().getDirection().normalize().multiply(1.4));
            if (!behind.getBlock().isPassable() || !behind.clone().add(0, 1, 0).getBlock().isPassable()) {
                behind = target.getLocation().clone().add(0, 0.2, 0);
            }
            player.teleport(behind);
        }
        if (player.getLocation().distanceSquared(target.getLocation()) <= 3.2 * 3.2) {
            target.damage(target.getHealth() + 1.0, player);
        } else {
            target.damage(13.0, player);
        }
        player.getWorld().spawnParticle(Particle.BLOCK, player.getLocation().add(0, 1, 0), 24, 0.5, 0.5, 0.5, org.bukkit.block.data.BlockData.class.cast(org.bukkit.Material.STONE.createBlockData()));
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_STONE_BREAK, 1.4f, 0.65f);
        return true;
    }
}
