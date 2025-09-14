package config;

public class GameConfig {

    private static GameConfig instance;

    private int fieldWidth = 10;
    private int fieldHeight = 20;
    private int initialLevel = 0;
    private String playerOneType = "Human";
    private String playerTwoType = "Human";
    private boolean musicOn = true;
    private boolean soundOn = true;
    private boolean extendMode = false;

    private GameConfig() {
        // private constructor
    }

    public static GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    /** --- Getters --- */
    public int getFieldWidth() { return fieldWidth; }
    public int getFieldHeight() { return fieldHeight; }
    public int getInitialLevel() { return initialLevel; }
    public String getPlayerOneType() { return playerOneType; }
    public String getPlayerTwoType() { return playerTwoType; }
    public boolean isMusicOn() { return musicOn; }
    public boolean isSoundOn() { return soundOn; }
    public boolean isExtendMode() { return extendMode; }

    /** --- Setters --- */
    public void setFieldWidth(int fieldWidth) { this.fieldWidth = fieldWidth; }
    public void setFieldHeight(int fieldHeight) { this.fieldHeight = fieldHeight; }
    public void setInitialLevel(int level) { this.initialLevel = level; }
    public void setPlayerOneType(String type) { this.playerOneType = type; }
    public void setPlayerTwoType(String type) { this.playerTwoType = type; }
    public void setMusicOn(boolean musicOn) { this.musicOn = musicOn; }
    public void setSoundOn(boolean soundOn) { this.soundOn = soundOn; }
    public void setExtendMode(boolean extendMode) { this.extendMode = extendMode; }
}
