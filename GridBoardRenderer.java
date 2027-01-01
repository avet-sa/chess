import java.util.Map;

public class GridBoardRenderer implements BoardRenderer {

    private static final String RESET       = "\u001B[0m";
    private static final String WHITE_PIECE = "\u001B[1;97m";
    private static final String BLACK_PIECE = "\u001B[1;33m";
    private static final String LIGHT_BG    = "\u001B[48;5;240m";
    private static final String DARK_BG     = "\u001B[48;5;236m";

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

    @Override
    public void render(Board board, String borderStyle) {
        int size = board.getSize();
        Map<String, String[]> b = borderStyle.equals("double") ? DOUBLE_BORDERS : SINGLE_BORDERS;
        String sep = b.get("separator")[0];

        String midLine = buildBorderLine(b.get("middle"), size);

        StringBuilder sb = new StringBuilder(1024);
        sb.append('\n');

        sb.append("   ").append(buildBorderLine(b.get("top"), size)).append('\n');

        for (int r = 0; r < size; r++) {
            sb.append(' ').append(size - r).append(' ');
            for (int c = 0; c < size; c++) {
                String bg = (r + c) % 2 == 0 ? LIGHT_BG : DARK_BG;
                Piece p = board.getPieceAt(r, c);
                sb.append(sep).append(bg).append(' ');
                if (p == null) {
                    sb.append(' ');
                } else {
                    sb.append(p.getColor() == Color.WHITE ? WHITE_PIECE : BLACK_PIECE)
                      .append(p.getSymbol());
                }
                sb.append(' ').append(RESET);
            }
            sb.append(sep).append('\n');

            if (r < size - 1) {
                sb.append("   ").append(midLine).append('\n');
            }
        }

        sb.append("   ").append(buildBorderLine(b.get("bottom"), size)).append('\n');

        sb.append("     ");
        for (int c = 0; c < size; c++) {
            sb.append((char) ('a' + c)).append("   ");
        }
        sb.append("\n\n");

        System.out.print(sb);
    }

    private String buildBorderLine(String[] parts, int size) {
        return parts[0] + parts[1].repeat(size - 1) + parts[2];
    }
}
