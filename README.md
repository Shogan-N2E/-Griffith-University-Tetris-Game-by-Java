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

## How to Build and Run the project with JavaFX 21 in IntelliJ

### Prerequisites

- Java 21 or later (LTS recommended)
- JavaFX 21 compatible with Java 21
- Maven 4.0.0 or later
- IntelliJ IDEA (or your preferred Java IDE)

### Steps

1. Clone this repository:
   git clone https://github.com/cherry4049/PG1.git
2. Open the project in IntelliJ IDEA.
3. Add JavaFX libraries to the module path
4. Build the project using Maven:
   mvn clean install
5. Run the application via the Main class (src/main/java).

## How to Play

    The following keyboard controls are used to interact with the game during active gameplay:

    - Left Arrow (←) — Move the falling tetromino one block to the left
    - Right Arrow (→) — Move the falling tetromino one block to the right
    - Down Arrow (↓) — Soft drop: move the tetromino downward faster without instantly locking it
    - Up Arrow (↑) — Rotate the tetromino clockwise
    - Z key — Rotate the tetromino counter-clockwise (if supported)
    - Spacebar — Hard drop: instantly drop the tetromino to the bottom and lock it
    - P key — Pause or resume the game
    - ESC key — Open the in-game pause menu or return to main menu
    - M key — Toggle background music on/off
    - + / - key — Increase or decrease game volume
    - F11 key — Toggle fullscreen mode
    - Enter key — Confirm selection in menu screens

    The game ends when blocks stack to the top of the grid.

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

## Team Members and Key Contributions

    - Yuehui Chen: Project coordinator, project setup, integration lead, version control, merging branches, scene & score management

    - Zhongyue Qiu: UI design, main screen, configuration screens, styling

    - Hogeun Shin: Gameplay UI, pause overlay, score display

    - Alexander Costello: Game logic, Tetromino implementation, high score screen

    - Yibo Zhang: Input handling, demo video, documentation

Thank you for trying out our Tetris game! Enjoy playing.
