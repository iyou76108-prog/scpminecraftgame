package ru.crysmp.scp.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbilityTypeTest {
    @Test
    void importantAbilitiesAreClassifiedByTheirGameplayRole() {
        assertEquals(AbilityType.TELEPORT, AbilityType.infer("reality_step"));
        assertEquals(AbilityType.CONTROL, AbilityType.infer("mask_whisper"));
        assertEquals(AbilityType.SUPPORT, AbilityType.infer("joy_wave"));
        assertEquals(AbilityType.AREA, AbilityType.infer("adaptive_roar"));
        assertEquals(AbilityType.ULTIMATE, AbilityType.infer("gate_edict"));
        assertEquals(AbilityType.ACTIVE, AbilityType.infer("blade_storm"));
    }

    @Test
    void allFrameworkAbilityCategoriesExist() {
        for (String id : new String[]{"ACTIVE","PASSIVE","TOGGLE","ULTIMATE","TRANSFORMATION",
                "AREA","PROJECTILE","TELEPORT","CONTROL","SUPPORT"}) {
            assertNotNull(AbilityType.valueOf(id));
        }
    }

    @Test
    void defaultAbilityRangesAreNonNegative() {
        for (String id : new String[]{"stone_lunge","shy_pursuit","pocket_rift","pestilent_touch",
                "echo_lure","adaptive_roar","blade_storm","mask_whisper","joy_wave","scout_pulse",
                "reality_step","gate_edict","foundation_guard","foundation_medic","foundation_engineer",
                "foundation_rally","foundation_scan","foundation_contain","0492_hunt"}) {
            assertTrue(AbilityType.defaultRange(id) >= 0);
        }
    }
}
