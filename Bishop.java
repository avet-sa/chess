public class Bishop extends Piece {

    public Bishop(Color color) {
        super(color, 'B');
    }

	@Override
	public boolean isValidMove(int fromRank, int fromFile, int toRank, int toFile, Board board) {
		if (Math.abs(fromRank - toRank) != Math.abs(fromFile - toFile)) return false;

	    int dRank = Integer.compare(toRank, fromRank);
        int dFile = Integer.compare(toFile, fromFile);

        int r = fromRank + dRank;
        int f = fromFile + dFile;

        while (r != toRank || f != toFile) {
            if (board.getPieceAt(r, f) != null) {
                return false;
            }
            r += dRank;
            f += dFile;
        }
        return true;
	}
}
