package audio;

import javafx.scene.media.AudioClip;
import java.net.URL;

/**
 * Singleton AudioManager for all game sounds and background music.
 * Low coupling: Game/UI only calls methods, doesn't manage AudioClip directly.
 */
public class AudioManager {

    private static AudioManager instance;

    // Short sound effects
    private AudioClip moveSound;
    private AudioClip lineClearSound;
    private AudioClip gameOverSound;
    private AudioClip levelCompleteSound;
    private AudioClip piecePlacedSound;
    private AudioClip rotateSound;

    // Background music as AudioClip
    private AudioClip backgroundMusic;
    private boolean musicOn = true;
    private boolean soundOn = true;

    private AudioManager() {
        // Load SFX
        moveSound = loadClip("/assets/sound/move.wav");
        lineClearSound = loadClip("/assets/sound/line_clear.wav");
        gameOverSound = loadClip("/assets/sound/game_over.wav");
        levelCompleteSound = loadClip("/assets/sound/level_completed.wav");
        piecePlacedSound = loadClip("/assets/sound/piece_placed.wav");
        rotateSound = loadClip("/assets/sound/move.wav"); // reusing move.wav for rotate

        // Load background music
        backgroundMusic = loadClip("/assets/sound/background.wav");
        if (backgroundMusic != null) {
            backgroundMusic.setCycleCount(AudioClip.INDEFINITE);
        }
    }

    public static AudioManager getInstance() {
        if (instance == null) instance = new AudioManager();
        return instance;
    }

    /** --- Load AudioClip --- */
    private AudioClip loadClip(String path) {
        try {
            URL url = getClass().getResource(path);
            if (url != null) return new AudioClip(url.toString());
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    /** --- Play SFX --- */
    public void playMove() { playClip(moveSound); }
    public void playRotate() { playClip(rotateSound); }
    public void playLineClear() { playClip(lineClearSound); }
    public void playGameOver() { playClip(gameOverSound); }
    public void playLevelComplete() { playClip(levelCompleteSound); }
    public void playPiecePlaced() { playClip(piecePlacedSound); }

    private void playClip(AudioClip clip) {
        if (soundOn && clip != null) clip.play();
    }

    /** --- Background music control --- */
    public void startMusic() {
        musicOn = true;
        if (backgroundMusic != null) backgroundMusic.play();
    }

    public void stopMusic() {
        musicOn = false;
        if (backgroundMusic != null) backgroundMusic.stop();
    }

    public void toggleMusic() {
        if (musicOn) stopMusic();
        else startMusic();
    }

    public void toggleSound() { setSound(!soundOn); }

    public void setMusic(boolean on) {
        if (on) startMusic();
        else stopMusic();
    }

    public void setSound(boolean on) { soundOn = on; }

    /** --- Status getters --- */
    public boolean isMusicOn() { return musicOn; }
    public boolean isSoundOn() { return soundOn; }
}
