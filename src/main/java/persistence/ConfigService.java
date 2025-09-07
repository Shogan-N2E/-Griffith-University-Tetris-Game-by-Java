package persistence;

import java.io.File;

/**
 * Placeholder ConfigService.
 * TODO: Implement actual loading/saving from Config.json using JSON parsing.
 * TODO: Provide getters/setters for config fields (fieldWidth, fieldHeight, initLevel, music/sound settings, player types).
 */
public class ConfigService {
    private static final String CONFIG_FILE = "resources/assets/data/Config.json";

    public void loadConfig() {
        System.out.println("Loading config from " + CONFIG_FILE);
        // TODO: parse JSON file and populate config fields
    }

    public void saveConfig() {
        System.out.println("Saving config to " + CONFIG_FILE);
        // TODO: serialize current config fields to JSON
    }

    // TODO: add methods like getFieldWidth(), setMusicOn(boolean), etc.
}
