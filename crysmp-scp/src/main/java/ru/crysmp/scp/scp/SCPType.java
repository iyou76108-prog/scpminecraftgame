package ru.crysmp.scp.scp;

import ru.crysmp.scp.game.Faction;

public enum SCPType {
    SCP_173("173", "Скульптура", "Euclid", "Rare", 72, 0.25f, 100, 12, 1, "stone_lunge", Faction.PREDATORS, 173,
            "Неподвижен под прямым наблюдением; игровая адаптация использует проверку взгляда и видимости."),
    SCP_096("096", "Скромник", "Euclid", "Epic", 86, 0.28f, 100, 12, 1, "shy_pursuit", Faction.PREDATORS, 96,
            "Переходит в преследование после визуального обнаружения лица; агрессия привязана к провокатору."),
    SCP_106("106", "Старик", "Keter", "Legendary", 120, 0.24f, 120, 10, 1, "pocket_rift", Faction.PREDATORS, 106,
            "Коррозия, прохождение сквозь препятствия и карманное измерение представлены игровыми эффектами."),
    SCP_049("049", "Чумной доктор", "Euclid", "Rare", 92, 0.25f, 100, 14, 1, "pestilent_touch", Faction.PREDATORS, 49,
            "Диагностика и смертельное прикосновение адаптированы к PvP без автоматических NPC."),
    SCP_049_2("049-2", "Зомби чумы", "Euclid", "Common", 52, 0.30f, 75, 0, 12, "0492_hunt", Faction.PREDATORS, 492,
            "Созданный SCP-049 реальный игрок под управлением клиента; заражение и возрождение являются игровой адаптацией."),
    SCP_939("939", "Многоголосые", "Keter", "Epic", 96, 0.31f, 100, 12, 1, "echo_lure", Faction.PREDATORS, 939,
            "Охота по звуку и голосовые приманки реализованы звуковыми событиями, без доступа к приватному голосовому чату."),
    SCP_682("682", "Трудноуничтожимая рептилия", "Keter", "Mythic", 220, 0.27f, 140, 8, 1, "adaptive_roar", Faction.PREDATORS, 682,
            "Высокая живучесть и адаптация к нанесённому урону являются PvP-адаптацией."),
    SCP_076_2("076-2", "Able", "Keter", "Legendary", 115, 0.34f, 110, 10, 1, "blade_storm", Faction.PREDATORS, 762,
            "Мобильный ближний бой и создание оружия представлены активной серией атак."),
    SCP_035("035", "Маска", "Keter", "Epic", 88, 0.25f, 100, 9, 1, "mask_whisper", Faction.PREDATORS, 35,
            "Разумная маска, воздействие и заражение адаптированы через контроль эффектами; отдельный носитель не создаётся."),
    SCP_999("999", "Щупальце радости", "Safe", "Uncommon", 74, 0.22f, 120, 10, 1, "joy_wave", Faction.DEFENDERS, 999,
            "Поддерживающая аномалия; лечит и снимает негативные эффекты с союзников."),
    SCP_131("131", "Глазастики", "Safe", "Uncommon", 64, 0.32f, 100, 10, 2, "scout_pulse", Faction.DEFENDERS, 131,
            "Разведка и предупреждение о ближайших опасностях; поддерживающая роль."),
    SCP_343("343", "Бог", "Safe", "Classified", 100, 0.25f, 150, 2, 1, "reality_step", Faction.DEFENDERS, 343,
            "В статье заявлено кажущееся всемогущество; способности в игре — ограниченная адаптация наблюдавшихся проявлений."),
    SCP_001_CLEF("001", "Бог-Творец", "Apollyon", "Apocalyptic", 300, 0.30f, 300, 1, 1, "divine_judgement", Faction.PREDATORS, 1,
            "Авторская игровая интерпретация SCP-001 как божественного существа: полёт, изменение мира, свет, время, перепись реальности и бессмертие.");

    private final String id;
    private final String name;
    private final String objectClass;
    private final String rarity;
    private final double maxHealth;
    private final float walkSpeed;
    private final double maxEnergy;
    private final int defaultWeight;
    private final int defaultMaxPerRound;
    private final String abilityId;
    private final Faction defaultFaction;
    private final int modelId;
    private final String summary;

    SCPType(String id, String name, String objectClass, String rarity, double maxHealth, float walkSpeed,
            double maxEnergy, int defaultWeight, int defaultMaxPerRound, String abilityId,
            Faction defaultFaction, int modelId, String summary) {
        this.id = id;
        this.name = name;
        this.objectClass = objectClass;
        this.rarity = rarity;
        this.maxHealth = maxHealth;
        this.walkSpeed = walkSpeed;
        this.maxEnergy = maxEnergy;
        this.defaultWeight = defaultWeight;
        this.defaultMaxPerRound = defaultMaxPerRound;
        this.abilityId = abilityId;
        this.defaultFaction = defaultFaction;
        this.modelId = modelId;
        this.summary = summary;
    }

    public String id() { return id; }
    public String displayName() { return name; }
    public String objectClass() { return objectClass; }
    public String rarity() { return rarity; }
    public double maxHealth() { return maxHealth; }
    public float walkSpeed() { return walkSpeed; }
    public double maxEnergy() { return maxEnergy; }
    public int defaultWeight() { return defaultWeight; }
    public int defaultMaxPerRound() { return defaultMaxPerRound; }
    public String abilityId() { return abilityId; }
    public Faction defaultFaction() { return defaultFaction; }
    public int modelId() { return modelId; }
    public String summary() { return summary; }
    public boolean isClef001() { return this == SCP_001_CLEF; }
    public String proposalId() { return isClef001() ? "god-creator" : null; }

    public static SCPType byId(String id) {
        if (id == null) return null;
        for (SCPType type : values()) {
            if (type.id.equalsIgnoreCase(id) || type.name().equalsIgnoreCase(id)) return type;
        }
        return null;
    }
}
