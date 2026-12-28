public class Pawn extends Piece {

    public Pawn(Color color) {
        super(color, 'P');
    }

    @Override
    public boolean isValidMove(
        int fromRank,
        int fromFile,
        int toRank,
        int toFile,
        Board board
    ) {
        int dir = getColor() == Color.WHITE ? -1 : 1;
        int startRank = getColor() == Color.WHITE ? 6 : 2;

        int rankDiff = toRank - fromRank;
        int fileDiff = Math.abs(fromFile - toFile);

        Piece target = board.getPieceAt(toRank, toFile);

        if (fileDiff == 0 && rankDiff == dir && target == null) return true;

        if (
            fileDiff == 0 &&
            startRank == fromRank &&
            rankDiff == 2 * dir &&
            target == null &&
            board.getPieceAt(fromRank + dir, fromFile) == null
        ) return true;

        if (fileDiff == 1 && rankDiff == dir && target != null) return true;

        return false;
    }
}
