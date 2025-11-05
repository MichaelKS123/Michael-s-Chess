package com.michaelsemera.chess;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Michael's Chess - Professional Chess Game
 * 
 * @author Michael Semera
 * @version 1.0
 * 
 * A complete chess implementation with:
 * - Full chess rules and move validation
 * - Five AI difficulty levels
 * - Timer functionality
 * - Undo/Redo moves
 * - Save/Load games
 * - Move history
 * - Position evaluation
 */
public class MichaelsChess extends Application {
    
    private ChessBoard board;
    private ChessEngine engine;
    private GameMode gameMode;
    private Difficulty aiDifficulty;
    
    // UI Components
    private GridPane boardGrid;
    private Label statusLabel;
    private Label whiteTimerLabel;
    private Label blackTimerLabel;
    private ListView<String> moveHistoryList;
    private Label evaluationLabel;
    private ProgressBar thinkingProgress;
    
    // Game state
    private Position selectedPosition;
    private List<Position> legalMoves;
    private GameTimer whiteTimer;
    private GameTimer blackTimer;
    private boolean isPlayerWhite = true;
    
    // Constants
    private static final int SQUARE_SIZE = 70;
    private static final Color LIGHT_SQUARE = Color.rgb(240, 217, 181);
    private static final Color DARK_SQUARE = Color.rgb(181, 136, 99);
    private static final Color SELECTED_COLOUR = Color.rgb(130, 151, 105);
    private static final Color LEGAL_MOVE_COLOUR = Color.rgb(186, 202, 68, 0.6);
    private static final Color CHECK_COLOUR = Color.rgb(231, 76, 60, 0.7);
    
    @Override
    public void start(Stage primaryStage) {
        this.board = new ChessBoard();
        this.engine = new ChessEngine();
        this.legalMoves = new ArrayList<>();
        
        // Show game setup dialog
        showGameSetupDialog();
        
        // Create main layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2c3e50;");
        
        // Top bar
        HBox topBar = createTopBar();
        root.setTop(topBar);
        
        // Center - Chess board
        VBox centerBox = new VBox(10);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(20));
        
        boardGrid = createChessBoard();
        centerBox.getChildren().add(boardGrid);
        
        root.setCenter(centerBox);
        
        // Right panel
        VBox rightPanel = createRightPanel();
        root.setRight(rightPanel);
        
