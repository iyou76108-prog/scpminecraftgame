package ru.crysmp.scp.ability.impl;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class PocketRift extends AbstractAbility {
    public PocketRift() { super("pocket_rift", "Карманное измерение", "Затянуть ближайшего противника в настроенную карманную зону.", 30, 480); }

    @Override public boolean execute(AbilityContext context) {
        Player target = context.nearestEnemy(8).orElse(null);
        Location pocket = context.plugin().zones().spawn("pocket");
        if (target != null && pocket != null) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0, false, false, false));
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 2, false, false, false));
            target.teleport(pocket);
            target.sendMessage("§5Вы провалились в карманное измерение. Ищите выход.");
            target.getWorld().playSound(target.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 1.0f, 0.6f);
            return true;
        }

        // If no victim is close, SCP-106 phases through the first solid obstruction.
        Location origin = context.player().getEyeLocation();
        Vector direction = origin.getDirection().normalize();
        double obstruction = -1.0;
        for (double distance = 0.5; distance <= context.range(8.0); distance += 0.5) {
            if (!origin.clone().add(direction.clone().multiply(distance)).getBlock().isPassable()) {
                obstruction = distance;
                break;
            }
        }
        if (obstruction < 0.0) {
            context.player().sendMessage("§7Нет цели рядом и перед вами нет преграды для фазового перехода.");
            return false;
        }

        Location exit = null;
        for (double distance = obstruction + 0.5; distance <= obstruction + 4.0; distance += 0.5) {
            Location candidate = origin.clone().add(direction.clone().multiply(distance));
            candidate.setYaw(context.player().getLocation().getYaw());
            candidate.setPitch(context.player().getLocation().getPitch());
            if (candidate.getBlock().isPassable() && candidate.clone().add(0, 1, 0).getBlock().isPassable()) {
                exit = candidate;
                break;
            }
        }
        if (exit == null) return false;

        Location corrosion = origin.clone().add(direction.clone().multiply(obstruction));
        AreaEffectCloud cloud = corrosion.getWorld().spawn(corrosion, AreaEffectCloud.class);
        cloud.setRadius(1.8f);
        cloud.setDuration(80);
        cloud.setWaitTime(0);
        cloud.setReapplicationDelay(20);
        cloud.addCustomEffect(new PotionEffect(PotionEffectType.POISON, 40, 0, false, false, false), true);
        cloud.setParticle(Particle.REVERSE_PORTAL);
        context.player().teleport(exit);
        context.player().getWorld().spawnParticle(Particle.REVERSE_PORTAL, exit, 36, 0.7, 0.8, 0.7, 0.05);
        context.player().getWorld().playSound(exit, Sound.BLOCK_PORTAL_TRAVEL, 1.2f, 0.55f);
        context.player().sendMessage("§5SCP-106 прошёл сквозь преграду, оставив коррозионный след.");
        return true;
    }
}
