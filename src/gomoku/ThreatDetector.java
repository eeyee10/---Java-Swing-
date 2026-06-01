package gomoku;

import java.util.*;

public class ThreatDetector {
    private final Board board;

    public ThreatDetector(Board board) {
        this.board = board;
    }

    public ThreatResult detectAllThreats() {
        ThreatResult result = new ThreatResult();

        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            for (int j = 0; j < Board.BOARD_SIZE; j++) {
                int piece = board.getPieceAt(i, j);
                if (piece == Board.EMPTY) continue;

                boolean isPlayer = (piece == Board.PLAYER);
                for (int[] dir : BoardUtils.DIRECTIONS) {
                    PatternInfo pattern = analyzePattern(i, j, dir[0], dir[1], piece);

                    if (isPlayer) {
                        result.updatePlayerThreat(pattern);
                    } else {
                        result.updateAIThreat(pattern);
                    }
                }
            }
        }
        return result;
    }

    public List<String> detectThreatDescriptions() {
        List<String> threats = new ArrayList<>();
        Set<String> uniqueThreats = new HashSet<>();

        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            for (int j = 0; j < Board.BOARD_SIZE; j++) {
                int piece = board.getPieceAt(i, j);
                if (piece == Board.EMPTY) continue;

                String pieceName = (piece == Board.PLAYER) ? "你" : "AI";

                for (int[] dir : BoardUtils.DIRECTIONS) {
                    PatternInfo pattern = analyzePattern(i, j, dir[0], dir[1], piece);
                    String desc = generateThreatDescription(pieceName, pattern);

                    if (desc != null && !uniqueThreats.contains(desc)) {
                        uniqueThreats.add(desc);
                        threats.add(desc);
                    }
                }
            }
        }
        return threats;
    }

    private PatternInfo analyzePattern(int x, int y, int dx, int dy, int piece) {
        int count = 1;
        int block = 0;

        int px = x + dx, py = y + dy;
        while (board.isValidPosition(px, py) && board.getPieceAt(px, py) == piece) {
            count++;
            px += dx;
            py += dy;
        }
        if (!BoardUtils.isValidAndEmpty(board, px, py)) block++;

        int nx = x - dx, ny = y - dy;
        while (board.isValidPosition(nx, ny) && board.getPieceAt(nx, ny) == piece) {
            count++;
            nx -= dx;
            ny -= dy;
        }
        if (!BoardUtils.isValidAndEmpty(board, nx, ny)) block++;

        return new PatternInfo(count, block);
    }

    private String generateThreatDescription(String pieceName, PatternInfo pattern) {
        if (pattern.count >= 5) {
            return pieceName + "连五！";
        } else if (pattern.count == 4 && pattern.block == 0) {
            return " " + pieceName + "有活四！(必胜)";
        } else if (pattern.count == 4 && pattern.block == 1) {
            return " " + pieceName + "有冲四";
        } else if (pattern.count == 3 && pattern.block == 0) {
            return " " + pieceName + "有活三";
        } else if (pattern.count == 3 && pattern.block == 1) {
            return " " + pieceName + "有眠三";
        } else if (pattern.count == 2 && pattern.block == 0) {
            return " " + pieceName + "有活二";
        }
        return null;
    }

    public static class ThreatResult {
        public boolean playerLiveThree;
        public boolean playerLiveFour;
        public boolean playerRushFour;
        public boolean aiLiveThree;
        public boolean aiLiveFour;
        public boolean aiRushFour;

        public ThreatResult() {
            reset();
        }

        public void reset() {
            playerLiveThree = false;
            playerLiveFour = false;
            playerRushFour = false;
            aiLiveThree = false;
            aiLiveFour = false;
            aiRushFour = false;
        }

        public void updatePlayerThreat(PatternInfo pattern) {
            if (pattern.count >= 4 && pattern.block == 0) playerLiveFour = true;
            else if (pattern.count >= 4 && pattern.block == 1) playerRushFour = true;
            else if (pattern.count == 3 && pattern.block == 0) playerLiveThree = true;
        }

        public void updateAIThreat(PatternInfo pattern) {
            if (pattern.count >= 4 && pattern.block == 0) aiLiveFour = true;
            else if (pattern.count >= 4 && pattern.block == 1) aiRushFour = true;
            else if (pattern.count == 3 && pattern.block == 0) aiLiveThree = true;
        }
    }

    public static class PatternInfo {
        public final int count;
        public final int block;

        public PatternInfo(int count, int block) {
            this.count = count;
            this.block = block;
        }
    }
}
