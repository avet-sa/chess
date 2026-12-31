public class Move {
    public final int fromRank, fromFile, toRank, toFile;
    public final Piece movedPiece;
    public final Piece capturedPiece;

    public Move(int fromRank, int fromFile, int toRank, int toFile, Piece movedPiece, Piece capturedPiece) {
        this.fromRank = fromRank;
        this.fromFile = fromFile;
        this.toRank = toRank;
        this.toFile = toFile;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
    }
}