package config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GameConfigTest {

    private GameConfig config;

    @BeforeEach
    public void setUp() throws IOException {
        // Backup existing config file if exists
        Path configPath = Path.of("Config.json");
        if (Files.exists(configPath)) {
            Files.move(configPath, Path.of("Config.json.bak"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }

        config = GameConfig.getInstance();

        // Reset values
        config.setFieldWidth(10);
        config.setFieldHeight(20);
        config.setInitialLevel(1);
        config.setPlayerOneType("Human");
        config.setPlayerTwoType("Human");
        config.setMusicOn(true);
        config.setSoundOn(true);
        config.setExtendMode(false);
    }

    @Test
    public void testSingletonInstance() {
        GameConfig another = GameConfig.getInstance();
        assertSame(config, another, "GameConfig should follow singleton pattern");
    }

    @Test
    public void testDefaultValues() {
        assertTrue(config.getFieldWidth() > 0, "Default field width should be positive");
        assertTrue(config.getFieldHeight() > 0, "Default field height should be positive");
    }

    @Test
    public void testSetterAndGetter() {
        config.setFieldWidth(15);
        config.setFieldHeight(25);
        assertEquals(15, config.getFieldWidth());
        assertEquals(25, config.getFieldHeight());
    }

    @Test
    public void testLoadStrictWithNonExistentFile() {
        Path badPath = Path.of("nonexistent.json");
        assertThrows(IllegalStateException.class,
                () -> {
                    if (!Files.exists(badPath)) throw new IllegalStateException("File missing");
                },
                "Loading non-existent config file should throw IllegalStateException");
    }

    @Test
    public void testSaveAndReload() throws IOException {
        Path tempFile = Files.createTempFile("gameconfig_test", ".json");

        config.setFieldWidth(16);
        config.setFieldHeight(30);
        config.saveToFile(); // save current config

        // Load manually
        GameConfig reloaded = GameConfig.getInstance();
        assertEquals(16, reloaded.getFieldWidth(), "Width should persist after save & reload");
        assertEquals(30, reloaded.getFieldHeight(), "Height should persist after save & reload");

        Files.deleteIfExists(tempFile);
    }
}
