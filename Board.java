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
        this.grid = new Piece[ranks][files];
    }

    public void printBoard() {
        System.out.println();
        int ranks = this.grid.length;
        int files = this.grid[0].length;
        int k = ranks;
        for (int i = 0; i < ranks * 2 + 1; i++) {
            if (i % 2 != 0) {
                System.out.print(" " + k + " ");
                k--;
            } else System.out.print("   ");
            for (int j = 0; j < files; j++) {
                if (i == 0) {
                    if (j == 0) System.out.print("┌───");
                    else System.out.print("┬───");
                    if (j == files - 1) System.out.print("┐");
                    continue;
                }
                if (i == ranks * 2) {
                    if (j == 0) System.out.print("└───");
                    else System.out.print("┴───");
                    if (j == files - 1) System.out.print("┘");
                    continue;
                }
                if (i % 2 != 0) {
                    char piece;
                    Piece p = this.grid[i / 2][j];
                    if (p == null) piece = ' ';
                    else piece = p.getSymbol();
                    System.out.print("│ " + piece + " ");
                    if (j == files - 1) System.out.print("│");
                    continue;
                }
                if (j == 0) System.out.print("├───");
                else System.out.print("┼───");
                if (j == files - 1) System.out.print("┤");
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
        this.grid[rank][file] = piece;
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
