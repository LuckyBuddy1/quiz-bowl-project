# Quiz Bowl Java Client & Server

A desktop Quiz Bowl application built using Java Swing. It features both a solo practice mode and a 2-player local network multiplayer mode via TCP sockets, integrating directly with the [QBReader API](https://www.qbreader.org/) for live tossup questions and answer validation.

---

## Architecture & Components

* **`HomeScreen.java`**: Main application entry point. Lets users select a difficulty level (`1`–`7`) and launch either Solo or Multiplayer mode.
* **`QuizBowlServer.java`**: Multi-threaded TCP server listening on port `12345`. Coordinates two connected clients (Team A and Team B), manages buzzer lockouts, streams question text word-by-word, and coordinates game flow.
* **`Game.java`**: Multiplayer client GUI. Connects to the server, displays live question streams, handles local buzzer inputs (`Spacebar` or button), and updates team scores.
* **`PracticeGame.java`**: Standalone single-player GUI. Manages local timers, question pacing, and session progression across a 20-question category distribution.
* **`QBReaderTossup.java`**: Handles HTTP GET requests to fetch random powermarked tossups by category, subcategory, and difficulty from the QBReader API.
* **`CheckAnswer.java`**: Wraps the QBReader answer-checking endpoint to evaluate user submissions (returning Correct, Prompt, or Wrong).
* **`Scoring.java`**: Tracks game stats including total score, powers (`+15`), tens (`+10`), and negs (`-5`).
* **`Category.java`**: Simple data model holding category and subcategory strings.

---

## Gameplay Mechanics

* **Question Streaming:** Tossups stream word-by-word at a 210ms interval to simulate a live moderator.
* **Scoring Rules (P/T/N):**
  * **Power (`+15`):** Correct answer buzzed at or before the `(*)` powermark.
  * **Ten (`+10`):** Correct answer buzzed after the powermark.
  * **Neg (`-5`):** Incorrect answer buzzed while the question is still being read.
* **Timers:** 10-second window to input an answer after buzzing; 3-second delay before a question goes dead if un-buzzed after reading finishes.

---

## Getting Started

### Prerequisites
* Java Development Kit (JDK) 8 or higher
* Internet connection for QBReader API communication

### Compilation
Compile all source files from the project root directory:
```bash
javac *.java
```

### Running Solo Practice
1. Launch the home screen:
   ```bash
   java HomeScreen
   ```
2. Select your desired difficulty and click **Solo**.
3. Press **Spacebar** or click **BUZZ** to interrupt the question, type your answer, and press **Enter**.

### Running Multiplayer Mode
Multiplayer requires running a server instance followed by two client instances.

1. **Start the server:**
   ```bash
   java QuizBowlServer
   ```
2. **Start Player 1 and Player 2:**
   Open two separate terminal windows and launch the client app:
   ```bash
   java HomeScreen
   ```
   Select a difficulty and click **Multiplayer** in both windows. Once both players are connected, the game will automatically initialize and begin streaming the first tossup.
````[cite: 1, 2, 3, 4, 5, 6, 7, 8]