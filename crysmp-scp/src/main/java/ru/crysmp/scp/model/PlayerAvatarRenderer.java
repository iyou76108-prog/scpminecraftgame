package ru.crysmp.scp.model;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.scp.SCPType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerAvatarRenderer {
    private final SCPBreachPlugin plugin;
    private final Map<UUID, ItemDisplay> displays = new HashMap<>();
    private final Map<UUID, Float> verticalOffsets = new HashMap<>();

    public PlayerAvatarRenderer(SCPBreachPlugin plugin) { this.plugin = plugin; }

    public void show(Player player, SCPType type) {
        clear(player);
        ItemStack model = new ItemStack(Material.PAPER);
        ItemMeta meta = model.getItemMeta();
        meta.setCustomModelData(type.modelId());
        model.setItemMeta(meta);
        float scale = visualScale(type);
        float verticalOffset = verticalOffset(type);
        Location location = player.getLocation().clone().add(0, verticalOffset, 0);
        ItemDisplay display = player.getWorld().spawn(location, ItemDisplay.class, entity -> {
            entity.setItemStack(model);
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            entity.setBillboard(Display.Billboard.FIXED);
            entity.setPersistent(false);
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setGravity(false);
            entity.setTransformation(new Transformation(
                    new Vector3f(0.0f, 0.0f, 0.0f),
                    new Quaternionf(),
                    new Vector3f(scale, scale, scale),
                    new Quaternionf()
            ));
            entity.setRotation(player.getLocation().getYaw(), 0.0f);
        });
        displays.put(player.getUniqueId(), display);
        verticalOffsets.put(player.getUniqueId(), verticalOffset);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 20 * 60 * 60, 0, false, false, false));
    }

    public void tick() {
        for (Map.Entry<UUID, ItemDisplay> entry : displays.entrySet()) {
            Player player = plugin.getServer().getPlayer(entry.getKey());
            ItemDisplay display = entry.getValue();
            if (player == null || !player.isOnline() || display.isDead()) {
                display.remove();
                continue;
            }
            Location target = player.getLocation().clone().add(0, verticalOffsets.getOrDefault(entry.getKey(), 0.85f), 0);
            display.teleport(target);
            display.setRotation(player.getLocation().getYaw(), 0.0f);
        }
        displays.entrySet().removeIf(entry -> entry.getValue().isDead() || !entry.getValue().isValid());
    }

    private float visualScale(SCPType type) {
        return switch (type) {
            case SCP_131 -> 0.62f;
            case SCP_999 -> 0.95f;
            case SCP_173, SCP_096, SCP_106, SCP_049, SCP_035, SCP_343, SCP_076_2, SCP_049_2 -> 1.65f;
            case SCP_939 -> 1.85f;
            case SCP_682 -> 2.45f;
            case SCP_001_CLEF -> 3.1f;
        };
    }

    private float verticalOffset(SCPType type) {
        return switch (type) {
            case SCP_131 -> 0.24f;
            case SCP_999 -> 0.48f;
            case SCP_682, SCP_001_CLEF -> 1.15f;
            default -> 0.85f;
        };
    }

    public void clear(Player player) {
        ItemDisplay display = displays.remove(player.getUniqueId());
        verticalOffsets.remove(player.getUniqueId());
        if (display != null) display.remove();
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
    }

    public void clearAll() {
        for (ItemDisplay display : displays.values()) if (display != null) display.remove();
        displays.clear();
        verticalOffsets.clear();
    }
}
