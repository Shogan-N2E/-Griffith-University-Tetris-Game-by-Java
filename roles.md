**Roles of each file/class in src/:**

✅ Summary of File Roles
Main.java -- Launches the JavaFX application and sets the main scene.
GameManager.java -- Manage game flow and timing
GameLogic.java -- Handle Tetris rules and board logic
Controls.java -- User input and control handling
UI.java -- Display game state (console or GUI)

🎮 Interfaces & Required Files:

1.  Main (Game Launcher / Application Entry)
    File: Main.java

    Role:Entry point (initialize and start the game).

    Code sample:

        import javafx.application.Application;
        import javafx.stage.Stage;

        public class Main extends Application {
            @Override
            public void start(Stage primaryStage) {
                GameManager gameManager = new GameManager();
                gameManager.start(primaryStage);
            }

            public static void main(String[] args) {
                launch(args);
            }
        }

2.  GameManager (Game State & Scene Management)

    File: GameManager.java

    Role: Oversees the game flow - starting, pausing, restarting.

    Purpose: Switch between screens, set up the game, manage game state (start, pause, game over, etc.).

    Typical responsibilities:
    Creating the main game scene
    Switching between menus and game
    Communicating with UI and GameLogic

    What to include:
    Instantiate GameLogic, Controls, and UI.
    Manage game loop and tick timing.

            public class GameManager {
                private GameLogic logic;
                private UI ui;
                private Controls controls;

                public GameManager() {
                    logic = new GameLogic();
                    ui = new UI();
                    controls = new Controls(logic);
                }

                public void start() {
                    // Loop with game updates
                    while (!logic.isGameOver()) {
                        logic.update();   // Move pieces down, check rows, etc.
                        ui.render(logic); // Draw game state
                        controls.listen(); // Listen for input
                        try {
                            Thread.sleep(500); // Slow down for visibility
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    ui.showGameOver();
                }
            }

3.  UI (User Interface Layer)

    File: UI.java

    Role: Displays the game board and status.
    Render game graphics with Swing or JavaFX (drawing grid, blocks, score, messages)

    Purpose: Build the layout using JavaFX controls (Canvas, Pane, VBox, etc.)

    Responsibilities:
    Draw game grid
    Render Tetrominoes
    Display score and status
    Tools: JavaFX Canvas for drawing

    What to include:
    Print board in console or render in GUI.

        public class UI {
            public void render(GameLogic logic) {
                int[][] board = logic.getBoard();
                for (int i = 0; i < board.length; i++) {
                    for (int j = 0; j < board[i].length; j++) {
                        System.out.print(board[i][j] == 0 ? "." : "#");
                    }
                    System.out.println();
                }
            }

            public void showGameOver() {
                System.out.println("Game Over!");
            }
        }

4.  GameLogic (Core Tetris Rules)

    File: GameLogic.java

    Role: Handles the core Tetris rules.

    Purpose: Tetris rules: piece generation, movement, collision, rotation, line clearing, scoring.

    Called by: GameManager or Controls on each game tick.

    What to include:
    The game board (2D array).
    Current piece and logic for falling, line clears, game over.

        public class GameLogic {
            private int[][] board;

            public GameLogic() {
                board = new int[20][10]; // standard Tetris grid
            }

            public void update() {
                // Move piece down, check collision, fix piece, clear lines
            }

            public boolean isGameOver() {
                // Check if pieces reach the top
                return false;
            }

            public int[][] getBoard() {
                return board;
            }
        }

5.  Controls (Player Input Handling)
    File: Controls.java

    Role: Handles user input (e.g. move left, rotate, drop).Listen to keyboard events (using KeyListener or similar) and invoke game logic methods

    Purpose: Keyboard input mapping (left/right/down, rotate, drop).

    ses: JavaFX Scene.setOnKeyPressed() or setOnKeyReleased().

    What to include:
    Key listeners (if using Swing/JavaFX) or simplified input for console.
    Methods that send commands to GameLogic.

            public class Controls {
                private GameLogic logic;

                public Controls(GameLogic logic) {
                    this.logic = logic;
                }

                public void listen() {
                    // Handle input from user
                }
            }
