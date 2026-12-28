public class Knight extends Piece {

    public Knight(Color color) {
        super(color, 'N');
    }

    @Override
    public boolean isValidMove(int fromRank, int fromFile, int toRank, int toFile, Board board) {
        int rankDiff = Math.abs(toRank - fromRank);
        int fileDiff = Math.abs(toFile - fromFile);
    
        return (rankDiff == 2 && fileDiff == 1) || (rankDiff == 1 && fileDiff == 2);
    }
}
