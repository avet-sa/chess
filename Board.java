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
        if (!piece.isValidMove(fromRank, fromFile, toRank, toFile, this)) {
            System.out.println("Invalid Move");
            return false;
        }

        if (piece instanceof Pawn) {
            int promotionRank = (piece.getColor() == Color.WHITE) ? 0 : 7;
            if (toRank == promotionRank) {
                this.grid[toRank][toFile] = new Queen(piece.getColor());
                return true;
            }
        }

        grid[fromRank][fromFile] = null;
        grid[toRank][toFile] = piece;
        
        if (isInCheck(piece.getColor())) {
            this.grid[fromRank][fromFile] = piece;
            this.grid[toRank][toFile] = target;
            System.out.println("Watch your king");
            return false;
        }
        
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
}
