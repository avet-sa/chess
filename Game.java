import java.util.Scanner;

public class Game {

    public void run() {
        Board board = new Board(8, 8);
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        board.setInitialPosition();
        String turn = "white";

        while (running) {
            board.printBoard("double");

            System.out.print("Input you next move for " + turn + " (1 2 4 5): ");
            String input = scanner.nextLine();
            System.out.println(input);
            String[] params = input.split(" ");

            board.movePiece(
                Integer.parseInt(params[0]),
                Integer.parseInt(params[1]),
                Integer.parseInt(params[2]),
                Integer.parseInt(params[3])
            );

            turn = turn.equals("white") ? "black" : "white";
        }

        scanner.close();
    }
}
