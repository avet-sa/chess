abstract class Piece {

    private final Color color;
    private final char symbol;

    public Piece(Color color, char symbol) {
        this.symbol = symbol;
        this.color = color;
    }

    public Color getColor() {
        return this.color;
    }

    public char getSymbol() {
        return color == Color.WHITE
            ? Character.toUpperCase(symbol)
            : Character.toLowerCase(symbol);
    }

    public abstract boolean isValidMove(int fromRank, int fromFile, int toRank, int toFile, Board board);
}
