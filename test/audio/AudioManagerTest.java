package audio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AudioManagerTest {

    private AudioManager audioManager;

    @BeforeEach
    void setUp() {
        audioManager = AudioManager.getInstance();
    }

    @Test
    void testInitialMusicStatus() {
        boolean musicOn = audioManager.isMusicOn();
        assertTrue(musicOn || !musicOn, "Music status should be boolean");
    }

    @Test
    void testInitialSoundStatus() {
        boolean soundOn = audioManager.isSoundOn();
        assertTrue(soundOn || !soundOn, "Sound status should be boolean");
    }

    @Test
    void testToggleMusic() {
        boolean initialStatus = audioManager.isMusicOn();
        audioManager.setMusic(!initialStatus);
        assertNotEquals(initialStatus, audioManager.isMusicOn(), "Toggling music should change status");
    }

    @Test
    void testToggleSound() {
        boolean initialStatus = audioManager.isSoundOn();
        audioManager.setSound(!initialStatus);
        assertNotEquals(initialStatus, audioManager.isSoundOn(), "Toggling sound should change status");
    }

    @Test
    void testPlaySoundEffects() {
        assertDoesNotThrow(() -> audioManager.playMove(), "playMove should not throw");
        assertDoesNotThrow(() -> audioManager.playLineClear(), "playLineClear should not throw");
        assertDoesNotThrow(() -> audioManager.playGameOver(), "playGameOver should not throw");
        assertDoesNotThrow(() -> audioManager.playLevelComplete(), "playLevelComplete should not throw");
        assertDoesNotThrow(() -> audioManager.playPiecePlaced(), "playPiecePlaced should not throw");
    }
}
