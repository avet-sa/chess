abstract class Piece {

    private final Color color;
    private final char symbol;
    private boolean hasMoved = false;
    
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

    public boolean hasMoved() {
        return hasMoved;
    }
    
    public void markMoved() {
        this.hasMoved = true;
    }

    public abstract boolean isValidMove(int fromRank, int fromFile, int toRank, int toFile, Board board);
}
