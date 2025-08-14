package ui;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class GameBoard {
    private static final int COLS = 10;
    private static final int ROWS = 20;

    private static final double MAX_CANVAS_WIDTH = 400;
    private static final double MAX_CANVAS_HEIGHT = 600;
    private VBox root;
    private Canvas gameCanvas;
    private boolean[][] board = new boolean[ROWS][COLS];
    private PauseOverlay pauseOverlay;
    private ControlPanel controlPanel;

    public GameBoard() {
        StackPane layer = new StackPane();

        // Background image
        Image backgroundImage = new Image(getClass().getResource("/assets/images/PlayBackground.jpeg").toExternalForm());
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setPreserveRatio(false);
        backgroundView.setEffect(new GaussianBlur(15));
        backgroundView.getStyleClass().add("background-image");

        // Bind background to fill window
        backgroundView.fitWidthProperty().bind(layer.widthProperty());
        backgroundView.fitHeightProperty().bind(layer.heightProperty());

        layer.getChildren().add(backgroundView);

        // Labels
        Text playText = new Text("PLAY");
        playText.getStyleClass().add("play-label");
        playText.setFill(Color.web("#4CAF50"));  // green fill
        playText.setStroke(Color.WHITE);         // white outline
        playText.setStrokeWidth(2);

        Label authorLabel = new Label("Author: PG1");
        authorLabel.getStyleClass().add("author-label");

        // Canvas
        gameCanvas = new Canvas(MAX_CANVAS_WIDTH, MAX_CANVAS_HEIGHT);

        // Wrap Canvas to apply background color via CSS
        StackPane canvasWrapper = new StackPane(gameCanvas);
        canvasWrapper.getStyleClass().add("game-canvas-wrapper");

        gameCanvas.getStyleClass().add("game-canvas");

        drawGrid();
        drawBlocks();

        // Control Panel (right side)
        controlPanel = new ControlPanel();

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> SceneManager.showMainScreen());

        // Pause overlay
        pauseOverlay = new PauseOverlay(
                () -> SceneManager.showMainScreen(),
                () -> pauseOverlay.setVisible(false)
        );
        pauseOverlay.setVisible(false);

        // Layout game + control panel side by side
        HBox gameContent = new HBox(20, canvasWrapper, controlPanel);
        gameContent.setAlignment(Pos.CENTER);

        VBox content = new VBox(10, playText, gameContent, backBtn, authorLabel);
        content.getStyleClass().add("gameboard-root");

        layer.getChildren().addAll(content, pauseOverlay);

        // Listen to layer size changes
        layer.widthProperty().addListener((obs, oldW, newW) -> resizeCanvas(layer));
        layer.heightProperty().addListener((obs, oldH, newH) -> resizeCanvas(layer));

        // Key events
        layer.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case P -> pauseOverlay.setVisible(!pauseOverlay.isVisible());
            }
        });
        layer.setFocusTraversable(true);

        root = new VBox(layer);

        // Sample blocks
        board[19][4] = true;
        board[18][4] = true;
        board[18][5] = true;

        redraw();
    }

    private void resizeCanvas(Pane layer) {
        double availableWidth = layer.getWidth() / 2; // leave half for control panel
        double availableHeight = layer.getHeight() - 100; // leave some padding for labels/buttons

        if (availableWidth <= 0 || availableHeight <= 0) return;

        double canvasWidth = Math.min(availableWidth, MAX_CANVAS_WIDTH);
        double canvasHeight = Math.min(canvasWidth * 2, Math.min(availableHeight, MAX_CANVAS_HEIGHT));

        if (gameCanvas.getWidth() != canvasWidth || gameCanvas.getHeight() != canvasHeight) {
            gameCanvas.setWidth(canvasWidth);
            gameCanvas.setHeight(canvasHeight);
            redraw();
        }
    }

    public Pane getRoot() {
        return root;
    }

    private void drawGrid() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());

        // Canvas background handled via wrapper CSS
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(1);

        double cellWidth = gameCanvas.getWidth() / COLS;
        double cellHeight = gameCanvas.getHeight() / ROWS;

        for (int i = 0; i <= ROWS; i++) {
            gc.strokeLine(0, i * cellHeight, gameCanvas.getWidth(), i * cellHeight);
        }
        for (int j = 0; j <= COLS; j++) {
            gc.strokeLine(j * cellWidth, 0, j * cellWidth, gameCanvas.getHeight());
        }
    }

    private void drawBlocks() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.setFill(Color.BLUE);

        double cellWidth = gameCanvas.getWidth() / COLS;
        double cellHeight = gameCanvas.getHeight() / ROWS;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (board[row][col]) {
                    gc.fillRect(col * cellWidth + 1, row * cellHeight + 1, cellWidth - 2, cellHeight - 2);
                }
            }
        }
    }

    public void redraw() {
        drawGrid();
        drawBlocks();
    }

    public ControlPanel getControlPanel() {
        return controlPanel;
    }
}
