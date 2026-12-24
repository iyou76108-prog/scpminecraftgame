package ru.crysmp.scp.storage;

import org.bukkit.entity.Player;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.game.Faction;
import ru.crysmp.scp.game.PlayerSession;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.UUID;

public final class StatsStore implements AutoCloseable {
    private final SCPBreachPlugin plugin;
    private Connection connection;

    public StatsStore(SCPBreachPlugin plugin) {
        this.plugin = plugin;
        open();
    }

    private void open() {
        try {
            File file = new File(plugin.getDataFolder(), "stats.db");
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                throw new IllegalStateException("Could not create plugin data directory");
            }
            connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_stats (
                      uuid TEXT PRIMARY KEY,
                      last_name TEXT NOT NULL,
                      rounds INTEGER NOT NULL DEFAULT 0,
                      wins INTEGER NOT NULL DEFAULT 0,
                      losses INTEGER NOT NULL DEFAULT 0,
                      experience INTEGER NOT NULL DEFAULT 0
                    )
                    """);
                statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS match_log (
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      ended_at INTEGER NOT NULL,
                      winner TEXT NOT NULL,
                      duration_seconds INTEGER NOT NULL,
                      participants INTEGER NOT NULL
                    )
                    """);
            }
        } catch (SQLException exception) {
            plugin.getLogger().severe("SQLite could not be opened: " + exception.getMessage());
        }
    }

    public void recordRound(Collection<PlayerSession> sessions, Faction winner, long durationSeconds) {
        if (connection == null) return;
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement upsert = connection.prepareStatement("""
                    INSERT INTO player_stats(uuid,last_name,rounds,wins,losses,experience)
                    VALUES(?,?,1,?,?,?)
                    ON CONFLICT(uuid) DO UPDATE SET
                      last_name=excluded.last_name,
                      rounds=rounds+1,
                      wins=wins+excluded.wins,
                      losses=losses+excluded.losses,
                      experience=experience+excluded.experience
                    """)) {
                for (PlayerSession session : sessions) {
                    Player player = plugin.getServer().getPlayer(session.uuid());
                    String name = player == null ? session.uuid().toString() : player.getName();
                    boolean won = session.faction() == winner;
                    upsert.setString(1, session.uuid().toString());
                    upsert.setString(2, name);
                    upsert.setInt(3, won ? 1 : 0);
                    upsert.setInt(4, won ? 0 : 1);
                    upsert.setInt(5, won ? 100 : 35);
                    upsert.addBatch();
                }
                upsert.executeBatch();
            }
            try (PreparedStatement log = connection.prepareStatement(
                    "INSERT INTO match_log(ended_at,winner,duration_seconds,participants) VALUES(?,?,?,?)")) {
                log.setLong(1, System.currentTimeMillis());
                log.setString(2, winner.name());
                log.setLong(3, durationSeconds);
                log.setInt(4, sessions.size());
                log.executeUpdate();
            }
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException exception) {
            try { connection.rollback(); connection.setAutoCommit(true); } catch (SQLException ignored) { }
            plugin.getLogger().warning("Could not save SCP round stats: " + exception.getMessage());
        }
    }

    public String format(UUID uuid) {
        if (connection == null) return "Статистика временно недоступна (SQLite не открылся).";
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT last_name,rounds,wins,losses,experience FROM player_stats WHERE uuid=?")) {
            query.setString(1, uuid.toString());
            try (ResultSet rs = query.executeQuery()) {
                if (!rs.next()) return "Матчей пока нет.";
                return "§6" + rs.getString("last_name") + " §7| Матчи: §f" + rs.getInt("rounds")
                        + " §7| Победы: §a" + rs.getInt("wins") + " §7| Поражения: §c" + rs.getInt("losses")
                        + " §7| XP: §e" + rs.getInt("experience");
            }
        } catch (SQLException exception) {
            return "Не удалось прочитать статистику: " + exception.getMessage();
        }
    }

    @Override public void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) { }
        }
    }
}
