package ru.crysmp.scp.ability.impl;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class GateEdict extends AbstractAbility {
    public GateEdict() { super("gate_edict", "Директива Хранителя", "Издать неотвратимую игровую директиву и подавить врагов вокруг.", 50, 900); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        int affected = 0;
        double radius = context.range(13.0);
        for (org.bukkit.entity.Entity entity : player.getNearbyEntities(radius, 8, radius)) {
            if (!(entity instanceof Player target) || !context.isEnemy(target)) continue;
            target.damage(10.0, player);
            target.setFireTicks(Math.max(target.getFireTicks(), 100));
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 140, 4, false, false, false));
            target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 140, 2, false, false, false));
            Vector push = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(1.0);
            push.setY(0.7);
            target.setVelocity(push);
            target.sendMessage("§6Голос Хранителя: ПРЕКРАТИТЬ.");
            affected++;
        }
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 2.0f, 0.6f);
        player.getWorld().strikeLightningEffect(player.getLocation());
        player.sendMessage("§6Dr Clef's Proposal — цель подавлена: " + affected);
        return true;
    }
}
