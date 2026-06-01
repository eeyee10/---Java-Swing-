package gomoku;

import java.awt.Point;
import java.util.*;

/**
 * 五子棋AI决策类 - 升级版
 * 集成Alpha-Beta剪枝算法 + 优化的评估函数 + 智能搜索范围
 * 参考GitHub开源项目: cstackess/Gobang, rockzhai/AI-Wuziqi
 */
public class GomokuAI {
    // ==================== 难度枚举 ====================
    public enum Difficulty {
        EASY(1, "简单"),       // 贪心算法（原版）
        MEDIUM(2, "普通"),     // 2层Minimax
        HARD(4, "困难"),        // 4层Alpha-Beta
        EXPERT(6, "专家");      // 6层深度搜索

        private final int searchDepth;
        private final String displayName;

        Difficulty(int searchDepth, String displayName) {
            this.searchDepth = searchDepth;
            this.displayName = displayName;
        }

        public int getSearchDepth() { return searchDepth; }
        public String getDisplayName() { return displayName; }
    }

    // ==================== 棋型评分常量（参考cstackess/Gobang精确评分体系） ====================
    private static final int WIN_SCORE = 10000000;     // 连五（必胜）
    private static final int LIVE_FOUR = 1000000;      // 活四（必胜）
    private static final int RUSH_FOUR = 100000;       // 冲四（眠四）
    private static final int LIVE_THREE = 50000;       // 活三
    private static final int SLEEP_THREE = 5000;       // 眠三
    private static final int LIVE_TWO = 2000;          // 活二
    private static final int SLEEP_TWO = 200;          // 眠二
    private static final int LIVE_ONE = 100;           // 活一
    private static final int POSITION_WEIGHT = 10;     // 位置权重基数

    // 防守系数：防守权重 = 进攻权重 * 防守系数
    private static final double DEFENSE_FACTOR = 0.95;

    // Alpha-Beta剪枝相关
    private static final int MAX_SCORE = Integer.MAX_VALUE - 1;
    private static final int MIN_SCORE = Integer.MIN_VALUE + 1;

    private final Board board;
    private Difficulty currentDifficulty = Difficulty.MEDIUM;

    // ==================== 分数统计成员变量 ====================
    private int playerTotalScore = 0;
    private int aiTotalScore = 0;
    private int lastPlayerBoardScore = 0;
    private int lastAIBoardScore = 0;

    public GomokuAI(Board board) {
        this.board = board;
    }

    // ==================== 公共接口方法 ====================

    /**
     * 设置AI难度
     */
    public void setDifficulty(Difficulty difficulty) {
        this.currentDifficulty = difficulty;
    }

    /**
     * 获取当前难度
     */
    public Difficulty getDifficulty() {
        return currentDifficulty;
    }

    /**
     * 获取AI最佳落子位置（根据难度自动选择算法）
     * @return 最佳落子点，无空位时返回null
     */
    public Point getBestMove() {
        List<Point> candidates = getCandidateMoves();
        if (candidates.isEmpty()) return null;

        switch (currentDifficulty) {
            case EASY:
                return getBestMoveGreedy(candidates);
            case MEDIUM:
                return getBestMoveMinimax(2);
            case HARD:
                return getBestMoveAlphaBeta(4);
            case EXPERT:
                return getBestMoveAlphaBeta(6);
            default:
                return getBestMoveGreedy(candidates);
        }
    }

    // ==================== 算法1: 贪心算法（简单模式/原版优化） ====================

