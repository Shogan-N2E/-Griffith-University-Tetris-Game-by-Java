** Structure:**

src/
├── Main.java ← Launches the JavaFX app
├── ui/
│ ├── StartScreen.java ← Welcome/start screen
│ ├── GameBoard.java ← Displays the grid and falling blocks
│ ├── ScoreDisplay.java ← Shows score & level
│ └── ControlPanel.java ← Buttons: Start, Pause, Reset
├── logic/
│ ├── Game.java ← Main game logic: loop, collision, etc.
│ ├── Tetromino.java ← Tetromino shape definitions, rotation
│ └── ScoreManager.java ← Score/level calculation
└── input/
└── InputHandler.java ← Keyboard input (left/right/down/rotate)
