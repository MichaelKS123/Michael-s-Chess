package com.michaelsemera.chess;

import java.io.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Game timer for timed matches
 * 
 * @author Michael Semera
 */
class GameTimer {
    private int remainingSeconds;
    private final int initialSeconds;
    private boolean running;
    private Thread timerThread;
    private Runnable onTimeExpired;
    
    public GameTimer(int seconds) {
        this.initialSeconds = seconds;
        this.remainingSeconds = seconds;
        this.running = false;
    }
    
    public void start() {
        if (running) return;
        
        running = true;
        timerThread = new Thread(() -> {
            while (running && remainingSeconds > 0) {
                try {
                    Thread.sleep(1000);
                    if (running) {
                        remainingSeconds--;
                        if (remainingSeconds == 0 && onTimeExpired != null) {
                            onTimeExpired.run();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        timerThread.setDaemon(true);
        timerThread.start();
    }
    
    public void stop() {
        running = false;
    }
    
    public void reset() {
        stop();
        remainingSeconds = initialSeconds;
    }
    
    public String getTimeString() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
    
    public int getRemainingSeconds() {
        return remainingSeconds;
    }
    
    public void setOnTimeExpired(Runnable callback) {
        this.onTimeExpired = callback;
    }
}

/**
 * Game save/load functionality
 * 
 * @author Michael Semera
 */
class GameSaver {
    
    /**
     * Save game to file
     */
    public static void saveGame(ChessBoard board, String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            
            // Save board state
            oos.writeObject(serializeBoard(board));
            oos.writeObject(board.getCurrentTurn());
            oos.writeObject(board.getMoveHistory());
        }
    }
    
    /**
     * Load game from file
     */
    public static ChessBoard loadGame(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            
            String boardData = (String) ois.readObject();
            PieceColour turn = (PieceColour) ois.readObject();
            @SuppressWarnings("unchecked")
            List<Move> history = (List<Move>) ois.readObject();
            
            return deserializeBoard(boardData, turn, history);
        }
    }
    
    /**
     * Serialize board to string (FEN-like notation)
     */
    private static String serializeBoard(ChessBoard board) {
        StringBuilder sb = new StringBuilder();
        
        for (int rank = 0; rank < 8; rank++) {
            int emptyCount = 0;
            
            for (int file = 0; file < 8; file++) {
                Piece piece = board.getPieceAt(new Position(rank, file));
                
                if (piece == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount);
                        emptyCount = 0;
                    }
                    sb.append(pieceToChar(piece));
                }
            }
            
            if (emptyCount > 0) {
                sb.append(emptyCount);
            }
            
            if (rank < 7) {
                sb.append('/');
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Deserialize board from string
     */
    private static ChessBoard deserializeBoard(String data, PieceColour turn, 
                                                List<Move> history) {
        ChessBoard board = new ChessBoard();
        
        // Clear board
        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                board.setPieceAt(new Position(r, f), null);
            }
        }
        
        // Parse board data
        String[] ranks = data.split("/");
        for (int rank = 0; rank < ranks.length; rank++) {
            int file = 0;
            for (char c : ranks[rank].toCharArray()) {
                if (Character.isDigit(c)) {
                    file += Character.getNumericValue(c);
                } else {
                    Piece piece = charToPiece(c);
                    if (piece != null) {
                        board.setPieceAt(new Position(rank, file), piece);
                    }
                    file++;
                }
            }
        }
        
        return board;
    }
    
    /**
     * Convert piece to character
     */
    private static char pieceToChar(Piece piece) {
        char c = switch(piece.getType()) {
            case KING -> 'k';
            case QUEEN -> 'q';
            case ROOK -> 'r';
            case BISHOP -> 'b';
            case KNIGHT -> 'n';
            case PAWN -> 'p';
        };
        
        return piece.getColour() == PieceColour.WHITE ? 
               Character.toUpperCase(c) : c;
    }
    
    /**
     * Convert character to piece
     */
    private static Piece charToPiece(char c) {
        PieceColour colour = Character.isUpperCase(c) ? 
                            PieceColour.WHITE : PieceColour.BLACK;
        
        return switch(Character.toLowerCase(c)) {
            case 'k' -> new King(colour);
            case 'q' -> new Queen(colour);
            case 'r' -> new Rook(colour);
            case 'b' -> new Bishop(colour);
            case 'n' -> new Knight(colour);
            case 'p' -> new Pawn(colour);
            default -> null;
        };
    }
}

/**
 * Game controller for managing game flow
 * 
 * @author Michael Semera
 */
class GameController {
    private ChessBoard board;
    private ChessEngine engine;
    private GameMode mode;
    private Difficulty aiDifficulty;
    private boolean playerIsWhite;
    
    public GameController(ChessBoard board, ChessEngine engine, 
                         GameMode mode, Difficulty difficulty, 
                         boolean playerIsWhite) {
        this.board = board;
        this.engine = engine;
        this.mode = mode;
        this.aiDifficulty = difficulty;
        this.playerIsWhite = playerIsWhite;
    }
    
    /**
     * Check if it's AI's turn
     */
    public boolean isAITurn() {
        return (board.getCurrentTurn() == PieceColour.WHITE && !playerIsWhite) ||
               (board.getCurrentTurn() == PieceColour.BLACK && playerIsWhite);
    }
    
    /**
     * Check if it's player's turn
     */
    public boolean isPlayerTurn() {
        return !isAITurn();
    }
    
    /**
     * Get AI move
     */
    public Move getAIMove() {
        if (!isAITurn()) return null;
        return engine.getBestMove(board, aiDifficulty);
    }
    
    /**
     * Validate player move
     */
    public boolean isValidPlayerMove(Position from, Position to) {
        if (!isPlayerTurn()) return false;
        return board.isLegalMove(from, to);
    }
    
    /**
     * Get game status
     */
    public String getGameStatus() {
        if (board.isCheckmate()) {
            PieceColour winner = board.getCurrentTurn() == PieceColour.WHITE ? 
                               PieceColour.BLACK : PieceColour.WHITE;
            return winner.name() + " wins by checkmate!";
        }
        
        if (board.isStalemate()) {
            return "Game drawn by stalemate!";
        }
        
        if (board.isInsufficientMaterial()) {
            return "Game drawn by insufficient material!";
        }
        
        if (board.isInCheck()) {
            return board.getCurrentTurn().name() + " is in check!";
        }
        
        return board.getCurrentTurn().name() + " to move";
    }
    
    /**
     * Get move evaluation
     */
    public int evaluateCurrentPosition() {
        return engine.evaluatePosition(board);
    }
}

/**
 * Move notation converter
 * 
 * @author Michael Semera
 */
class NotationConverter {
    
    /**
     * Convert algebraic notation to position (e.g., "e4" -> Position(4, 4))
     */
    public static Position fromAlgebraic(String notation) {
        if (notation.length() < 2) return null;
        
        char file = notation.charAt(0);
        char rank = notation.charAt(1);
        
        int f = file - 'a';
        int r = '8' - rank;
        
        if (f < 0 || f > 7 || r < 0 || r > 7) return null;
        
        return new Position(r, f);
    }
    
    /**
     * Parse full algebraic move (e.g., "e2e4")
     */
    public static Move parseMove(String notation, ChessBoard board) {
        if (notation.length() < 4) return null;
        
        Position from = fromAlgebraic(notation.substring(0, 2));
        Position to = fromAlgebraic(notation.substring(2, 4));
        
        if (from == null || to == null) return null;
        
        Move move = new Move(from, to, board);
        
        // Check for promotion
        if (notation.length() > 4) {
            char promotionChar = notation.charAt(4);
            PieceType promotionType = switch(promotionChar) {
                case 'q', 'Q' -> PieceType.QUEEN;
                case 'r', 'R' -> PieceType.ROOK;
                case 'b', 'B' -> PieceType.BISHOP;
                case 'n', 'N' -> PieceType.KNIGHT;
                default -> null;
            };
            
            if (promotionType != null) {
                move.setPromotionType(promotionType);
            }
        }
        
        return move;
    }
}