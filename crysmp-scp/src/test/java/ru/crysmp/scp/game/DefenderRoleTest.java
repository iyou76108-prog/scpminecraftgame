package ru.crysmp.scp.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefenderRoleTest {
    @Test
    void allSevenFoundationRolesHaveAbilities() {
        assertEquals(7, DefenderRole.values().length);
        for (DefenderRole role : DefenderRole.values()) {
            assertNotNull(role.displayName());
            assertFalse(role.displayName().isBlank());
            assertNotNull(role.abilityId());
            assertFalse(role.abilityId().isBlank());
        }
    }

    @Test
    void randomRoleAlwaysBelongsToTheFoundationRoleCatalog() {
        for (int i = 0; i < 500; i++) {
            assertNotNull(DefenderRole.random());
        }
    }
}
