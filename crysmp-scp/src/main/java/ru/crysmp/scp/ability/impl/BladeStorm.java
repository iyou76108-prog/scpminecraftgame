package ru.crysmp.scp.ability.impl;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class BladeStorm extends AbstractAbility {
    public BladeStorm() { super("blade_storm", "Серия Able", "Резко сблизиться с целью и нанести серию быстрых ударов.", 16, 200); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        Player target = context.nearestEnemy(4.5).orElse(null);
        if (target == null) return false;
        Vector dash = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(1.15);
        dash.setY(0.18);
        player.setVelocity(dash);
        for (int i = 0; i < 3; i++) target.damage(3.5, player);
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 0, false, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 50, 0, false, false, false));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.5f, 0.75f);
        return true;
    }
}
