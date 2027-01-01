import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Board {

    //           3x3
    // 0    ┌───┬───┬───┐
    // 1  1 │ Q │ Q │ Q │
    // 2    ├───┼───┼───┤
    // 3  2 │ Q │ Q │ Q │
    // 4    ├───┼───┼───┤
    // 5  3 │ Q │ Q │ Q │
    // 6    └───┴───┴───┘
    //        a   b   c

    private Piece[][] grid;
    private final List<Move> history = new ArrayList<>();

    public Move getLastMove() {
        return history.isEmpty() ? null : history.getLast();
    }

    public List<Move> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public int getSize() {
        return grid.length;
    }

    public Board(int ranks, int files) {
        grid = new Piece[ranks][files];
    }

    public boolean movePiece(int fromRank, int fromFile, int toRank, int toFile, Color byColor) {
        Piece piece = this.grid[fromRank][fromFile];
        Piece target = this.grid[toRank][toFile];

        if (piece == null) {
            System.out.println("No piece at the starting square");
            return false;
        }
        if (byColor != piece.getColor()) {
            System.out.println("It is not your turn");
            return false;
        }
        if (fromRank == toRank && fromFile == toFile) {
            System.out.println("You moved the piece to the same square");
            return false;
        }
        if (target != null && piece.getColor() == target.getColor()) {
            System.out.println("You can't capture a piece of the same color");
            return false;
        }
        if (piece instanceof King && fromRank == toRank && Math.abs(toFile - fromFile) == 2) {
            if (canCastle(fromRank, fromFile, toFile, piece.getColor())) {
                castle(fromRank, fromFile, toFile, piece.getColor());
                history.add(new Move(fromRank, fromFile, toRank, toFile, piece, target));
                return true;
            }
            System.out.println("Illegal castle");
            return false;
        }
        if (canEnPassant(fromRank, fromFile, toRank, toFile, piece)) {
            Piece captured = grid[fromRank][toFile];
            enPassant(fromRank, fromFile, toRank, toFile, piece);
            history.add(new Move(fromRank, fromFile, toRank, toFile, piece, captured));
            return true;
        }
        if (!piece.isValidMove(fromRank, fromFile, toRank, toFile, this)) {
            System.out.println("Invalid Move");
            return false;
        }

        grid[fromRank][fromFile] = null;
        grid[toRank][toFile] = piece;

        if (isInCheck(piece.getColor())) {
            grid[fromRank][fromFile] = piece;
            grid[toRank][toFile] = target;
            System.out.println("Watch your king");
            return false;
        }

        piece.markMoved();
        history.add(new Move(fromRank, fromFile, toRank, toFile, piece, target));
        return true;
    }

    public boolean isSquareAttacked(int rank, int file, Color byColor) {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                Piece piece = grid[i][j];
                if (piece == null || piece.getColor() != byColor) continue;
                if (piece.isValidMove(i, j, rank, file, this)) return true;
            }
        }
        return false;
    }

    public boolean isInCheck(Color color) {
        Color enemyColor = color == Color.WHITE ? Color.BLACK : Color.WHITE;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] instanceof King && grid[i][j].getColor() == color)
                return isSquareAttacked(i, j, enemyColor);
            }
        }
        return false;
    }

    public boolean hasAnyLegalMoves(Color color) {
        for (int fromRank = 0; fromRank < grid.length; fromRank++) {
            for (int fromFile = 0; fromFile < grid[0].length; fromFile++) {
                Piece p = grid[fromRank][fromFile];
                if (p != null && p.getColor() == color && !getLegalMoves(fromRank, fromFile).isEmpty()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isCheckmate(Color color) {
        if (!hasAnyLegalMoves(color) && isInCheck(color)) return true;
        return false;
    }

    public boolean isStalemate(Color color) {
        if (!hasAnyLegalMoves(color) && !isInCheck(color)) return true;
        return false;
    }

    public Piece getPieceAt(int rank, int file) {
        return grid[rank][file];
    }

    public void placePiece(int rank, int file, Piece piece) {
        grid[rank][file] = piece;
    }

    public void setInitialPosition() {
        for (int i = 0; i < grid.length; i++) {
            placePiece(grid.length - 2, i, new Pawn(Color.WHITE));
            placePiece(1, i, new Pawn(Color.BLACK));
        }
        setupBackRank(0, Color.BLACK);
        setupBackRank(grid.length - 1, Color.WHITE);
    }

    public boolean needsPromotion(int rank, int file) {
        Piece piece = grid[rank][file];
        if (!(piece instanceof Pawn)) return false;
        int promoRank = (piece.getColor() == Color.WHITE) ? 0 : 7;
        return rank == promoRank;
    }

    public boolean promotePawn(int rank, int file, char intoPiece) {
        Piece piece = grid[rank][file];
        if (!(piece instanceof Pawn)) return false;

        Color color = piece.getColor();
        Piece promoted = switch (Character.toUpperCase(intoPiece)) {
            case 'Q' -> new Queen(color);
            case 'R' -> new Rook(color);
            case 'B' -> new Bishop(color);
            case 'N' -> new Knight(color);
            default  -> null;
        };

        if (promoted == null) return false;
        grid[rank][file] = promoted;
        return true;
    }

    public List<int[]> getLegalMoves(int fromRank, int fromFile) {
        List<int[]> legalMoves = new ArrayList<int[]>();
        Piece piece = grid[fromRank][fromFile];
        if (piece == null) {
            return legalMoves;
        }
        Color color = piece.getColor();

        for (int toRank = 0; toRank < grid.length; toRank++) {
            for (int toFile = 0; toFile < grid[0].length; toFile++) {
                if (fromRank == toRank && fromFile == toFile) {
                    continue;
                }

                Piece target = grid[toRank][toFile];
                if (target != null && target.getColor() == color) {
                    continue;
                }

                boolean enPassant = canEnPassant(fromRank, fromFile, toRank, toFile, piece);
                if (!enPassant && !piece.isValidMove(fromRank, fromFile, toRank, toFile, this)) {
                    continue;
                }

                grid[fromRank][fromFile] = null;
                grid[toRank][toFile] = piece;
                Piece capturedEP = null;
                if (enPassant) {
                    capturedEP = grid[fromRank][toFile];
                    grid[fromRank][toFile] = null;
                }

                boolean stillInCheck = isInCheck(color);
                grid[fromRank][fromFile] = piece;
                grid[toRank][toFile] = target;
                if (enPassant) {
                    grid[fromRank][toFile] = capturedEP;
                }

                if (!stillInCheck) legalMoves.add(new int[] {toRank, toFile});
            }
        }
        
        if (piece instanceof King && !piece.hasMoved() && !isInCheck(color)) {
            if (canCastle(fromRank, fromFile, fromFile + 2, color)) {
                legalMoves.add(new int[] { fromRank, fromFile + 2 });
            }
            if (canCastle(fromRank, fromFile, fromFile - 2, color)) {
                legalMoves.add(new int[] { fromRank, fromFile - 2 });
            }
        }

        return legalMoves;
    }

    private void setupBackRank(int row, Color color) {
        Piece[] pieces = {
            new Rook(color),
            new Knight(color),
            new Bishop(color),
            new Queen(color),
            new King(color),
            new Bishop(color),
            new Knight(color),
            new Rook(color),
        };
        for (int i = 0; i < pieces.length; i++) {
            placePiece(row, i, pieces[i]);
        }
    }

    private boolean canCastle(int rank, int fromFile, int toFile, Color color) {
        Piece king = grid[rank][fromFile];
        if (king.hasMoved() || isInCheck(color)) return false;

        boolean kingside = toFile > fromFile;
        int rookFromFile = kingside ? 7 : 0;
        int step         = kingside ? 1 : -1;

        Piece rook = grid[rank][rookFromFile];
        if (!(rook instanceof Rook) || rook.getColor() != color || rook.hasMoved()) return false;

        for (int file = fromFile + step; file != rookFromFile; file += step) {
            if (grid[rank][file] != null) return false;
        }

        Color enemy = (color == Color.WHITE) ? Color.BLACK : Color.WHITE;
        if (isSquareAttacked(rank, fromFile + step, enemy) || isSquareAttacked(rank, toFile, enemy)) return false;

        return true;
    }

    private void castle(int rank, int fromFile, int toFile, Color color) {
        if (!canCastle(rank, fromFile, toFile, color)) return;

        Piece king = grid[rank][fromFile];

        boolean kingside = toFile > fromFile;
        int rookFromFile = kingside ? 7 : 0;
        int rookToFile   = kingside ? 5 : 3;

        Piece rook = grid[rank][rookFromFile];

        grid[rank][fromFile] = null;
        grid[rank][toFile] = king;
        grid[rank][rookFromFile] = null;
        grid[rank][rookToFile] = rook;

        king.markMoved();
        rook.markMoved();
    }

    private boolean canEnPassant(int fromRank, int fromFile, int toRank, int toFile, Piece piece) {
        if (!(piece instanceof Pawn)) return false;
        Color color = piece.getColor();
        int dir = (color == Color.WHITE) ? -1 : 1;
        if (toRank - fromRank != dir || Math.abs(toFile - fromFile) != 1) return false;
        if (grid[toRank][toFile] != null) return false;

        Move last = getLastMove();
        if (last == null || !(last.movedPiece instanceof Pawn)) return false;

        if (Math.abs(last.toRank - last.fromRank) == 2 && last.toRank == fromRank && last.toFile == toFile) {
            Piece target = grid[fromRank][toFile];
            grid[toRank][toFile] = piece;
            grid[fromRank][toFile] = null;
            grid[fromRank][fromFile] = null;

            if (isInCheck(color)) {
                grid[fromRank][fromFile] = piece;
                grid[fromRank][toFile] = target;
                grid[toRank][toFile] = null;
                return false;
            }

            grid[fromRank][fromFile] = piece;
            grid[fromRank][toFile] = target;
            grid[toRank][toFile] = null;

            return true;
        }

        return false;
    }

    private void enPassant(int fromRank, int fromFile, int toRank, int toFile, Piece piece) {
        if (canEnPassant(fromRank, fromFile, toRank, toFile, piece)) {
            grid[toRank][toFile] = piece;
            grid[fromRank][toFile] = null;
            grid[fromRank][fromFile] = null;
            piece.markMoved();
        }
    }
}
