package ui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import logic.Score;
import logic.ScoreManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreDisplayTest {

    private ScoreManager scoreManager;
    private ScoreDisplay scoreDisplay;
    private Stage stage;
    private Score.ScoreConfig dummyConfig;

    // Waits for all JavaFX events to complete
    public static void waitForFxEvents() {
        try {
            var latch = new java.util.concurrent.CountDownLatch(1);
            Platform.runLater(latch::countDown);
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeAll
    static void initToolkit() {
        try {
            Platform.startup(() -> {}); // initialize JavaFX toolkit
        } catch (IllegalStateException ignored) {
            // already initialized
        }
    }

    @BeforeEach
    void setUp() {
        // 1 player for testing
        scoreManager = new ScoreManager(1);

        // Dummy config for testing (fill with real constructor values)
        dummyConfig = new Score.ScoreConfig(10, 20, 1, 0, 5);

        // Create ScoreDisplay on JavaFX thread
        Platform.runLater(() -> {
            stage = new Stage();
            scoreDisplay = new ScoreDisplay(scoreManager, 0, stage, dummyConfig);

            Scene scene = new Scene(scoreDisplay);
            stage.setScene(scene);
            // stage.show(); // optional for unit testing
        });

        waitForFxEvents(); // ensure UI is ready
    }

    @Test
    void testInitialValues() {
        assertEquals(0, scoreDisplay.scoreProperty().get());
        assertEquals(1, scoreDisplay.levelProperty().get());
        assertEquals(1, scoreDisplay.initialLevelProperty().get());
        assertEquals(0, scoreDisplay.linesClearedProperty().get());
        assertEquals("Human", scoreDisplay.playerTypeProperty().get());
    }

    @Test
    void testUpdateFromScoreManager() {
        // Arrange: add points and lines
        scoreManager.addScore(0, 500);
        for (int i = 0; i < 25; i++) {
            scoreManager.addClearedLines(0, 1); // 100 points each
        }

        // Act
        Platform.runLater(scoreDisplay::updateFromScoreManager);
        waitForFxEvents();

        // Assert
        int expectedScore = 500 + 25 * 100; // addScore + cleared lines
        int expectedLevel = dummyConfig.getInitLevel() + scoreManager.getTotalLinesCleared(0) / 10;

        assertEquals(expectedScore, scoreDisplay.scoreProperty().get(),
                "Score should include base points from lines");
        assertEquals(25, scoreDisplay.linesClearedProperty().get());
        assertEquals(expectedLevel, scoreDisplay.levelProperty().get());
    }

    @Test
    void testReset() {
        scoreDisplay.scoreProperty().set(1234);
        scoreDisplay.linesClearedProperty().set(40);
        scoreDisplay.levelProperty().set(6);

        Platform.runLater(scoreDisplay::reset);
        waitForFxEvents();

        assertEquals(0, scoreDisplay.scoreProperty().get());
        assertEquals(0, scoreDisplay.linesClearedProperty().get());
        assertEquals(dummyConfig.getInitLevel(), scoreDisplay.levelProperty().get());
    }

    @Test
    void testPlayerTypeChangeUpdatesText() {
        Platform.runLater(() -> scoreDisplay.playerTypeProperty().set("AI"));
        waitForFxEvents();

        boolean found = scoreDisplay.lookupAll(".player-type-text").stream()
                .anyMatch(n -> n instanceof Text &&
                        ((Text) n).getText().equals("Player Type: AI"));

        assertTrue(found, "PlayerType text should update when property changes");
    }

    @Test
    void testCheckAndShowHighScoreDialog_NoTopScore() {
        // No score yet, so should not throw
        Platform.runLater(() -> assertDoesNotThrow(() -> scoreDisplay.checkAndShowHighScoreDialog()));
        waitForFxEvents();
    }

    @Test
    void testAttachedToScene() {
        assertNotNull(scoreDisplay.getChildren(), "ScoreDisplay should have UI children");
        assertFalse(scoreDisplay.getChildren().isEmpty(), "ScoreDisplay should contain UI elements");
    }
}
