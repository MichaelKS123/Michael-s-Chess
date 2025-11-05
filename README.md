# Michael's Chess ♔

**A Professional Java Chess Game with AI**

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/technologies/javase-downloads.html)
[![JavaFX](https://img.shields.io/badge/JavaFX-17+-blue.svg)](https://openjfx.io/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

*By Michael Semera*

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Installation](#installation)
- [How to Play](#how-to-play)
- [AI Difficulty Levels](#ai-difficulty-levels)
- [Architecture](#architecture)
- [Game Rules](#game-rules)
- [Technical Implementation](#technical-implementation)
- [Project Structure](#project-structure)
- [Future Enhancements](#future-enhancements)
- [Contributing](#contributing)
- [License](#license)
- [Contact](#contact)

---

## 🎯 Overview

**Michael's Chess** is a complete chess game implementation in Java featuring a sophisticated AI opponent, beautiful JavaFX interface, and comprehensive chess rules including special moves like castling, en passant, and pawn promotion. Built with clean architecture and professional code practices, this project demonstrates advanced programming concepts including game AI, minimax algorithms, and object-oriented design.

### Why This Project Stands Out

- **Complete Chess Rules**: All standard chess rules including special moves
- **Five AI Levels**: From beginner to expert using minimax with alpha-beta pruning
- **Beautiful UI**: Modern JavaFX interface with intuitive controls
- **Advanced Features**: Undo/redo, save/load, timers, move history
- **Clean Code**: Well-documented, maintainable, UK English spelling
- **Professional**: Portfolio-ready with comprehensive documentation

---

## ✨ Features

### Core Chess Engine

**Complete Rule Implementation**
- All piece movements (King, Queen, Rook, Bishop, Knight, Pawn)
- Check and checkmate detection
- Stalemate and draw conditions
- Insufficient material recognition
- Move validation

**Special Moves**
- ♜ **Castling**: Kingside and queenside
- 🎯 **En Passant**: Special pawn capture
- 👑 **Pawn Promotion**: Choose Queen, Rook, Bishop, or Knight
- 📝 **Move History**: Complete game record

### AI System

**Five Difficulty Levels**
1. **Beginner**: Makes occasional random moves
2. **Easy**: Looks 2 moves ahead, sometimes suboptimal
3. **Intermediate**: Balanced 3-move lookahead
4. **Advanced**: Strong 4-move analysis
5. **Expert**: Deep 5-move search with positional understanding

**AI Features**
- Minimax algorithm with alpha-beta pruning
- Position evaluation with piece-square tables
- Mobility and king safety assessment
- Pawn structure analysis
- Move ordering for optimal pruning

### User Interface

**Game Board**
- 8×8 visual chess board
- Highlighted selected pieces
- Legal move indicators
- Check highlighting
- Smooth piece movements

**Information Panels**
- Game clock (timed matches)
- Move history viewer
- Position evaluation
- AI thinking indicator
- Status messages

**Game Modes**
- Standard: Classic untimed chess
- Timed: Configurable time controls
- Blitz: Fast-paced games

### Game Management

**Save/Load System**
- Save games to disk
- Load previous games
- FEN-like board serialization
- Move history preservation

**Move Control**
- ↶ Undo moves
- ↷ Redo moves
- Move validation
- Algebraic notation support

**Additional Features**
- New game option
- Game rules reference
- About dialog
- Graceful exit handling

---

## 🚀 Installation

### Prerequisites

**Required:**
- Java Development Kit (JDK) 17 or higher
- JavaFX SDK 17 or higher
- Maven 3.6+ (recommended)

**Verify Installation:**
```bash
java -version    # Should show Java 17+
javac -version   # Should show Java 17+
```

### Option 1: Maven Build

**pom.xml:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.michaelsemera</groupId>
    <artifactId>michaels-chess</artifactId>
    <version>1.0.0</version>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <javafx.version>17.0.2</javafx.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>${javafx.version}</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>com.michaelsemera.chess.MichaelsChess</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

**Build and Run:**
```bash
mvn clean install
mvn javafx:run
```

### Option 2: Manual Compilation

```bash
# Compile
javac --module-path $PATH_TO_FX --add-modules javafx.controls \
      -d bin src/com/michaelsemera/chess/*.java

# Run
java --module-path $PATH_TO_FX --add-modules javafx.controls \
     -cp bin com.michaelsemera.chess.MichaelsChess
```

### Option 3: IDE Setup

**IntelliJ IDEA:**
1. File → Open → Select project directory
2. Add JavaFX library to project dependencies
3. Run → Edit Configurations
4. Add VM options: `--module-path $PATH_TO_FX --add-modules javafx.controls`
5. Run `MichaelsChess.main()`

**Eclipse:**
1. File → Import → Existing Projects
2. Add JavaFX to build path
3. Run As → Java Application

---

## 🎮 How to Play

### Starting a Game

1. **Launch Application**
   - Run the compiled JAR or from IDE
   - Game setup dialog appears

2. **Configure Game**
   - Select game mode (Standard/Timed/Blitz)
   - Choose your colour (White/Black)
   - Set AI difficulty (Beginner to Expert)
   - Set time control (if timed)

3. **Play**
   - Click to select your piece
   - Legal moves highlight in yellow-green
   - Click destination to move
   - Wait for AI response

### Making Moves

**Standard Move:**
1. Click piece to select (highlights in green)
2. Legal moves show as semi-transparent circles
3. Click destination square
4. Move executes if legal

**Special Moves:**
- **Castling**: Click king, then move 2 squares toward rook
- **En Passant**: Move pawn diagonally to capture
- **Promotion**: Select piece when pawn reaches end rank

### Game Controls

**Menu Options:**
- **Game → New Game**: Start fresh game
- **Game → Save Game**: Save current position
- **Game → Load Game**: Load saved game
- **Game → Exit**: Quit application

**Moves Menu:**
- **Undo**: Take back last move (Ctrl+Z concept)
- **Redo**: Replay undone move

**Help Menu:**
- **Chess Rules**: View complete rules
- **About**: Application information

### Understanding the Interface

**Board Colors:**
- 🟡 Selected piece: Green highlight
- 🟢 Legal moves: Yellow-green indicators
- 🔴 King in check: Red highlight
- ⬜ Light squares: Beige
- ⬛ Dark squares: Brown

**Information Display:**
- ⏱ **Timers**: White and Black remaining time
- 📊 **Evaluation**: Position assessment (+/-)
- 📝 **Move History**: Complete game record
- 💭 **Status**: Current game state

---

## 🎓 AI Difficulty Levels

### 1. Beginner (Depth 1)
**Characteristics:**
- Looks only 1 move ahead
- 30% chance of random moves
- Makes obvious blunders
- Good for new players

**Strategy:**
- Minimal position evaluation
- Captures pieces when available
- Basic material awareness

### 2. Easy (Depth 2)
**Characteristics:**
- Looks 2 moves ahead
- 20% chance of suboptimal moves
- Occasionally misses tactics
- Suitable for learning

**Strategy:**
- Simple material counting
- Basic position understanding
- Sometimes hangs pieces

### 3. Intermediate (Depth 3)
**Characteristics:**
- Balanced 3-move lookahead
- Consistent play
- Finds tactical combinations
- Challenging for beginners

**Strategy:**
- Material and position balance
- Recognizes simple tactics
- Develops pieces logically

### 4. Advanced (Depth 4)
**Characteristics:**
- Strong 4-move analysis
- Positional understanding
- Finds most tactics
- Difficult for average players

**Strategy:**
- Advanced position evaluation
- King safety consideration
- Pawn structure awareness
- Strategic planning

### 5. Expert (Depth 5)
**Characteristics:**
- Deep 5-move search
- Strong positional play
- Finds complex combinations
- Very challenging

**Strategy:**
- Comprehensive evaluation
- Long-term planning
- Piece coordination
- Endgame technique

**Algorithm:** Minimax with Alpha-Beta Pruning
- Reduces search space by ~95%
- Evaluates winning/losing positions
- Uses piece-square tables
- Considers mobility and safety

---

## 🏗️ Architecture

### Design Pattern: MVC (Model-View-Controller)

```
┌─────────────────────────────────────────┐
│         MichaelsChess (View)            │
│   - JavaFX UI Components                │
│   - User Input Handling                 │
│   - Display Updates                     │
└──────────────┬──────────────────────────┘
               │
               ↓
┌─────────────────────────────────────────┐
│      GameController (Controller)        │
│   - Game Flow Management                │
│   - AI Turn Detection                   │
│   - Move Validation                     │
└──────────────┬──────────────────────────┘
               │
               ↓
┌─────────────────────────────────────────┐
│        ChessBoard (Model)               │
│   - Board State                         │
│   - Move Execution                      │
│   - Rule Enforcement                    │
└──────────────┬──────────────────────────┘
               │
               ↓
┌─────────────────────────────────────────┐
│        ChessEngine (AI)                 │
│   - Move Generation                     │
│   - Position Evaluation                 │
│   - Minimax Algorithm                   │
└─────────────────────────────────────────┘
```

### Class Hierarchy

**Piece Classes (Abstract Base)**
```
Piece (abstract)
├── King
├── Queen
├── Rook
├── Bishop
├── Knight
└── Pawn
```

**Core Classes**
- **ChessBoard**: Board representation and game state
- **ChessEngine**: AI and move generation
- **GameController**: Game flow orchestration
- **GameTimer**: Time control management
- **GameSaver**: Save/load functionality

**Utility Classes**
- **Position**: Board coordinate representation
- **Move**: Move data and notation
- **NotationConverter**: Algebraic notation parsing

**Enumerations**
- **PieceColour**: WHITE, BLACK
- **PieceType**: KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN
- **GameMode**: STANDARD, TIMED, BLITZ
- **Difficulty**: BEGINNER, EASY, INTERMEDIATE, ADVANCED, EXPERT

---

## ♟ Game Rules

### Piece Movements

**♔ King**
- Moves one square in any direction
- Cannot move into check
- Special: Castling with rook

**♕ Queen**
- Moves any number of squares
- Horizontally, vertically, or diagonally
- Cannot jump over pieces

**♖ Rook**
- Moves any number of squares
- Horizontally or vertically only
- Used in castling

**♗ Bishop**
- Moves any number of squares diagonally
- Always stays on same colour
- Cannot jump over pieces

**♘ Knight**
- Moves in L-shape (2+1 squares)
- Only piece that can jump
- Attacks 8 squares maximum

**♙ Pawn**
- Moves forward one square
- Two squares on first move
- Captures diagonally
- Special: En passant, Promotion

### Special Rules

**Castling**
- King and rook must not have moved
- No pieces between them
- King not in check
- King doesn't pass through check
- King moves 2 squares, rook jumps over

**En Passant**
- Opponent pawn moves two squares
- Lands beside your pawn
- Capture as if it moved one square
- Must be done immediately

**Pawn Promotion**
- Pawn reaches opposite end
- Promoted to Queen, Rook, Bishop, or Knight
- Usually choose Queen (most powerful)

### Game End Conditions

**Checkmate**
- King is in check
- No legal move to escape
- Attacker wins

**Stalemate**
- Player has no legal moves
- King is NOT in check
- Game is drawn

**Insufficient Material**
- King vs King
- King + Bishop/Knight vs King
- Cannot force checkmate
- Game is drawn

**Time Forfeit**
- Player runs out of time
- Opponent wins (timed games)

---

## 💻 Technical Implementation

### Chess Board Representation

**8×8 Array Structure**
```java
Piece[][] board = new Piece[8][8];
// board[rank][file]
// rank: 0 (8th rank) to 7 (1st rank)
// file: 0 (a-file) to 7 (h-file)
```

### Move Generation

**Legal Move Algorithm:**
1. Get all pseudo-legal moves (piece movement rules)
2. For each move:
   - Simulate move on board
   - Check if king is in check
   - If not in check, move is legal
3. Return list of legal moves

### AI Algorithm: Minimax with Alpha-Beta Pruning

**Pseudocode:**
```
function minimax(position, depth, alpha, beta, maximizing):
    if depth == 0 or game_over:
        return evaluate(position)
    
    if maximizing:
        maxEval = -infinity
        for each move in legal_moves:
            eval = minimax(make_move(position, move), 
                          depth-1, alpha, beta, false)
            maxEval = max(maxEval, eval)
            alpha = max(alpha, eval)
            if beta <= alpha:
                break  # Beta cutoff
        return maxEval
    else:
        minEval = +infinity
        for each move in legal_moves:
            eval = minimax(make_move(position, move), 
                          depth-1, alpha, beta, true)
            minEval = min(minEval, eval)
            beta = min(beta, eval)
            if beta <= alpha:
                break  # Alpha cutoff
        return minEval
```

**Complexity:**
- Without pruning: O(b^d) where b=35 (avg branches), d=depth
- With alpha-beta: O(b^(d/2)) - Reduces by ~95%

### Position Evaluation

**Evaluation Components:**
1. **Material Count**: Sum of piece values
2. **Piece Position**: Bonus for central control
3. **Mobility**: Number of legal moves
4. **King Safety**: Penalty for exposed king
5. **Pawn Structure**: Penalties for doubled/isolated pawns

**Piece Values:**
- Pawn: 100
- Knight: 320
- Bishop: 330
- Rook: 500
- Queen: 900
- King: 20,000 (cannot lose)

**Piece-Square Tables:**
- Positional bonuses for each square
- Encourages center control
- Promotes piece development

### Save/Load System

**FEN-Like Notation:**
```
rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR
```
- Ranks separated by `/`
- Numbers represent empty squares
- Uppercase = White, Lowercase = Black
- Additional data: turn, castling rights, en passant

---

## 📁 Project Structure

```
michaels-chess/
│
├── src/
│   └── com/
│       └── michaelsemera/
│           └── chess/
│               ├── MichaelsChess.java       # Main application
│               ├── ChessBoard.java          # Board logic
│               ├── ChessEngine.java         # AI engine
│               ├── GameController.java      # Game flow
│               ├── GameTimer.java           # Timer logic
│               ├── GameSaver.java           # Save/load
│               ├── NotationConverter.java   # Notation parsing
│               │
│               ├── Piece.java               # Abstract base
│               ├── King.java                # King piece
│               ├── Queen.java               # Queen piece
│               ├── Rook.java                # Rook piece
│               ├── Bishop.java              # Bishop piece
│               ├── Knight.java              # Knight piece
│               ├── Pawn.java                # Pawn piece
│               │
│               ├── Position.java            # Board position
│               ├── Move.java                # Move representation
│               │
│               ├── PieceColour.java         # Colour enum (UK spelling)
│               ├── PieceType.java           # Type enum
│               ├── GameMode.java            # Mode enum
│               └── Difficulty.java          # Difficulty enum
│
├── pom.xml                                  # Maven configuration
├── README.md                                # This file
├── LICENSE                                  # MIT License
└── .gitignore                               # Git ignore rules
```

---

## 🔮 Future Enhancements

### Phase 1: Gameplay Improvements
- [ ] Opening book for AI
- [ ] Endgame tablebase
- [ ] Hint system for players
- [ ] Analysis mode
- [ ] Take back moves in analysis

### Phase 2: UI/UX Enhancements
- [ ] Piece themes (different piece sets)
- [ ] Board themes (colour schemes)
- [ ] Sound effects
- [ ] Animations for moves
- [ ] 3D board view option

### Phase 3: Online Features
- [ ] Network multiplayer
- [ ] Online matchmaking
- [ ] Chess server integration
- [ ] Tournament mode
- [ ] Rating system (ELO)

### Phase 4: Advanced Features
- [ ] Chess puzzles
- [ ] Training mode
- [ ] Game database
- [ ] PGN import/export
- [ ] Engine analysis comparison
- [ ] Opening trainer

### Phase 5: Mobile/Web
- [ ] Android version
- [ ] iOS version
- [ ] Web version (GWT/TeaVM)
- [ ] Cross-platform sync

---

## 🤝 Contributing

Contributions welcome! Here's how:

### Reporting Issues
- Check existing issues first
- Provide detailed description
- Include steps to reproduce
- Attach screenshots if relevant

### Feature Requests
- Describe the feature clearly
- Explain use case
- Consider implementation complexity

### Pull Requests
1. Fork repository
2. Create feature branch
3. Make changes
4. Test thoroughly
5. Commit with clear messages
6. Push and create PR

### Code Standards
- Follow Java naming conventions
- Use UK English spelling (colour, not color)
- Add Javadoc comments
- Write clean, readable code
- Keep methods under 50 lines

---

## 📄 License

MIT License

Copyright (c) 2024 Michael Semera

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

---

## 📧 Contact

**Michael Semera**

- 💼 LinkedIn: [Michael Semera](https://www.linkedin.com/in/michael-semera-586737295/)
- 🐙 GitHub: [@MichaelKS123](https://github.com/MichaelKS123)
- 📧 Email: michaelsemera15@gmail.com

---

## 🙏 Acknowledgments

- Chess programming community
- JavaFX documentation and community
- Minimax algorithm research papers
- Chess rules and standards organizations

---

## 📚 References

- [Chess Programming Wiki](https://www.chessprogramming.org/)
- [JavaFX Documentation](https://openjfx.io/)
- [Minimax Algorithm](https://en.wikipedia.org/wiki/Minimax)
- [Alpha-Beta Pruning](https://en.wikipedia.org/wiki/Alpha%E2%80%93beta_pruning)

---

**Last Updated**: November 2024  
**Version**: 1.0.0  
**Status**: Production Ready

---

*Built with ♟ for chess enthusiasts everywhere*