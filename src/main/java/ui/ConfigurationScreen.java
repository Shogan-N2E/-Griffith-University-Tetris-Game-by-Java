package ui;

import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.function.Consumer;
import audio.AudioManager;
import config.GameConfig;

public class ConfigurationScreen {
    private final VBox root;

    // Example settings state (can be linked to actual game settings)
    private int fieldWidth = 10;  // default is 10 within 5-15
    private int fieldHeight = 20; // default is 20 within 15-30
    private int gameLevel = 1;    // default is 1 within 1-5
    private boolean musicOn = true;
    private boolean soundOn = true;
    private boolean extendMode = false;
    private String playerOneType = "Human";
    private String playerTwoType = "Human";

// References to UI components we need to control
    private ComboBox<String> playerOneComboBox;
    private ComboBox<String> playerTwoComboBox;
    private ToggleButton extendModeToggle;

    private final AudioManager audio = AudioManager.getInstance();
    private final SceneManager sceneManager;  // <-- instance-based SceneManager

    public ConfigurationScreen(SceneManager sceneManager) {
        this.sceneManager = sceneManager;  // store reference to SceneManager

        // Load initial values from GameConfig
        GameConfig config = GameConfig.getInstance();
        fieldWidth = config.getFieldWidth();
        fieldHeight = config.getFieldHeight();
        gameLevel = config.getInitialLevel();
        musicOn = config.isMusicOn();
        soundOn = config.isSoundOn();
        extendMode = config.isExtendMode();
        playerOneType = config.getPlayerOneType();
        playerTwoType = config.getPlayerTwoType();

        // Title
        Text title = new Text("Configuration");
        title.getStyleClass().add("title-text");

        // Field Width slider with value label on top
        VBox fieldWidthBox = createSliderRow(
                "Field Width (No. of cells):",
                5, 15, fieldWidth,
                val -> fieldWidth = val.intValue()
        );

        // Field Height slider with value label on top
        VBox fieldHeightBox = createSliderRow(
                "Field Height (No. of cells):",
                15, 30, fieldHeight,
                val -> fieldHeight = val.intValue()
        );

        // Game Level slider with value label on top
        VBox gameLevelBox = createSliderRow(
                "Game Level:",
                1, 10, gameLevel,
                val -> gameLevel = val.intValue()
        );

        // Music checkbox
        HBox musicBox = createCheckboxRow("Music (On|Off):", musicOn, val -> {
            musicOn = val;
            AudioManager.getInstance().setMusic(val);  // immediately play/stop background music
        });

        // Sound Effect checkbox
        HBox soundBox = createCheckboxRow("Sound Effect (On|Off):", soundOn, val -> {
            soundOn = val;
            AudioManager.getInstance().setSound(val);  // enable/disable SFX immediately
        });

        // Extend Mode checkbox
        HBox extendBox = createToggleButtonRow("Extend Mode (On|Off):", extendMode, val ->
        {
            extendMode = val;
            updatePlayerTypeControls();
        });

        // Player One Type dropdown
        HBox playerOneBox = createDropdownRow(
                "Player One Type:",
                new String[]{"Human", "AI", "External"},
                playerOneType,
                val -> playerOneType = val
        );

        // Player Two Type dropdown
        HBox playerTwoBox = createDropdownRow(
                "Player Two Type:",
                new String[]{"Human", "AI", "External"},
                playerTwoType,
                val -> playerTwoType = val
        );

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");

        backBtn.setOnAction(e -> {
            // Save settings to GameConfig
            GameConfig cfg = GameConfig.getInstance();
            // Persist the current user settings
            cfg.setFieldWidth(fieldWidth);
            cfg.setFieldHeight(fieldHeight);
            cfg.setInitialLevel(gameLevel);
            cfg.setMusicOn(musicOn);
            cfg.setSoundOn(soundOn);
            cfg.setExtendMode(extendMode);
            cfg.setPlayerOneType(playerOneType);
            if (extendMode) {
                cfg.setPlayerTwoType(playerTwoType);
            }

            // --- Update ControlPanel fields immediately for player 0 ---
            GameBoard player0Board = sceneManager.getGameBoard(0); // new method to retrieve board
            if (player0Board != null) {
                player0Board.getControlPanel().setInitialLevel(cfg.getInitialLevel());
                player0Board.getControlPanel().setPlayerType(cfg.getPlayerOneType());
            }

            // --- Optionally, update Player 1 ControlPanel if extend mode ---
            if (extendMode) {
                GameBoard player1Board = sceneManager.getGameBoard(1);
                if (player1Board != null) {
                    player1Board.getControlPanel().setPlayerType(cfg.getPlayerTwoType());
                }
            }

            // Switch back to MainScreen using instance method
            sceneManager.showMainScreen();
        });

        // Content box (all config items except Back)
        VBox contentBox = new VBox(10,
                title,
                fieldWidthBox,
                fieldHeightBox,
                gameLevelBox,
                musicBox,
                soundBox,
                extendBox,
                playerOneBox,
                playerTwoBox

        );
        contentBox.setAlignment(Pos.TOP_CENTER);

        // Root layout: content + back button
        root = new VBox(20, contentBox, backBtn);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(20, 30, 20, 30));
        root.getStyleClass().add("config-screen");

