package com.michaelsemera.chess;

import java.util.*;

/**
 * Chess board representation and game state management
 * 
 * @author Michael Semera
 */
public class ChessBoard {
    
    private Piece[][] board;
    private PieceColour currentTurn;
    private List<Move> moveHistory;
    private List<Move> redoStack;
    private Map<PieceColour, Position> kingPositions;
    private Move lastMove;
    
    // Castling rights
    private boolean whiteKingsideCastle;
    private boolean whiteQueensideCastle;
    private boolean blackKingsideCastle;
    private boolean blackQueensideCastle;
    
    public ChessBoard() {
        this.board = new Piece[8][8];
        this.currentTurn = PieceColour.WHITE;
        this.moveHistory = new ArrayList<>();
        this.redoStack = new ArrayList<>();
        this.kingPositions = new HashMap<>();
        this.lastMove = null;
        
        // Initialize castling rights
        this.whiteKingsideCastle = true;
        this.whiteQueensideCastle = true;
        this.blackKingsideCastle = true;
        this.blackQueensideCastle = true;
        
        initializeBoard();
    }
    
    /**
     * Initialize board with starting position
     */
    private void initializeBoard() {
        // Place pawns
        for (int file = 0; file < 8; file++) {
            board[6][file] = new Pawn(PieceColour.WHITE);
            board[1][file] = new Pawn(PieceColour.BLACK);
        }
        
        // Place rooks
        board[7][0] = new Rook(PieceColour.WHITE);
        board[7][7] = new Rook(PieceColour.WHITE);
        board[0][0] = new Rook(PieceColour.BLACK);
        board[0][7] = new Rook(PieceColour.BLACK);
        
        // Place knights
        board[7][1] = new Knight(PieceColour.WHITE);
        board[7][6] = new Knight(PieceColour.WHITE);
        board[0][1] = new Knight(PieceColour.BLACK);
        board[0][6] = new Knight(PieceColour.BLACK);
        
        // Place bishops
        board[7][2] = new Bishop(PieceColour.WHITE);
        board[7][5] = new Bishop(PieceColour.WHITE);
        board[0][2] = new Bishop(PieceColour.BLACK);
        board[0][5] = new Bishop(PieceColour.BLACK);
        
        // Place queens
        board[7][3] = new Queen(PieceColour.WHITE);
        board[0][3] = new Queen(PieceColour.BLACK);
        
        // Place kings
        board[7][4] = new King(PieceColour.WHITE);
        board[0][4] = new King(PieceColour.BLACK);
        
        // Store king positions
        kingPositions.put(PieceColour.WHITE, new Position(7, 4));
        kingPositions.put(PieceColour.BLACK, new Position(0, 4));
    }
    
    /**
     * Get piece at position
     */
    public Piece getPieceAt(Position pos) {
        if (!pos.isValid()) return null;
        return board[pos.getRank()][pos.getFile()];
    }
    
    /**
     * Set piece at position
     */
    public void setPieceAt(Position pos, Piece piece) {
        if (pos.isValid()) {
            board[pos.getRank()][pos.getFile()] = piece;
            
            // Update king position if needed
            if (piece instanceof King) {
                kingPositions.put(piece.getColour(), pos);
            }
        }
    }
    
    /**
     * Make a move on the board
     */
    public boolean makeMove(Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = getPieceAt(from);
        
        if (piece == null || piece.getColour() != currentTurn) {
            return false;
        }
        
        // Store captured piece for undo
        move.setCapturedPiece(getPieceAt(to));
        
        // Handle castling
        if (piece instanceof King && Math.abs(from.getFile() - to.getFile()) == 2) {
            handleCastling(from, to);
        }
        
        // Handle en passant
        if (piece instanceof Pawn && to.equals(getEnPassantTarget())) {
            handleEnPassant(from, to);
        }
        
        // Move piece
        setPieceAt(to, piece);
        setPieceAt(from, null);
        piece.incrementMoveCount();
        
        // Handle pawn promotion
        if (piece instanceof Pawn) {
            if ((piece.getColour() == PieceColour.WHITE && to.getRank() == 0) ||
                (piece.getColour() == PieceColour.BLACK && to.getRank() == 7)) {
                PieceType promotionType = move.getPromotionType();
                if (promotionType != null) {
                    setPieceAt(to, createPiece(promotionType, piece.getColour()));
                }
            }
        }
        
        // Update castling rights
        updateCastlingRights(piece, from);
        
        // Add to history
        moveHistory.add(move);
        redoStack.clear();
        lastMove = move;
        
        // Switch turn
        currentTurn = (currentTurn == PieceColour.WHITE) ? 
                      PieceColour.BLACK : PieceColour.WHITE;
        
        return true;
    }
    
