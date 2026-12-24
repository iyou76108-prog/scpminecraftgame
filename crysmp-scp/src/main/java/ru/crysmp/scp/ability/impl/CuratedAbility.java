package ru.crysmp.scp.ability.impl;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.crysmp.scp.ability.Ability;
import ru.crysmp.scp.ability.AbilityContext;
import ru.crysmp.scp.ability.AbilityType;
import java.util.ArrayList;
import java.util.List;

public final class CuratedAbility implements Ability {
    private final String id,name,description;
    private final double energy,range;
    private final long cooldown;
    private final AbilityType type;

    private CuratedAbility(String id,String name,String description,double energy,long seconds,double range){
        this.id=id;this.name=name;this.description=description;this.energy=energy;this.cooldown=seconds*20L;this.range=range;
        String t=range==0?"ACTIVE":(id.contains("heal")||id.contains("barrier")?"SUPPORT":"AREA");
        AbilityType chosen;
        try{chosen=AbilityType.valueOf(t);}catch(IllegalArgumentException ex){chosen=AbilityType.values()[0];}
        this.type=chosen;
    }
    @Override public String id(){return id;}
    @Override public String displayName(){return name;}
    @Override public String description(){return description;}
    @Override public double energyCost(){return energy;}
    @Override public long defaultCooldownTicks(){return cooldown;}
    @Override public double range(){return range;}
    @Override public AbilityType type(){return type;}
    @Override public String animationId(){return id;}
    @Override public String soundId(){return switch(id){case "time_stop"->"BLOCK_BEACON_DEACTIVATE";case "light_beam","divine_judgement"->"BLOCK_BEACON_POWER_SELECT";case "rage_scream"->"ENTITY_WARDEN_SONIC_BOOM";case "divine_flight","divine_immortality","rewrite_story"->"ITEM_TOTEM_USE";default->"ENTITY_PLAYER_ATTACK_SWEEP";};}

    public static List<Ability> additionalAbilities(){return List.of(
        a("stone_crush","Каменный сокрушитель","Каменный удар наносит высокий урон ближайшей цели.",18,18,12),
        a("petrify_stare","Окаменяющий взгляд","Обездвиживает врага в поле зрения SCP-173.",22,22,16),
        a("berserk_rush","Безумный рывок","Рывок вперёд и усиление ближнего боя.",20,16,0),
        a("rage_scream","Крик ярости","Волна ужаса отбрасывает врагов вокруг.",28,26,9),
        a("red_mist","Красный туман","Временно повышает скорость и силу атаки.",25,24,0),
        a("corrosion_touch","Коррозийное касание","Отравляет ближайшего противника.",20,20,4),
        a("wall_phase","Фазовый проход","Проскальзывает сквозь стену в свободную точку.",28,30,8),
        a("shadow_pull","Теневой захват","Притягивает противника к SCP-106.",22,21,10),
        a("pocket_escape","Выход из карманного измерения","Рывок назад через разлом.",16,15,8),
        a("plague_cloud","Чумное облако","Заражает врагов вокруг доктора.",24,24,7),
        a("diagnosis_mark","Диагностика","Подсвечивает и ослабляет выбранную цель.",14,14,24),
        a("predator_sense","Чутьё хищника","Обнаруживает врагов поблизости.",16,16,24),
        a("silence_step","Бесшумный шаг","Делает SCP-939 невидимым и ускоряет его.",18,18,0),
        a("sonic_bite","Звуковой укус","Сильная атака по ближайшей цели.",18,18,4),
        a("regeneration","Регенерация","Быстро восстанавливает здоровье SCP-682.",24,26,0),
        a("armored_hide","Бронированная чешуя","Временно снижает входящий урон.",22,24,0),
        a("seismic_bite","Сейсмический укус","Удар по земле поражает врагов рядом.",30,30,7),
        a("toxic_breath","Ядовитое дыхание","Поражает ближайшего врага токсином.",20,21,10),
        a("berserk_adaptation","Боевая адаптация","Повышает скорость, силу и защиту.",30,30,0),
        a("blood_dash","Кровавый рывок","Стремительный рывок Able вперёд.",18,15,0),
        a("sword_rain","Ливень клинков","Серия ударов поражает врагов вокруг Able.",30,30,7),
        a("parry","Идеальный парирующий блок","На короткое время резко повышает защиту.",14,15,0),
        a("combat_focus","Боевой фокус","Усиливает урон и скорость Able.",20,21,0),
        a("toxic_aura","Токсичная аура","Отравляет противников рядом с SCP-035.",22,22,6),
        a("hallucination","Галлюцинация","Затуманивает зрение ближайшего противника.",20,21,10),
        a("mimic_voice","Чужой голос","Звуковая приманка дезориентирует врагов.",14,15,18),
        a("healing_bounce","Лечебный отскок","Лечит союзников и очищает от яда.",16,16,8),
        a("danger_ping","Сигнал опасности","Подсвечивает вражеских игроков поблизости.",12,13,24),
        a("divine_heal","Божественное исцеление","Восстанавливает здоровье союзникам.",28,26,12),
        a("divine_barrier","Небесный барьер","Даёт союзникам временную защиту.",26,26,12),
        a("creation","Сотворение","Создаёт алмазы из ничего.",22,23,0),
        a("divine_flight","Полёт Творца","Свободный полёт в течение 12 секунд.",28,28,0),
        a("terraforming","Изменение территории","Временно превращает площадку вокруг в золотой пьедестал.",45,45,6),
        a("light_beam","Световой луч","Выстреливает лучом света в противника перед собой.",32,32,28),
        a("time_stop","Остановка времени","На 4 секунды останавливает движение врагов вокруг.",48,50,14),
        a("rewrite_story","Перепись сюжета","Восстанавливает Творца и подавляет врагов.",55,60,16),
        a("divine_immortality","Божественное бессмертие","На 12 секунд делает Творца неуязвимым.",60,70,0),
        a("divine_teleport","Божественное перемещение","Мгновенно переносит Творца вперёд.",26,26,20),
        a("divine_judgement","Божественный приговор","Карающий свет поражает врагов поблизости.",70,80,14)
    );}
    private static Ability a(String id,String n,String d,double energy,long cd,double range){return new CuratedAbility(id,n,d,energy,cd,range);}