    /**
     * 贪心算法：单步评估，但使用优化的候选位置和评估函数
     * 优化点：只搜索已有棋子附近 + 位置权重 + 精确棋型识别
     */
    private Point getBestMoveGreedy(List<Point> candidates) {
        int bestScore = -1;
        List<Point> bestMoves = new ArrayList<>();

        for (Point p : candidates) {
            int attackScore = evaluatePosition(p.x, p.y, Board.AI_PIECE);
            int defenseScore = (int) (evaluatePosition(p.x, p.y, Board.PLAYER) * DEFENSE_FACTOR);
            int positionBonus = getPositionWeight(p.x, p.y);
            int totalScore = attackScore + defenseScore + positionBonus;

            if (totalScore > bestScore) {
                bestScore = totalScore;
                bestMoves.clear();
                bestMoves.add(p);
            } else if (totalScore == bestScore) {
                bestMoves.add(p);
            }
        }

        if (bestMoves.isEmpty()) return null;
        return bestMoves.get((int) (Math.random() * bestMoves.size()));
    }

    // ==================== 算法2: Minimax算法（中等难度） ====================

    /**
     * Minimax极大极小算法（无剪枝）
     * @param depth 搜索深度
     */
    private Point getBestMoveMinimax(int depth) {
        List<Point> candidates = getCandidateMoves();
        if (candidates.isEmpty()) return null;

        int bestScore = MIN_SCORE;
        Point bestMove = candidates.get(0);

        for (Point p : candidates) {
            board.setPiece(p.x, p.y, Board.AI_PIECE);  // 修复：使用setPiece不记录历史
            int score = minimax(depth - 1, false, MIN_SCORE, MAX_SCORE);
            board.setPieceEmpty(p.x, p.y);

            if (score > bestScore) {
                bestScore = score;
                bestMove = p;
            }
        }

        return bestMove;
    }

