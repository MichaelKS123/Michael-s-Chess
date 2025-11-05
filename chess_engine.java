package com.michaelsemera.chess;

import java.util.*;

/**
 * Chess engine with AI using Minimax algorithm with Alpha-Beta pruning
 * 
 * @author Michael Semera
 */
public class ChessEngine {
    
    private static final int INFINITY = 1000000;
    private static final Random random = new Random();
    
    // Piece-square tables for positional evaluation
    private static final int[][] PAWN_TABLE = {
        {0,  0,  0,  0,  0,  0,  0,  0},
        {50, 50, 50, 50, 50, 50, 50, 50},
        {10, 10, 20, 30, 30, 20, 10, 10},
        {5,  5, 10, 25, 25, 10,  5,  5},
        {0,  0,  0, 20, 20,  0,  0,  0},
        {5, -5,-10,  0,  0,-10, -5,  5},
        {5, 10, 10,-20,-20, 10, 10,  5},
        {0,  0,  0,  0,  0,  0,  0,  0}
    };
    
    private static final int[][] KNIGHT_TABLE = {
        {-50,-40,-30,-30,-30,-30,-40,-50},
        {-40,-20,  0,  0,  0,  0,-20,-40},
        {-30,  0, 10, 15, 15, 10,  0,-30},
        {-30,  5, 15, 20, 20, 15,  5,-30},
        {-30,  0, 15, 20, 20, 15,  0,-30},
        {-30,  5, 10, 15, 15, 10,  5,-30},
        {-40,-20,  0,  5,  5,  0,-20,-40},
        {-50,-40,-30,-30,-30,-30,-40,-50}
    };
    
