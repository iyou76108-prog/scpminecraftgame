package ru.crysmp.scp.ability.impl;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class AdaptiveRoar extends AbstractAbility {
    public AdaptiveRoar() { super("adaptive_roar", "Адаптивный рёв", "Отбросить противников и усилить защиту; сопротивления SCP-682 меняются при получении урона.", 28, 440); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 160, 2, false, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160, 1, false, false, false));
        double radius = context.range(8.0);
        for (org.bukkit.entity.Entity entity : player.getNearbyEntities(radius, 5, radius)) {
            if (!(entity instanceof Player target) || !context.isEnemy(target)) continue;
            target.damage(6.0, player);
            Vector push = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(1.4);
            push.setY(0.35);
            target.setVelocity(push);
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 1, false, false, false));
        }
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 2.0f, 0.55f);
        return true;
    }
}
