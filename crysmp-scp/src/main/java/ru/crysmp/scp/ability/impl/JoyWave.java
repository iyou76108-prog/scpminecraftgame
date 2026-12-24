package ru.crysmp.scp.ability.impl;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

import java.util.List;

public final class JoyWave extends AbstractAbility {
    private static final List<PotionEffectType> NEGATIVE = List.of(
            PotionEffectType.POISON, PotionEffectType.WITHER, PotionEffectType.SLOWNESS,
            PotionEffectType.WEAKNESS, PotionEffectType.BLINDNESS, PotionEffectType.DARKNESS,
            PotionEffectType.NAUSEA, PotionEffectType.MINING_FATIGUE
    );

    public JoyWave() { super("joy_wave", "Волна радости", "Лечит союзников и снимает с них часть негативных эффектов.", 20, 320); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        int healed = 0;
        double radius = context.range(8.0);
        for (org.bukkit.entity.Entity entity : player.getNearbyEntities(radius, 5, radius)) {
            if (!(entity instanceof Player ally)) continue;
            if (!context.plugin().rounds().isAlly(player, ally)) continue;
            ally.setHealth(Math.min(ally.getMaxHealth(), ally.getHealth() + 6.0));
            for (PotionEffectType type : NEGATIVE) ally.removePotionEffect(type);
            ally.getWorld().spawnParticle(Particle.HEART, ally.getLocation().add(0, 1.5, 0), 8, 0.5, 0.4, 0.5, 0.02);
            healed++;
        }
        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 4.0));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ALLAY_AMBIENT_WITH_ITEM, 1.1f, 1.25f);
        player.sendMessage("§aSCP-999 поддержал союзников: " + healed);
        return true;
    }
}
