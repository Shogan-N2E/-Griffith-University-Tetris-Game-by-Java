package ui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ControlPanelTest {

    private ControlPanel controlPanel;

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
        controlPanel = new ControlPanel("Tester");
    }

    @Test
    void testRootNotNull() {
        assertNotNull(controlPanel, "ControlPanel should not be null");
    }

    @Test
    void testSetScore() {
        Platform.runLater(() -> controlPanel.setScore(500));
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".score-text").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Score: 500")));
    }

    @Test
    void testSetLevel() {
        Platform.runLater(() -> controlPanel.setLevel(3));
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".player-info-text").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Current Level: 3")));
    }

    @Test
    void testSetInitialLevel() {
        Platform.runLater(() -> controlPanel.setInitialLevel(2));
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".player-info-text").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Initial Level: 2")));
    }

    @Test
    void testSetSpeed() {
        Platform.runLater(() -> controlPanel.setSpeed(750));
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".player-info-text").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Speed: 750 ms/drop")));
    }

    @Test
    void testSetPlayerType() {
        Platform.runLater(() -> controlPanel.setPlayerType("AI"));
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".player-info-text").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Player Type: AI")));
    }

    @Test
    void testSetLineCleared() {
        Platform.runLater(() -> controlPanel.setLineCleared(20));
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".player-info-text").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Line Cleared: 20")));
    }

    @Test
    void testShowAndClearMessage() {
        Platform.runLater(() -> controlPanel.showMessage("Paused"));
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".paused-message").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Paused")));

        Platform.runLater(controlPanel::clearMessage);
        waitForFxEvents();
        assertTrue(controlPanel.lookupAll(".paused-message").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().isEmpty()));
    }

    @Test
    void testSetNextBlock() {
        Rectangle[] rects = {
                new Rectangle(10, 10),
                new Rectangle(10, 10),
                new Rectangle(10, 10),
                new Rectangle(10, 10)
        };
        int[][] positions = {
                {0, 0}, {1, 0}, {0, 1}, {1, 1}
        };

        Platform.runLater(() -> controlPanel.setNextBlock(rects, positions));
        waitForFxEvents();

        // Should contain >0 children inside nextBlockGroup
        assertFalse(controlPanel.lookupAll(".next-block-text").isEmpty(),
                "Next block text should be present");
        assertTrue(controlPanel.lookupAll(".next-block-text").stream()
                .anyMatch(n -> n instanceof Text && ((Text) n).getText().equals("Next Tetromino:")));
    }
}
