# Tetris Game

## Project Overview

This project is a classic Tetris game implemented in Java using JavaFX.  
It features multiple screens including splash, configuration, gameplay, pause overlay, and high scores.  
The game demonstrates object-oriented design, scene management, and user input handling.

## Features

- Splash screen on launch
- Main menu with start and configuration options
- Configurable game settings
- Real-time gameplay with Tetromino shapes and rotations
- Pause and resume functionality via overlay
- Score and level tracking
- High score display
- Keyboard controls (left, right, down, rotate)

## How to Build and Run

### Prerequisites

- Java 21 or later (LTS recommended)
- JavaFX 21 compatible with Java 21
- Maven 4.0.0 or later
- IntelliJ IDEA (or your preferred Java IDE)

### Steps

1. Clone this repository:

   git clone https://github.com/cherry4049/PG1.git

2. Open the project in IntelliJ IDEA.

3. Build the project using Maven:
   mvn clean install
4. Run the application via the Main class (src/Main.java).

## How to Play

- Use arrow keys for moving the Tetromino blocks:

  - Left / Right: Move block horizontally
  - Down: Speed up block falling
  - Up or Space: Rotate the block

- Complete full horizontal rows to score points and increase levels.

- Use the Pause button to pause and resume gameplay.

- The game ends when blocks stack to the top of the grid.

## Architecture Overview

- The app entry point is Main.java, which initializes the SceneManager.

- SceneManager handles switching between UI screens such as splash, start, game, configuration, and high score screens.

- Game logic is implemented in logic/Game.java and logic/Tetromino.java.

- UI components and screens are in the ui/ package, including overlays and control panels.

- Keyboard input is handled by input/InputHandler.java.

- The project uses JavaFX for the UI and Maven for build management.

## Contributing

This project is a team effort by five members with assigned roles for coding, documentation, and testing.

If you wish to contribute:

    Fork the repo and create feature branches.
    Follow Git best practices for commits and pull requests.
    Coordinate with the team lead for merges and reviews.

### Known Issues

- **Back Button Pause Behavior:**  
  Currently, pressing the Back button during gameplay will display the exit overlay but does **not** actually pause the tetromino drop. The "Game paused" message in the control panel is not shown to avoid misleading the user.  
  This is a known limitation and may be revisited in a future update to implement full pause functionality when using the Back button.
  
- **Workaround for testers:**  
  If you want to pause the game temporarily, use the **"P" key** during gameplay. This will correctly pause the tetromino and display the pause overlay.

## Team

    - Person A: Project coordination, scene management, score management

    - Person B: UI design, start and configuration screens, styling

    - Person C: Gameplay UI, pause overlay, score display

    - Person D: Game logic, Tetromino implementation, high score screen

    - Person E: Input handling, demo video, documentation

Thank you for trying out our Tetris game! Enjoy playing.
