package ru.crysmp.scp.arena;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import ru.crysmp.scp.SCPBreachPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ZoneManager {
    private final SCPBreachPlugin plugin;
    private final Map<UUID, Location> pos1 = new HashMap<>();
    private final Map<UUID, Location> pos2 = new HashMap<>();

    public ZoneManager(SCPBreachPlugin plugin) { this.plugin = plugin; }

    public void select(Player player, String zone, int point) {
        if (point == 1) pos1.put(player.getUniqueId(), player.getLocation().getBlock().getLocation());
        else pos2.put(player.getUniqueId(), player.getLocation().getBlock().getLocation());
        player.sendMessage("§aПозиция " + point + " зоны §f" + zone + " §aустановлена.");
    }

    public boolean save(Player player, String zone) {
        Location a = pos1.get(player.getUniqueId());
        Location b = pos2.get(player.getUniqueId());
        if (a == null || b == null || !a.getWorld().equals(b.getWorld())) return false;
        String path = "zones." + zone + ".";
        plugin.getConfig().set(path + "world", a.getWorld().getName());
        plugin.getConfig().set(path + "min-x", Math.min(a.getBlockX(), b.getBlockX()));
        plugin.getConfig().set(path + "min-y", Math.min(a.getBlockY(), b.getBlockY()));
        plugin.getConfig().set(path + "min-z", Math.min(a.getBlockZ(), b.getBlockZ()));
        plugin.getConfig().set(path + "max-x", Math.max(a.getBlockX(), b.getBlockX()));
        plugin.getConfig().set(path + "max-y", Math.max(a.getBlockY(), b.getBlockY()));
        plugin.getConfig().set(path + "max-z", Math.max(a.getBlockZ(), b.getBlockZ()));
        plugin.saveConfig();
        return true;
    }

    public Region region(String name) {
        String path = "zones." + name + ".";
        String worldName = plugin.getConfig().getString(path + "world");
        if (worldName == null) return null;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        if (!plugin.getConfig().contains(path + "min-x")) return null;
        return new Region(world,
                plugin.getConfig().getInt(path + "min-x"), plugin.getConfig().getInt(path + "min-y"), plugin.getConfig().getInt(path + "min-z"),
                plugin.getConfig().getInt(path + "max-x"), plugin.getConfig().getInt(path + "max-y"), plugin.getConfig().getInt(path + "max-z"));
    }

    public boolean isInside(Location location, String name) {
        Region region = region(name);
        return region != null && region.contains(location);
    }

    public Location spawn(String name) {
        Location location = plugin.getConfig().getLocation("game.spawns." + name);
        return location == null ? null : location.clone();
    }

    public void setSpawn(String name, Location location) {
        plugin.getConfig().set("game.spawns." + name, location);
        plugin.saveConfig();
    }

    public static final class Region {
        private final World world;
        private final int minX, minY, minZ, maxX, maxY, maxZ;

        public Region(World world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
            this.world = world;
            this.minX = minX; this.minY = minY; this.minZ = minZ;
            this.maxX = maxX; this.maxY = maxY; this.maxZ = maxZ;
        }

        public World world() { return world; }
        public int minX() { return minX; }
        public int minY() { return minY; }
        public int minZ() { return minZ; }
        public int maxX() { return maxX; }
        public int maxY() { return maxY; }
        public int maxZ() { return maxZ; }

        public Location center() {
            return new Location(world, (minX + maxX) / 2.0 + 0.5,
                    (minY + maxY) / 2.0 + 0.1, (minZ + maxZ) / 2.0 + 0.5);
        }

        public boolean contains(Location location) {
            if (location.getWorld() == null || !location.getWorld().equals(world)) return false;
            return location.getBlockX() >= minX && location.getBlockX() <= maxX
                    && location.getBlockY() >= minY && location.getBlockY() <= maxY
                    && location.getBlockZ() >= minZ && location.getBlockZ() <= maxZ;
        }
    }
}
