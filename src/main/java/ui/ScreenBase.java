package ui;

import javafx.scene.layout.Pane;

/**
 * Abstract base class for screens.
 */
public abstract class ScreenBase {
    /** Returns the root node for this screen */
    public abstract Pane getRoot();
}
