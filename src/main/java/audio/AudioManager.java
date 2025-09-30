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

        // Load background music
        backgroundMusic = loadClip("/assets/sound/background.wav");
        if (backgroundMusic != null) {
            backgroundMusic.setCycleCount(AudioClip.INDEFINITE);
            if (musicOn) backgroundMusic.play();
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
    public void playRotate() { playClip(moveSound); }
    public void playLineClear() { playClip(lineClearSound); }
    public void playGameOver() { playClip(gameOverSound); }
    public void playLevelComplete() { playClip(levelCompleteSound); }
    public void playPiecePlaced() { playClip(piecePlacedSound); }

    private void playClip(AudioClip clip) {
        if (soundOn && clip != null) clip.play();
    }

    /** --- Background music control --- */
    public void toggleMusic() { setMusic(!musicOn); }
    public void toggleSound() { setSound(!soundOn); }

    public void setMusic(boolean on) {
        musicOn = on;
        if (backgroundMusic == null) return;

        if (musicOn) {
            backgroundMusic.play();   // start/resume music
        } else {
            backgroundMusic.stop();   // pause music
        }
    }

    public void setSound(boolean on) { soundOn = on; }

    /** --- Status getters --- */
    public boolean isMusicOn() { return musicOn; }
    public boolean isSoundOn() { return soundOn; }
}
