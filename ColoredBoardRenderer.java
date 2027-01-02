import java.util.List;
import java.util.Map;

public class ColoredBoardRenderer implements BoardRenderer {

    @Override
    public void render(Board board, String borderStyle) {
        render(board, borderStyle, -1, -1, null);
    }

    private static final String RESET       = "\u001B[0m";
    private static final String WHITE_PIECE = "\u001B[1;38;2;248;250;252m";
    private static final String BLACK_PIECE = "\u001B[1;38;2;3;7;18m";
    private static final String LIGHT_BG    = "\u001B[48;2;75;85;99m";
    private static final String DARK_BG     = "\u001B[48;2;31;41;55m";
    

    private static final String SELECTED_DARK_BG  = "\u001B[48;2;38;81;110m";
    private static final String SELECTED_LIGHT_BG = "\u001B[48;2;118;150;170m";
    private static final String DOT_LIGHT_COLOR   = "\u001B[1;38;2;148;163;184m";
    private static final String DOT_DARK_COLOR    = "\u001B[1;38;2;3;7;18m";
    private static final String CAPTURE_BG        = "\u001B[48;2;129;43;43m";

    private static final Map<String, String[]> DOUBLE_BORDERS = Map.of(
        "corners", new String[] {"╔", "╗", "╚", "╝"},
        "horiz",   new String[] {"═══════"},
        "vert",    new String[] {"║"}
    );

    private static final Map<String, String[]> SINGLE_BORDERS = Map.of(
        "corners", new String[] {"┌", "┐", "└", "┘"},
        "horiz",   new String[] {"───────"},
        "vert",    new String[] {"│"}
    );


    @Override
    public void render(Board board, String borderStyle, int selectedRank, int selectedFile, List<int[]> legalMoves) {
        int size = board.getSize();
        boolean[][] isLegalAt = new boolean[size][size];

        if (legalMoves != null) {
            for (int[] m: legalMoves) {
                isLegalAt[m[0]][m[1]] = true;
            }
        }

        Map<String, String[]> b = borderStyle.equals("double") ? DOUBLE_BORDERS : SINGLE_BORDERS;
        String[] corners = b.get("corners");
        String horiz = b.get("horiz")[0].repeat(size);
        String vert  = b.get("vert")[0];
        Piece selectedPiece = (selectedRank >= 0 && selectedFile >= 0)
            ? board.getPieceAt(selectedRank, selectedFile)
            : null;
        String dotColor = (selectedPiece != null && selectedPiece.getColor() == Color.WHITE)
            ? DOT_LIGHT_COLOR
            : DOT_DARK_COLOR;

        System.out.println();

        System.out.println("   " + corners[0] + horiz + corners[1]);

        for (int r = 0; r < size; r++) {
            for (int sub = 0; sub < 3; sub++) {
                String label = (sub == 1) ? (" " + (size - r) + " ") : "   ";
                System.out.print(label + vert);

                for (int c = 0; c < size; c++) {
                    Piece p = board.getPieceAt(r, c);
                    boolean isLight = (r + c) % 2 == 0;
                    boolean isSelected = (r == selectedRank && c == selectedFile);
                    boolean canMoveHere = isLegalAt[r][c];

                    String bg = isSelected
                        ? (isLight ? SELECTED_LIGHT_BG : SELECTED_DARK_BG)
                        : (canMoveHere && p != null)
                            ? CAPTURE_BG
                            : (isLight ? LIGHT_BG : DARK_BG);
                    if (sub == 1) {
                        String cell = (p == null)
                            ? (canMoveHere ? (dotColor + "o") : " ")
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
