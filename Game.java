import java.util.Scanner;
import java.util.List;

public class Game {

    public void run() {
        Board board = new Board(8, 8);
        boolean renderColor = true;
        BoardRenderer renderer = renderColor ? new ColoredBoardRenderer() : new GridBoardRenderer();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        board.setInitialPosition();
        board.placePiece(3, 7, new Queen(Color.WHITE));
        Color currentTurn = Color.WHITE;
        String message = "";

        while (running) {
            clearScreen();
            renderer.render(board, "double");
            if (!message.isEmpty()) System.out.println(message);

            System.out.print("Input you next move for " + currentTurn + " (e2 e4, or e2 to select): ");
            if (!scanner.hasNextLine()) break;
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("q") || input.equals("quit")) break;

            String[] params = input.split("\\s+");

            if (params.length == 1) {
                int[] from = parseSquare(params[0]);
                if (from == null) {
                    message = "Invalid format. Use algebraic notation (e.g. e2 e4).";
                    continue;
                }

                Piece selected = board.getPieceAt(from[0], from[1]);
                if (selected == null || selected.getColor() != currentTurn) {
                    message = "Select one of your own pieces.";
                    continue;
                }

                List<int[]> legalMoves = board.getLegalMoves(from[0], from[1]);
                clearScreen();
                renderer.render(board, "double", from[0], from[1], legalMoves);
                System.out.print("Move " + params[0] + " to (or Enter to cancel): ");
                if (!scanner.hasNextLine()) break;

                String dest = scanner.nextLine().trim().toLowerCase();
                int to[] = parseSquare(dest);
                if (to == null) {
                    message = "Selection cancelled.";
                    continue;
                }

                if (board.movePiece(from[0], from[1], to[0], to[1], currentTurn)) {
                    message = params[0] + " " + dest;
                    currentTurn = switchTurn(currentTurn);
                    running = handlePostMove(board, renderer, scanner, to[0], to[1], currentTurn);
                    if (running && board.isInCheck(currentTurn)) message = currentTurn + " is in check!";
                } else {
                    message = "Illegal move.";
                }
                continue;
            }

            if (params.length == 2) {
                int[] from = parseSquare(params[0]);
                int[] to = parseSquare(params[1]);
                if (from == null || to == null) {
                    message = "Invalid format. Use algebraic notation (e.g. e2 e4).";
                    continue;
                }

                if (board.movePiece(from[0], from[1], to[0], to[1], currentTurn)) {
                    message = input;
                    currentTurn = switchTurn(currentTurn);
                    running = handlePostMove(board, renderer, scanner, to[0], to[1], currentTurn);
                    if (running && board.isInCheck(currentTurn)) {
                        message = currentTurn + " is in check!";
                    }
                }
                continue;
            }

            message = "Invalid format. Use algebraic notation (e.g. e2 e4).";
        }
        scanner.close();
    }

    private boolean handlePostMove(
        Board board,
        BoardRenderer renderer,
        Scanner scanner,
        int toRank,
        int toFile,
        Color nextTurn
    ) {
        if (board.needsPromotion(toRank, toFile)) {
            char pieceChar;
            do {
                System.out.print("Promote the pawn into (Q/R/N/B): ");
                String choice = scanner.nextLine().trim();
                pieceChar = choice.isEmpty() ? ' ' : choice.charAt(0);
            } while (!board.promotePawn(toRank, toFile, pieceChar));
        }

        if (board.isCheckmate(nextTurn)) {
            clearScreen();
            renderer.render(board, "double");
            System.out.println("Checkmate! " + switchTurn(nextTurn) + " wins!");
            return false;
        } else if (board.isStalemate(nextTurn)) {
            clearScreen();
            renderer.render(board, "double");
            System.out.println("Stalemate! It's a draw.");
            return false;
        } 
        return true;
    }

    private Color switchTurn(Color color) {
        return color == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    private int[] parseSquare(String square) {
        if (square.length() != 2) return null;
        int rank = 8 - (square.charAt(1) - '0');
        int file = square.charAt(0) - 'a';
        if (file < 0 || file > 7 || rank < 0 || rank > 7) return null;
        return new int[] { rank, file };
    }

    private void clearScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
}