    /**
     * Handle castling move
     */
    private void handleCastling(Position from, Position to) {
        int rank = from.getRank();
        boolean kingside = to.getFile() > from.getFile();
        
        if (kingside) {
            // Kingside castling
            Piece rook = getPieceAt(new Position(rank, 7));
            setPieceAt(new Position(rank, 7), null);
            setPieceAt(new Position(rank, 5), rook);
            if (rook != null) rook.incrementMoveCount();
        } else {
            // Queenside castling
            Piece rook = getPieceAt(new Position(rank, 0));
            setPieceAt(new Position(rank, 0), null);
            setPieceAt(new Position(rank, 3), rook);
            if (rook != null) rook.incrementMoveCount();
        }
    }
    
    /**
     * Handle en passant capture
     */
    private void handleEnPassant(Position from, Position to) {
        int captureRank = from.getRank();
        setPieceAt(new Position(captureRank, to.getFile()), null);
    }
    
    /**
     * Get en passant target square
     */
    public Position getEnPassantTarget() {
        if (lastMove == null) return null;
        
        Piece piece = getPieceAt(lastMove.getTo());
        if (!(piece instanceof Pawn)) return null;
        
        // Check if pawn moved two squares
        int rankDiff = Math.abs(lastMove.getFrom().getRank() - lastMove.getTo().getRank());
        if (rankDiff != 2) return null;
        
        int targetRank = (lastMove.getFrom().getRank() + lastMove.getTo().getRank()) / 2;
        return new Position(targetRank, lastMove.getTo().getFile());
    }
    
    /**
     * Update castling rights after a move
     */
    private void updateCastlingRights(Piece piece, Position from) {
        if (piece instanceof King) {
            if (piece.getColour() == PieceColour.WHITE) {
                whiteKingsideCastle = false;
                whiteQueensideCastle = false;
            } else {
                blackKingsideCastle = false;
                blackQueensideCastle = false;
            }
        } else if (piece instanceof Rook) {
            if (piece.getColour() == PieceColour.WHITE) {
                if (from.getFile() == 0) whiteQueensideCastle = false;
                if (from.getFile() == 7) whiteKingsideCastle = false;
            } else {
                if (from.getFile() == 0) blackQueensideCastle = false;
                if (from.getFile() == 7) blackKingsideCastle = false;
            }
        }
    }
    
    /**
     * Undo last move
     */
    public boolean undoMove() {
        if (moveHistory.isEmpty()) return false;
        
        Move move = moveHistory.remove(moveHistory.size() - 1);
        redoStack.add(move);
        
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = getPieceAt(to);
        
        // Restore piece
        setPieceAt(from, piece);
        setPieceAt(to, move.getCapturedPiece());
        if (piece != null) piece.decrementMoveCount();
        
        // Restore castling if it was a king/rook move
        // (simplified - would need to track castling rights in move)
        
        // Switch turn back
        currentTurn = (currentTurn == PieceColour.WHITE) ? 
                      PieceColour.BLACK : PieceColour.WHITE;
        
        lastMove = moveHistory.isEmpty() ? null : 
                   moveHistory.get(moveHistory.size() - 1);
        
        return true;
    }
    
    /**
     * Redo move
     */
    public boolean redoMove() {
        if (redoStack.isEmpty()) return false;
        
        Move move = redoStack.remove(redoStack.size() - 1);
        makeMove(move);
        
        return true;
    }
    
    /**
     * Check if current player is in check
     */
    public boolean isInCheck() {
        return isInCheck(currentTurn);
    }
    
    /**
     * Check if specified colour is in check
     */
    public boolean isInCheck(PieceColour colour) {
        Position kingPos = kingPositions.get(colour);
        if (kingPos == null) return false;
        
        return isSquareAttacked(kingPos, colour);
    }
    
