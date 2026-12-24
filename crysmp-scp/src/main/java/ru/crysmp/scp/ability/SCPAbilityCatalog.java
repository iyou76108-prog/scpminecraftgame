package ru.crysmp.scp.ability;
import ru.crysmp.scp.scp.SCPType;
import java.util.List;
import java.util.Map;

public final class SCPAbilityCatalog {
    private SCPAbilityCatalog() {}
    private static final Map<SCPType,List<String>> LOADOUTS=Map.ofEntries(
        Map.entry(SCPType.SCP_173,List.of("stone_lunge","stone_crush","petrify_stare")),
        Map.entry(SCPType.SCP_096,List.of("shy_pursuit","berserk_rush","rage_scream","red_mist")),
        Map.entry(SCPType.SCP_106,List.of("pocket_rift","corrosion_touch","wall_phase","shadow_pull","pocket_escape")),
        Map.entry(SCPType.SCP_049,List.of("pestilent_touch","plague_cloud","diagnosis_mark")),
        Map.entry(SCPType.SCP_049_2,List.of("0492_hunt")),
        Map.entry(SCPType.SCP_939,List.of("echo_lure","predator_sense","silence_step","sonic_bite")),
        Map.entry(SCPType.SCP_682,List.of("adaptive_roar","regeneration","armored_hide","seismic_bite","toxic_breath","berserk_adaptation")),
        Map.entry(SCPType.SCP_076_2,List.of("blade_storm","blood_dash","sword_rain","parry","combat_focus")),
        Map.entry(SCPType.SCP_035,List.of("mask_whisper","toxic_aura","hallucination","mimic_voice")),
        Map.entry(SCPType.SCP_999,List.of("joy_wave","healing_bounce")),
        Map.entry(SCPType.SCP_131,List.of("scout_pulse","danger_ping")),
        Map.entry(SCPType.SCP_343,List.of("reality_step","divine_heal","divine_barrier","creation")),
        Map.entry(SCPType.SCP_001_CLEF,List.of("divine_flight","terraforming","light_beam","time_stop","rewrite_story","divine_immortality","divine_teleport","divine_judgement"))
    );
    private static final List<String> ALL=List.of(
        "stone_lunge","stone_crush","petrify_stare","shy_pursuit","berserk_rush","rage_scream","red_mist",
        "pocket_rift","corrosion_touch","wall_phase","shadow_pull","pocket_escape","pestilent_touch","plague_cloud",
        "diagnosis_mark","0492_hunt","echo_lure","predator_sense","silence_step","sonic_bite","adaptive_roar",
        "regeneration","armored_hide","seismic_bite","toxic_breath","berserk_adaptation","blade_storm","blood_dash",
        "sword_rain","parry","combat_focus","mask_whisper","toxic_aura","hallucination","mimic_voice","joy_wave",
        "healing_bounce","scout_pulse","danger_ping","reality_step","divine_heal","divine_barrier","creation",
        "divine_flight","terraforming","light_beam","time_stop","rewrite_story","divine_immortality","divine_teleport",
        "divine_judgement","foundation_guard","foundation_medic","foundation_engineer","foundation_rally","foundation_scan","foundation_contain"
    );
    public static List<String> forScp(SCPType type){return type==null?List.of():LOADOUTS.getOrDefault(type,List.of(type.abilityId()));}
    public static List<String> allAbilityIds(){return ALL;}
    public static int customModelData(String id){int i=ALL.indexOf(id);return i<0?0:1001+i;}
    public static int count(SCPType type){return forScp(type).size();}
}
