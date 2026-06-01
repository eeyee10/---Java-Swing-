package gomoku;

/**
 * 五子棋棋盘数据模型 - 升级版
 * 负责存储棋盘状态和实现核心游戏规则
 * 优化：新增setPieceEmpty方法、移动记录支持、代码规范化
 */
public class Board {
    // 棋盘常量
    public static final int BOARD_SIZE = 15;
    public static final int EMPTY = 0;
    public static final int PLAYER = 1;  // 黑棋(玩家)
    public static final int AI_PIECE = 2; // 白棋(AI)

    private final int[][] board;

    // 移动历史记录（用于多步悔棋）
    private java.util.Stack<int[]> moveHistory;

    public Board() {
        board = new int[BOARD_SIZE][BOARD_SIZE];
        moveHistory = new java.util.Stack<>();
        init();
    }

    /**
     * 初始化棋盘为全空，并清空历史记录
     */
    public void init() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = EMPTY;
            }
        }
        moveHistory.clear();
    }

    /**
     * 检查坐标是否在棋盘范围内
     */
    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < BOARD_SIZE && y >= 0 && y < BOARD_SIZE;
    }

    /**
     * 落子（仅当位置为空时成功），并记录到历史
     * @return 落子是否成功
     */
    public boolean placePiece(int x, int y, int piece) {
        if (!isValidPosition(x, y) || board[x][y] != EMPTY) {
            return false;
        }
        board[x][y] = piece;
        // 记录到历史栈
        moveHistory.push(new int[]{x, y, piece});
        return true;
    }

    /**
     * 直接设置棋盘位置（用于AI临时评估，不做合法性检查）
     * 不记录到历史（用于Alpha-Beta搜索中的临时落子）
     */
    public void setPiece(int x, int y, int piece) {
        if (isValidPosition(x, y)) {
            board[x][y] = piece;
        }
    }

    /**
     * 清除指定位置的棋子（设置为空）
     * 用于AI搜索中的撤销操作
     */
    public void setPieceEmpty(int x, int y) {
        if (isValidPosition(x, y)) {
            board[x][y] = EMPTY;
        }
    }

    /**
     * 获取指定位置的棋子
     */
    public int getPieceAt(int x, int y) {
        return isValidPosition(x, y) ? board[x][y] : -1;
    }

    /**
     * 检查指定位置落子后是否获胜
     */
    public boolean checkWin(int x, int y, int piece) {
        // 四个检查方向：水平、垂直、主对角线、副对角线
        int[][] dirs = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        for (int[] dir : dirs) {
            int count = 1;
            // 正方向延伸
            for (int step = 1; step <= 4; step++) {
                int nx = x + dir[0] * step;
                int ny = y + dir[1] * step;
                if (!isValidPosition(nx, ny) || board[nx][ny] != piece) break;
                count++;
            }
            // 负方向延伸
            for (int step = 1; step <= 4; step++) {
                int nx = x - dir[0] * step;
                int ny = y - dir[1] * step;
                if (!isValidPosition(nx, ny) || board[nx][ny] != piece) break;
                count++;
            }
            if (count >= 5) return true;
        }
        return false;
    }

    /**
     * 检查棋盘是否已满（平局）
     */
    public boolean isFull() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) return false;
            }
        }
        return true;
    }

    // ==================== 悔棋相关方法 ====================

    /**
     * 撤销最后一步棋
     * @return 是否成功撤销（如果没有历史记录则返回false）
     */
    public boolean undoLastMove() {
        if (moveHistory.isEmpty()) {
            return false;
        }
        int[] lastMove = moveHistory.pop();
        board[lastMove[0]][lastMove[1]] = EMPTY;
        return true;
    }

    /**
     * 撤销多步棋（用于多步悔棋）
     * @param steps 要撤销的步数
     * @return 实际撤销的步数
     */
    public int undoMoves(int steps) {
        int undone = 0;
        for (int i = 0; i < steps && !moveHistory.isEmpty(); i++) {
            int[] lastMove = moveHistory.pop();
            board[lastMove[0]][lastMove[1]] = EMPTY;
            undone++;
        }
        return undone;
    }

    /**
     * 获取移动历史记录数量
     */
    public int getMoveCount() {
        return moveHistory.size();
    }

    /**
     * 获取最后一步移动信息 [x, y, piece]
     * 如果没有历史返回null
     */
    public int[] getLastMove() {
        if (moveHistory.isEmpty()) {
            return null;
        }
        return moveHistory.peek();
    }

    /**
     * 复制当前棋盘状态（用于AI搜索时的快照）
     * @return 棋盘状态的深拷贝二维数组
     */
    public int[][] copyBoard() {
        int[][] copy = new int[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, BOARD_SIZE);
        }
        return copy;
    }
}
