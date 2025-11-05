package com.michaelsemera.chess;

/**
 * Base class for all chess pieces
 * 
 * @author Michael Semera
 */
abstract class Piece {
    protected PieceColour colour;
    protected int moveCount;
    
    public Piece(PieceColour colour) {
        this.colour = colour;
        this.moveCount = 0;
    }
    
    public abstract boolean canMove(Position from, Position to, ChessBoard board);
    public abstract String getSymbol();
    public abstract int getValue();
    public abstract PieceType getType();
    
    public PieceColour getColour() { return colour; }
    public int getMoveCount() { return moveCount; }
    public void incrementMoveCount() { moveCount++; }
    public void decrementMoveCount() { if (moveCount > 0) moveCount--; }
    
    protected boolean isPathClear(Position from, Position to, ChessBoard board) {
        int rankDir = Integer.compare(to.getRank() - from.getRank(), 0);
        int fileDir = Integer.compare(to.getFile() - from.getFile(), 0);
        
        int rank = from.getRank() + rankDir;
        int file = from.getFile() + fileDir;
        
        while (rank != to.getRank() || file != to.getFile()) {
            if (board.getPieceAt(new Position(rank, file)) != null) {
                return false;
            }
            rank += rankDir;
            file += fileDir;
        }
        
        return true;
    }
}

/**
 * Pawn piece
 */
class Pawn extends Piece {
    public Pawn(PieceColour colour) { super(colour); }
    
    @Override
    public boolean canMove(Position from, Position to, ChessBoard board) {
        int direction = (colour == PieceColour.WHITE) ? -1 : 1;
        int rankDiff = to.getRank() - from.getRank();
        int fileDiff = Math.abs(to.getFile() - from.getFile());
        
        // Forward move
        if (fileDiff == 0 && rankDiff == direction) {
            return board.getPieceAt(to) == null;
        }
        
        // Double move from start
        if (fileDiff == 0 && rankDiff == 2 * direction && moveCount == 0) {
            Position intermediate = new Position(from.getRank() + direction, from.getFile());
            return board.getPieceAt(intermediate) == null && board.getPieceAt(to) == null;
        }
        
        // Capture
        if (fileDiff == 1 && rankDiff == direction) {
            Piece target = board.getPieceAt(to);
            if (target != null && target.getColour() != colour) {
                return true;
            }
            // En passant
            return to.equals(board.getEnPassantTarget());
        }
        
        return false;
    }
    
    @Override
    public String getSymbol() {
        return colour == PieceColour.WHITE ? "♙" : "♟";
    }
    
    @Override
    public int getValue() { return 100; }
    
    @Override
    public PieceType getType() { return PieceType.PAWN; }
}

/**
 * Knight piece
 */
class Knight extends Piece {
    public Knight(PieceColour colour) { super(colour); }
    
    @Override
    public boolean canMove(Position from, Position to, ChessBoard board) {
        int rankDiff = Math.abs(to.getRank() - from.getRank());
        int fileDiff = Math.abs(to.getFile() - from.getFile());
        
        if ((rankDiff == 2 && fileDiff == 1) || (rankDiff == 1 && fileDiff == 2)) {
            Piece target = board.getPieceAt(to);
            return target == null || target.getColour() != colour;
        }
        
        return false;
    }
    
    @Override
    public String getSymbol() {
        return colour == PieceColour.WHITE ? "♘" : "♞";
    }
    
    @Override
    public int getValue() { return 320; }
    
    @Override
    public PieceType getType() { return PieceType.KNIGHT; }
}

/**
 * Bishop piece
 */
class Bishop extends Piece {
    public Bishop(PieceColour colour) { super(colour); }
    
    @Override
    public boolean canMove(Position from, Position to, ChessBoard board) {
        int rankDiff = Math.abs(to.getRank() - from.getRank());
        int fileDiff = Math.abs(to.getFile() - from.getFile());
        
        if (rankDiff == fileDiff && rankDiff > 0) {
            if (isPathClear(from, to, board)) {
                Piece target = board.getPieceAt(to);
                return target == null || target.getColour() != colour;
            }
        }
        
        return false;
    }
    
