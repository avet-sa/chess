public class King extends Piece {
    
    public King(Color color) {
        super(color, 'K');
    }

    @Override
    public boolean isValidMove(int fromRank, int fromFile, int toRank, int toFile, Board board) {

        Piece target = board.getPieceAt(toRank, toFile);
        if (target != null && target.getColor() == this.getColor()) return false;

        return Math.abs(fromRank - toRank) <= 1 && Math.abs(fromFile - toFile) <= 1;
    }
}
