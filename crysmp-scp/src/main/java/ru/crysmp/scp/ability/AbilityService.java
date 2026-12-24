package ru.crysmp.scp.ability;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import ru.crysmp.scp.SCPBreachPlugin;
import ru.crysmp.scp.ability.impl.*;
import ru.crysmp.scp.game.PlayerSession;
import ru.crysmp.scp.scp.SCPType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AbilityService {
    private final SCPBreachPlugin plugin;
    private final Map<String,Ability> abilities=new HashMap<>();
    private final NamespacedKey abilityKey;
    private long ticks;
    public AbilityService(SCPBreachPlugin plugin){
        this.plugin=plugin;this.abilityKey=new NamespacedKey(plugin,"ability");
        register(new StoneLunge());register(new ShyPursuit());register(new PocketRift());register(new PestilentTouch());
        register(new InfectedHunt());register(new EchoLure());register(new AdaptiveRoar());register(new BladeStorm());
        register(new MaskWhisper());register(new JoyWave());register(new ScoutPulse());register(new RealityStep());register(new GateEdict());
        register(new FoundationAbility("foundation_guard"));register(new FoundationAbility("foundation_medic"));
        register(new FoundationAbility("foundation_engineer"));register(new FoundationAbility("foundation_rally"));
        register(new FoundationAbility("foundation_scan"));register(new FoundationAbility("foundation_contain"));
        for(Ability ability:CuratedAbility.additionalAbilities())register(ability);
    }
    public void register(Ability ability){if(abilities.putIfAbsent(ability.id(),ability)!=null)throw new IllegalStateException("Duplicate ability id: "+ability.id());}
    public Ability get(String id){return abilities.get(id);} public int size(){return abilities.size();}
    public String abilityFromItem(ItemStack item){if(item==null||!item.hasItemMeta())return null;return item.getItemMeta().getPersistentDataContainer().get(abilityKey,PersistentDataType.STRING);}
    public void grantLoadout(Player player,PlayerSession session){
        player.getInventory().clear();
        List<String> loadout=session.scp()!=null?SCPAbilityCatalog.forScp(session.scp()):List.of(session.role().abilityId());
        int slot=0;
        for(String id:loadout){Ability a=abilities.get(id);if(a==null){plugin.getLogger().warning("Missing ability "+id+" in loadout for "+session.displayRole());continue;}if(slot>=9)break;player.getInventory().setItem(slot++,createAbilityItem(a));}
        if(session.scp()==SCPType.SCP_076_2){ItemStack weapon=new ItemStack(Material.NETHERITE_SWORD);ItemMeta wm=weapon.getItemMeta();wm.setDisplayName(ChatColor.DARK_RED+"Клинок Able");wm.addEnchant(Enchantment.SHARPNESS,5,true);wm.setUnbreakable(true);weapon.setItemMeta(wm);player.getInventory().setItem(8,weapon);}
        ItemStack identity=new ItemStack(Material.BOOK);ItemMeta meta=identity.getItemMeta();meta.setDisplayName(ChatColor.GOLD+"Протокол BREACH");
        meta.setLore(List.of(ChatColor.GRAY+session.displayRole(),ChatColor.DARK_GRAY+"Каждая способность — отдельный предмет. ПКМ для активации.",ChatColor.DARK_GRAY+"SCP и SCP-049-2 управляются игроками, не мобами."));
        identity.setItemMeta(meta);player.getInventory().setItem(35,identity);
    }
    private ItemStack createAbilityItem(Ability a){
        ItemStack item=new ItemStack(Material.PAPER);ItemMeta meta=item.getItemMeta();meta.setDisplayName(ChatColor.LIGHT_PURPLE+a.displayName());meta.setCustomModelData(SCPAbilityCatalog.customModelData(a.id()));
        long cd=plugin.getConfig().getLong("abilities."+a.id()+".cooldown-seconds",Math.max(1,a.defaultCooldownTicks()/20));
        double energy=plugin.getConfig().getDouble("abilities."+a.id()+".energy",a.energyCost()),range=plugin.getConfig().getDouble("abilities."+a.id()+".range",a.range());
        meta.setLore(List.of(ChatColor.GRAY+a.description(),ChatColor.YELLOW+"ПКМ — активировать",ChatColor.DARK_AQUA+"Тип: "+a.type().name(),ChatColor.AQUA+"Радиус: "+range+" блоков",ChatColor.LIGHT_PURPLE+"Энергия: "+energy,ChatColor.GRAY+"Перезарядка: "+cd+" сек."));
        meta.getPersistentDataContainer().set(abilityKey,PersistentDataType.STRING,a.id());
        if(a.type().name().equals("ULTIMATE")){meta.addEnchant(Enchantment.UNBREAKING,1,true);meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);}item.setItemMeta(meta);return item;
    }
    public boolean cast(Player player,String id){
        PlayerSession s=plugin.rounds().session(player.getUniqueId());Ability a=abilities.get(id);if(s==null||!s.alive()||a==null||!plugin.rounds().isActive())return false;
        if(!player.hasPermission("scp.ability")){player.sendMessage("§cУ вас нет разрешения на использование способностей.");return false;}
        long now=System.currentTimeMillis(),next=s.cooldowns().getOrDefault(id,0L);if(now<next){player.sendMessage("§cПерезарядка: "+Math.max(1,(next-now+999)/1000)+" сек.");return false;}
        double cost=plugin.getConfig().getDouble("abilities."+id+".energy",a.energyCost());if(s.energy()<cost){player.sendMessage("§cНедостаточно энергии.");return false;}
        try{boolean ok=a.execute(new AbilityContext(plugin,player,s,id));if(!ok){player.sendMessage("§7Нет подходящей цели или условия способности не выполнены.");return false;}
            long cd=plugin.getConfig().getLong("abilities."+id+".cooldown-seconds",Math.max(1,a.defaultCooldownTicks()/20));s.cooldowns().put(id,now+cd*1000L);s.energy(s.energy()-cost);player.sendMessage("§d"+a.displayName()+" §7активирована.");return true;
        }catch(RuntimeException e){plugin.getLogger().warning("Ability "+id+" failed for "+player.getName()+": "+e.getMessage());player.sendMessage("§cСпособность дала сбой. Администратор уведомлён.");return false;}
    }
    public void tick(){ticks++;if(ticks%20!=0||!plugin.rounds().isActive())return;double regen=plugin.getConfig().getDouble("game.energy.regeneration-per-second",4.0);
        for(Player p:plugin.getServer().getOnlinePlayers()){PlayerSession s=plugin.rounds().session(p.getUniqueId());if(s!=null&&s.alive())s.energy(s.energy()+regen);}}
}
