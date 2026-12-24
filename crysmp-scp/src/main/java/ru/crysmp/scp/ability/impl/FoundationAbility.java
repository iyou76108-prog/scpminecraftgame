package ru.crysmp.scp.ability.impl;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbstractAbility;

public final class FoundationAbility extends AbstractAbility {
    public FoundationAbility(String id) {
        super(id, switch (id) {
            case "foundation_guard" -> "Удар щитом";
            case "foundation_medic" -> "Полевая медицина";
            case "foundation_engineer" -> "Аварийный ремонт";
            case "foundation_rally" -> "Приказ командира";
            case "foundation_scan" -> "Сканирование";
            default -> "Контрмера содержания";
        }, "Специализированная способность персонала Фонда.", 16, 360);
    }

    @Override public boolean execute(AbilityContext context) {
        Player player = context.player();
        return switch (id()) {
            case "foundation_guard" -> guard(context);
            case "foundation_medic" -> medic(context);
            case "foundation_engineer" -> engineer(context);
            case "foundation_rally" -> rally(context);
            case "foundation_scan" -> scan(context);
            default -> contain(context);
        };
    }

    private boolean guard(AbilityContext context) {
        Player player = context.player();
        Player target = context.nearestEnemy(3.5).orElse(null);
        if (target == null) return false;
        Vector push = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(1.4);
        push.setY(0.4);
        target.setVelocity(push);
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1, false, false, false));
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.2f, 0.8f);
        return true;
    }

    private boolean medic(AbilityContext context) {
        Player player = context.player();
        int count = 0;
        double radius = context.range(7.0);
        for (org.bukkit.entity.Entity entity : player.getNearbyEntities(radius, 4, radius)) {
            if (!(entity instanceof Player ally) || !context.plugin().rounds().isAlly(player, ally)) continue;
            ally.setHealth(Math.min(ally.getMaxHealth(), ally.getHealth() + 7));
            ally.removePotionEffect(PotionEffectType.POISON);
            ally.removePotionEffect(PotionEffectType.WITHER);
            count++;
        }
        player.sendMessage("§aСтабилизировано союзников: " + count);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 1, 0.6, 1, 0.02);
        return true;
    }

    private boolean engineer(AbilityContext context) {
        Player player = context.player();
        player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 200, 1, false, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 0, false, false, false));
        context.plugin().incidents().engineerRepair(player);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_IRON_TRAPDOOR_OPEN, 1.0f, 1.2f);
        player.sendMessage("§eИнженерный протокол выполнен: системы сектора стабилизированы.");
        return true;
    }

    private boolean rally(AbilityContext context) {
        Player player = context.player();
        for (Player ally : player.getWorld().getPlayers()) {
            if (!context.plugin().rounds().isAlly(player, ally) || ally.getLocation().distanceSquared(player.getLocation()) > context.range(18.0) * context.range(18.0)) continue;
            ally.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 180, 0, false, false, false));
            ally.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 0, false, false, false));
            ally.sendMessage("§bПриказ МОГ: удерживать позицию!");
        }
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BELL_USE, 1.5f, 1.0f);
        return true;
    }

    private boolean scan(AbilityContext context) {
        Player player = context.player();
        int found = 0;
        for (Player target : player.getWorld().getPlayers()) {
            if (!context.isEnemy(target) || target.getLocation().distanceSquared(player.getLocation()) > context.range(30.0) * context.range(30.0)) continue;
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false, false));
            found++;
        }
        player.sendMessage("§bСканирование завершено. Обнаружено аномалий: " + found);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.1f, 1.4f);
        return true;
    }

    private boolean contain(AbilityContext context) {
        Player player = context.player();
        Player target = context.nearestEnemy(10).orElse(null);
        if (target == null) return false;
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 140, 3, false, false, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 140, 1, false, false, false));
        target.sendMessage("§bПротокол подавления содержания активирован.");
        player.getWorld().playSound(target.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1, 0.8f);
        return true;
    }
}