    /**
     * Minimax递归函数
     */
    private int minimax(int depth, boolean isMaximizing, int alpha, int beta) {
        // 终止条件：达到深度或有人获胜
        if (depth == 0) {
            return evaluateBoard(Board.AI_PIECE) - evaluateBoard(Board.PLAYER);
        }

        List<Point> candidates = getCandidateMoves();
        if (candidates.isEmpty()) {
            return evaluateBoard(Board.AI_PIECE) - evaluateBoard(Board.PLAYER);
        }

        if (isMaximizing) {
            int maxEval = MIN_SCORE;
            for (Point p : candidates) {
                board.setPiece(p.x, p.y, Board.AI_PIECE);  // 修复：使用setPiece
                int eval = minimax(depth - 1, false, alpha, beta);
                board.setPieceEmpty(p.x, p.y);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break; // 简单的Alpha-Beta检查
            }
            return maxEval;
        } else {
            int minEval = MAX_SCORE;
            for (Point p : candidates) {
                board.setPiece(p.x, p.y, Board.PLAYER);   // 修复：使用setPiece
                int eval = minimax(depth - 1, true, alpha, beta);
                board.setPieceEmpty(p.x, p.y);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    // ==================== 算法3: Alpha-Beta剪枝（困难/专家模式） ====================

    /**
     * Alpha-Beta剪枝算法（核心算法，参考GitHub cstackess/Gobang实现）
     * 时间复杂度从O(b^d)降至O(b^(d/2))，性能提升显著
     *
     * @param depth 搜索深度（4-6层推荐）
     * @return 最佳落子点
     */
    private Point getBestMoveAlphaBeta(int depth) {
        List<Point> candidates = getCandidateMovesSorted();
        if (candidates.isEmpty()) return null;

        int bestScore = MIN_SCORE;
        Point bestMove = candidates.get(0);

        for (Point p : candidates) {
            board.setPiece(p.x, p.y, Board.AI_PIECE);  // 修复：使用setPiece不记录历史

            // 检查是否直接获胜
            if (board.checkWin(p.x, p.y, Board.AI_PIECE)) {
                board.setPieceEmpty(p.x, p.y);
                return p; // 直接获胜，无需继续搜索
            }

            int score = alphaBeta(depth - 1, MIN_SCORE, MAX_SCORE, false);
            board.setPieceEmpty(p.x, p.y);

            if (score > bestScore) {
                bestScore = score;
                bestMove = p;
            }
        }

        return bestMove;
    }

    /**
     * Alpha-Beta剪枝递归核心（参考rockzhai/AI-Wuziqi实现）
     *
     * @param depth 剩余搜索深度
     * @param alpha Alpha值（当前Max节点最佳下界）
     * @param beta Beta值（当前Min节点最佳上界）
     * @param isMaximizing 是否为最大化节点（AI回合）
     * @return 当前局面的评估分数
     */
    private int alphaBeta(int depth, int alpha, int beta, boolean isMaximizing) {
        // 终止条件1：达到搜索深度
        if (depth == 0) {
            return evaluateBoardTotal();
        }

        List<Point> candidates = getCandidateMoves();

        // 终止条件2：无可用落子位置
        if (candidates.isEmpty()) {
            return evaluateBoardTotal();
        }

        // 终止条件3：快速胜负检测（剪枝优化）
        int quickWin = checkQuickWin();
        if (quickWin != 0) {
            return quickWin * (depth + 1); // 越早发现得分越高
        }

        if (isMaximizing) {
            // AI回合：试图最大化分数
            int maxEval = MIN_SCORE;
            for (Point p : candidates) {
                board.setPiece(p.x, p.y, Board.AI_PIECE);  // 修复：使用setPiece
                int eval = alphaBeta(depth - 1, alpha, beta, false);
                board.setPieceEmpty(p.x, p.y);

                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);

                // Alpha-Beta剪枝：如果当前值>=beta，则Min节点不会选择此分支
                if (beta <= alpha) {
                    break; // 剪枝！
                }
            }
            return maxEval;
        } else {
            // 玩家回合：试图最小化分数
            int minEval = MAX_SCORE;
            for (Point p : candidates) {
                board.setPiece(p.x, p.y, Board.PLAYER);   // 修复：使用setPiece
                int eval = alphaBeta(depth - 1, alpha, beta, true);
                board.setPieceEmpty(p.x, p.y);

                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);

                // Alpha-Beta剪枝：如果当前值<=alpha，则Max节点不会选择此分支
                if (beta <= alpha) {
                    break; // 剪枝！
                }
            }
            return minEval;
        }
    }

    // ==================== 核心优化：智能候选位置生成 ====================

    /**
     * 获取候选落子位置（关键性能优化！）
     * 只考虑已有棋子周围2格范围内的空位，大幅减少搜索空间
     * 从225个格子降至通常20-50个候选位置
     *
     * 参考：GitHub开源项目的"邻居搜索"策略
     */
    private List<Point> getCandidateMoves() {
        Set<Point> candidates = new LinkedHashSet<>();
        boolean hasPieces = false;

        // 如果棋盘为空，返回中心点
        int center = Board.BOARD_SIZE / 2;
        if (board.getPieceAt(center, center) == Board.EMPTY) {
            candidates.add(new Point(center, center));
            return new ArrayList<>(candidates);
        }

        // 遍历所有已有棋子，收集其周围的空位
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            for (int j = 0; j < Board.BOARD_SIZE; j++) {
                if (board.getPieceAt(i, j) != Board.EMPTY) {
                    hasPieces = true;
                    // 添加周围2格范围内的空位
                    for (int di = -2; di <= 2; di++) {
                        for (int dj = -2; dj <= 2; dj++) {
                            int ni = i + di;
                            int nj = j + dj;
                            if (board.isValidPosition(ni, nj) &&
                                board.getPieceAt(ni, nj) == Board.EMPTY) {
                                candidates.add(new Point(ni, nj));
                            }
                        }
                    }
                }
            }
        }

        // 如果没有任何棋子（理论上不应该发生），返回中心
        if (!hasPieces && candidates.isEmpty()) {
            candidates.add(new Point(center, center));
        }

        return new ArrayList<>(candidates);
    }

