import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.HashMap;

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
            if (castle(fromRank, fromFile, toFile, piece.getColor())) {
                history.add(new Move(fromRank, fromFile, toRank, toFile, piece, target));
                return true;
            }
            System.out.println("Illegal castle");
            return false;
        }
        if (enPassant(fromRank, fromFile, toRank, toFile, piece)) {
            history.add(new Move(fromRank, fromFile, toRank, toFile, piece, target));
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
                Piece piece = grid[fromRank][fromFile];
                if (piece == null || piece.getColor() != color) continue; // skip enemy pieces
                
                for (int toRank = 0; toRank < grid.length; toRank++) {
                    for (int toFile = 0; toFile < grid[0].length; toFile++) {
                        if (fromRank == toRank && fromFile == toFile) continue; // skip pairs (e2 e2)
                        Piece target = grid[toRank][toFile];
                        if (target != null && target.getColor() == color) continue; // skip ally pieces
                        if (!piece.isValidMove(fromRank, fromFile, toRank, toFile, this)) continue; // skip invalid moves

                        grid[fromRank][fromFile] = null;           // | move a piece to a square, check if
                        grid[toRank][toFile] = piece;              // | its check and put it back
                        boolean stillInCheck = isInCheck(color);   // |
                        grid[fromRank][fromFile] = piece;          // |
                        grid[toRank][toFile] = target;             // |

                        if (!stillInCheck) return true; 
                        // true only if there's at least one move that doesn't result in a check
                    }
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

    public void printBoard(String borderStyle) {
        HashMap<String, String[]> doubleBorders = new HashMap<String, String[]>();
        HashMap<String, String[]> singleBorders = new HashMap<String, String[]>();

        doubleBorders.put("top",    new String[] {"╔═══", "╦═══", "╗"});
        doubleBorders.put("middle", new String[] {"╠═══", "╬═══", "╣"});
        doubleBorders.put("bottom", new String[] {"╚═══", "╩═══", "╝"});
        doubleBorders.put("separator", new String[] {"║"});

        singleBorders.put("top",    new String[] {"┌───", "┬───", "┐"});
        singleBorders.put("middle", new String[] {"├───", "┼───", "┤"});
        singleBorders.put("bottom", new String[] {"└───", "┴───", "┘"});
        singleBorders.put("separator", new String[] {"│"});

        HashMap<String, String[]> currentBorders = borderStyle.equals("double") ? doubleBorders : singleBorders;

        System.out.println();
        int ranks = grid.length;
        int files = grid[0].length;
        int k = ranks;
        for (int i = 0; i < ranks * 2 + 1; i++) {
            if (i % 2 != 0) {
                System.out.print(" " + k + " ");
                k--;
            } else System.out.print("   ");
            for (int j = 0; j < files; j++) {
                if (i == 0) {
                    if (j == 0) System.out.print(currentBorders.get("top")[0]);
                    else System.out.print(currentBorders.get("top")[1]);
                    if (j == files - 1) System.out.print(currentBorders.get("top")[2]);
                    continue;
                }
                if (i == ranks * 2) {
                    if (j == 0) System.out.print(currentBorders.get("bottom")[0]);
                    else System.out.print(currentBorders.get("bottom")[1]);
                    if (j == files - 1) System.out.print(currentBorders.get("bottom")[2]);
                    continue;
                }
                if (i % 2 != 0) {
                    char piece;
                    Piece p = grid[i / 2][j];
                    if (p == null) piece = ' ';
                    else piece = p.getSymbol();
                    System.out.print(currentBorders.get("separator")[0] + " " + piece + " ");
                    if (j == files - 1) System.out.print(currentBorders.get("separator")[0]);
                    continue;
                }
                if (j == 0) System.out.print(currentBorders.get("middle")[0]);
                else System.out.print(currentBorders.get("middle")[1]);
                if (j == files - 1) System.out.print(currentBorders.get("middle")[2]);
            }
            System.out.println("");
        }
        System.out.print("     ");
        for (char file = 'a'; file < 'a' + files; file++) {
            System.out.print(file + "   ");
        }
        System.out.println("\n");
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

    private boolean castle(int rank, int fromFile, int toFile, Color color) {
        Piece king = grid[rank][fromFile];
        if (king.hasMoved() || isInCheck(color)) return false;

        boolean kingside = toFile > fromFile;
        int rookFromFile = kingside ? 7 : 0;
        int rookToFile   = kingside ? 5 : 3;
        int step         = kingside ? 1 : -1;

        Piece rook = grid[rank][rookFromFile];
        if (!(rook instanceof Rook) || rook.getColor() != color || rook.hasMoved()) return false;

        for (int file = fromFile + step; file != rookToFile; file += step) {
            if (grid[rank][file] != null) return false;
        }

        Color enemy = (color == Color.WHITE) ? Color.BLACK : Color.WHITE;
        if (isSquareAttacked(rank, fromFile + step, enemy) || isSquareAttacked(rank, toFile, enemy)) return false;

        grid[rank][fromFile] = null;
        grid[rank][toFile] = king;
        grid[rank][rookFromFile] = null;
        grid[rank][rookToFile] = rook;
        
        king.markMoved();
        rook.markMoved();
        return true;
    }

    private boolean enPassant(int fromRank, int fromFile, int toRank, int toFile, Piece piece) {
        if (!(piece instanceof Pawn)) return false;
        int dir = (piece.getColor() == Color.WHITE) ? -1 : 1;
        if (toRank - fromRank != dir || Math.abs(toFile - fromFile) != 1) return false;
        if (grid[toRank][toFile] != null) return false;

        Move last = getLastMove();
        if (last == null || !(last.movedPiece instanceof Pawn)) return false;
        
        if (Math.abs(last.toRank - last.fromRank) == 2 && last.toRank == fromRank && last.toFile == toFile) {
            Piece target = grid[fromRank][toFile];
            grid[toRank][toFile] = piece;
            grid[fromRank][toFile] = null;
            grid[fromRank][fromFile] = null;
            
            if (isInCheck(piece.getColor())) {
                grid[fromRank][fromFile] = piece;
                grid[fromRank][toFile] = target;
                return false;
            }
            
            return true;
        }
        
        return false;
    }
}
