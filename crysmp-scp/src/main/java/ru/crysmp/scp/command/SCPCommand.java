package ru.crysmp.scp.command;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.game.Faction;
import ru.crysmp.scp.scp.SCPType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class SCPCommand implements CommandExecutor, TabCompleter {
    private final SCPBreachPlugin plugin;

    public SCPCommand(SCPBreachPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("info")) {
            sender.sendMessage("§cSCP: BREACH PROTOCOL §7| Фаза: §f" + plugin.rounds().phase()
                    + " §7| Активных участников: §f" + plugin.rounds().sessions().size()
                    + " §7| SCP: §f" + plugin.scps().all().size()
                    + " §7| Способностей: §f" + plugin.abilities().size());
            sender.sendMessage("§7Все SCP и сотрудники — реальные игроки. Визуальный слой: ItemDisplay fallback.");
            return true;
        }
        if (!sender.hasPermission("scp.admin")) {
            sender.sendMessage("§cНедостаточно прав. Требуется scp.admin.");
            return true;
        }
        switch (sub) {
            case "start" -> sender.sendMessage(plugin.rounds().startRound() ? "§aОбратный отсчёт запущен." : "§cНельзя начать: проверьте фазу и минимум игроков.");
            case "test" -> {
                if (!(sender instanceof Player player)) { playerOnly(sender); break; }
                String id = args.length >= 2 ? args[1] : "173";
                sender.sendMessage(plugin.rounds().startTestRound(player, id)
                        ? "§aТестовый раунд запущен: SCP-" + id
                        : "§cНе удалось запустить тест. Проверьте SCP ID и убедитесь, что сейчас нет активного раунда.");
            }
            case "stop" -> {
                if (plugin.rounds().phase() != ru.crysmp.scp.game.RoundPhase.WAITING
                        && plugin.rounds().phase() != ru.crysmp.scp.game.RoundPhase.ENDING) {
                    plugin.rounds().finish(Faction.DEFENDERS);
                    sender.sendMessage("§eРаунд/подготовка принудительно остановлены.");
                } else {
                    sender.sendMessage("§cАктивного раунда нет.");
                }
            }
            case "reload" -> {
                plugin.reloadAll();
                sender.sendMessage("§aКонфигурации SCP, событий и игры перезагружены.");
            }
            case "setlobby" -> {
                if (!(sender instanceof Player player)) return playerOnly(sender);
                plugin.zones().setSpawn("lobby", player.getLocation());
                sender.sendMessage("§aЛобби установлено.");
            }
            case "setspawn" -> setSpawn(sender, args);
            case "setzone" -> setZone(sender, args);
            case "roulette" -> {
                if (!plugin.rounds().isActive()) sender.sendMessage("§cРулетка доступна во время активного раунда.");
                else if (plugin.incidents().startRandom()) sender.sendMessage("§aРулетка ситуаций запущена.");
                else sender.sendMessage("§cСитуация уже активна или нет доступных событий.");
            }
            case "event" -> {
                if (args.length < 2) {
                    sender.sendMessage("§eИспользование: /scp event <id|random>");
                } else {
                    if (args[1].equalsIgnoreCase("cancel")) {
                        if (plugin.incidents().currentId() == null) sender.sendMessage("§7Нет активной ситуации.");
                        else {
                            String old = plugin.incidents().displayName();
                            plugin.incidents().stop();
                            sender.sendMessage("§aСитуация отменена: " + old);
                        }
                    } else {
                        boolean started = args[1].equalsIgnoreCase("random")
                                ? plugin.incidents().startRandom() : plugin.incidents().start(args[1].toLowerCase(Locale.ROOT));
                        sender.sendMessage(started ? "§aСитуация запущена." : "§cНе удалось запустить ситуацию.");
                    }
                }
            }
            case "give" -> give(sender, args);
            case "faction" -> faction(sender, args);
            case "tpzone" -> tpZone(sender, args);
            case "reset" -> reset(sender, args);
            case "stats" -> stats(sender, args);
            case "admin" -> admin(sender);
            default -> help(sender);
        }
        return true;
    }

    private void setSpawn(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) { playerOnly(sender); return; }
        if (args.length < 2) {
            sender.sendMessage("§eИспользование: /scp setspawn <defenders|predators|pocket>");
            return;
        }
        String key = args[1].toLowerCase(Locale.ROOT);
        if (!List.of("defenders", "predators", "pocket", "lobby").contains(key)) {
            sender.sendMessage("§cНеизвестная точка.");
            return;
        }
        plugin.zones().setSpawn(key, player.getLocation());
        sender.sendMessage("§aТочка " + key + " установлена.");
    }

    private void setZone(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) { playerOnly(sender); return; }
        if (args.length < 3) {
            sender.sendMessage("§eИспользование: /scp setzone <name> <pos1|pos2|save>");
            return;
        }
        String name = args[1].toLowerCase(Locale.ROOT);
        switch (args[2].toLowerCase(Locale.ROOT)) {
            case "pos1" -> plugin.zones().select(player, name, 1);
            case "pos2" -> plugin.zones().select(player, name, 2);
            case "save" -> sender.sendMessage(plugin.zones().save(player, name) ? "§aЗона сохранена: " + name : "§cСначала задайте обе позиции в одном мире.");
            default -> sender.sendMessage("§eИспользование: /scp setzone <name> <pos1|pos2|save>");
        }
    }

    private void give(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("§eИспользование: /scp give <player> <scp-id>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cИгрок не найден или не в сети.");
            return;
        }
        boolean result = plugin.rounds().assignSCP(target, args[2]);
        sender.sendMessage(result ? "§aSCP назначен игроку " + target.getName() : "§cНазначение возможно только активному участнику раунда.");
    }

    private void faction(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("§eИспользование: /scp faction <player> <defenders|predators>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cИгрок не найден или не в сети.");
            return;
        }
        Faction faction = switch (args[2].toLowerCase(Locale.ROOT)) {
            case "defenders" -> Faction.DEFENDERS;
            case "predators" -> Faction.PREDATORS;
            default -> null;
        };
        if (faction == null) {
            sender.sendMessage("§cУкажите defenders или predators.");
            return;
        }
        sender.sendMessage(plugin.rounds().assignFaction(target, faction)
                ? "§aФракция назначена игроку " + target.getName()
                : "§cИгрок должен быть участником активного раунда.");
    }

    private void tpZone(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) { playerOnly(sender); return; }
        if (args.length < 2) {
            sender.sendMessage("§eИспользование: /scp tpzone <zone-name>");
            return;
        }
        var region = plugin.zones().region(args[1].toLowerCase(Locale.ROOT));
        if (region == null) {
            sender.sendMessage("§cЗона не найдена или её мир не загружен.");
            return;
        }
        player.teleport(region.center());
        sender.sendMessage("§aТелепорт в центр зоны: " + args[1]);
    }

    private void reset(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§eИспользование: /scp reset <player>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null || !plugin.rounds().resetPlayer(target)) sender.sendMessage("§cИгрок не найден в текущем раунде.");
        else sender.sendMessage("§aСостояние игрока восстановлено.");
    }

    private void stats(CommandSender sender, String[] args) {
        Player target;
        if (args.length >= 2) target = Bukkit.getPlayerExact(args[1]);
        else target = sender instanceof Player player ? player : null;
        if (target == null) {
            sender.sendMessage("§eУкажите игрока, который сейчас в сети.");
            return;
        }
        sender.sendMessage(plugin.stats().format(target.getUniqueId()));
    }

    private void admin(CommandSender sender) {
        sender.sendMessage("§cSCP Admin §7| phase=" + plugin.rounds().phase()
                + " | incident=" + plugin.incidents().displayName()
                + " | zones=" + List.of("interior", "outside", "lower", "reactor", "laboratory", "flood"));
        sender.sendMessage("§7Use /scp setspawn, /scp setzone, /scp event, /scp give, /scp reset.");
    }

    private boolean playerOnly(CommandSender sender) {
        sender.sendMessage("§cЭта команда доступна только игроку.");
        return false;
    }

    private void help(CommandSender sender) {
        sender.sendMessage("§c§lSCP: BREACH PROTOCOL §7— команды");
        sender.sendMessage("§e/scp info §7— информация о режиме");
        sender.sendMessage("§e/scp stats [player] §7— статистика");
        sender.sendMessage("§e/scp start|stop §7— управление раундом §8(админ)");
        sender.sendMessage("§e/scp test [scp-id] §7— одиночный тестовый раунд §8(админ, по умолчанию 173)");
        sender.sendMessage("§e/scp reload §7— перезагрузить конфиги §8(админ)");
        sender.sendMessage("§e/scp setlobby §7— точка лобби §8(админ)");
        sender.sendMessage("§e/scp setspawn <defenders|predators|pocket> §8(админ)");
        sender.sendMessage("§e/scp setzone <name> <pos1|pos2|save> §8(админ)");
        sender.sendMessage("§e/scp roulette §7— рулетка инцидента §8(админ)");
        sender.sendMessage("§e/scp event <id|random|cancel> §8(админ)");
        sender.sendMessage("§e/scp faction <player> <defenders|predators> §8(админ)");
        sender.sendMessage("§e/scp tpzone <zone> §8(админ)");
        sender.sendMessage("§e/scp give <player> <scp-id> §8(админ)");
        sender.sendMessage("§e/scp reset <player> §8(админ)");
        sender.sendMessage("§e/scp admin §7— состояние системы §8(админ)");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("help", "info", "start", "test", "stop", "reload", "setlobby", "setspawn", "setzone", "roulette", "event", "give", "faction", "tpzone", "reset", "stats", "admin"), args[0]);
        if (args.length == 2 && args[0].equalsIgnoreCase("test")) return filter(plugin.scps().all().stream().map(SCPType::id).collect(Collectors.toList()), args[1]);
        if (args.length == 2 && args[0].equalsIgnoreCase("setspawn")) return filter(List.of("defenders", "predators", "pocket", "lobby"), args[1]);
        if (args.length == 2 && args[0].equalsIgnoreCase("setzone")) return filter(List.of("interior", "outside", "lower", "reactor", "laboratory", "flood"), args[1]);
        if (args.length == 3 && args[0].equalsIgnoreCase("setzone")) return filter(List.of("pos1", "pos2", "save"), args[2]);
        if (args.length == 2 && args[0].equalsIgnoreCase("event")) return filter(List.of("random", "cancel", "acid-rain", "flooding", "blackout", "containment-breach", "biohazard", "toxic-fog", "ventilation-failure", "lockdown", "reactor-failure", "containment-cascade", "quarantine", "lab-accident", "decompression", "evacuation", "emergency-protocol"), args[1]);
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) return filter(plugin.scps().all().stream().map(SCPType::id).collect(Collectors.toList()), args[2]);
        if (args.length == 3 && args[0].equalsIgnoreCase("faction")) return filter(List.of("defenders", "predators"), args[2]);
        if (args.length == 2 && args[0].equalsIgnoreCase("tpzone")) return filter(List.of("interior", "outside", "lower", "reactor", "laboratory", "flood"), args[1]);
        if (args.length == 2 && List.of("give", "reset", "stats").contains(args[0].toLowerCase(Locale.ROOT))) return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()), args[1]);
        return List.of();
    }

    private List<String> filter(List<String> values, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lower)).collect(Collectors.toList());
    }
}
