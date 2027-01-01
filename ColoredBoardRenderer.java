import java.util.Map;

public class ColoredBoardRenderer implements BoardRenderer {

    private static final String RESET       = "\u001B[0m";
    private static final String WHITE_PIECE = "\u001B[1;97m";
    private static final String BLACK_PIECE = "\033[1;38;2;0;0;0m";
    private static final String LIGHT_BG    = "\u001B[48;2;75;85;99m";
    // private static final String LIGHT_BG    = "\033[1;48;2;172;172;172m";
    private static final String DARK_BG     = "\u001B[48;2;31;41;55m";
    // private static final String DARK_BG     = "\033[48;2;75;115;153m";

    private static final Map<String, String[]> DOUBLE_BORDERS = Map.of(
        "corners", new String[] {"╔", "╗", "╚", "╝"},
        "horiz",   new String[] {"═══════"},
        "vert",    new String[] {"║"}
    );

    private static final Map<String, String[]> SINGLE_BORDERS = Map.of(
        "corners", new String[] {"┌", "┐", "└", "┘"},
        "horiz",   new String[] {"────────"},
        "vert",    new String[] {"│"}
    );

    @Override
    public void render(Board board, String borderStyle) {
        int size = board.getSize();
        Map<String, String[]> b = borderStyle.equals("double") ? DOUBLE_BORDERS : SINGLE_BORDERS;
        String[] corners = b.get("corners");
        String horiz = b.get("horiz")[0].repeat(size);
        String vert  = b.get("vert")[0];

        System.out.println();

        System.out.println("   " + corners[0] + horiz + corners[1]);

        for (int r = 0; r < size; r++) {
            for (int sub = 0; sub < 3; sub++) {
                String label = (sub == 1) ? (" " + (size - r) + " ") : "   ";
                System.out.print(label + vert);

                for (int c = 0; c < size; c++) {
                    String bg = (r + c) % 2 == 0 ? LIGHT_BG : DARK_BG;
                    if (sub == 1) {
                        Piece p = board.getPieceAt(r, c);
                        String cell = (p == null)
                            ? " "
                            : (p.getColor() == Color.WHITE ? WHITE_PIECE : BLACK_PIECE) + p.getSymbol();
                        System.out.print(bg + "   " + cell + "   " + RESET);
                    } else {
                        System.out.print(bg + "       " + RESET);
                    }
                }

                System.out.println(vert);
            }
        }
    
        System.out.println("   " + corners[2] + horiz + corners[3]);

        System.out.print("    ");
        for (int c = 0; c < size; c++) {
            System.out.print("   " + (char) ('a' + c) + "   ");
        }
        System.out.println("\n");
    }
}