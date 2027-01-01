import java.util.Scanner;

public class Game {

    public void run() {
        Board board = new Board(8, 8);
        boolean renderColor = true;
        BoardRenderer renderer = renderColor ? new ColoredBoardRenderer() : new GridBoardRenderer();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        board.setInitialPosition();
        Color currentTurn = Color.WHITE;
        String message = "";

        while (running) {
            clearScreen();
            renderer.render(board, "double");
            if (message.length() != 0) System.out.println(message);

            System.out.print("Input you next move for " + currentTurn + " (e2 e4): ");
            if (!scanner.hasNextLine()) {
                running = false;
                scanner.close();
                continue;
            }
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("q") || input.equals("quit")) {
                running = false;
                scanner.close();
                continue;
            }

            int[] move = parseMoveInput(input);
            if (move == null) {
                message = "Invalid format. Use algebraic notation (e.g. e2 e4).";
                continue;
            }

            if (board.movePiece(move[0], move[1], move[2], move[3], currentTurn)) {
                currentTurn = currentTurn == Color.WHITE ? Color.BLACK : Color.WHITE;
                message = input;

                if (board.needsPromotion(move[2], move[3])) {
                    char pieceChar;
                    do {
                        System.out.print("Promote the pawn into (Q/R/N/B): ");
                        String choice = scanner.nextLine().trim();
                        pieceChar = choice.isEmpty() ? ' ' : choice.charAt(0);
                    } while (!board.promotePawn(move[2], move[3], pieceChar));
                }

                if (board.isCheckmate(currentTurn)) {
                    clearScreen();
                    renderer.render(board, "double");
                    Color winner = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;
                    System.out.println("Checkmate! " + winner + " wins!");
                    running = false;
                } else if (board.isStalemate(currentTurn)) {
                    clearScreen();
                    renderer.render(board, "double");
                    System.out.println("Stalemate! It's a draw.");
                    running = false;
                } else if (board.isInCheck(currentTurn)) {
                    message = currentTurn + " is in check!";
                }
            }
        }
        scanner.close();
    }

    private int[] parseMoveInput(String input) {
        String[] params = input.split("\\s+");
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

    private void clearScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
}