    /**
     * 获取排序后的候选位置（进一步优化剪枝效率）
     * 使用简单的启发式排序：优先评估高分位置
     * 排序好的候选列表可以让Alpha-Beta更早触发剪枝
     */
    private List<Point> getCandidateMovesSorted() {
        List<Point> candidates = getCandidateMoves();

        // 对候选位置进行初步排序（杀手指向优先）
        candidates.sort((p1, p2) -> {
            int score1 = evaluatePositionQuick(p1.x, p1.y);
            int score2 = evaluatePositionQuick(p2.x, p2.y);
            return score2 - score1; // 降序排列
        });

        return candidates;
    }

    /**
     * 快速评估（用于排序，使用统一的方向评估）
     */
    private int evaluatePositionQuick(int x, int y) {
        int attack = evaluatePosition(x, y, Board.AI_PIECE);
        int defense = evaluatePosition(x, y, Board.PLAYER);
        return attack + defense;
    }

    // ==================== 统一评估函数 ====================

    private int evaluatePosition(int x, int y, int piece) {
        board.setPiece(x, y, piece);
        int totalScore = 0;

        for (int[] dir : BoardUtils.DIRECTIONS) {
            totalScore += evaluateDirection(x, y, dir[0], dir[1], piece);
        }

        board.setPieceEmpty(x, y);
        return totalScore;
    }

    /**
     * 统一的单方向评估函数（精确棋型匹配）
     * 区分：活四/冲四、活三/眠三、活二/眠二等细粒度棋型
     */
    private int evaluateDirection(int x, int y, int dx, int dy, int piece) {
        int count = 1;
        int block = 0;

        // 正向扫描
        int px = x + dx, py = y + dy;
        while (board.isValidPosition(px, py) && board.getPieceAt(px, py) == piece) {
            count++;
            px += dx;
            py += dy;
        }
        if (!BoardUtils.isValidAndEmpty(board, px, py)) block++;

        // 反向扫描
        int nx = x - dx, ny = y - dy;
        while (board.isValidPosition(nx, ny) && board.getPieceAt(nx, ny) == piece) {
            count++;
            nx -= dx;
            ny -= dy;
        }
        if (!BoardUtils.isValidAndEmpty(board, nx, ny)) block++;

        // 根据棋型和封锁情况评分
        if (count >= 5) return WIN_SCORE;

        switch (count) {
            case 4:
                if (block == 0) return LIVE_FOUR;      // 活四 _XXXX_
                if (block == 1) return RUSH_FOUR;     // 冲四 XXXX_ 或 _XXXX
                break;
            case 3:
                if (block == 0) return LIVE_THREE;     // 活三 _XXX_
                if (block == 1) return SLEEP_THREE;   // 眠三
                break;
            case 2:
                if (block == 0) return LIVE_TWO;       // 活二
                if (block == 1) return SLEEP_TWO;      // 眠二
                break;
            case 1:
                if (block == 0) return LIVE_ONE;       // 活一
                break;
        }

        return 0;
    }

    // ==================== 整体棋盘评估（用于Alpha-Beta叶子节点） ====================

