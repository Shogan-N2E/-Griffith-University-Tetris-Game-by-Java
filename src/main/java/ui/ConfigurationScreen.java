package ui;

import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.function.Consumer;
import audio.AudioManager;

public class ConfigurationScreen {
    private final VBox root;

    // Example settings state (can be linked to actual game settings)
    private int fieldWidth = 10;  // default is 10 within 5-15
    private int fieldHeight = 20; // default is 20 within 15-30
    private int gameLevel = 1;    // default is 1 within 1-5
    private boolean musicOn = true;
    private boolean soundOn = true;
    private boolean aiPlay = false;
    private boolean extendMode = false;

    private final AudioManager audio = AudioManager.getInstance();

    public ConfigurationScreen(Runnable onBack) {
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
                1, 5, gameLevel,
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

        // AI Play checkbox
        HBox aiPlayBox = createCheckboxRow("AI Play (On|Off):", aiPlay, val -> aiPlay = val);

        // Extend Mode checkbox
        HBox extendBox = createCheckboxRow("Extend Mode (On|Off):", extendMode, val -> extendMode = val);

        // Back button
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> {
            // TODO: save settings if needed before going back
            onBack.run();
        });

        // Content box (all config items except Back)
        VBox contentBox = new VBox(10,
                title,
                fieldWidthBox,
                fieldHeightBox,
                gameLevelBox,
                musicBox,
                soundBox,
                aiPlayBox,
                extendBox
        );
        contentBox.setAlignment(Pos.TOP_CENTER);

        // Root layout: content + back button
        root = new VBox(20, contentBox, backBtn);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(20, 30, 20, 30));
        root.getStyleClass().add("config-screen");

        // Add spacing below content to push Back button down a bit
        VBox.setMargin(contentBox, new Insets(0, 0, 40, 0));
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
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public VBox getRoot() {
        return root;
    }
}
