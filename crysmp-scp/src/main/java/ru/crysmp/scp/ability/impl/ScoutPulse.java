package ru.crysmp.scp.ability.impl;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class ScoutPulse extends AbstractAbility {
    public ScoutPulse() { super("scout_pulse", "Импульс разведки", "Обнаружить опасных игроков и подсветить их команде.", 18, 360); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        int found = 0;
        double radius = context.range(24.0);
        for (Player target : player.getWorld().getPlayers()) {
            if (!context.isEnemy(target) || target.getLocation().distanceSquared(player.getLocation()) > radius * radius) continue;
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false, false));
            found++;
        }
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1, 0), 24, 1.0, 0.7, 1.0, 0.03);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.2f, 1.8f);
        player.sendMessage("§bОбнаружено целей: " + found);
        return true;
    }
}
