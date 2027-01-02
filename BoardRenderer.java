import java.util.List;

public interface BoardRenderer {
    void render(Board board, String borderStyle);

    default void render(
        Board board,
        String borderStyle,
        int selectedRank,
        int selectedFile,
        List<int[]> legalMoves
    ) {
        render(board, borderStyle);
    }
}
