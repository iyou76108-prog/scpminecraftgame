package ru.crysmp.scp.game;

import ru.crysmp.scp.scp.SCPType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerSession {
    private final UUID uuid;
    private final PlayerSnapshot snapshot;
    private Faction faction;
    private DefenderRole role;
    private SCPType scp;
    private boolean alive = true;
    private double energy;
    private UUID aggressionTarget;
    private long graceUntil;
    private boolean pending0492;
    private boolean pending076;
    private final Map<String, Long> cooldowns = new HashMap<>();
    private final Map<String, Double> damageTaken = new HashMap<>();

    public PlayerSession(UUID uuid, PlayerSnapshot snapshot, Faction faction, DefenderRole role, SCPType scp) {
        this.uuid = uuid;
        this.snapshot = snapshot;
        this.faction = faction;
        this.role = role;
        this.scp = scp;
        this.energy = scp == null ? 100.0 : scp.maxEnergy();
    }

    public UUID uuid() { return uuid; }
    public PlayerSnapshot snapshot() { return snapshot; }
    public Faction faction() { return faction; }
    public void faction(Faction faction) { this.faction = faction; }
    public DefenderRole role() { return role; }
    public void role(DefenderRole role) { this.role = role; }
    public SCPType scp() { return scp; }
    public void scp(SCPType scp) { this.scp = scp; }
    public boolean alive() { return alive; }
    public void alive(boolean alive) { this.alive = alive; }
    public double energy() { return energy; }
    public void energy(double energy) { this.energy = Math.max(0, Math.min(maxEnergy(), energy)); }
    public double maxEnergy() { return scp == null ? 100.0 : scp.maxEnergy(); }
    public UUID aggressionTarget() { return aggressionTarget; }
    public void aggressionTarget(UUID target) { this.aggressionTarget = target; }
    public boolean pending076() { return pending076; }
    public void pending076(boolean pending) { this.pending076 = pending; }
    public boolean pending0492() { return pending0492; }
    public void pending0492(boolean pending) { this.pending0492 = pending; }
    public long graceUntil() { return graceUntil; }
    public void graceUntil(long until) { this.graceUntil = until; }
    public Map<String, Long> cooldowns() { return cooldowns; }
    public Map<String, Double> damageTaken() { return damageTaken; }
    public String displayRole() { return scp != null ? "SCP-" + scp.id() + " " + scp.name() : role.displayName(); }
}
