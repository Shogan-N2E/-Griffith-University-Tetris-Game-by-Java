**Workflow \& Role Assignments**

**Phase 1: Planning \& Requirements (Week 1)**

Person A：

- Project planning \& coordination
- GitHub repo setup and management
- Oversee Git merges and code reviews

Person B

- Functional Requirements document
- Collaborate on UI/UX considerations

Person C

- Non-Functional Requirements document
- Assist with Functional Requirements review

Person D

- Use Case Diagram
- Activity Diagram
- Support other team members in understanding system flow

Person E

- Prepare initial demo script
- Assist with documentation and setup

**Phase 2: Implementation (Week 2–3)**

**File Module - Person - Description**

- Main.java - Person A - App launcher and scene control
- logic/ScoreManager.java - Person A - Score and level management
- ui/StartScreen.java - Person B - Welcome/start screen UI
- ui/ControlPanel.java - Person B - Start, Pause, Reset buttons
- ui/GameBoard.java - Person C - Grid and block rendering
- ui/ScoreDisplay.java - Person C - Display score and level
- logic/Game.java - Person D - Main game logic and collision
- logic/Tetromino.java - Person D - Tetromino shapes and rotation
- input/InputHandler.java - Person E - Keyboard input handling
- Demo video recording - Person E - Record and narrate demo

**Phase 3: Integration, Testing \& Demonstration (Week 3–4)**

- All team members test features and fix bugs.
- Person A manages final merges and integration.
- Person E records the demo video.
- Everyone participates in peer review and final polish.

**🔑 Summary**
**Person Roles \& Focus**

A Project Manager, Git lead, Main.java, ScoreManager.java
B Functional requirements, StartScreen.java, ControlPanel.java
C Non-functional requirements, GameBoard.java, ScoreDisplay.java
D Use Case \& Activity diagrams, Game.java, Tetromino.java
E Demo script, InputHandler.java, demo video recording

** src file structure:**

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
