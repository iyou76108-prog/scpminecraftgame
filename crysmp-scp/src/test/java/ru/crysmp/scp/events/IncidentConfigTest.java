package ru.crysmp.scp.events;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class IncidentConfigTest {
    @Test
    void allFifteenIncidentsAreConfigured() {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("events.yml")) {
            assertNotNull(stream);
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            assertEquals(15, yaml.getConfigurationSection("incidents").getKeys(false).size());
            for (String id : yaml.getConfigurationSection("incidents").getKeys(false)) {
                assertTrue(yaml.getBoolean("incidents." + id + ".enabled"));
                assertTrue(yaml.getDouble("incidents." + id + ".weight") > 0);
                assertTrue(yaml.getInt("incidents." + id + ".duration") > 0);
            }
        } catch (Exception exception) {
            fail("Could not read events.yml: " + exception.getMessage());
        }
    }
}
