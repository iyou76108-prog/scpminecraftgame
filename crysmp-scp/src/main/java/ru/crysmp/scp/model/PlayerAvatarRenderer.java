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

    public PlayerAvatarRenderer(SCPBreachPlugin plugin) { this.plugin = plugin; }

    public void show(Player player, SCPType type) {
        clear(player);
        ItemStack model = new ItemStack(Material.PAPER);
        ItemMeta meta = model.getItemMeta();
        meta.setCustomModelData(type.modelId());
        model.setItemMeta(meta);
        Location location = player.getLocation().clone().add(0, 0.85, 0);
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
                    new Vector3f(2.35f, 2.35f, 2.35f),
                    new Quaternionf()
            ));
            entity.setRotation(player.getLocation().getYaw(), 0.0f);
        });
        displays.put(player.getUniqueId(), display);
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
            Location target = player.getLocation().clone().add(0, 0.85, 0);
            display.teleport(target);
            display.setRotation(player.getLocation().getYaw(), 0.0f);
        }
        displays.entrySet().removeIf(entry -> entry.getValue().isDead() || !entry.getValue().isValid());
    }

    public void clear(Player player) {
        ItemDisplay display = displays.remove(player.getUniqueId());
        if (display != null) display.remove();
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
    }

    public void clearAll() {
        for (ItemDisplay display : displays.values()) if (display != null) display.remove();
        displays.clear();
    }
}
