package ru.crysmp.scp.game;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.scp.SCPType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public final class RoundManager {
    private final SCPBreachPlugin plugin;
    private final Map<UUID, PlayerSession> sessions = new HashMap<>();
    private final Map<UUID, PlayerSnapshot> pendingRestore = new HashMap<>();
    private final Map<UUID, Long> noiseTimes = new HashMap<>();
    private final Random random = new Random();
    private RoundPhase phase = RoundPhase.WAITING;
    private BukkitTask countdownTask;
    private int secondsRemaining;
    private long startedAt;
    private long tickCounter;
    private Faction winner;
    private boolean testMode;

    public RoundManager(SCPBreachPlugin plugin) { this.plugin = plugin; }

    public RoundPhase phase() { return phase; }
    public PlayerSession session(UUID uuid) { return sessions.get(uuid); }
    public Collection<PlayerSession> sessions() { return List.copyOf(sessions.values()); }
    public boolean isActive() { return phase == RoundPhase.ACTIVE; }
    public long secondsRemaining() { return secondsRemaining; }
    public Faction winner() { return winner; }

    private void setPhase(RoundPhase next) {
        phase.requireTransition(next);
        phase = next;
    }

    public boolean startRound() {
        if (phase != RoundPhase.WAITING) return false;
        List<Player> players = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) if (player.hasPermission("scp.play")) players.add(player);
        int minimum = plugin.getConfig().getInt("game.min-players", 2);
        if (players.size() < minimum) return false;
        setPhase(RoundPhase.COUNTDOWN);
        int seconds = plugin.getConfig().getInt("game.countdown-seconds", 10);
        countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int remaining = seconds;
            @Override public void run() {
                if (phase != RoundPhase.COUNTDOWN) {
                    if (countdownTask != null) countdownTask.cancel();
                    return;
                }
                if (remaining <= 0) {
                    countdownTask.cancel();
                    beginAssignment();
                    return;
                }
                for (Player player : Bukkit.getOnlinePlayers()) {
                    player.sendTitle("§cBREACH PROTOCOL", "§fНачало через §e" + remaining, 0, 25, 0);
                }
                remaining--;
            }
        }, 0L, 20L);
        return true;
    }

    public boolean startTestRound(Player player, String scpId) {
        if (phase != RoundPhase.WAITING || player == null || !player.isOnline()) return false;
        SCPType type = SCPType.byId(scpId);
        if (type == null) return false;

        setPhase(RoundPhase.COUNTDOWN);
        testMode = true;
        sessions.clear();
        PlayerSession session = new PlayerSession(player.getUniqueId(), PlayerSnapshot.capture(player),
                Faction.PREDATORS, null, type);
        sessions.put(player.getUniqueId(), session);

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setGameMode(GameMode.ADVENTURE);
        player.setFireTicks(0);
        player.setFoodLevel(20);
        player.setSaturation(20);
        if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(type.maxHealth());
            player.setHealth(type.maxHealth());
        }
        player.setWalkSpeed(type.walkSpeed());
        Location spawn = plugin.zones().spawn("predators");
        if (spawn == null) spawn = plugin.zones().spawn("lobby");
        if (spawn != null) player.teleport(spawn);

        plugin.avatars().show(player, type);
        plugin.abilities().grantLoadout(player, session);
        setPhase(RoundPhase.ROLLING_SCP);
        setPhase(RoundPhase.ROLLING_INCIDENT);
        setPhase(RoundPhase.ACTIVE);
        secondsRemaining = plugin.getConfig().getInt("game.round-seconds", 900);
        startedAt = System.currentTimeMillis();
        winner = null;
        plugin.hud().begin(secondsRemaining);
        player.sendTitle("§6ТЕСТОВЫЙ РЕЖИМ", "§fSCP-" + type.id() + " — без второго игрока", 5, 60, 15);
        player.sendMessage("§aТестовый раунд запущен. Способности и механики доступны; статистика не записывается.");
        return true;
    }

    private void beginAssignment() {
        List<Player> participants = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) if (player.hasPermission("scp.play")) participants.add(player);
        if (participants.size() < plugin.getConfig().getInt("game.min-players", 2)) {
            setPhase(RoundPhase.WAITING);
            return;
        }
        Collections.shuffle(participants, random);
        sessions.clear();
        Set<String> selectedPredators = new HashSet<>();
        double fraction = plugin.getConfig().getDouble("game.predator-fraction", 0.25);
        int predatorCount = Math.max(1, (int) Math.ceil(participants.size() * fraction));
        predatorCount = Math.min(predatorCount, participants.size() - 1);
        int supportCount = 0;
        for (int i = 0; i < participants.size(); i++) {
            Player player = participants.get(i);
            PlayerSnapshot snapshot = PlayerSnapshot.capture(player);
            Faction faction = i < predatorCount ? Faction.PREDATORS : Faction.DEFENDERS;
            SCPType scp = null;
            DefenderRole role = faction == Faction.DEFENDERS ? DefenderRole.random() : null;
            if (faction == Faction.PREDATORS) {
                scp = plugin.scps().roll(Faction.PREDATORS, selectedPredators, plugin.getConfig().getBoolean("game.allow-apocalyptic-roll", false));
                if (scp == null) scp = SCPType.SCP_049_2;
                if (scp.isClef001()) scp = SCPType.SCP_173;
                selectedPredators.add(scp.id());
            } else if (supportCount < 1 && random.nextDouble() < plugin.getConfig().getDouble("game.support-scp-chance", 0.08)) {
                scp = plugin.scps().roll(Faction.DEFENDERS, Set.of(), false);
                if (scp != null) {
                    role = null;
                    supportCount++;
                }
            }
            PlayerSession session = new PlayerSession(player.getUniqueId(), snapshot, faction, role, scp);
            sessions.put(player.getUniqueId(), session);
        }
        preparePlayers();
        setPhase(RoundPhase.ROLLING_SCP);
        beginSCPRoulette();
    }

    private void preparePlayers() {
        for (PlayerSession session : sessions.values()) {
            Player player = Bukkit.getPlayer(session.uuid());
            if (player == null) continue;
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.setGameMode(GameMode.ADVENTURE);
            player.setFireTicks(0);
            player.setFoodLevel(20);
            player.setSaturation(20);
            player.setAllowFlight(false);
            if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
                double health = session.scp() == null ? 20.0 : session.scp().maxHealth();
                player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
                player.setHealth(health);
            }
            if (session.scp() != null) {
                player.setWalkSpeed(session.scp().walkSpeed());
                plugin.avatars().show(player, session.scp());
            } else {
                player.setWalkSpeed(0.2f);
            }
            Location spawn = plugin.zones().spawn(session.faction() == Faction.PREDATORS ? "predators" : "defenders");
            if (spawn == null) spawn = plugin.zones().spawn("lobby");
            if (spawn != null) player.teleport(spawn);
            plugin.abilities().grantLoadout(player, session);
        }
    }

    private void beginSCPRoulette() {
        int rouletteSeconds = plugin.getConfig().getInt("game.roulette-seconds", 7);
        for (PlayerSession session : sessions.values()) {
            if (session.scp() == null) continue;
            Player player = Bukkit.getPlayer(session.uuid());
            if (player == null) continue;
            new BukkitRunnable() {
                int ticks = 0;
                @Override public void run() {
                    if (!player.isOnline() || phase != RoundPhase.ROLLING_SCP) {
                        cancel();
                        return;
                    }
                    ticks++;
                    if (ticks % 5 == 0 && ticks < rouletteSeconds * 20) {
                        List<SCPType> types = plugin.scps().rouletteOptions(Faction.PREDATORS,
                                plugin.getConfig().getBoolean("game.allow-apocalyptic-roll", false));
                        if (types.isEmpty()) types = List.of(session.scp());
                        SCPType sample = types.get(random.nextInt(types.size()));
                        plugin.hud().roulette(player, "SCP-" + sample.id() + " — " + sample.displayName()
                                + " §8[" + sample.rarity() + "]", false);
                    }
                    if (ticks >= rouletteSeconds * 20) {
                        plugin.hud().roulette(player, "§6SCP-" + session.scp().id() + " — "
                                + session.scp().displayName(), true);
                        player.sendMessage("§cНазначено: §fSCP-" + session.scp().id()
                                + " §7(" + session.scp().objectClass() + ")");
                        if (session.scp().isClef001()) {
                            player.sendMessage("§6Используется исключительно предложение Dr Clef — SCP-001.");
                        }
                        cancel();
                    }
                }
            }.runTaskTimer(plugin, 0L, 5L);
        }
        Bukkit.getScheduler().runTaskLater(plugin, this::beginIncidentRoulette, rouletteSeconds * 20L + 10L);
    }

    private void beginIncidentRoulette() {
        if (phase != RoundPhase.ROLLING_SCP) return;
        setPhase(RoundPhase.ROLLING_INCIDENT);
        String chosen = plugin.incidents().rollRandomId();
        if (chosen == null) chosen = "emergency-protocol";
        final String result = chosen;
        int durationSeconds = plugin.getConfig().getInt("game.roulette-seconds", 7);
        int totalFrames = Math.max(12, durationSeconds * 4);
        new BukkitRunnable() {
            int frame = 0;
            @Override
            public void run() {
                if (phase != RoundPhase.ROLLING_INCIDENT) {
                    cancel();
                    return;
                }
                frame++;
                int interval = frame < totalFrames / 2 ? 1 : frame < totalFrames * 3 / 4 ? 2 : frame < totalFrames * 9 / 10 ? 4 : 7;
                if (frame % interval == 0 && frame < totalFrames) {
                    List<String> cards = plugin.incidents().ids();
                    String sample = cards.get(random.nextInt(cards.size()));
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        plugin.hud().title(player, "§4РУЛЕТКА СИТУАЦИИ", "§f" + plugin.incidents().displayNameFor(sample));
                    }
                }
                if (frame >= totalFrames) {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        plugin.hud().title(player, "§cСИТУАЦИЯ ВЫБРАНА", "§f" + plugin.incidents().displayNameFor(result));
                    }
                    cancel();
                    plugin.incidents().start(result);
                    int warning = plugin.getConfig().getInt("incidents.warning-seconds", 8);
                    Bukkit.getScheduler().runTaskLater(plugin, RoundManager.this::beginActiveRound, Math.max(1, warning) * 20L);
                }
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    private void beginActiveRound() {
        if (phase != RoundPhase.ROLLING_INCIDENT) return;
        setPhase(RoundPhase.ACTIVE);
        secondsRemaining = plugin.getConfig().getInt("game.round-seconds", 900);
        startedAt = System.currentTimeMillis();
        plugin.hud().begin(secondsRemaining);
        for (Player player : Bukkit.getOnlinePlayers()) player.sendTitle("§cBREACH!", "§fКомплекс потерял контроль над содержанием.", 5, 50, 15);
    }

    public void tick() {
        tickCounter++;
        if (phase != RoundPhase.ACTIVE || tickCounter % 20 != 0) return;
        long now = System.currentTimeMillis();
        for (PlayerSession session : sessions.values()) {
            if (session.alive() && Bukkit.getPlayer(session.uuid()) == null
                    && session.graceUntil() > 0 && now >= session.graceUntil()) {
                session.alive(false);
            }
        }
        secondsRemaining--;
        processPassiveAbilities();
        checkWinner();
        if (secondsRemaining <= 0 && phase == RoundPhase.ACTIVE) finish(Faction.DEFENDERS);
    }

    private void processPassiveAbilities() {
        for (PlayerSession session : new ArrayList<>(sessions.values())) {
            Player player = Bukkit.getPlayer(session.uuid());
            if (player == null || !session.alive()) continue;
            SCPType scp = session.scp();
            if (scp == null) continue;
            switch (scp) {
                case SCP_173 -> player.setWalkSpeed(isObserved(player) ? 0.0f : scp.walkSpeed());
                case SCP_096 -> updateShyGuy(player, session);
                case SCP_682 -> {
                    player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 0.65));
                    double totalExposure = session.damageTaken().values().stream().mapToDouble(Double::doubleValue).sum();
                    if (totalExposure >= 6.0) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 1, false, false, false));
                    }
                }
                case SCP_939 -> {
                    long now = System.currentTimeMillis();
                    Player heard = noiseTimes.entrySet().stream()
                            .filter(entry -> now - entry.getValue() <= 2500L)
                            .map(entry -> Bukkit.getPlayer(entry.getKey()))
                            .filter(candidate -> candidate != null && isEnemy(player, candidate))
                            .filter(candidate -> candidate.getWorld().equals(player.getWorld()))
                            .filter(candidate -> candidate.getLocation().distanceSquared(player.getLocation()) <= 22 * 22)
                            .min(java.util.Comparator.comparingDouble(candidate ->
                                    candidate.getLocation().distanceSquared(player.getLocation())))
                            .orElse(null);
                    long nextPing = session.cooldowns().getOrDefault("sound_ping", 0L);
                    if (heard != null && now >= nextPing) {
                        double distance = Math.sqrt(heard.getLocation().distanceSquared(player.getLocation()));
                        player.playSound(heard.getLocation(), org.bukkit.Sound.ENTITY_WARDEN_SNIFF, 0.65f, 0.85f);
                        player.sendMessage("§cSCP-939 слышит движение поблизости: примерно " + Math.round(distance) + " блоков.");
                        session.cooldowns().put("sound_ping", now + 3000L);
                    }
                }
                case SCP_999 -> {
                    for (Player ally : player.getWorld().getPlayers()) {
                        if (isAlly(player, ally) && ally.getLocation().distanceSquared(player.getLocation()) <= 7 * 7) {
                            ally.setHealth(Math.min(ally.getMaxHealth(), ally.getHealth() + 0.5));
                        }
                    }
                }
                case SCP_131 -> {
                    for (Player enemy : player.getWorld().getPlayers()) {
                        PlayerSession other = session(enemy.getUniqueId());
                        if (other != null && other.alive() && other.faction() != session.faction()
                                && enemy.getLocation().distanceSquared(player.getLocation()) <= 14 * 14) {
                            enemy.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 30, 0, false, false, false));
                        }
                    }
                }
                case SCP_343 -> player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 4, false, false, false));
                case SCP_001_CLEF -> {
                    for (org.bukkit.entity.Entity entity : player.getNearbyEntities(8, 6, 8)) {
                        if (!(entity instanceof Player enemy) || !isEnemy(player, enemy)) continue;
                        enemy.damage(1.5, player);
                        enemy.setFireTicks(Math.max(enemy.getFireTicks(), 40));
                    }
                }
                default -> { }
            }
        }
    }

    private void updateShyGuy(Player player, PlayerSession session) {
        Player target = session.aggressionTarget() == null ? null : Bukkit.getPlayer(session.aggressionTarget());
        if (target == null || !target.isOnline() || !isEnemy(player, target)) {
            Player provoker = Bukkit.getOnlinePlayers().stream()
                    .filter(candidate -> isEnemy(player, candidate))
                    .filter(candidate -> candidate.getWorld().equals(player.getWorld()))
                    .filter(candidate -> candidate.getLocation().distanceSquared(player.getLocation()) < 24 * 24)
                    .filter(candidate -> looksAt(candidate, player, 0.965))
                    .findFirst().orElse(null);
            if (provoker != null) {
                session.aggressionTarget(provoker.getUniqueId());
                target = provoker;
                player.getWorld().playSound(player.getLocation(), org.bukkit.Sound.ENTITY_RAVAGER_ROAR, 1.4f, 0.6f);
            }
        }
        if (target == null) {
            player.setWalkSpeed(SCPType.SCP_096.walkSpeed());
            return;
        }
        player.setWalkSpeed(Math.min(0.45f, SCPType.SCP_096.walkSpeed() + 0.12f));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, false, false, false));
        Vector direction = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
        if (player.getLocation().distanceSquared(target.getLocation()) > 3.2) {
            player.setVelocity(direction.multiply(0.34).setY(Math.min(0.24, player.getVelocity().getY() + 0.02)));
        } else {
            long now = System.currentTimeMillis();
            long last = session.cooldowns().getOrDefault("shy_melee", 0L);
            if (now >= last) {
                target.damage(6.5, player);
                session.cooldowns().put("shy_melee", now + 900L);
            }
            if (target.isDead()) session.aggressionTarget(null);
        }
    }

    public boolean isObserved(Player target) {
        for (Player observer : Bukkit.getOnlinePlayers()) {
            if (observer.getUniqueId().equals(target.getUniqueId()) || !observer.getWorld().equals(target.getWorld())) continue;
            PlayerSession session = sessions.get(observer.getUniqueId());
            if (session == null || !session.alive()) continue;
            if (observer.getLocation().distanceSquared(target.getLocation()) > 28 * 28) continue;
            if (looksAt(observer, target, 0.93)) return true;
        }
        return false;
    }

    private boolean looksAt(Player observer, Player target, double dotMinimum) {
        if (!observer.hasLineOfSight(target)) return false;
        Vector toTarget = target.getEyeLocation().toVector().subtract(observer.getEyeLocation().toVector());
        if (toTarget.lengthSquared() < 0.01) return true;
        return observer.getEyeLocation().getDirection().normalize().dot(toTarget.normalize()) >= dotMinimum;
    }

    public boolean isAlly(Player first, Player second) {
        PlayerSession a = sessions.get(first.getUniqueId());
        PlayerSession b = sessions.get(second.getUniqueId());
        return a != null && b != null && a.alive() && b.alive() && a.faction() == b.faction();
    }

    public boolean isEnemy(Player first, Player second) {
        PlayerSession a = sessions.get(first.getUniqueId());
        PlayerSession b = sessions.get(second.getUniqueId());
        return a != null && b != null && a.alive() && b.alive() && a.faction() != b.faction();
    }

    public void recordNoise(Player player) {
        if (!isActive()) return;
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session != null && session.alive()) noiseTimes.put(player.getUniqueId(), System.currentTimeMillis());
    }

    public double recordDamage(Player player, String cause) {
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session == null || session.scp() != SCPType.SCP_682) return 1.0;
        double hits = session.damageTaken().merge(cause, 1.0, Double::sum);
        if (hits >= 4.0) return plugin.getConfig().getDouble("scp.682.adapted-damage-multiplier", 0.30);
        if (hits >= 2.0) return plugin.getConfig().getDouble("scp.682.repeated-damage-multiplier", 0.45);
        return plugin.getConfig().getDouble("scp.682.initial-damage-multiplier", 0.65);
    }

    public void handleDeath(Player player) {
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session == null || !isActive()) return;
        session.alive(false);
        session.aggressionTarget(null);
        plugin.avatars().clear(player);
        player.sendMessage("§cВы выведены из раунда. После завершения раунда состояние будет восстановлено.");
        if (session.pending0492()) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (session.pending0492() && !session.alive()) session.pending0492(false);
                checkWinner();
            }, 60L);
        } else if (session.scp() == SCPType.SCP_076_2) {
            session.pending076(true);
            long delay = plugin.getConfig().getLong("scp.076.return-delay-seconds", 8L);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (session.pending076() && !session.alive()) session.pending076(false);
                checkWinner();
            }, Math.max(1L, delay * 20L + 40L));
        } else {
            Bukkit.getScheduler().runTask(plugin, this::checkWinner);
        }
    }

    public void handleRespawn(org.bukkit.event.player.PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session == null || session.alive()) return;
        if (session.pending0492()) {
            Location predatorSpawn = plugin.zones().spawn("predators");
            if (predatorSpawn != null) event.setRespawnLocation(predatorSpawn);
            Bukkit.getScheduler().runTaskLater(plugin, () -> convertTo0492(player, session), 1L);
            return;
        }
        if (session.pending076()) {
            Location predatorSpawn = plugin.zones().spawn("predators");
            if (predatorSpawn != null) event.setRespawnLocation(predatorSpawn);
            Bukkit.getScheduler().runTask(plugin, () -> player.setGameMode(GameMode.SPECTATOR));
            long delay = plugin.getConfig().getLong("scp.076.return-delay-seconds", 8L);
            Bukkit.getScheduler().runTaskLater(plugin, () -> return076(player, session), Math.max(1L, delay * 20L));
            return;
        }
        Location lobby = plugin.zones().spawn("lobby");
        if (lobby != null) event.setRespawnLocation(lobby);
        Bukkit.getScheduler().runTask(plugin, () -> player.setGameMode(GameMode.SPECTATOR));
    }

    private void return076(Player player, PlayerSession session) {
        if (!player.isOnline() || !isActive() || sessions.get(player.getUniqueId()) != session || !session.pending076()) return;
        session.pending076(false);
        session.alive(true);
        session.cooldowns().clear();
        session.energy(SCPType.SCP_076_2.maxEnergy());
        if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(SCPType.SCP_076_2.maxHealth());
        }
        player.setGameMode(GameMode.ADVENTURE);
        player.setHealth(SCPType.SCP_076_2.maxHealth());
        player.setFoodLevel(20);
        player.setWalkSpeed(SCPType.SCP_076_2.walkSpeed());
        plugin.abilities().grantLoadout(player, session);
        plugin.avatars().show(player, SCPType.SCP_076_2);
        player.sendTitle("§4SCP-076-2 ВОЗВРАЩЁН", "§fSCP-076-1 восстановил Able", 5, 50, 15);
        player.sendMessage("§cВы вернулись из SCP-076-1. Это всё ещё ваш Player UUID.");
        checkWinner();
    }

    public void mark0492(Player player) {
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session != null && isActive() && session.faction() == Faction.DEFENDERS) {
            session.pending0492(true);
        }
    }

    private void convertTo0492(Player player, PlayerSession session) {
        if (!player.isOnline() || !isActive() || sessions.get(player.getUniqueId()) != session || !session.pending0492()) return;
        session.pending0492(false);
        session.alive(true);
        session.faction(Faction.PREDATORS);
        session.role(null);
        session.scp(SCPType.SCP_049_2);
        session.aggressionTarget(null);
        session.cooldowns().clear();
        session.energy(SCPType.SCP_049_2.maxEnergy());
        if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(SCPType.SCP_049_2.maxHealth());
        }
        player.setGameMode(GameMode.ADVENTURE);
        player.setHealth(SCPType.SCP_049_2.maxHealth());
        player.setFoodLevel(20);
        player.setWalkSpeed(SCPType.SCP_049_2.walkSpeed());
        plugin.abilities().grantLoadout(player, session);
        plugin.avatars().show(player, SCPType.SCP_049_2);
        player.sendTitle("§2ПРОЦЕДУРА ЗАВЕРШЕНА", "§fВы — управляемый игроком SCP-049-2", 5, 50, 15);
        player.sendMessage("§2Вы стали SCP-049-2. UUID и управление вашим персонажем сохранены.");
        checkWinner();
    }

    public void handleQuit(Player player) {
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session == null || !session.alive()) return;
        int grace = plugin.getConfig().getInt("game.disconnect-grace-seconds", 30);
        session.graceUntil(System.currentTimeMillis() + grace * 1000L);
    }

    public void handleJoin(Player player) {
        PlayerSnapshot pending = pendingRestore.remove(player.getUniqueId());
        if (pending != null) {
            pending.restore(player);
            return;
        }
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session == null) return;
        if (session.pending0492() && !session.alive() && isActive()) {
            Location predatorSpawn = plugin.zones().spawn("predators");
            if (predatorSpawn != null) player.teleport(predatorSpawn);
            Bukkit.getScheduler().runTaskLater(plugin, () -> convertTo0492(player, session), 1L);
            return;
        }
        if (session.pending076() && !session.alive() && isActive()) {
            Location predatorSpawn = plugin.zones().spawn("predators");
            if (predatorSpawn != null) player.teleport(predatorSpawn);
            player.setGameMode(GameMode.SPECTATOR);
            long delay = plugin.getConfig().getLong("scp.076.return-delay-seconds", 8L);
            Bukkit.getScheduler().runTaskLater(plugin, () -> return076(player, session), Math.max(1L, delay * 20L));
            return;
        }
        if (phase == RoundPhase.WAITING || phase == RoundPhase.ENDING || !session.alive()) {
            plugin.avatars().clear(player);
            session.snapshot().restore(player);
            sessions.remove(player.getUniqueId());
            return;
        }
        session.graceUntil(0L);
        player.setGameMode(GameMode.ADVENTURE);
        plugin.abilities().grantLoadout(player, session);
        if (session.scp() != null) plugin.avatars().show(player, session.scp());
    }

    public void checkWinner() {
        if (phase != RoundPhase.ACTIVE || testMode) return;
        boolean defendersAlive = false;
        boolean predatorsAlive = false;
        long now = System.currentTimeMillis();
        for (PlayerSession session : sessions.values()) {
            if (!session.alive()) {
                if (session.pending076() || session.pending0492()) predatorsAlive = true;
                continue;
            }
            Player online = Bukkit.getPlayer(session.uuid());
            if (online == null && (session.graceUntil() == 0 || session.graceUntil() <= now)) continue;
            if (session.faction() == Faction.DEFENDERS) defendersAlive = true;
            else predatorsAlive = true;
        }
        if (!predatorsAlive) finish(Faction.DEFENDERS);
        else if (!defendersAlive) finish(Faction.PREDATORS);
    }

    public boolean assignFaction(Player player, Faction faction) {
        if (!isActive()) return false;
        PlayerSession session = sessions.get(player.getUniqueId());
        if (session == null || faction == null) return false;

        plugin.avatars().clear(player);
        session.pending0492(false);
        session.pending076(false);
        session.alive(true);
        session.aggressionTarget(null);
        session.cooldowns().clear();
        session.damageTaken().clear();
        session.faction(faction);

        if (faction == Faction.DEFENDERS) {
            session.scp(null);
            session.role(DefenderRole.random());
            session.energy(100.0);
            if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
                player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20.0);
            }
            player.setHealth(20.0);
            player.setWalkSpeed(0.2f);
        } else {
            Set<String> selected = new HashSet<>();
            for (PlayerSession other : sessions.values()) {
                if (other != session && other.faction() == Faction.PREDATORS && other.scp() != null) {
                    selected.add(other.scp().id());
                }
            }
            SCPType type = plugin.scps().roll(Faction.PREDATORS, selected, false);
            if (type == null) type = SCPType.SCP_049_2;
            session.scp(type);
            session.role(null);
            session.energy(type.maxEnergy());
            if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
                player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(type.maxHealth());
            }
            player.setHealth(type.maxHealth());
            player.setWalkSpeed(type.walkSpeed());
            plugin.avatars().show(player, type);
        }
        player.setGameMode(GameMode.ADVENTURE);
        plugin.abilities().grantLoadout(player, session);
        player.sendMessage("§eАдминистратор изменил вашу фракцию: "
                + (faction == Faction.DEFENDERS ? "§bЗащитники — " + session.role().displayName()
                : "§cХищники — SCP-" + session.scp().id() + " " + session.scp().displayName()));
        return true;
    }

    public boolean assignSCP(Player player, String id) {
        if (!isActive()) return false;
        SCPType type = SCPType.byId(id);
        PlayerSession session = sessions.get(player.getUniqueId());
        if (type == null || session == null) return false;
        plugin.avatars().clear(player);
        session.scp(type);
        session.role(null);
        session.faction(type.defaultFaction());
        session.energy(type.maxEnergy());
        if (player.getAttribute(Attribute.MAX_HEALTH) != null) player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(type.maxHealth());
        player.setHealth(Math.min(type.maxHealth(), player.getMaxHealth()));
        player.setWalkSpeed(type.walkSpeed());
        plugin.abilities().grantLoadout(player, session);
        plugin.avatars().show(player, type);
        player.sendMessage("§cНазначен SCP-" + type.id() + " " + type.displayName());
        return true;
    }

    public boolean resetPlayer(Player player) {
        PlayerSession session = sessions.remove(player.getUniqueId());
        if (session == null) return false;
        plugin.avatars().clear(player);
        session.snapshot().restore(player);
        return true;
    }

    public void finish(Faction winningFaction) {
        if (phase == RoundPhase.WAITING || phase == RoundPhase.ENDING) return;
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        if (phase != RoundPhase.ACTIVE) {
            plugin.incidents().stop();
            for (PlayerSession session : new ArrayList<>(sessions.values())) {
                Player player = Bukkit.getPlayer(session.uuid());
                if (player != null) {
                    plugin.avatars().clear(player);
                    session.snapshot().restore(player);
                } else {
                    pendingRestore.put(session.uuid(), session.snapshot());
                }
            }
            sessions.clear();
            plugin.hud().end();
            setPhase(RoundPhase.WAITING);
            return;
        }
        setPhase(RoundPhase.ENDING);
        winner = winningFaction;
        plugin.incidents().stop();
        long duration = Math.max(0, (System.currentTimeMillis() - startedAt) / 1000L);
        if (!testMode) plugin.stats().recordRound(new ArrayList<>(sessions.values()), winningFaction, duration);
        testMode = false;
        for (PlayerSession session : new ArrayList<>(sessions.values())) {
            Player player = Bukkit.getPlayer(session.uuid());
            if (player != null) {
                plugin.avatars().clear(player);
                session.snapshot().restore(player);
                player.sendTitle("§6РАУНД ЗАВЕРШЁН",
                        winningFaction == Faction.DEFENDERS ? "§bПобеда Защитников" : "§cПобеда Хищников",
                        5, 60, 15);
            } else {
                pendingRestore.put(session.uuid(), session.snapshot());
            }
        }
        sessions.clear();
        noiseTimes.clear();
        testMode = false;
        plugin.hud().end();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (phase == RoundPhase.ENDING) setPhase(RoundPhase.WAITING);
        }, 60L);
    }

    public void shutdown() {
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        for (PlayerSession session : new ArrayList<>(sessions.values())) {
            Player player = Bukkit.getPlayer(session.uuid());
            if (player != null) {
                plugin.avatars().clear(player);
                session.snapshot().restore(player);
            } else {
                pendingRestore.put(session.uuid(), session.snapshot());
            }
        }
        sessions.clear();
        noiseTimes.clear();
        plugin.incidents().stop();
        plugin.avatars().clearAll();
        plugin.hud().end();
        phase = RoundPhase.WAITING;
    }
}