    @Override
    public String getSymbol() {
        return colour == PieceColour.WHITE ? "♗" : "♝";
    }
    
    @Override
    public int getValue() { return 330; }
    
    @Override
    public PieceType getType() { return PieceType.BISHOP; }
}

/**
 * Rook piece
 */
class Rook extends Piece {
    public Rook(PieceColour colour) { super(colour); }
    
    @Override
    public boolean canMove(Position from, Position to, ChessBoard board) {
        if (from.getRank() != to.getRank() && from.getFile() != to.getFile()) {
            return false;
        }
        
        if (isPathClear(from, to, board)) {
            Piece target = board.getPieceAt(to);
            return target == null || target.getColour() != colour;
        }
        
        return false;
    }
    
    @Override
    public String getSymbol() {
        return colour == PieceColour.WHITE ? "♖" : "♜";
    }
    
    @Override
    public int getValue() { return 500; }
    
    @Override
    public PieceType getType() { return PieceType.ROOK; }
}

/**
 * Queen piece
 */
class Queen extends Piece {
    public Queen(PieceColour colour) { super(colour); }
    
    @Override
    public boolean canMove(Position from, Position to, ChessBoard board) {
        int rankDiff = Math.abs(to.getRank() - from.getRank());
        int fileDiff = Math.abs(to.getFile() - from.getFile());
        
        // Rook-like or Bishop-like move
        if ((from.getRank() == to.getRank() || from.getFile() == to.getFile()) ||
            (rankDiff == fileDiff && rankDiff > 0)) {
            if (isPathClear(from, to, board)) {
                Piece target = board.getPieceAt(to);
                return target == null || target.getColour() != colour;
            }
        }
        
        return false;
    }
    
    @Override
    public String getSymbol() {
        return colour == PieceColour.WHITE ? "♕" : "♛";
    }
    
    @Override
    public int getValue() { return 900; }
    
    @Override
    public PieceType getType() { return PieceType.QUEEN; }
}

/**
 * King piece
 */
class King extends Piece {
    public King(PieceColour colour) { super(colour); }
    
    @Override
    public boolean canMove(Position from, Position to, ChessBoard board) {
        int rankDiff = Math.abs(to.getRank() - from.getRank());
        int fileDiff = Math.abs(to.getFile() - from.getFile());
        
        // Normal king move (one square)
        if (rankDiff <= 1 && fileDiff <= 1) {
            Piece target = board.getPieceAt(to);
            return target == null || target.getColour() != colour;
        }
        
        // Castling
        if (rankDiff == 0 && fileDiff == 2 && moveCount == 0) {
            return canCastle(from, to, board);
        }
        
        return false;
    }
    
    private boolean canCastle(Position from, Position to, ChessBoard board) {
        boolean kingside = to.getFile() > from.getFile();
        
        // Check castling rights
        if (kingside && !board.canCastleKingside(colour)) return false;
        if (!kingside && !board.canCastleQueenside(colour)) return false;
        
        // Check if king is in check
        if (board.isInCheck(colour)) return false;
        
        // Check path is clear and not attacked
        int fileStep = kingside ? 1 : -1;
        int file = from.getFile();
        
        for (int i = 0; i < (kingside ? 2 : 3); i++) {
            file += fileStep;
            Position pos = new Position(from.getRank(), file);
            
            if (board.getPieceAt(pos) != null) return false;
            if (i < 2 && board.isSquareAttacked(pos, colour)) return false;
        }
        
        // Check rook exists
        int rookFile = kingside ? 7 : 0;
        Piece rook = board.getPieceAt(new Position(from.getRank(), rookFile));
        return rook instanceof Rook && rook.getMoveCount() == 0;
    }
    
    @Override
    public String getSymbol() {
        return colour == PieceColour.WHITE ? "♔" : "♚";
    }
    
    @Override
    public int getValue() { return 20000; }
    
