public class Queen extends Piece {

    public Queen(Color color) {
        super(color, 'Q');
    }

    @Override
    public boolean isValidMove(int fromRank, int fromFile, int toRank, int toFile, Board board) {
        boolean isStraight = (fromRank == toRank || fromFile == toFile);
        boolean isDiagonal = (Math.abs(fromRank - toRank) == Math.abs(fromFile - toFile));
        
        if (!isStraight && !isDiagonal) {
            return false;
        }
        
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
