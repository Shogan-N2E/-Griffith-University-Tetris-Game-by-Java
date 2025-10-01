package ui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.layout.Pane;
import javafx.scene.Node;
import logic.ScoreManager;
import logic.Score;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreScreenTest {

    private ScoreManager scoreManager;
    private HighScoreScreen highScoreScreen;

    private boolean containsNodeWithStyle(Pane parent, String styleClass) {
        for (Node node : parent.getChildrenUnmodifiable()) { // use getChildrenUnmodifiable()
            if (node.getStyleClass().contains(styleClass)) {
                return true;
            }
            if (node instanceof Pane) {
                if (containsNodeWithStyle((Pane) node, styleClass)) {
                    return true;
                }
            }
        }
        return false;
    }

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
        // Start JavaFX runtime (only once)
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Toolkit already started
        }
    }

    @BeforeEach
    void setUp() {
        scoreManager = new ScoreManager();
        highScoreScreen = new HighScoreScreen(scoreManager, () -> {});
    }

    @Test
    void testRootNotNull() {
        Pane root = highScoreScreen.getRoot();
        assertNotNull(root, "Root pane should not be null");
    }

    @Test
    void testClearHighScores() {
        // Submit one score
        scoreManager.submitHighScore(
                0,
                "Player1",
                new Score.ScoreConfig(10, 20, 1, 0, 0) // sample config
        );

        assertFalse(scoreManager.getHighScores().isEmpty(),
                "High scores should contain at least one entry before clear");

        scoreManager.clearHighScores();

        assertTrue(scoreManager.getHighScores().isEmpty(),
                "High scores should be empty after clear");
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
        scoreManager.addScore(0, 150);

        Platform.runLater(() -> {
            scoreManager.submitHighScore(
                    0,
                    "Tester",
                    new Score.ScoreConfig(10, 20, 1, 0, 0) // sample config
            );

            // Attach HighScoreScreen to a Scene and Stage
            Stage stage = new Stage();
            Scene scene = new Scene(highScoreScreen.getRoot());
            stage.setScene(scene);
            stage.show();

            // Update UI
            highScoreScreen.loadScores();
            highScoreScreen.refreshScores();
        });

        waitForFxEvents(); // wait until UI nodes are added

        // Lookup labels
        boolean found = highScoreScreen.getRoot().lookupAll(".high-score-label").stream()
                .filter(node -> node instanceof Label)
                .map(node -> ((Label) node).getText())
                .anyMatch(text -> text.equals("Tester") || text.equals("150"));

        assertTrue(found, "High score row should be displayed in the UI after submitting a score");
    }
}