    /**
     * 评估整个棋盘对某方的优势
     */
    private int evaluateBoard(int piece) {
        int score = 0;
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            for (int j = 0; j < Board.BOARD_SIZE; j++) {
                if (board.getPieceAt(i, j) == piece) {
                    score += evaluateExistingPiece(i, j, piece);
                }
            }
        }
        return score;
    }

    /**
     * 评估已有棋子的价值（带位置权重）
     */
    private int evaluateExistingPiece(int x, int y, int piece) {
        int baseScore = 0;

        for (int[] dir : BoardUtils.DIRECTIONS) {
            baseScore += evaluateDirection(x, y, dir[0], dir[1], piece);
        }

        // 加入位置权重（中心位置更有价值）
        return baseScore + getPositionWeight(x, y) / 10;
    }

    /**
     * 综合评估（AI总分 - 玩家总分）
     * 用于Alpha-Beta的叶子节点评估
     */
    private int evaluateBoardTotal() {
        int aiScore = evaluateBoard(Board.AI_PIECE);
        int playerScore = evaluateBoard(Board.PLAYER);
        return aiScore - playerScore;
    }

    /**
     * 快速胜负检测（用于提前终止搜索）
     * @return AI胜返回正值，玩家胜返回负值，无胜负返回0
     */
    private int checkQuickWin() {
        // 检查AI是否获胜
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            for (int j = 0; j < Board.BOARD_SIZE; j++) {
                if (board.getPieceAt(i, j) == Board.AI_PIECE) {
                    if (board.checkWin(i, j, Board.AI_PIECE)) {
                        return WIN_SCORE;
                    }
                }
                if (board.getPieceAt(i, j) == Board.PLAYER) {
                    if (board.checkWin(i, j, Board.PLAYER)) {
                        return -WIN_SCORE;
                    }
                }
            }
        }
        return 0;
    }

    // ==================== 辅助方法 ====================

    /**
     * 计算位置权重（中心位置加分，参考围棋"金角银边草肚皮"策略）
     * 越靠近中心，位置价值越高
     */
    private int getPositionWeight(int x, int y) {
        int centerX = Board.BOARD_SIZE / 2;
        int centerY = Board.BOARD_SIZE / 2;
        int distanceToCenter = Math.abs(x - centerX) + Math.abs(y - centerY);
        int maxDistance = centerX + centerY;
        return ((maxDistance - distanceToCenter) * POSITION_WEIGHT);
    }

    // ==================== 分数统计接口（用于UI显示） ====================

    /**
     * 根据棋型长度和两端开放情况返回对应分数（用于分数统计显示）
     */
    private int scoreByPattern(int len, boolean leftOpen, boolean rightOpen) {
        if (len >= 5) return WIN_SCORE;
        if (len == 4 && leftOpen && rightOpen) return LIVE_FOUR;
        if (len == 4 && (leftOpen ^ rightOpen)) return RUSH_FOUR;
        if (len == 3 && leftOpen && rightOpen) return LIVE_THREE;
        if (len == 3 && (leftOpen ^ rightOpen)) return SLEEP_THREE;
        if (len == 2 && leftOpen && rightOpen) return LIVE_TWO;
        if (len == 2 && (leftOpen ^ rightOpen)) return SLEEP_TWO;
        return len == 1 ? LIVE_ONE : 0;
    }

    /**
     * 计算指定玩家当前整个棋盘的总棋型分数（无重复计算）
     */
    private int calculateTotalBoardScore(int piece) {
        int totalScore = 0;

        // 1. 水平方向（从左到右）
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            for (int j = 0; j < Board.BOARD_SIZE; j++) {
                if (board.getPieceAt(i, j) == piece) {
                    if (j == 0 || board.getPieceAt(i, j - 1) != piece) {
                        int len = 1;
                        int k = j + 1;
                        while (k < Board.BOARD_SIZE && board.getPieceAt(i, k) == piece) {
                            len++;
                            k++;
                        }
                        boolean leftOpen = (j > 0) && (board.getPieceAt(i, j - 1) == Board.EMPTY);
                        boolean rightOpen = (k < Board.BOARD_SIZE) && (board.getPieceAt(i, k) == Board.EMPTY);
                        totalScore += scoreByPattern(len, leftOpen, rightOpen);
                    }
                }
            }
        }

        // 2. 垂直方向（从上到下）
        for (int j = 0; j < Board.BOARD_SIZE; j++) {
            for (int i = 0; i < Board.BOARD_SIZE; i++) {
                if (board.getPieceAt(i, j) == piece) {
                    if (i == 0 || board.getPieceAt(i - 1, j) != piece) {
                        int len = 1;
                        int k = i + 1;
                        while (k < Board.BOARD_SIZE && board.getPieceAt(k, j) == piece) {
                            len++;
                            k++;
                        }
                        boolean topOpen = (i > 0) && (board.getPieceAt(i - 1, j) == Board.EMPTY);
                        boolean bottomOpen = (k < Board.BOARD_SIZE) && (board.getPieceAt(k, j) == Board.EMPTY);
                        totalScore += scoreByPattern(len, topOpen, bottomOpen);
                    }
                }
            }
        }

        // 3-4. 对角线方向（简化实现，保持性能）
        totalScore += calculateDiagonalScore(piece);

        return totalScore;
    }

    /**
     * 计算对角线方向的分数
     */
    private int calculateDiagonalScore(int piece) {
        int score = 0;

        // 正斜方向（\）
        for (int start = 0; start < Board.BOARD_SIZE; start++) {
            score += scanDiagonal(start, 0, 1, 1, piece);
            if (start > 0) score += scanDiagonal(0, start, 1, 1, piece);
        }

        // 反斜方向（/）
        for (int start = 0; start < Board.BOARD_SIZE; start++) {
            score += scanDiagonal(start, Board.BOARD_SIZE - 1, 1, -1, piece);
            if (start > 0) score += scanDiagonal(0, Board.BOARD_SIZE - 1 - start, 1, -1, piece);
        }

        return score;
    }

    /**
     * 扫描单条对角线
     */
    private int scanDiagonal(int startX, int startY, int dx, int dy, int piece) {
        int score = 0;
        int x = startX, y = startY;

        while (x < Board.BOARD_SIZE && y >= 0 && y < Board.BOARD_SIZE) {
            if (board.getPieceAt(x, y) == piece) {
                // 检查是否是连续棋型的起始点
                int prevX = x - dx, prevY = y - dy;
                if (!board.isValidPosition(prevX, prevY) || board.getPieceAt(prevX, prevY) != piece) {
                    int len = 0;
                    int tempX = x, tempY = y;
                    while (tempX < Board.BOARD_SIZE && tempY >= 0 && tempY < Board.BOARD_SIZE &&
                           board.getPieceAt(tempX, tempY) == piece) {
                        len++;
                        tempX += dx;
                        tempY += dy;
                    }

                    boolean openStart = board.isValidPosition(prevX, prevY) &&
                                       board.getPieceAt(prevX, prevY) == Board.EMPTY;
                    boolean openEnd = board.isValidPosition(tempX, tempY) &&
                                     board.getPieceAt(tempX, tempY) == Board.EMPTY;
                    score += scoreByPattern(len, openStart, openEnd);
                }
            }
            x += dx;
            y += dy;
        }

        return score;
    }

    // ==================== 对外调用的分数统计接口 ====================

    public void onPlayerMove(int x, int y) {
        int currentBoardScore = calculateTotalBoardScore(Board.PLAYER);
        int scoreIncrement = currentBoardScore - lastPlayerBoardScore;
        playerTotalScore += scoreIncrement;
        lastPlayerBoardScore = currentBoardScore;
    }

    public void onAIMove(int x, int y) {
        int currentBoardScore = calculateTotalBoardScore(Board.AI_PIECE);
        int scoreIncrement = currentBoardScore - lastAIBoardScore;
        aiTotalScore += scoreIncrement;
        lastAIBoardScore = currentBoardScore;
    }

    /**
     * 悔棋后重新计算分数（关键修复！）
     * 由于悔棋会移除棋子，必须重新计算当前棋盘的实际分数
     * 而不是简单地回退增量（因为可能撤销多步）
     */
    public void recalculateScoresAfterUndo() {
        // 重新计算当前棋盘双方的总分
        lastPlayerBoardScore = calculateTotalBoardScore(Board.PLAYER);
        playerTotalScore = lastPlayerBoardScore;

        lastAIBoardScore = calculateTotalBoardScore(Board.AI_PIECE);
        aiTotalScore = lastAIBoardScore;
    }

    public void resetScores() {
        playerTotalScore = 0;
        aiTotalScore = 0;
        lastPlayerBoardScore = 0;
        lastAIBoardScore = 0;
    }

    public int getPlayerTotalScore() {
        return playerTotalScore;
    }

    public int getAITotalScore() {
        return aiTotalScore;
    }
}
