public class Main {

    public void main(String[] args) {
        int files = 8;
        int ranks = 8;
        Board board = new Board(ranks, files);
        // board.setInitialPosition();
        Rook rook = new Rook(Color.WHITE);
        board.placePiece(0, 4, rook);
        board.movePiece(0, 4, 1, 4);
        board.printBoard("double");
    }
}
