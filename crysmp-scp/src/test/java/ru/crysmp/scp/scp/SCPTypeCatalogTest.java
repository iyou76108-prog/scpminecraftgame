package ru.crysmp.scp.scp;

import org.junit.jupiter.api.Test;
import ru.crysmp.scp.game.Faction;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.configuration.file.YamlConfiguration;

import static org.junit.jupiter.api.Assertions.*;

class SCPTypeCatalogTest {
    @Test
    void allRequiredPlayableProfilesAreRegisteredWithUniqueIds() {
        assertEquals(13, SCPType.values().length);
        Set<String> ids = Arrays.stream(SCPType.values()).map(SCPType::id).collect(Collectors.toSet());
        assertEquals(SCPType.values().length, ids.size());
        for (SCPType type : SCPType.values()) {
            assertNotNull(type.displayName());
            assertFalse(type.displayName().isBlank());
            assertNotNull(type.abilityId());
            assertFalse(type.abilityId().isBlank());
            assertNotNull(SCPType.byId(type.id()));
        }
    }

    @Test
    void gateGuardianIsExplicitlyDrClefProposal() {
        assertTrue(SCPType.SCP_001_CLEF.isClef001());
        assertEquals("dr-clef", SCPType.SCP_001_CLEF.proposalId());
        assertNull(SCPType.SCP_173.proposalId());
    }

    @Test
    void supportAndInfectionProfilesKeepTheirFactionRules() {
        assertEquals(Faction.DEFENDERS, SCPType.SCP_999.defaultFaction());
        assertEquals(Faction.DEFENDERS, SCPType.SCP_131.defaultFaction());
        assertEquals(Faction.DEFENDERS, SCPType.SCP_343.defaultFaction());
        assertEquals(Faction.PREDATORS, SCPType.SCP_049_2.defaultFaction());
        assertEquals("0492_hunt", SCPType.SCP_049_2.abilityId());
    }

    @Test
    void everyProfileHasAConfigurationEntry() {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("scps.yml")) {
            assertNotNull(stream);
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            for (SCPType type : SCPType.values()) {
                assertTrue(yaml.isConfigurationSection("scps." + type.id().toLowerCase()),
                        "Missing configuration for " + type.id());
            }
        } catch (Exception exception) {
            fail("Could not read scps.yml: " + exception.getMessage());
        }
    }
}
