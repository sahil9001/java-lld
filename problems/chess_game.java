package lld;
import java.util.*;

public class chess_game {
    
}


enum Color {
    BLACK, WHITE
}

enum PieceType {
    KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN
}

interface MoveStrategy {
    boolean canMove(int srcRow, int srcCol, int destRow, int destCol);
}

class StraightMove implements MoveStrategy {
    public boolean canMove(int srcRow, int srcCol, int destRow, int destCol) {
        return (srcRow == destRow) || (srcCol == destCol);
    }
}

class DiagonalMove implements MoveStrategy {
    public boolean canMove(int srcRow, int srcCol, int destRow, int destCol) {
        return Math.abs(destCol - srcCol) == Math.abs(srcRow - destRow);
    }
}


class LShapeMove implements MoveStrategy {
    public boolean canMove(int srcRow, int srcCol, int destRow, int destCol) {
        int rowDiff = Math.abs(destRow - srcRow);
        int colDiff = Math.abs(destCol - srcCol);
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }
}

abstract class Piece {
    protected Color color;
    protected MoveStrategy moveStrategy;

    Piece(Color color, MoveStrategy moveStrategy) {
        this.moveStrategy = moveStrategy;
        this.color = color;
    }
}



class Rook extends Piece {
    public Rook(Color color) {
        super(color, new StraightMove());
    }
}


class Bishop extends Piece {
    public Bishop(Color color) {
        super(color, new DiagonalMove());
    }
}

class Knight extends Piece {
    public Knight(Color color) {
        super(color, new LShapeMove());
    }
}

class King extends Piece {
    public King(Color color) {
        super(color, new CompositeMoveStrategy(
            new StraightMove(), new DiagonalMove()));
    }
}

class Queen extends Piece {
    public Queen(Color color) {
        super(color, new CompositeMoveStrategy(
            new StraightMove(), new DiagonalMove()));
    }
}

class CompositeMoveStrategy implements MoveStrategy {
    private List<MoveStrategy> strategies;

    public CompositeMoveStrategy(MoveStrategy... strategies) {
        this.strategies = Arrays.asList(strategies);
    }

    public boolean canMove(int srcRow, int srcCol, int destRow, int destCol) {
        for (MoveStrategy strategy : strategies) {
            if (strategy.canMove(srcRow, srcCol, destRow, destCol)) return true;
        }
        return false;
    }
}


class PieceFactory {
    public static Piece createPiece(PieceType type, Color color) {
        return switch (type) {
            case KING -> new King(color);
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
            default -> throw new IllegalArgumentException("Invalid type");
        };
    }
}


class ChessBoard {
    private Piece[][] board = new Piece[8][8];

    public void placePiece(Piece piece, int row, int col) {
        board[row][col] = piece;
    }

    public boolean movePiece(int srcRow, int srcCol, int destRow, int destCol) {
        Piece piece = board[srcRow][srcCol];
        if (piece == null) return false;

        if (piece.canMove(srcRow, srcCol, destRow, destCol)) {
            board[destRow][destCol] = piece;
            board[srcRow][srcCol] = null;
            return true;
        }
        return false;
    }
}