        // Add spacing below content to push Back button down a bit
        VBox.setMargin(contentBox, new Insets(0, 0, 40, 0));

        // Initialize the UI state based on extend mode
        updatePlayerTypeControls();
    }

    private void updatePlayerTypeControls() {
        if (playerOneComboBox != null && playerTwoComboBox != null && extendModeToggle != null) {
            if (extendMode) {
                // Enable both player type controls when extend mode is on
                playerOneComboBox.setDisable(false);
                playerTwoComboBox.setDisable(false);
                extendModeToggle.setText("On");
            } else {
                // Disable player two type control when extend mode is off
                playerOneComboBox.setDisable(false);
                playerTwoComboBox.setDisable(true);
                extendModeToggle.setText("Off");
            }
        }
    }

    private VBox createSliderRow(String labelText, int min, int max, int initial, Consumer<Number> onChange) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        Slider slider = new Slider(min, max, initial);
        slider.setShowTickLabels(false);
        slider.setShowTickMarks(false);
        slider.setPrefWidth(300);

        Label minLabel = new Label(String.valueOf(min));
        Label maxLabel = new Label(String.valueOf(max));
        minLabel.setStyle("-fx-font-size: 16px;");
        maxLabel.setStyle("-fx-font-size: 16px;");

        Label valueLabel = new Label(String.valueOf(initial));
        valueLabel.getStyleClass().add("slider-value-label");
        valueLabel.setAlignment(Pos.CENTER);

        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int intValue = newVal.intValue();
            valueLabel.setText(String.valueOf(intValue));
            onChange.accept(intValue);
        });

        VBox valueBox = new VBox(valueLabel);
        valueBox.setAlignment(Pos.CENTER);

        HBox sliderBox = new HBox(8, minLabel, slider, maxLabel);
        sliderBox.setAlignment(Pos.CENTER);

        VBox vbox = new VBox(6, label, valueBox, sliderBox);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(10, 0, 25, 0));  // Bigger gap after each slider group

        return vbox;
    }

    private HBox createCheckboxRow(String labelText, boolean initial, Consumer<Boolean> onChange) {
        Label label = new Label(labelText);
        label.getStyleClass().add("config-label");

        CheckBox checkBox = new CheckBox();
        checkBox.setSelected(initial);
        checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> onChange.accept(newVal));

        Text statusLabel = new Text(initial ? "On" : "Off");
        statusLabel.getStyleClass().add("config-label");

        checkBox.selectedProperty().addListener((obs, oldVal, newVal) ->
                statusLabel.setText(newVal ? "On" : "Off")
        );

        HBox row = new HBox(10, label, checkBox, statusLabel);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private HBox createToggleButtonRow(String labelText, boolean initial, Consumer<Boolean> onChange) {
        Label label = new Label(labelText);
        label.getStyleClass().add("config-label");

        extendModeToggle = new ToggleButton(initial ? "On" : "Off");
        extendModeToggle.setSelected(initial);
        extendModeToggle.getStyleClass().add("toggle-button");

        // Style the toggle button to look like a switch
        extendModeToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            extendModeToggle.setText(newVal ? "On" : "Off");
            onChange.accept(newVal);
        });

        HBox row = new HBox(10, label, extendModeToggle);
        row.setAlignment(Pos.CENTER);
        return row;
}

        private HBox createDropdownRow(String labelText, String[] options, String initial, Consumer<String> onChange) {
        Label label = new Label(labelText);
        label.getStyleClass().add("config-label");

        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(options);
        comboBox.setValue(initial);
        comboBox.setOnAction(e -> onChange.accept(comboBox.getValue()));

        // Store references to the combo boxes for later control
            if (labelText.equals("Player One Type:")) {
                playerOneComboBox = comboBox;
            } else if (labelText.equals("Player Two Type:")) {
                playerTwoComboBox = comboBox;
            }

        HBox row = new HBox(10, label, comboBox);
        row.setAlignment(Pos.CENTER);
        return row;
    }


    public VBox getRoot() {
        return root;
    }
}