        // Bottom status
        HBox bottomBar = createBottomBar();
        root.setBottom(bottomBar);
        
        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setTitle("Michael's Chess");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            e.consume();
            handleExit();
        });
        primaryStage.show();
        
        // Start timers if applicable
        if (gameMode == GameMode.TIMED) {
            whiteTimer.start();
        }
        
        updateBoard();
        updateStatus();
    }
    
    /**
     * Show game setup dialog
     */
    private void showGameSetupDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Game Setup");
        dialog.setHeaderText("Configure Your Chess Game");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        // Game mode selection
        Label modeLabel = new Label("Game Mode:");
        ComboBox<GameMode> modeCombo = new ComboBox<>();
        modeCombo.getItems().addAll(GameMode.values());
        modeCombo.setValue(GameMode.STANDARD);
        
        // Player colour selection
        Label colourLabel = new Label("Play as:");
        ComboBox<String> colourCombo = new ComboBox<>();
        colourCombo.getItems().addAll("White", "Black");
        colourCombo.setValue("White");
        
        // Difficulty selection
        Label difficultyLabel = new Label("AI Difficulty:");
        ComboBox<Difficulty> difficultyCombo = new ComboBox<>();
        difficultyCombo.getItems().addAll(Difficulty.values());
        difficultyCombo.setValue(Difficulty.INTERMEDIATE);
        
        // Time control (if timed)
        Label timeLabel = new Label("Time (minutes):");
        Spinner<Integer> timeSpinner = new Spinner<>(1, 60, 10);
        
        grid.add(modeLabel, 0, 0);
        grid.add(modeCombo, 1, 0);
        grid.add(colourLabel, 0, 1);
        grid.add(colourCombo, 1, 1);
        grid.add(difficultyLabel, 0, 2);
        grid.add(difficultyCombo, 1, 2);
        grid.add(timeLabel, 0, 3);
        grid.add(timeSpinner, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            this.gameMode = modeCombo.getValue();
            this.isPlayerWhite = colourCombo.getValue().equals("White");
            this.aiDifficulty = difficultyCombo.getValue();
            
            // Initialize timers
            int minutes = timeSpinner.getValue();
            this.whiteTimer = new GameTimer(minutes * 60);
            this.blackTimer = new GameTimer(minutes * 60);
            
            whiteTimer.setOnTimeExpired(() -> {
                Platform.runLater(() -> endGame("Black wins on time!"));
            });
            
            blackTimer.setOnTimeExpired(() -> {
                Platform.runLater(() -> endGame("White wins on time!"));
            });
            
        } else {
            System.exit(0);
        }
    }
    
    /**
     * Create top menu bar
     */
    private HBox createTopBar() {
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #34495e;");
        topBar.setAlignment(Pos.CENTER_LEFT);
        
        MenuBar menuBar = new MenuBar();
        menuBar.setStyle("-fx-background-color: transparent;");
        
        // Game menu
        Menu gameMenu = new Menu("Game");
        MenuItem newGameItem = new MenuItem("New Game");
        newGameItem.setOnAction(e -> newGame());
        MenuItem saveGameItem = new MenuItem("Save Game");
        saveGameItem.setOnAction(e -> saveGame());
        MenuItem loadGameItem = new MenuItem("Load Game");
        loadGameItem.setOnAction(e -> loadGame());
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> handleExit());
        gameMenu.getItems().addAll(newGameItem, saveGameItem, loadGameItem, 
                                    new SeparatorMenuItem(), exitItem);
        
        // Moves menu
        Menu movesMenu = new Menu("Moves");
        MenuItem undoItem = new MenuItem("Undo");
        undoItem.setOnAction(e -> undoMove());
        MenuItem redoItem = new MenuItem("Redo");
        redoItem.setOnAction(e -> redoMove());
        movesMenu.getItems().addAll(undoItem, redoItem);
        
        // Help menu
        Menu helpMenu = new Menu("Help");
        MenuItem rulesItem = new MenuItem("Chess Rules");
        rulesItem.setOnAction(e -> showRules());
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().addAll(rulesItem, aboutItem);
        
        menuBar.getMenus().addAll(gameMenu, movesMenu, helpMenu);
        
        Label titleLabel = new Label("♔ Michael's Chess ♔");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        topBar.getChildren().addAll(menuBar, spacer, titleLabel, spacer);
        return topBar;
    }
    
    /**
     * Create chess board grid
     */
    private GridPane createChessBoard() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        
        // Add rank labels (8-1)
        for (int rank = 0; rank < 8; rank++) {
            Label label = new Label(String.valueOf(8 - rank));
            label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            label.setStyle("-fx-text-fill: white;");
            label.setMinWidth(20);
            label.setAlignment(Pos.CENTER);
            grid.add(label, 0, rank);
        }
        
        // Add file labels (a-h)
        for (int file = 0; file < 8; file++) {
            Label label = new Label(String.valueOf((char) ('a' + file)));
            label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            label.setStyle("-fx-text-fill: white;");
            label.setMinHeight(20);
            label.setAlignment(Pos.CENTER);
            grid.add(label, file + 1, 8);
        }
        
        // Create squares
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                StackPane square = createSquare(rank, file);
                grid.add(square, file + 1, rank);
            }
        }
        
        return grid;
    }
    
    /**
     * Create individual chess square
     */
    private StackPane createSquare(int rank, int file) {
        StackPane square = new StackPane();
        square.setMinSize(SQUARE_SIZE, SQUARE_SIZE);
        square.setMaxSize(SQUARE_SIZE, SQUARE_SIZE);
        
        // Determine square colour
        boolean isLight = (rank + file) % 2 == 0;
        Color squareColour = isLight ? LIGHT_SQUARE : DARK_SQUARE;
        square.setStyle("-fx-background-color: " + toHexString(squareColour) + ";");
        
        Position pos = new Position(rank, file);
        
        square.setOnMouseClicked(e -> handleSquareClick(pos));
        square.setOnMouseEntered(e -> {
            if (selectedPosition == null) {
                square.setStyle("-fx-background-color: " + 
                              toHexString(squareColour.darker()) + ";");
            }
        });
        square.setOnMouseExited(e -> {
            if (selectedPosition == null || !selectedPosition.equals(pos)) {
                square.setStyle("-fx-background-color: " + 
                              toHexString(squareColour) + ";");
            }
        });
        
        return square;
    }
    
    /**
     * Create right information panel
     */
    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(300);
        panel.setStyle("-fx-background-color: #34495e;");
        
        // Timers section
        VBox timersBox = new VBox(10);
        timersBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 15; -fx-background-radius: 5;");
        
        Label timersTitle = new Label("⏱ Game Clock");
        timersTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        timersTitle.setStyle("-fx-text-fill: white;");
        
        whiteTimerLabel = new Label("White: 10:00");
        whiteTimerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        whiteTimerLabel.setStyle("-fx-text-fill: white;");
        
        blackTimerLabel = new Label("Black: 10:00");
        blackTimerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        blackTimerLabel.setStyle("-fx-text-fill: white;");
        
        timersBox.getChildren().addAll(timersTitle, whiteTimerLabel, blackTimerLabel);
        
        // Evaluation section
        VBox evalBox = new VBox(5);
        evalBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 15; -fx-background-radius: 5;");
        
        Label evalTitle = new Label("📊 Position Evaluation");
        evalTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        evalTitle.setStyle("-fx-text-fill: white;");
        
        evaluationLabel = new Label("Equal position");
        evaluationLabel.setFont(Font.font("Arial", 13));
        evaluationLabel.setStyle("-fx-text-fill: #ecf0f1;");
        evaluationLabel.setWrapText(true);
        
        thinkingProgress = new ProgressBar(0);
        thinkingProgress.setPrefWidth(250);
        thinkingProgress.setVisible(false);
        
        evalBox.getChildren().addAll(evalTitle, evaluationLabel, thinkingProgress);
        
        // Move history section
        VBox historyBox = new VBox(5);
        historyBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 15; -fx-background-radius: 5;");
        
        Label historyTitle = new Label("📝 Move History");
        historyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        historyTitle.setStyle("-fx-text-fill: white;");
        
        moveHistoryList = new ListView<>();
        moveHistoryList.setPrefHeight(300);
        moveHistoryList.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        
        historyBox.getChildren().addAll(historyTitle, moveHistoryList);
        
        panel.getChildren().addAll(timersBox, evalBox, historyBox);
        return panel;
    }
    
    /**
     * Create bottom status bar
     */
    private HBox createBottomBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10));
        bar.setStyle("-fx-background-color: #34495e;");
        bar.setAlignment(Pos.CENTER_LEFT);
        
        statusLabel = new Label("White to move");
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statusLabel.setStyle("-fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label difficultyLabel = new Label("AI: " + aiDifficulty.getDisplayName());
        difficultyLabel.setFont(Font.font("Arial", 12));
        difficultyLabel.setStyle("-fx-text-fill: #bdc3c7;");
        
        bar.getChildren().addAll(statusLabel, spacer, difficultyLabel);
        return bar;
    }
    
    /**
     * Handle square click
     */
    private void handleSquareClick(Position pos) {
        // Don't allow moves if game is over or AI is thinking
        if (board.isGameOver() || isAIThinking()) {
            return;
        }
        
        // If it's AI's turn, ignore clicks
        if ((board.getCurrentTurn() == PieceColour.WHITE && !isPlayerWhite) ||
            (board.getCurrentTurn() == PieceColour.BLACK && isPlayerWhite)) {
            return;
        }
        
        if (selectedPosition == null) {
            // Select piece
            Piece piece = board.getPieceAt(pos);
            if (piece != null && piece.getColour() == board.getCurrentTurn()) {
                selectedPosition = pos;
                legalMoves = engine.getLegalMoves(board, pos);
                updateBoard();
            }
        } else {
            // Try to move
            if (legalMoves.contains(pos)) {
                makeMove(selectedPosition, pos);
            }
            selectedPosition = null;
            legalMoves.clear();
            updateBoard();
        }
    }
    
    /**
     * Make a move
     */
    private void makeMove(Position from, Position to) {
        Move move = new Move(from, to, board);
        
        // Check for pawn promotion
        Piece piece = board.getPieceAt(from);
        if (piece instanceof Pawn) {
            if ((piece.getColour() == PieceColour.WHITE && to.getRank() == 0) ||
                (piece.getColour() == PieceColour.BLACK && to.getRank() == 7)) {
                PieceType promotionType = showPromotionDialog();
                move.setPromotionType(promotionType);
            }
        }
        
        board.makeMove(move);
        addMoveToHistory(move);
        updateBoard();
        updateStatus();
        
        // Switch timers
        if (gameMode == GameMode.TIMED) {
            if (board.getCurrentTurn() == PieceColour.WHITE) {
                blackTimer.stop();
                whiteTimer.start();
            } else {
                whiteTimer.stop();
                blackTimer.start();
            }
        }
        
        // Check for game end
        if (board.isCheckmate()) {
            PieceColour winner = board.getCurrentTurn() == PieceColour.WHITE ? 
                               PieceColour.BLACK : PieceColour.WHITE;
            endGame(winner.name() + " wins by checkmate!");
        } else if (board.isStalemate()) {
            endGame("Game drawn by stalemate!");
        } else if (board.isInsufficientMaterial()) {
            endGame("Game drawn by insufficient material!");
        }
        
        // If it's AI's turn, make AI move
        if ((board.getCurrentTurn() == PieceColour.WHITE && !isPlayerWhite) ||
            (board.getCurrentTurn() == PieceColour.BLACK && isPlayerWhite)) {
            makeAIMove();
        }
    }
    
    /**
     * Make AI move
     */
    private void makeAIMove() {
        thinkingProgress.setVisible(true);
        thinkingProgress.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        
        // Run AI in background thread
        new Thread(() -> {
            Move aiMove = engine.getBestMove(board, aiDifficulty);
            
            Platform.runLater(() -> {
                if (aiMove != null) {
                    board.makeMove(aiMove);
                    addMoveToHistory(aiMove);
                    updateBoard();
                    updateStatus();
                    
                    // Switch timers
                    if (gameMode == GameMode.TIMED) {
                        if (board.getCurrentTurn() == PieceColour.WHITE) {
                            blackTimer.stop();
                            whiteTimer.start();
                        } else {
                            whiteTimer.stop();
                            blackTimer.start();
                        }
                    }
                    
                    // Check for game end
                    if (board.isCheckmate()) {
                        PieceColour winner = board.getCurrentTurn() == PieceColour.WHITE ? 
                                           PieceColour.BLACK : PieceColour.WHITE;
                        endGame(winner.name() + " wins by checkmate!");
                    } else if (board.isStalemate()) {
                        endGame("Game drawn by stalemate!");
                    }
                }
                
                thinkingProgress.setVisible(false);
            });
        }).start();
    }
    
    /**
     * Update board display
     */
    private void updateBoard() {
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position pos = new Position(rank, file);
                StackPane square = (StackPane) boardGrid.getChildren().get(
                    (rank * 8 + file) + 8 + 1  // +8 for rank labels, +1 for offset
                );
                
                // Clear square
                square.getChildren().clear();
                
                // Set background colour
                boolean isLight = (rank + file) % 2 == 0;
                Color baseColour = isLight ? LIGHT_SQUARE : DARK_SQUARE;
                
                if (pos.equals(selectedPosition)) {
                    square.setStyle("-fx-background-color: " + toHexString(SELECTED_COLOUR) + ";");
                } else if (legalMoves.contains(pos)) {
                    square.setStyle("-fx-background-color: " + toHexString(LEGAL_MOVE_COLOUR) + ";");
                } else if (board.isInCheck() && board.getKingPosition(board.getCurrentTurn()).equals(pos)) {
                    square.setStyle("-fx-background-color: " + toHexString(CHECK_COLOUR) + ";");
                } else {
                    square.setStyle("-fx-background-color: " + toHexString(baseColour) + ";");
                }
                
                // Add piece
                Piece piece = board.getPieceAt(pos);
                if (piece != null) {
                    Label pieceLabel = new Label(piece.getSymbol());
                    pieceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 40));
                    square.getChildren().add(pieceLabel);
                }
            }
        }
        
        // Update evaluation
        updateEvaluation();
    }
    
    /**
     * Update status label
     */
    private void updateStatus() {
        String status;
        if (board.isCheckmate()) {
            status = "Checkmate! Game Over";
        } else if (board.isStalemate()) {
            status = "Stalemate! Game Drawn";
        } else if (board.isInCheck()) {
            status = board.getCurrentTurn().name() + " is in check!";
        } else {
            status = board.getCurrentTurn().name() + " to move";
        }
        
        statusLabel.setText(status);
        
        // Update timers
        if (gameMode == GameMode.TIMED) {
            whiteTimerLabel.setText("White: " + whiteTimer.getTimeString());
            blackTimerLabel.setText("Black: " + blackTimer.getTimeString());
        }
    }
    
    /**
     * Update position evaluation
     */
    private void updateEvaluation() {
        int eval = engine.evaluatePosition(board);
        String evalText;
        
        if (Math.abs(eval) > 1000) {
            evalText = eval > 0 ? "White is winning" : "Black is winning";
        } else if (Math.abs(eval) > 300) {
            evalText = eval > 0 ? "White has advantage" : "Black has advantage";
        } else if (Math.abs(eval) > 100) {
            evalText = eval > 0 ? "White slightly better" : "Black slightly better";
        } else {
            evalText = "Equal position";
        }
        
        evalText += String.format(" (%+.2f)", eval / 100.0);
        evaluationLabel.setText(evalText);
    }
    
    /**
     * Add move to history
     */
    private void addMoveToHistory(Move move) {
        int moveNumber = board.getMoveHistory().size();
        String notation = move.toAlgebraicNotation(board);
        
        if (moveNumber % 2 == 1) {
            moveHistoryList.getItems().add(
                String.format("%d. %s", (moveNumber + 1) / 2, notation)
            );
        } else {
            String lastEntry = moveHistoryList.getItems().get(moveHistoryList.getItems().size() - 1);
            moveHistoryList.getItems().set(
                moveHistoryList.getItems().size() - 1,
                lastEntry + " " + notation
            );
        }
        
        moveHistoryList.scrollTo(moveHistoryList.getItems().size() - 1);
    }
    
    /**
     * Show promotion dialog
     */
    private PieceType showPromotionDialog() {
        Dialog<PieceType> dialog = new Dialog<>();
        dialog.setTitle("Pawn Promotion");
        dialog.setHeaderText("Choose promotion piece:");
        
        HBox box = new HBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        
        Button queenBtn = new Button("♕ Queen");
        Button rookBtn = new Button("♖ Rook");
        Button bishopBtn = new Button("♗ Bishop");
        Button knightBtn = new Button("♘ Knight");
        
        queenBtn.setOnAction(e -> {
            dialog.setResult(PieceType.QUEEN);
            dialog.close();
        });
        rookBtn.setOnAction(e -> {
            dialog.setResult(PieceType.ROOK);
            dialog.close();
        });
        bishopBtn.setOnAction(e -> {
            dialog.setResult(PieceType.BISHOP);
            dialog.close();
        });
        knightBtn.setOnAction(e -> {
            dialog.setResult(PieceType.KNIGHT);
            dialog.close();
        });
        
        box.getChildren().addAll(queenBtn, rookBtn, bishopBtn, knightBtn);
        dialog.getDialogPane().setContent(box);
        
        Optional<PieceType> result = dialog.showAndWait();
        return result.orElse(PieceType.QUEEN);
    }
    
    /**
     * Undo last move
     */
    private void undoMove() {
        if (board.undoMove()) {
            if (!moveHistoryList.getItems().isEmpty()) {
                int lastIndex = moveHistoryList.getItems().size() - 1;
                String lastEntry = moveHistoryList.getItems().get(lastIndex);
                
                if (lastEntry.contains(" ")) {
                    // Remove second move from entry
                    String[] parts = lastEntry.split(" ");
                    moveHistoryList.getItems().set(lastIndex, parts[0]);
                } else {
                    // Remove entire entry
                    moveHistoryList.getItems().remove(lastIndex);
                }
            }
            
            selectedPosition = null;
            legalMoves.clear();
            updateBoard();
            updateStatus();
        }
    }
    
    /**
     * Redo move
     */
    private void redoMove() {
        if (board.redoMove()) {
            Move redoneMove = board.getMoveHistory().get(board.getMoveHistory().size() - 1);
            addMoveToHistory(redoneMove);
            updateBoard();
            updateStatus();
        }
    }
    
    /**
     * Save game
     */
    private void saveGame() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Chess Game");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Chess Files", "*.chess")
        );
        
        File file = fileChooser.showSaveDialog(boardGrid.getScene().getWindow());
        if (file != null) {
            try {
                GameSaver.saveGame(board, file.getAbsolutePath());
                showAlert(Alert.AlertType.INFORMATION, "Success", "Game saved successfully!");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to save game: " + e.getMessage());
            }
        }
    }
    
    /**
     * Load game
     */
    private void loadGame() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Chess Game");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Chess Files", "*.chess")
        );
        
        File file = fileChooser.showOpenDialog(boardGrid.getScene().getWindow());
        if (file != null) {
            try {
                this.board = GameSaver.loadGame(file.getAbsolutePath());
                moveHistoryList.getItems().clear();
                
                // Rebuild move history
                for (int i = 0; i < board.getMoveHistory().size(); i++) {
                    addMoveToHistory(board.getMoveHistory().get(i));
                }
                
                updateBoard();
                updateStatus();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Game loaded successfully!");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to load game: " + e.getMessage());
            }
        }
    }
    
    /**
     * Start new game
     */
    private void newGame() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("New Game");
        alert.setHeaderText("Start a new game?");
        alert.setContentText("Current game will be lost if not saved.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            board = new ChessBoard();
            moveHistoryList.getItems().clear();
            selectedPosition = null;
            legalMoves.clear();
            
            if (gameMode == GameMode.TIMED) {
                whiteTimer.reset();
                blackTimer.reset();
                whiteTimer.start();
            }
            
            updateBoard();
            updateStatus();
        }
    }
    
    /**
     * Show rules dialog
     */
    private void showRules() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Chess Rules");
        alert.setHeaderText("How to Play Chess");
        alert.setContentText(
            "Objective: Checkmate the opponent's king.\n\n" +
            "Piece Movements:\n" +
            "♔ King: One square in any direction\n" +
            "♕ Queen: Any number of squares in any direction\n" +
            "♖ Rook: Any number of squares horizontally or vertically\n" +
            "♗ Bishop: Any number of squares diagonally\n" +
            "♘ Knight: L-shape (2+1 squares)\n" +
            "♙ Pawn: Forward one square (two on first move)\n\n" +
            "Special Moves:\n" +
            "- Castling: King and rook special move\n" +
            "- En Passant: Special pawn capture\n" +
            "- Promotion: Pawn reaches opposite end\n\n" +
            "Game Ends:\n" +
            "- Checkmate: King is captured\n" +
            "- Stalemate: No legal moves (draw)\n" +
            "- Insufficient Material: Draw"
        );
        alert.showAndWait();
    }
    
    /**
     * Show about dialog
     */
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Michael's Chess v1.0");
        alert.setContentText(
            "A professional chess game with AI.\n\n" +
            "Features:\n" +
            "- Full chess rules implementation\n" +
            "- Five AI difficulty levels\n" +
            "- Move validation and hints\n" +
            "- Undo/Redo functionality\n" +
            "- Save/Load games\n" +
            "- Timer support\n" +
            "- Move history\n" +
            "- Position evaluation\n\n" +
            "Author: Michael Semera\n" +
            "© 2024 All rights reserved"
        );
        alert.showAndWait();
    }
    
    /**
     * End game
     */
    private void endGame(String message) {
        if (gameMode == GameMode.TIMED) {
            whiteTimer.stop();
            blackTimer.stop();
        }
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText(message);
        alert.setContentText("Would you like to start a new game?");
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            newGame();
        }
    }
    
    /**
     * Handle exit
     */
    private void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("Unsaved progress will be lost.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
        }
    }
    
    /**
     * Check if AI is thinking
     */
    private boolean isAIThinking() {
        return thinkingProgress.isVisible();
    }
    
    /**
     * Show alert
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Convert colour to hex string
     */
    private String toHexString(Color colour) {
        return String.format("#%02X%02X%02X",
            (int)(colour.getRed() * 255),
            (int)(colour.getGreen() * 255),
            (int)(colour.getBlue() * 255)
        );
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}