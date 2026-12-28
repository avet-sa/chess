public class Main {

    public void main(String[] args) {
        int files = 8;
        int ranks = 8;
        Board board = new Board(ranks, files);
        board.setInitialPosition();
        board.printBoard("double");
    }
}