    @Override public boolean execute(AbilityContext c){
        Player p=c.player();
        return switch(id){
            case "stone_crush" -> hit(c,9,PotionEffectType.SLOWNESS,60,1);
            case "petrify_stare" -> petrify(c);
            case "berserk_rush","blood_dash" -> dash(c,id.equals("blood_dash")?1.9:1.55);
            case "rage_scream" -> scream(c);
            case "red_mist" -> {p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,160,1));p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,160,1));yield true;}
            case "corrosion_touch" -> hit(c,6,PotionEffectType.POISON,100,1);
            case "wall_phase" -> phase(c,6,false);
            case "shadow_pull" -> pull(c);
            case "pocket_escape" -> phase(c,7,true);
            case "plague_cloud" -> toxicArea(c,7,100);
            case "diagnosis_mark" -> mark(c);
            case "predator_sense","danger_ping" -> reveal(c,24);
            case "silence_step" -> {p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY,100,0));p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,100,1));yield true;}
            case "sonic_bite" -> hit(c,10,PotionEffectType.SLOWNESS,50,1);
            case "regeneration" -> {heal(p,12);p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION,140,1));yield true;}
            case "armored_hide" -> {p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,180,1));p.getWorld().spawnParticle(Particle.CRIT,p.getLocation().add(0,1,0),25,.7,.8,.7,.1);yield true;}
            case "seismic_bite" -> seismic(c);
            case "toxic_breath" -> hit(c,4,PotionEffectType.POISON,120,1);
            case "berserk_adaptation" -> {p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,120,1));p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,120,1));p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,100,0));yield true;}
            case "sword_rain" -> swordRain(c);
            case "parry" -> {p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,60,3));p.getWorld().playSound(p.getLocation(),Sound.ITEM_SHIELD_BLOCK,1.5f,.7f);yield true;}
            case "combat_focus" -> {p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,160,1));p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,120,0));yield true;}
            case "toxic_aura" -> toxicArea(c,6,80);
            case "hallucination" -> hallucinate(c);
            case "mimic_voice" -> mimic(c);
            case "healing_bounce" -> healingBounce(c);
            case "divine_heal" -> divineHeal(c);
            case "divine_barrier" -> divineBarrier(c);
            case "creation" -> createItem(c);
            case "divine_flight" -> flight(c);
            case "terraforming" -> terraform(c);
            case "light_beam" -> lightBeam(c);
            case "time_stop" -> timeStop(c);
            case "rewrite_story" -> rewriteStory(c);
            case "divine_immortality" -> immortality(c);
            case "divine_teleport" -> phase(c,18,false);
            case "divine_judgement" -> judgement(c);
            default -> false;
        };
    }
    private static boolean isEnemy(AbilityContext c,Player t){
        if(t==c.player())return false;
        try{
            java.lang.reflect.Method m=c.getClass().getMethod("isEnemy",Player.class);
            return Boolean.TRUE.equals(m.invoke(c,t));
        }catch(ReflectiveOperationException ignored){}
        try{
            Object rounds=c.plugin().rounds();
            java.lang.reflect.Method m=rounds.getClass().getMethod("isEnemy",Player.class,Player.class);
            return Boolean.TRUE.equals(m.invoke(rounds,c.player(),t));
        }catch(ReflectiveOperationException ignored){}
        return false;
    }
    private static List<Player> enemies(AbilityContext c,double radius){
        double r=radius*radius;
        return c.player().getWorld().getPlayers().stream().filter(t->isEnemy(c,t)).filter(t->t.getLocation().distanceSquared(c.player().getLocation())<=r).toList();
    }
    private static List<Player> allies(AbilityContext c,double radius){
        double r=radius*radius;
        return c.player().getWorld().getPlayers().stream().filter(t->t!=c.player()&&!isEnemy(c,t)).filter(t->t.getLocation().distanceSquared(c.player().getLocation())<=r).toList();
    }
    private static void heal(Player p,double n){p.setHealth(Math.min(p.getMaxHealth(),p.getHealth()+n));}
    private boolean hit(AbilityContext c,double dmg,PotionEffectType effect,int duration,int amp){
        Player t=c.nearestEnemy(range).orElse(null);if(t==null)return false;t.damage(dmg,c.player());t.addPotionEffect(new PotionEffect(effect,duration,amp));
        t.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR,t.getLocation().add(0,1,0),10,.3,.3,.3,.1);return true;
    }
    private boolean petrify(AbilityContext c){
        Player t=c.nearestEnemy(range).orElse(null);if(t==null||!c.player().hasLineOfSight(t))return false;
        Vector look=c.player().getEyeLocation().getDirection().normalize(),toward=t.getEyeLocation().toVector().subtract(c.player().getEyeLocation().toVector()).normalize();
        if(look.dot(toward)<.88)return false;t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,100,8));t.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS,30,0));
        t.setVelocity(new Vector(0,0,0));return true;
    }
    private static boolean dash(AbilityContext c,double power){
        Player p=c.player();Vector v=p.getLocation().getDirection().normalize().multiply(power);v.setY(Math.max(.25,v.getY()+.25));
        p.setVelocity(v);p.setFallDistance(0);p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,80,0));p.getWorld().spawnParticle(Particle.CRIT,p.getLocation(),18,.4,.4,.4,.2);return true;
    }
    private boolean scream(AbilityContext c){
        List<Player> ts=enemies(c,range);if(ts.isEmpty())return false;
        for(Player t:ts){t.damage(5,c.player());t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,80,1));Vector v=t.getLocation().toVector().subtract(c.player().getLocation().toVector()).normalize().multiply(1.2);v.setY(.45);t.setVelocity(v);}
        c.player().getWorld().playSound(c.player().getLocation(),Sound.ENTITY_WARDEN_SONIC_BOOM,1.4f,.7f);c.player().getWorld().spawnParticle(Particle.SONIC_BOOM,c.player().getLocation().add(0,1,0),1);return true;
    }
    private boolean phase(AbilityContext c,int distance,boolean backwards){
        Player p=c.player();Vector d=p.getLocation().getDirection().setY(0).normalize();if(backwards)d.multiply(-1);Location base=p.getLocation();
        for(int n=distance;n>=2;n--){Location q=base.clone().add(d.clone().multiply(n));q.setY(base.getY());q.setX(Math.floor(q.getX())+.5);q.setZ(Math.floor(q.getZ())+.5);
            if(q.getBlock().isPassable()&&q.clone().add(0,1,0).getBlock().isPassable()){p.teleport(q);p.setFallDistance(0);p.getWorld().spawnParticle(Particle.PORTAL,q,35,.5,.8,.5,.15);return true;}}
        return false;
    }
    private boolean pull(AbilityContext c){
        Player t=c.nearestEnemy(range).orElse(null);if(t==null)return false;Vector v=c.player().getLocation().toVector().subtract(t.getLocation().toVector()).normalize().multiply(1.45);v.setY(.35);
        t.setVelocity(v);t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,50,1));return true;
    }
    private boolean toxicArea(AbilityContext c,double radius,int duration){
        List<Player> ts=enemies(c,radius);if(ts.isEmpty())return false;for(Player t:ts){t.addPotionEffect(new PotionEffect(PotionEffectType.POISON,duration,1));
            if(id.equals("plague_cloud"))t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS,duration,0));}
        c.player().getWorld().spawnParticle(Particle.CLOUD,c.player().getLocation().add(0,1,0),55,radius/2,.8,radius/2,.02);return true;
    }
    private boolean mark(AbilityContext c){Player t=c.nearestEnemy(range).orElse(null);if(t==null)return false;t.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,160,0));t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS,100,0));return true;}
    private boolean reveal(AbilityContext c,double radius){
        List<Player> ts=enemies(c,radius);if(ts.isEmpty())return false;ts.forEach(t->t.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,100,0)));
        c.player().sendMessage("§bОбнаружено противников: "+ts.size());return true;
    }
    private boolean seismic(AbilityContext c){
        List<Player> ts=enemies(c,range);if(ts.isEmpty())return false;for(Player t:ts){t.damage(8,c.player());t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,50,1));
            Vector v=t.getLocation().toVector().subtract(c.player().getLocation().toVector()).normalize().multiply(1.1);v.setY(.7);t.setVelocity(v);}
        c.player().getWorld().spawnParticle(Particle.BLOCK,c.player().getLocation(),70,2.2,.3,2.2,.05,Material.DEEPSLATE.createBlockData());return true;
    }
    private boolean swordRain(AbilityContext c){
        List<Player> ts=enemies(c,range);if(ts.isEmpty())return false;for(Player t:ts){t.damage(7,c.player());t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,40,0));t.getWorld().spawnParticle(Particle.SWEEP_ATTACK,t.getLocation().add(0,1,0),4,.5,.7,.5,0);}return true;
    }
    private boolean hallucinate(AbilityContext c){
        Player t=c.nearestEnemy(range).orElse(null);if(t==null)return false;t.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS,80,0));t.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA,100,0));t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,80,0));t.sendMessage("§5Маска шепчет прямо в сознание...");return true;
    }
    private boolean mimic(AbilityContext c){
        List<Player> ts=enemies(c,range);if(ts.isEmpty())return false;for(Player t:ts){t.getWorld().playSound(t.getLocation(),Sound.ENTITY_WARDEN_AMBIENT,.9f,1.5f);t.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS,50,0));}return true;
    }
    private boolean healingBounce(AbilityContext c){
        List<Player> ts=allies(c,range);for(Player t:ts){heal(t,5);t.removePotionEffect(PotionEffectType.POISON);t.removePotionEffect(PotionEffectType.WITHER);t.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST,70,1));}
        c.player().getWorld().spawnParticle(Particle.HAPPY_VILLAGER,c.player().getLocation().add(0,1,0),32,2,1,2,.05);return !ts.isEmpty();
    }
    private boolean divineHeal(AbilityContext c){
        List<Player> ts=allies(c,range);for(Player t:ts){heal(t,12);t.removePotionEffect(PotionEffectType.POISON);t.removePotionEffect(PotionEffectType.WITHER);t.removePotionEffect(PotionEffectType.SLOWNESS);}
        c.player().getWorld().spawnParticle(Particle.END_ROD,c.player().getLocation().add(0,1,0),70,2,1,2,.04);return !ts.isEmpty();
    }
    private boolean divineBarrier(AbilityContext c){
        List<Player> ts=allies(c,range);for(Player t:ts)t.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,180,1));c.player().getWorld().spawnParticle(Particle.ENCHANT,c.player().getLocation().add(0,1,0),90,2,1,2,.4);return !ts.isEmpty();
    }
    private boolean createItem(AbilityContext c){Player p=c.player();if(p.getInventory().firstEmpty()<0)return false;p.getInventory().addItem(new ItemStack(Material.DIAMOND,2));p.getWorld().playSound(p.getLocation(),Sound.BLOCK_AMETHYST_BLOCK_CHIME,1.2f,1.8f);return true;}
    private boolean flight(AbilityContext c){
        Player p=c.player();boolean had=p.getAllowFlight();p.setAllowFlight(true);p.setFlying(true);p.setFallDistance(0);p.getWorld().spawnParticle(Particle.END_ROD,p.getLocation(),35,.7,.8,.7,.08);
        c.plugin().getServer().getScheduler().runTaskLater(c.plugin(),()->{if(p.isOnline()&&!had){p.setFlying(false);p.setAllowFlight(false);}},240L);return true;
    }
    private boolean terraform(AbilityContext c){
        Player p=c.player();List<BlockState> before=new ArrayList<>();int y=p.getLocation().getBlockY()-1;
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){Block b=p.getWorld().getBlockAt(p.getLocation().getBlockX()+x,y,p.getLocation().getBlockZ()+z);
            if(!b.getType().isSolid()||b.getState() instanceof TileState)continue;before.add(b.getState());b.setType(Material.GOLD_BLOCK,false);}
        if(before.isEmpty())return false;c.plugin().getServer().getScheduler().runTaskLater(c.plugin(),()->before.forEach(s->s.update(true,false)),120L);
        p.getWorld().spawnParticle(Particle.END_ROD,p.getLocation(),80,2,.2,2,.08);p.getWorld().playSound(p.getLocation(),Sound.BLOCK_BEACON_ACTIVATE,1.4f,.7f);return true;
    }
    private boolean lightBeam(AbilityContext c){
        Player p=c.player();Player t=c.nearestEnemy(range).orElse(null);if(t==null||!p.hasLineOfSight(t))return false;Vector look=p.getEyeLocation().getDirection().normalize(),toward=t.getEyeLocation().toVector().subtract(p.getEyeLocation().toVector()).normalize();
        if(look.dot(toward)<.93)return false;Location start=p.getEyeLocation();Vector ray=t.getEyeLocation().toVector().subtract(start.toVector());double len=ray.length();ray.normalize();
        for(double d=0;d<len;d+=.45)p.getWorld().spawnParticle(Particle.END_ROD,start.clone().add(ray.clone().multiply(d)),2,.02,.02,.02,.01);
        t.damage(18,p);t.setFireTicks(Math.max(t.getFireTicks(),60));p.getWorld().playSound(p.getLocation(),Sound.BLOCK_BEACON_POWER_SELECT,1.8f,2);return true;
    }
    private boolean timeStop(AbilityContext c){
        List<Player> ts=enemies(c,range);if(ts.isEmpty())return false;for(Player t:ts){t.setVelocity(new Vector(0,0,0));t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,80,255));t.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST,80,250));t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS,80,5));t.sendMessage("§bВремя остановлено.");}
        c.player().getWorld().spawnParticle(Particle.END_ROD,c.player().getLocation().add(0,1,0),100,4,2,4,.02);c.player().getWorld().playSound(c.player().getLocation(),Sound.BLOCK_BEACON_DEACTIVATE,1.8f,.5f);return true;
    }
    private boolean rewriteStory(AbilityContext c){
        Player p=c.player();heal(p,p.getMaxHealth());p.setFoodLevel(20);p.setFireTicks(0);p.clearActivePotionEffects();
        for(Player t:enemies(c,range)){t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,100,3));t.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS,50,0));t.damage(8,p);t.sendMessage("§6История переписана. Этот исход больше не ваш.");}
        p.getWorld().spawnParticle(Particle.ENCHANT,p.getLocation().add(0,1,0),120,2,1.5,2,.8);p.getWorld().playSound(p.getLocation(),Sound.ITEM_TOTEM_USE,2,1);return true;
    }
    private boolean immortality(AbilityContext c){
        Player p=c.player();p.setInvulnerable(true);p.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING,p.getLocation().add(0,1,0),45,.6,1,.6,.1);
        c.plugin().getServer().getScheduler().runTaskLater(c.plugin(),()->{if(p.isOnline()&&p.getGameMode()!=org.bukkit.GameMode.CREATIVE&&p.getGameMode()!=org.bukkit.GameMode.SPECTATOR)p.setInvulnerable(false);},240L);return true;
    }
    private boolean judgement(AbilityContext c){
        List<Player> ts=enemies(c,range);if(ts.isEmpty())return false;for(Player t:ts){t.damage(16,c.player());t.setFireTicks(Math.max(t.getFireTicks(),100));t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,100,2));t.getWorld().strikeLightningEffect(t.getLocation());}c.player().getWorld().playSound(c.player().getLocation(),Sound.ITEM_TOTEM_USE,2,.6f);return true;
    }
}
