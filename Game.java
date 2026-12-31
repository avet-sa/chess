import java.util.Scanner;

public class Game {

    public void run() {
        Board board = new Board(8, 8);
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        board.setInitialPosition();
        Color currentTurn = Color.WHITE;

        while (running) {
            board.printBoard("double");

            System.out.print(
                "Input you next move for " + currentTurn + " (e2 e4): "
            );
            String input = scanner.nextLine().trim();

            if (input.equals("q") || input.equals("quit")) {
                running = false;
                scanner.close();
                continue;
            }

            int[] move = parseMoveInput(input);
            if (move == null) {
                System.out.println(
                    "Invalid format. Use algebraic notation (e.g. e2 e4)."
                );
                continue;
            }

            if (board.movePiece(move[0], move[1], move[2], move[3], currentTurn)) {
                currentTurn = currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
                System.out.println(input);

                if (board.isCheckmate(currentTurn)) {
                    board.printBoard("double");
                    Color winner = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;
                    System.out.println("Checkmate! " + winner + " wins!");
                    running = false;
                } else if (board.isStalemate(currentTurn)) {
                    board.printBoard("double");
                    System.out.println("Stalemate! It's a draw.");
                    running = false;
                } else if (board.isInCheck(currentTurn)) {
                    System.out.println(currentTurn + " is in check!");
                }
            }
        }
        scanner.close();
    }

    private int[] parseMoveInput(String input) {
        String[] params = input.trim().toLowerCase().split("\\s+");
        if (
            params.length != 2 ||
            params[0].length() != 2 ||
            params[1].length() != 2
        ) {
            return null;
        }
        int fromFile = params[0].charAt(0) - 'a';
        int fromRank = 8 - (params[0].charAt(1) - '0');
        int toFile = params[1].charAt(0) - 'a';
        int toRank = 8 - (params[1].charAt(1) - '0');
        if (
            fromFile < 0 ||
            fromFile > 7 ||
            fromRank < 0 ||
            fromRank > 7 ||
            toFile < 0 ||
            toFile > 7 ||
            toRank < 0 ||
            toRank > 7
        ) {
            return null;
        }
        return new int[] { fromRank, fromFile, toRank, toFile };
    }
}
