package ui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import logic.ScoreManager;
import logic.Score.ScoreConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreDisplayTest {

    private ScoreManager scoreManager;
    private ScoreDisplay scoreDisplay;
    private Stage stage;

    public static void waitForFxEvents() {
        try {
            final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            Platform.runLater(latch::countDown);
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @BeforeAll
    static void initToolkit() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // already started
        }
    }

    @BeforeEach
    void setUp() {
        scoreManager = new ScoreManager();

        // Create Stage and ScoreDisplay on JavaFX thread
        Platform.runLater(() -> {
            stage = new Stage();
            ScoreConfig config = new ScoreConfig(10, 20, 1, 0, 0);
            scoreDisplay = new ScoreDisplay(scoreManager, 0, stage, config);

            Scene scene = new Scene(scoreDisplay);
            stage.setScene(scene);
            stage.show();
        });

        waitForFxEvents(); // ensures the above code finishes before tests run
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
        // Arrange: give the player a score and clear lines
        scoreManager.addScore(0, 500);
        for (int i = 0; i < 25; i++) {
            scoreManager.addClearedLines(0, 1); // fixed
        }

        // Act
        Platform.runLater(() -> scoreDisplay.updateFromScoreManager());
        waitForFxEvents();

        // Assert
        assertEquals(500 + (25 * 100), scoreDisplay.scoreProperty().get(),
                "Score should include base points from lines");
        assertEquals(25, scoreDisplay.linesClearedProperty().get());
        assertEquals(1 + 25 / 10, scoreDisplay.levelProperty().get());
    }


    @Test
    void testReset() {
        scoreDisplay.scoreProperty().set(1234);
        scoreDisplay.linesClearedProperty().set(40);
        scoreDisplay.levelProperty().set(6);

        Platform.runLater(() -> scoreDisplay.reset());
        waitForFxEvents();

        assertEquals(0, scoreDisplay.scoreProperty().get());
        assertEquals(0, scoreDisplay.linesClearedProperty().get());
        assertEquals(1, scoreDisplay.levelProperty().get());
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
        // No score yet, so not a top score
        Platform.runLater(() -> assertDoesNotThrow(() -> scoreDisplay.checkAndShowHighScoreDialog()));
        waitForFxEvents();
    }

    @Test
    void testAttachedToScene() {
        assertNotNull(scoreDisplay.getChildren(), "ScoreDisplay should have UI children");
        assertFalse(scoreDisplay.getChildren().isEmpty(), "ScoreDisplay should contain UI elements");
    }
}