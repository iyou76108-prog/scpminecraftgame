package ru.crysmp.scp.ability.impl;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class PestilentTouch extends AbstractAbility {
    public PestilentTouch() { super("pestilent_touch", "Прикосновение доктора", "Диагностировать ближайшую цель и вызвать тяжёлое заражение.", 12, 160); }

    @Override public boolean execute(AbilityContext context) {
        Player target = context.nearestEnemy(3.2).orElse(null);
        if (target == null) return false;
        if (target.getHealth() <= 8.0) {
            context.plugin().rounds().mark0492(target);
            target.damage(100.0, context.player());
            target.sendMessage("§2SCP-049 завершил процедуру. После возрождения вы станете SCP-049-2.");
            return true;
        }
        target.damage(8.0, context.player());
        target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1, false, false, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 140, 1, false, false, false));
        context.player().getWorld().playSound(target.getLocation(), Sound.ENTITY_ELDER_GUARDIAN_HURT, 0.9f, 1.4f);
        target.sendMessage("§2SCP-049 диагностировал вас. Состояние ухудшается.");
        return true;
    }
}