    @Override
    public PieceType getType() { return PieceType.KING; }
}

/**
 * Position on the chess board
 */
class Position {
    private final int rank;
    private final int file;
    
    public Position(int rank, int file) {
        this.rank = rank;
        this.file = file;
    }
    
    public int getRank() { return rank; }
    public int getFile() { return file; }
    
    public boolean isValid() {
        return rank >= 0 && rank < 8 && file >= 0 && file < 8;
    }
    
    public String toAlgebraic() {
        return "" + (char)('a' + file) + (8 - rank);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Position)) return false;
        Position other = (Position) obj;
        return rank == other.rank && file == other.file;
    }
    
    @Override
    public int hashCode() {
        return rank * 8 + file;
    }
    
    @Override
    public String toString() {
        return toAlgebraic();
    }
}

/**
 * Represents a move
 */
class Move {
    private final Position from;
    private final Position to;
    private Piece capturedPiece;
    private PieceType promotionType;
    private final ChessBoard boardState;
    
    public Move(Position from, Position to, ChessBoard board) {
        this.from = from;
        this.to = to;
        this.boardState = board;
    }
    
    public Position getFrom() { return from; }
    public Position getTo() { return to; }
    public Piece getCapturedPiece() { return capturedPiece; }
    public void setCapturedPiece(Piece piece) { this.capturedPiece = piece; }
    public PieceType getPromotionType() { return promotionType; }
    public void setPromotionType(PieceType type) { this.promotionType = type; }
    
    public String toAlgebraic Notation(ChessBoard board) {
        Piece piece = board.getPieceAt(to);
        if (piece == null && capturedPiece != null) {
            piece = capturedPiece;
        }
        if (piece == null) return from.toAlgebraic() + "-" + to.toAlgebraic();
        
        String notation = "";
        
        // Piece symbol (not for pawns)
        if (!(piece instanceof Pawn)) {
            notation += switch(piece.getType()) {
                case KING -> "K";
                case QUEEN -> "Q";
                case ROOK -> "R";
                case BISHOP -> "B";
                case KNIGHT -> "N";
                default -> "";
            };
        } else if (capturedPiece != null) {
            notation += (char)('a' + from.getFile());
        }
        
        // Capture
        if (capturedPiece != null) {
            notation += "x";
        }
        
        // Destination
        notation += to.toAlgebraic();
        
        // Promotion
        if (promotionType != null) {
            notation += "=" + switch(promotionType) {
                case QUEEN -> "Q";
                case ROOK -> "R";
                case BISHOP -> "B";
                case KNIGHT -> "N";
                default -> "";
            };
        }
        
        // Check/Checkmate
        if (board.isCheckmate()) {
            notation += "#";
        } else if (board.isInCheck()) {
            notation += "+";
        }
        
        return notation;
    }
    
    @Override
    public String toString() {
        return from.toAlgebraic() + " -> " + to.toAlgebraic();
    }
}

/**
 * Piece colour enumeration
 */
enum PieceColour {
    WHITE, BLACK
}

/**
 * Piece type enumeration
 */
enum PieceType {
    KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN
}

/**
 * Game mode enumeration
 */
enum GameMode {
    STANDARD("Standard"),
    TIMED("Timed"),
    BLITZ("Blitz");
    
    private final String displayName;
    
    GameMode(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() { return displayName; }
    
    @Override
    public String toString() { return displayName; }
}

/**
 * AI difficulty levels
 */
enum Difficulty {
    BEGINNER("Beginner", 1),
    EASY("Easy", 2),
    INTERMEDIATE("Intermediate", 3),
    ADVANCED("Advanced", 4),
    EXPERT("Expert", 5);
    
    private final String displayName;
    private final int depth;
    
    Difficulty(String displayName, int depth) {
        this.displayName = displayName;
        this.depth = depth;
    }
    
    public String getDisplayName() { return displayName; }
    public int getDepth() { return depth; }
    
    @Override
    public String toString() { return displayName; }
}