package ru.crysmp.scp.ability.impl;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class InfectedHunt extends AbstractAbility {
    public InfectedHunt() {
        super("0492_hunt", "Голодный бросок", "SCP-049-2 резко бросается на ближайшего противника и заражает его слабостью.", 12, 180);
    }

    @Override
    public boolean execute(AbilityContext context) {
        Player target = context.nearestEnemy(8.0).orElse(null);
        if (target == null) return false;
        Vector leap = target.getLocation().toVector().subtract(context.player().getLocation().toVector()).normalize().multiply(0.9);
        leap.setY(0.28);
        context.player().setVelocity(leap);
        target.damage(5.0, context.player());
        target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 0, false, false, false));
        context.player().getWorld().playSound(context.player().getLocation(), Sound.ENTITY_ZOMBIE_AMBIENT, 1.0f, 0.8f);
        return true;
    }
}
