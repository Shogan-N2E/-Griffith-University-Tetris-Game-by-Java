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

   AI and External type:
      - AI control the game play.
   Human type:
    - The following keyboard controls are used to interact with the game during active gameplay:
   1. Single player or player 1 in 2-player mode:

    - Left Arrow (←) — Move the falling tetromino one block to the left
    - Right Arrow (→) — Move the falling tetromino one block to the right
    - Down Arrow (↓) — Soft drop: move the tetromino downward faster without instantly locking it
    - Up Arrow (↑) — Rotate the tetromino clockwise

   2. player 2 in 2-player mode:

    - A — Move the falling tetromino one block to the left
    - D — Move the falling tetromino one block to the right
    - SPACE — Soft drop: move the tetromino downward faster without instantly locking it
    - W — Rotate the tetromino clockwise
    
   3. Global keys:
      P key — Pause or resume the game; 
      M key — Toggle background music on/off; 
      S key — Toggle sound effect on/off.
   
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

- **Nil**  
  

## Team Members and Key Contributions

    - Yuehui Chen: Project coordinator, project setup, integration lead, version control, merging branches, scene & score management

    - Zhongyue Qiu: UI design, main screen, configuration screens, styling

    - Hogeun Shin: Gameplay UI, pause overlay, score display, networking

    - Alexander Costello: Game logic, Tetromino implementation, high score screen

    - Yibo Zhang: Persistance, documentation

Thank you for trying out our Tetris game! Enjoy playing.
