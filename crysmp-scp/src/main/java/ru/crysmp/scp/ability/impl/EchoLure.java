package ru.crysmp.scp.ability.impl;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class EchoLure extends AbstractAbility {
    public EchoLure() { super("echo_lure", "Голосовая приманка", "Создать ложный человеческий звук и скрыться на короткое время.", 18, 300); }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        Location lure = player.getLocation().add(player.getLocation().getDirection().normalize().multiply(context.range(7.0)));
        lure.getWorld().playSound(lure, Sound.ENTITY_PLAYER_HURT, 1.8f, 0.85f);
        lure.getWorld().playSound(lure, Sound.BLOCK_NOTE_BLOCK_BELL, 1.4f, 0.65f);
        lure.getWorld().spawnParticle(Particle.SCULK_SOUL, lure.add(0, 1, 0), 12, 0.4, 0.5, 0.4, 0.02);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 80, 0, false, false, false));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_SNIFF, 0.8f, 1.6f);
        return true;
    }
}
