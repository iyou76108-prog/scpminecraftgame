package ru.crysmp.scp.ability;

import org.bukkit.entity.Player;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.game.Faction;
import ru.crysmp.scp.game.PlayerSession;

import java.util.Comparator;
import java.util.Optional;

public record AbilityContext(SCPBreachPlugin plugin, Player player, PlayerSession session, String abilityId) {
    public double range(double fallback) {
        return abilityId == null ? fallback : plugin.getConfig().getDouble("abilities." + abilityId + ".range", fallback);
    }
    public Optional<Player> nearestEnemy(double radius) {
        double effectiveRadius = range(radius);
        return plugin.getServer().getOnlinePlayers().stream()
                .filter(candidate -> !candidate.getUniqueId().equals(player.getUniqueId()))
                .filter(candidate -> {
                    PlayerSession other = plugin.rounds().session(candidate.getUniqueId());
                    return other != null && other.alive() && other.faction() != session.faction();
                })
                .filter(candidate -> candidate.getWorld().equals(player.getWorld()))
                .filter(candidate -> candidate.getLocation().distanceSquared(player.getLocation()) <= effectiveRadius * effectiveRadius)
                .min(Comparator.comparingDouble(candidate -> candidate.getLocation().distanceSquared(player.getLocation())))
                .map(candidate -> (Player) candidate);
    }

    public boolean isEnemy(Player candidate) {
        PlayerSession other = plugin.rounds().session(candidate.getUniqueId());
        return other != null && other.alive() && other.faction() != session.faction();
    }
}
