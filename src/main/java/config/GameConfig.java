package config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Singleton to manage game configuration stored in Config.json
 */
public class GameConfig {

    private static GameConfig instance;

    // Core grid config
    private int fieldWidth = 10;   // columns
    private int fieldHeight = 20;  // rows

    // Gameplay & UX
    private int initialLevel = 1;
    private String playerOneType = "Human";
    private String playerTwoType = "Human";
    private boolean musicOn = true;
    private boolean soundOn = true;
    private boolean extendMode = false;

    private static final Path CONFIG_FILE = Path.of("Config.json");
    private static final Path TMP_FILE = Path.of("Config.json.tmp");

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private GameConfig() {
        loadFromFile();
    }

    /** Preferred accessor */
    public static synchronized GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    /** Legacy alias to avoid confusion in callers; prefer {@link #isExtendMode()} */
    @Deprecated
    public boolean isExtendedMode() {
        return isExtendMode();
    }

    /** Load configuration from file */
    private void loadFromFile() {
        if (!Files.exists(CONFIG_FILE)) {
            saveToFile(); // create default if missing
            return;
        }

        try (Reader reader = new FileReader(CONFIG_FILE.toFile())) {
            ConfigDTO dto = gson.fromJson(reader, ConfigDTO.class);
            if (dto != null) {
                fieldWidth = dto.fieldWidth;
                fieldHeight = dto.fieldHeight;
                initialLevel = dto.initialLevel;
                playerOneType = dto.playerOneType;

                // Treat "Disabled" string as inactive player
                if ("Disabled (Extend Mode Off)".equals(dto.playerTwoType)) {
                    playerTwoType = "Human"; // default fallback, but won’t be used
                    extendMode = false;      // ensure extend mode consistency
                } else {
                    playerTwoType = dto.playerTwoType;
                }

                musicOn = dto.musicOn;
                soundOn = dto.soundOn;
                extendMode = dto.extendMode;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Save current configuration to file (atomic) */
    public synchronized void saveToFile() {
        try {
            ConfigDTO dto = new ConfigDTO();
            dto.fieldWidth = fieldWidth;
            dto.fieldHeight = fieldHeight;
            dto.initialLevel = initialLevel;
            dto.playerOneType = playerOneType;

            // If extend mode is off, show player two as disabled
            if (!extendMode) {
                dto.playerTwoType = "Disabled (Extend Mode Off)";
            } else {
                dto.playerTwoType = playerTwoType;
            }

            dto.musicOn = musicOn;
            dto.soundOn = soundOn;
            dto.extendMode = extendMode;

            try (Writer writer = new FileWriter(TMP_FILE.toFile())) {
                gson.toJson(dto, writer);
            }
            Files.move(TMP_FILE, CONFIG_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Existing Getters ---
    public int getFieldWidth() { return fieldWidth; }
    public int getFieldHeight() { return fieldHeight; }
    public int getInitialLevel() { return initialLevel; }
    public String getPlayerOneType() { return playerOneType; }
    public String getPlayerTwoType() { return playerTwoType; }
    public boolean isMusicOn() { return musicOn; }
    public boolean isSoundOn() { return soundOn; }
    public boolean isExtendMode() { return extendMode; }

    // --- Adapter API (Option A) - preferred by SceneManager ---
    /** Columns (alias of fieldWidth). */
    public int getCols() { return getFieldWidth(); }

    /** Rows (alias of fieldHeight). */
    public int getRows() { return getFieldHeight(); }

    // --- Existing Setters (save on change) ---
    public void setFieldWidth(int v) { fieldWidth = v; saveToFile(); }
    public void setFieldHeight(int v) { fieldHeight = v; saveToFile(); }
    public void setInitialLevel(int v) { initialLevel = v; saveToFile(); }
    public void setPlayerOneType(String v) { playerOneType = v; saveToFile(); }
    public void setPlayerTwoType(String v) { playerTwoType = v; saveToFile(); }
    public void setMusicOn(boolean v) { musicOn = v; saveToFile(); }
    public void setSoundOn(boolean v) { soundOn = v; saveToFile(); }
    public void setExtendMode(boolean v) { extendMode = v; saveToFile(); }

    // --- Adapter setters (optional but convenient for ConfigurationScreen) ---
    public void setCols(int cols) { setFieldWidth(cols); }
    public void setRows(int rows) { setFieldHeight(rows); }

    /** DTO for JSON */
    private static class ConfigDTO {
        int fieldWidth;
        int fieldHeight;
        int initialLevel;
        String playerOneType;
        String playerTwoType;
        boolean musicOn;
        boolean soundOn;
        boolean extendMode;
    }
}
