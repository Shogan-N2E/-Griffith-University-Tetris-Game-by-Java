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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class GameBoard {
    private static final int COLS = 10;
    private static final int ROWS = 20;

    private static final double MAX_CANVAS_WIDTH = 216;
    private static final double MAX_CANVAS_HEIGHT = 500;
    private VBox root;
    private Canvas gameCanvas;
    private boolean[][] board = new boolean[ROWS][COLS];
    private PauseOverlay pauseOverlay;

    public GameBoard() {
        StackPane layer = new StackPane();

        // Background image
        Image backgroundImage = new Image(getClass().getResource("/assets/images/PlayBackground.jpeg").toExternalForm());
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setPreserveRatio(false);
        backgroundView.setEffect(new GaussianBlur(15));
        layer.getChildren().add(backgroundView);

        Label playLabel = new Label("PLAY");
        playLabel.getStyleClass().add("playLabel");
        playLabel.setFont(Font.font("Arial", FontWeight.BOLD, 45));
        playLabel.setTextFill(Color.GREEN);

        Label authorLabel = new Label("Author: PG1");
        authorLabel.getStyleClass().add("authorLabel");
        authorLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        authorLabel.setTextFill(Color.WHITE);

        Label scoreLabel = new Label("Score: 0");
        scoreLabel.getStyleClass().add("scoreLabel");
        scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        scoreLabel.setTextFill(Color.WHITE);
        scoreLabel.setAlignment(Pos.CENTER_RIGHT);
        scoreLabel.setMaxWidth(Double.MAX_VALUE);

        // Initial canvas size - start with max allowed
        gameCanvas = new Canvas(MAX_CANVAS_WIDTH, MAX_CANVAS_HEIGHT);

        drawGrid();
        drawBlocks();

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("backButton");
        backBtn.setOnAction(e -> SceneManager.showMainScreen());

        pauseOverlay = new PauseOverlay(
                () -> SceneManager.showMainScreen(),
                () -> {
                    pauseOverlay.setVisible(false);
                    System.out.println("Game resumed");
                    // TODO: add resume logic
                }
        );
        pauseOverlay.setVisible(false);

        VBox headerBox = new VBox(5, playLabel, scoreLabel);
        headerBox.setAlignment(Pos.CENTER);

        VBox gameBox = new VBox(0, scoreLabel, gameCanvas);
        gameBox.setAlignment(Pos.CENTER);

        VBox content = new VBox(50, headerBox, gameBox, backBtn, authorLabel);
        content.setStyle("-fx-alignment: center; -fx-padding: 20;");

        layer.getChildren().addAll(content, pauseOverlay);

        // Listen to layer size changes (parent container)
        layer.widthProperty().addListener((obs, oldW, newW) -> resizeCanvas(layer));
        layer.heightProperty().addListener((obs, oldH, newH) -> resizeCanvas(layer));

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
        double availableWidth = layer.getWidth();
        double availableHeight = layer.getHeight();

        if (availableWidth <= 0 || availableHeight <= 0) {
            return; // Not ready yet
        }

        // Calculate max canvas size with 1:2 aspect ratio fitting into available size
        double canvasWidth = availableWidth;
        double canvasHeight = availableWidth * 2;

        if (canvasHeight > availableHeight) {
            canvasHeight = availableHeight;
            canvasWidth = canvasHeight / 2;
        }

        // Clamp to max sizes so it doesn't get too big
        canvasWidth = Math.min(canvasWidth, MAX_CANVAS_WIDTH);
        canvasHeight = Math.min(canvasHeight, MAX_CANVAS_HEIGHT);

        // Update canvas size only if changed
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

        gc.setFill(Color.rgb(255, 192, 203)); // Pink background
        gc.fillRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());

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
}
