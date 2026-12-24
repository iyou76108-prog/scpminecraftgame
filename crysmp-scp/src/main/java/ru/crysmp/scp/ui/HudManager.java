package ru.crysmp.scp.ui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.game.PlayerSession;
import ru.crysmp.scp.game.RoundPhase;

public final class HudManager {
    private final SCPBreachPlugin plugin;
    private final BossBar bar = Bukkit.createBossBar("SCP: BREACH PROTOCOL", BarColor.RED, BarStyle.SOLID);
    private long totalSeconds;
    private long tickCounter;

    public HudManager(SCPBreachPlugin plugin) {
        this.plugin = plugin;
        bar.setVisible(false);
    }

    public void begin(long seconds) {
        totalSeconds = Math.max(1, seconds);
        bar.setProgress(1.0);
        bar.setTitle("§cSCP: BREACH PROTOCOL §8| §fНарушение содержания");
        bar.setVisible(true);
        for (Player player : plugin.getServer().getOnlinePlayers()) bar.addPlayer(player);
    }

    public void tick() {
        tickCounter++;
        if (tickCounter % 10 != 0) return;
        RoundPhase phase = plugin.rounds().phase();
        if (phase == RoundPhase.ACTIVE) {
            long remaining = plugin.rounds().secondsRemaining();
            bar.setProgress(Math.max(0.0, Math.min(1.0, remaining / (double) totalSeconds)));
            bar.setTitle("§cBREACH §8| §f" + format(remaining) + " §8| §7" + plugin.incidents().displayName());
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                if (!bar.getPlayers().contains(player)) bar.addPlayer(player);
                PlayerSession session = plugin.rounds().session(player.getUniqueId());
                if (session == null || !session.alive()) continue;
                String faction = session.faction() == ru.crysmp.scp.game.Faction.DEFENDERS ? "§bЗАЩИТНИКИ" : "§cХИЩНИКИ";
                String ability = session.scp() == null ? session.role().displayName() : "SCP-" + session.scp().id() + " " + session.scp().name();
                String state = session.scp() != null && session.scp().isClef001() ? " §6[Dr Clef's Proposal]" : "";
                String abilityId = session.scp() != null ? session.scp().abilityId() : session.role().abilityId();
                long nextUse = session.cooldowns().getOrDefault(abilityId, 0L);
                long remainingCooldown = Math.max(0L, (nextUse - System.currentTimeMillis() + 999L) / 1000L);
                String cooldown = remainingCooldown > 0 ? " §8| §eКД " + remainingCooldown + "с" : " §8| §aГотово";
                player.sendActionBar(Component.text(faction + " §8| §f" + ability + state + cooldown + " §8| §dЭнергия " +
                        Math.round(session.energy()) + "/" + Math.round(session.maxEnergy()) + " §8| §c❤ " +
                        Math.round(player.getHealth()) + "/" + Math.round(player.getMaxHealth())));
            }
        } else if (phase == RoundPhase.WAITING) {
            bar.setVisible(false);
            bar.removeAll();
        } else {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                player.sendActionBar(Component.text("§cSCP: BREACH PROTOCOL §8| §f" + phase.name()));
            }
        }
    }

    public void title(Player player, String title, String subtitle) {
        player.sendTitle(title, subtitle, 5, 30, 10);
    }

    public void incidentWarning(String name) {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            title(player, "§c⚠ ПРОТОКОЛ ЧС", "§e" + name + " §7— подготовьтесь");
            player.sendMessage("§c[ФОНД] §eПредупреждение: " + name);
        }
    }

    public void incidentStarted(String name) {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            player.sendMessage("§4[ФОНД] §cАктивирована ситуация: §f" + name);
        }
    }

    public void roulette(Player player, String card, boolean finalCard) {
        title(player, finalCard ? "§cНАЗНАЧЕН SCP" : "§8Распределение SCP", card);
    }

    private String format(long seconds) {
        return String.format("%02d:%02d", Math.max(0, seconds) / 60, Math.max(0, seconds) % 60);
    }

    public void end() {
        bar.setVisible(false);
        bar.removeAll();
    }
}