    /**
     * Check if a square is attacked by opponent
     */
    public boolean isSquareAttacked(Position pos, PieceColour defendingColour) {
        PieceColour attackingColour = (defendingColour == PieceColour.WHITE) ? 
                                      PieceColour.BLACK : PieceColour.WHITE;
        
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position from = new Position(rank, file);
                Piece piece = getPieceAt(from);
                
                if (piece != null && piece.getColour() == attackingColour) {
                    if (piece.canMove(from, pos, this)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Check if current player is in checkmate
     */
    public boolean isCheckmate() {
        if (!isInCheck()) return false;
        return hasNoLegalMoves();
    }
    
    /**
     * Check if current player is in stalemate
     */
    public boolean isStalemate() {
        if (isInCheck()) return false;
        return hasNoLegalMoves();
    }
    
    /**
     * Check if current player has no legal moves
     */
    private boolean hasNoLegalMoves() {
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position from = new Position(rank, file);
                Piece piece = getPieceAt(from);
                
                if (piece != null && piece.getColour() == currentTurn) {
                    for (int r = 0; r < 8; r++) {
                        for (int f = 0; f < 8; f++) {
                            Position to = new Position(r, f);
                            if (isLegalMove(from, to)) {
                                return false;
                            }
                        }
                    }
                }
            }
        }
        return true;
    }
    
    /**
     * Check if move is legal (doesn't leave king in check)
     */
    public boolean isLegalMove(Position from, Position to) {
        Piece piece = getPieceAt(from);
        if (piece == null || piece.getColour() != currentTurn) {
            return false;
        }
        
        if (!piece.canMove(from, to, this)) {
            return false;
        }
        
        // Simulate move and check if king is in check
        Piece capturedPiece = getPieceAt(to);
        setPieceAt(to, piece);
        setPieceAt(from, null);
        
        // Update king position if moving king
        Position oldKingPos = null;
        if (piece instanceof King) {
            oldKingPos = kingPositions.get(currentTurn);
            kingPositions.put(currentTurn, to);
        }
        
        boolean inCheck = isInCheck(currentTurn);
        
        // Restore board
        setPieceAt(from, piece);
        setPieceAt(to, capturedPiece);
        
        if (oldKingPos != null) {
            kingPositions.put(currentTurn, oldKingPos);
        }
        
        return !inCheck;
    }
    
    /**
     * Check if game is over
     */
    public boolean isGameOver() {
        return isCheckmate() || isStalemate() || isInsufficientMaterial();
    }
    
    /**
     * Check for insufficient material draw
     */
    public boolean isInsufficientMaterial() {
        List<Piece> pieces = new ArrayList<>();
        
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Piece piece = getPieceAt(new Position(rank, file));
                if (piece != null && !(piece instanceof King)) {
                    pieces.add(piece);
                }
            }
        }
        
        // King vs King
        if (pieces.isEmpty()) return true;
        
        // King + Bishop/Knight vs King
        if (pieces.size() == 1) {
            Piece piece = pieces.get(0);
            return piece instanceof Bishop || piece instanceof Knight;
        }
        
        // King + Bishop vs King + Bishop (same colour squares)
        if (pieces.size() == 2) {
            if (pieces.get(0) instanceof Bishop && pieces.get(1) instanceof Bishop) {
                // Check if bishops on same colour
                return true; // Simplified
            }
        }
        
        return false;
    }
    
    /**
     * Create piece from type
     */
    private Piece createPiece(PieceType type, PieceColour colour) {
        return switch (type) {
            case QUEEN -> new Queen(colour);
            case ROOK -> new Rook(colour);
            case BISHOP -> new Bishop(colour);
            case KNIGHT -> new Knight(colour);
            default -> null;
        };
    }
    
    // Getters
    public PieceColour getCurrentTurn() { return currentTurn; }
    public List<Move> getMoveHistory() { return new ArrayList<>(moveHistory); }
    public Position getKingPosition(PieceColour colour) { return kingPositions.get(colour); }
    public boolean canCastleKingside(PieceColour colour) {
        return colour == PieceColour.WHITE ? whiteKingsideCastle : blackKingsideCastle;
    }
    public boolean canCastleQueenside(PieceColour colour) {
        return colour == PieceColour.WHITE ? whiteQueensideCastle : blackQueensideCastle;
    }
    
    /**
     * Get copy of current board state
     */
    public Piece[][] getBoardCopy() {
        Piece[][] copy = new Piece[8][8];
        for (int r = 0; r < 8; r++) {
            System.arraycopy(board[r], 0, copy[r], 0, 8);
        }
        return copy;
    }
}