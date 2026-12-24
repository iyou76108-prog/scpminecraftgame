package ru.crysmp.scp;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import ru.crysmp.scp.ability.AbilityService;
import ru.crysmp.scp.arena.ZoneManager;
import ru.crysmp.scp.events.IncidentManager;
import ru.crysmp.scp.game.RoundManager;
import ru.crysmp.scp.listener.GameListener;
import ru.crysmp.scp.model.PlayerAvatarRenderer;
import ru.crysmp.scp.scp.SCPRegistry;
import ru.crysmp.scp.storage.StatsStore;
import ru.crysmp.scp.ui.HudManager;
import ru.crysmp.scp.command.SCPCommand;

import java.io.File;

public final class SCPBreachPlugin extends JavaPlugin {
    private ZoneManager zones;
    private SCPRegistry scps;
    private StatsStore stats;
    private IncidentManager incidents;
    private PlayerAvatarRenderer avatars;
    private HudManager hud;
    private AbilityService abilities;
    private RoundManager rounds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveIfMissing("scps.yml");
        saveIfMissing("events.yml");
        saveIfMissing("factions.yml");
        saveIfMissing("messages.yml");

        zones = new ZoneManager(this);
        scps = new SCPRegistry(this);
        stats = new StatsStore(this);
        incidents = new IncidentManager(this);
        avatars = new PlayerAvatarRenderer(this);
        hud = new HudManager(this);
        abilities = new AbilityService(this);
        rounds = new RoundManager(this);

        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        if (getCommand("scp") != null) {
            SCPCommand command = new SCPCommand(this);
            getCommand("scp").setExecutor(command);
            getCommand("scp").setTabCompleter(command);
        }

        if (Bukkit.getPluginManager().getPlugin("ModelEngine") != null) {
            getLogger().info("ModelEngine detected. Player SCP visuals are currently rendered with the bundled ItemDisplay fallback; no unverified ModelEngine API is invoked.");
        } else {
            getLogger().info("ModelEngine not found. Bundled vanilla ItemDisplay player-avatar renderer enabled.");
        }

        getServer().getScheduler().runTaskTimer(this, () -> {
            rounds.tick();
            abilities.tick();
            avatars.tick();
            hud.tick();
            incidents.tick();
        }, 1L, 1L);

        getLogger().info("SCP: BREACH PROTOCOL enabled. All playable participants remain real Player entities.");
    }

    private void saveIfMissing(String name) {
        File file = new File(getDataFolder(), name);
        if (!file.exists()) saveResource(name, false);
    }

    @Override
    public void onDisable() {
        if (rounds != null) rounds.shutdown();
        if (incidents != null) incidents.stop();
        if (avatars != null) avatars.clearAll();
        if (hud != null) hud.end();
        if (stats != null) stats.close();
    }

    public ZoneManager zones() { return zones; }
    public SCPRegistry scps() { return scps; }
    public StatsStore stats() { return stats; }
    public IncidentManager incidents() { return incidents; }
    public PlayerAvatarRenderer avatars() { return avatars; }
    public HudManager hud() { return hud; }
    public AbilityService abilities() { return abilities; }
    public RoundManager rounds() { return rounds; }
    public NamespacedKey key(String value) { return new NamespacedKey(this, value); }

    public void reloadAll() {
        reloadConfig();
        scps.reload();
        incidents.reload();
    }
}