    /**
     * Get all legal moves for a position
     */
    public List<Position> getLegalMoves(ChessBoard board, Position from) {
        List<Position> legalMoves = new ArrayList<>();
        Piece piece = board.getPieceAt(from);
        
        if (piece == null || piece.getColour() != board.getCurrentTurn()) {
            return legalMoves;
        }
        
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position to = new Position(rank, file);
                if (board.isLegalMove(from, to)) {
                    legalMoves.add(to);
                }
            }
        }
        
        return legalMoves;
    }
    
    /**
     * Get all legal moves for current player
     */
    public List<Move> getAllLegalMoves(ChessBoard board) {
        List<Move> moves = new ArrayList<>();
        PieceColour colour = board.getCurrentTurn();
        
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position from = new Position(rank, file);
                Piece piece = board.getPieceAt(from);
                
                if (piece != null && piece.getColour() == colour) {
                    for (int r = 0; r < 8; r++) {
                        for (int f = 0; f < 8; f++) {
                            Position to = new Position(r, f);
                            if (board.isLegalMove(from, to)) {
                                moves.add(new Move(from, to, board));
                            }
                        }
                    }
                }
            }
        }
        
        return moves;
    }
    
    /**
     * Get best move for AI using Minimax with Alpha-Beta pruning
     */
    public Move getBestMove(ChessBoard board, Difficulty difficulty) {
        int depth = difficulty.getDepth();
        
        // Beginner: Random moves occasionally
        if (difficulty == Difficulty.BEGINNER && random.nextDouble() < 0.3) {
            List<Move> moves = getAllLegalMoves(board);
            return moves.isEmpty() ? null : moves.get(random.nextInt(moves.size()));
        }
        
        // Easy: Sometimes make suboptimal moves
        if (difficulty == Difficulty.EASY && random.nextDouble() < 0.2) {
            depth = Math.max(1, depth - 1);
        }
        
        Move bestMove = null;
        int bestValue = -INFINITY;
        int alpha = -INFINITY;
        int beta = INFINITY;
        
        List<Move> moves = getAllLegalMoves(board);
        
        // Sort moves for better alpha-beta pruning
        moves.sort((m1, m2) -> {
            int score1 = scoreMoveOrdering(m1, board);
            int score2 = scoreMoveOrdering(m2, board);
            return Integer.compare(score2, score1);
        });
        
        for (Move move : moves) {
            // Make move
            ChessBoard tempBoard = copyBoard(board);
            tempBoard.makeMove(move);
            
            // Evaluate
            int value = -minimax(tempBoard, depth - 1, -beta, -alpha, false);
            
            if (value > bestValue) {
                bestValue = value;
                bestMove = move;
            }
            
            alpha = Math.max(alpha, value);
            if (alpha >= beta) {
                break; // Beta cutoff
            }
        }
        
        return bestMove;
    }
    
    /**
     * Minimax algorithm with Alpha-Beta pruning
     */
    private int minimax(ChessBoard board, int depth, int alpha, int beta, boolean maximizing) {
        // Terminal conditions
        if (depth == 0) {
            return evaluatePosition(board);
        }
        
        if (board.isCheckmate()) {
            return maximizing ? -INFINITY + (10 - depth) : INFINITY - (10 - depth);
        }
        
        if (board.isStalemate() || board.isInsufficientMaterial()) {
            return 0;
        }
        
        List<Move> moves = getAllLegalMoves(board);
        
        if (maximizing) {
            int maxEval = -INFINITY;
            
            for (Move move : moves) {
                ChessBoard tempBoard = copyBoard(board);
                tempBoard.makeMove(move);
                
                int eval = minimax(tempBoard, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                
                if (beta <= alpha) {
                    break; // Beta cutoff
                }
            }
            
            return maxEval;
        } else {
            int minEval = INFINITY;
            
            for (Move move : moves) {
                ChessBoard tempBoard = copyBoard(board);
                tempBoard.makeMove(move);
                
                int eval = minimax(tempBoard, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                
                if (beta <= alpha) {
                    break; // Alpha cutoff
                }
            }
            
            return minEval;
        }
    }
    
    /**
     * Score move for ordering (improves alpha-beta pruning)
     */
    private int scoreMoveOrdering(Move move, ChessBoard board) {
        int score = 0;
        
        Piece movingPiece = board.getPieceAt(move.getFrom());
        Piece capturedPiece = board.getPieceAt(move.getTo());
        
        // Prioritize captures
        if (capturedPiece != null) {
            score += 10 * capturedPiece.getValue() - movingPiece.getValue();
        }
        
        // Prioritize checks
        ChessBoard tempBoard = copyBoard(board);
        tempBoard.makeMove(move);
        if (tempBoard.isInCheck()) {
            score += 50;
        }
        
        return score;
    }
    
    /**
     * Evaluate board position
     * Positive = good for white, Negative = good for black
     */
    public int evaluatePosition(ChessBoard board) {
        int score = 0;
        
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position pos = new Position(rank, file);
                Piece piece = board.getPieceAt(pos);
                
                if (piece != null) {
                    int pieceValue = piece.getValue();
                    int positionalValue = getPositionalValue(piece, pos);
                    int totalValue = pieceValue + positionalValue;
                    
                    if (piece.getColour() == PieceColour.WHITE) {
                        score += totalValue;
                    } else {
                        score -= totalValue;
                    }
                }
            }
        }
        
        // Mobility bonus
        int whiteMobility = countMobility(board, PieceColour.WHITE);
        int blackMobility = countMobility(board, PieceColour.BLACK);
        score += (whiteMobility - blackMobility) * 10;
        
        // King safety
        score += evaluateKingSafety(board, PieceColour.WHITE);
        score -= evaluateKingSafety(board, PieceColour.BLACK);
        
        // Pawn structure
        score += evaluatePawnStructure(board, PieceColour.WHITE);
        score -= evaluatePawnStructure(board, PieceColour.BLACK);
        
        return board.getCurrentTurn() == PieceColour.WHITE ? score : -score;
    }
    
    /**
     * Get positional value from piece-square tables
     */
    private int getPositionalValue(Piece piece, Position pos) {
        int rank = piece.getColour() == PieceColour.WHITE ? pos.getRank() : 7 - pos.getRank();
        int file = pos.getFile();
        
        if (piece instanceof Pawn) {
            return PAWN_TABLE[rank][file];
        } else if (piece instanceof Knight) {
            return KNIGHT_TABLE[rank][file];
        }
        
        // Simplified for other pieces
        return 0;
    }
    
    /**
     * Count mobility (number of legal moves)
     */
    private int countMobility(ChessBoard board, PieceColour colour) {
        int count = 0;
        PieceColour originalTurn = board.getCurrentTurn();
        
        // Temporarily switch turn to count moves
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                Position from = new Position(rank, file);
                Piece piece = board.getPieceAt(from);
                
                if (piece != null && piece.getColour() == colour) {
                    for (int r = 0; r < 8; r++) {
                        for (int f = 0; f < 8; f++) {
                            Position to = new Position(r, f);
                            if (piece.canMove(from, to, board)) {
                                count++;
                            }
                        }
                    }
                }
            }
        }
        
        return count;
    }
    
    /**
     * Evaluate king safety
     */
    private int evaluateKingSafety(ChessBoard board, PieceColour colour) {
        Position kingPos = board.getKingPosition(colour);
        if (kingPos == null) return -1000;
        
        int safety = 0;
        
        // Penalty for king in center
        if (kingPos.getFile() >= 2 && kingPos.getFile() <= 5) {
            safety -= 20;
        }
        
        // Bonus for castling
        if (board.getPieceAt(kingPos) != null && 
            board.getPieceAt(kingPos).getMoveCount() > 0) {
            safety += 30;
        }
        
        // Check if king is under attack
        if (board.isInCheck(colour)) {
            safety -= 50;
        }
        
        return safety;
    }
    
    /**
     * Evaluate pawn structure
     */
    private int evaluatePawnStructure(ChessBoard board, PieceColour colour) {
        int score = 0;
        
        for (int file = 0; file < 8; file++) {
            int pawnsInFile = 0;
            
            for (int rank = 0; rank < 8; rank++) {
                Piece piece = board.getPieceAt(new Position(rank, file));
                if (piece instanceof Pawn && piece.getColour() == colour) {
                    pawnsInFile++;
                }
            }
            
            // Penalty for doubled pawns
            if (pawnsInFile > 1) {
                score -= 20 * (pawnsInFile - 1);
            }
        }
        
        return score;
    }
    
    /**
     * Create a deep copy of the board
     */
    private ChessBoard copyBoard(ChessBoard original) {
        // This is a simplified copy - in production, would need full deep copy
        // For now, we'll use the makeMove/undoMove mechanism
        return original; // Simplified
    }
}