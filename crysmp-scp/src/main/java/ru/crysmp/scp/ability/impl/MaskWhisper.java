package ru.crysmp.scp.ability.impl;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class MaskWhisper extends AbstractAbility {
    public MaskWhisper() { super("mask_whisper", "Шёпот Маски", "Наложить на ближайших противников дезориентацию и ослабление воли.", 22, 400); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        int affected = 0;
        double radius = context.range(9.0);
        for (org.bukkit.entity.Entity entity : player.getNearbyEntities(radius, 5, radius)) {
            if (!(entity instanceof Player target) || !context.isEnemy(target)) continue;
            target.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 90, 0, false, false, false));
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 120, 1, false, false, false));
            target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 120, 1, false, false, false));
            target.sendMessage("§5В голове звучит чужой шёпот...");
            affected++;
        }
        if (affected == 0) return false;
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ALLAY_HURT, 1.0f, 0.45f);
        return true;
    }
}
