package ru.crysmp.scp.ability.impl;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class ShyPursuit extends AbstractAbility {
    public ShyPursuit() { super("shy_pursuit", "Зафиксировать лицо", "Назначить увидевшего целью и начать яростное преследование.", 25, 360); }

    @Override public boolean execute(AbilityContext context) {
        Player target = context.nearestEnemy(24).orElse(null);
        if (target == null) return false;
        context.session().aggressionTarget(target.getUniqueId());
        context.player().addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 240, 2, false, false, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 240, 0, false, false, false));
        context.player().getWorld().playSound(context.player().getLocation(), Sound.ENTITY_RAVAGER_ROAR, 1.5f, 0.7f);
        context.player().sendMessage("§cSCP-096: цель зафиксирована.");
        target.sendMessage("§4Вы спровоцировали SCP-096.");
        return true;
    }
}
