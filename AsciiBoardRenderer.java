import java.util.Map;

public class AsciiBoardRenderer implements BoardRenderer {

    private static final String RESET       = "\u001B[0m";
    private static final String WHITE_PIECE = "\u001B[1;97m"; // bold bright white
    private static final String BLACK_PIECE = "\u001B[1;33m"; // bold gold/yellow
    private static final String LIGHT_BG    = "\u001B[48;5;240m";
    private static final String DARK_BG     = "\u001B[48;5;236m";

    @Override
    public void render(Board board, String borderStyle) {
        int ranks = board.getSize();
        int files = board.getSize();
        Map<String, String[]> currentBorders = borderStyle.equals("double") ? DOUBLE_BORDERS : SINGLE_BORDERS;
    
        System.out.println();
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
                    String bg = ((i / 2) + j) % 2 == 0 ? LIGHT_BG : DARK_BG;
                    Piece p = board.getPieceAt(i / 2, j);
                    String cell = (p == null)
                        ? " "
                        : (p.getColor() == Color.WHITE ? WHITE_PIECE : BLACK_PIECE) + p.getSymbol();
                    System.out.print(currentBorders.get("separator")[0] + bg + " " + cell + " " + RESET);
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
    private static final Map<String, String[]> DOUBLE_BORDERS = Map.of(
        "top",       new String[] {"╔═══", "╦═══", "╗"},
        "middle",    new String[] {"╠═══", "╬═══", "╣"},
        "bottom",    new String[] {"╚═══", "╩═══", "╝"},
        "separator", new String[] {"║"}
    );
    
    private static final Map<String, String[]> SINGLE_BORDERS = Map.of(
        "top",       new String[] {"┌───", "┬───", "┐"},
        "middle",    new String[] {"├───", "┼───", "┤"},
        "bottom",    new String[] {"└───", "┴───", "┘"},
        "separator", new String[] {"│"}
    );
}