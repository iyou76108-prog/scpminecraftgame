package ru.crysmp.scp.ability.impl;

import org.bukkit.Location;
import org.bukkit.Sound;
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
        if (target == null || pocket == null) {
            context.player().sendMessage("§cНужна цель рядом и настроенная точка /scp setspawn pocket.");
            return false;
        }
        target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0, false, false, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 2, false, false, false));
        target.teleport(pocket);
        target.sendMessage("§5Вы провалились в карманное измерение. Ищите выход.");
        target.getWorld().playSound(target.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 1.0f, 0.6f);
        return true;
    }
}
