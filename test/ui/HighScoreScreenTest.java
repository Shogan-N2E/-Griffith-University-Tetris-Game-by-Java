package ui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import logic.Score;
import logic.ScoreManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreScreenTest {

    private ScoreManager scoreManager;
    private HighScoreScreen highScoreScreen;

    private static final Score.ScoreConfig dummyConfig = new Score.ScoreConfig(
            10, 20, 1, 0, 0 // fieldWidth, fieldHeight, initLevel, playerType, extra
    );

    /** Helper to wait for JavaFX events to finish */
    public static void waitForFxEvents() {
        try {
            final CountDownLatch latch = new CountDownLatch(1);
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
            // Toolkit already started
        }
    }

    @BeforeEach
    void setUp() {
        scoreManager = new ScoreManager(1); // single-player

        Platform.runLater(() -> highScoreScreen = new HighScoreScreen(scoreManager, () -> {}));
        waitForFxEvents();
    }

    private boolean containsNodeWithStyle(Pane parent, String styleClass) {
        for (var node : parent.getChildren()) {
            if (node.getStyleClass().contains(styleClass)) return true;
            if (node instanceof Pane && containsNodeWithStyle((Pane) node, styleClass)) return true;
        }
        return false;
    }

    @Test
    void testRootNotNull() {
        Pane root = highScoreScreen.getRoot();
        assertNotNull(root, "Root pane should not be null");
    }

    @Test
    void testClearHighScores() {
        scoreManager.submitHighScore(0, "Player1", dummyConfig);
        assertFalse(scoreManager.getHighScores().isEmpty(), "High scores should contain at least one entry before clear");

        Platform.runLater(() -> highScoreScreen.getRoot()); // ensure FX thread
        scoreManager.clearHighScores();
        waitForFxEvents();

        assertTrue(scoreManager.getHighScores().isEmpty(), "High scores should be empty after clear");
    }

    @Test
    void testUIContainsTitle() {
        Pane root = highScoreScreen.getRoot();
        assertTrue(containsNodeWithStyle(root, "title-text"),
                "Root should contain a title label with style 'title-text'");
    }

    @Test
    void testBackButtonExists() {
        Pane root = highScoreScreen.getRoot();
        assertTrue(containsNodeWithStyle(root, "back-button"),
                "Root should contain a Back button with style 'back-button'");
    }

    @Test
    void testTopScoresDisplay() throws InterruptedException {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            Scene scene = new Scene(highScoreScreen.getRoot());
            stage.setScene(scene);
            stage.show();

            // Submit score on FX thread
            scoreManager.addScore(0, 150);
            scoreManager.submitHighScore(0, "Tester", dummyConfig);

            // Refresh the UI
            highScoreScreen.loadScores();
            highScoreScreen.refreshScores();
        });

        // Wait for all JavaFX events to finish
        waitForFxEvents();

        boolean found = highScoreScreen.getRoot().lookupAll(".high-score-label").stream()
                .filter(n -> n instanceof Label)
                .map(n -> ((Label) n).getText())
                .anyMatch(text -> text.equals("Tester") || text.equals("150"));

        assertTrue(found, "High score row should be displayed in the UI after submitting a score");
    }
}
