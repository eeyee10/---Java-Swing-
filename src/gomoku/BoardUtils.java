package gomoku;

public class BoardUtils {
    public static final int[][] DIRECTIONS = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

    private BoardUtils() {
    }

    public static boolean isValidAndEmpty(Board board, int x, int y) {
        return board.isValidPosition(x, y) && board.getPieceAt(x, y) == Board.EMPTY;
    }
}
