package gomoku;

import javax.swing.*;
import java.awt.*;
import com.formdev.flatlaf.FlatIntelliJLaf;

public class GomokuGame extends JFrame {
    private final Board board;
    private final GomokuAI ai;
    private final ThreatDetector threatDetector;
    private GameBoardPanel gameBoardPanel;
    private JLabel statusLabel;
    private JPanel photoPanel;
    private JLabel characterPhotoLabel;
    private AIAnalysisPanel analysisPanel;

    private AyanamiDialogSystem dialogSystem;
    private AyanamiDialogPanel dialogPanel;

    private AyanamiDialogSystem.GameState gameState;

    private boolean gameOver;
    private int currentPlayer;

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    private JComboBox<GomokuAI.Difficulty> difficultyComboBox;

    public GomokuGame() {
        setTitle("爱音五子棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        board = new Board();
        ai = new GomokuAI(board);
        threatDetector = new ThreatDetector(board);
        gameOver = false;
        currentPlayer = Board.PLAYER;

        dialogSystem = new AyanamiDialogSystem();
        gameState = new AyanamiDialogSystem.GameState();

        initUI();
        pack();
        setSize(920, 780);
        setLocationRelativeTo(null);
        setVisible(true);

        dialogPanel.showScene(AyanamiDialogSystem.DialogScene.GAME_START);
    }

    private void initUI() {
        gameBoardPanel = new GameBoardPanel(board, this);

        statusLabel = new JLabel("您的回合 (黑棋)");
        statusLabel.setFont(UIConstants.FONT_BOLD_16);
        statusLabel.setForeground(UIConstants.TEXT_DARK);

        JButton regretButton = new JButton("悔棋");
        JButton multiRegretButton = new JButton("多步悔棋");
        JButton newGameButton = new JButton("新游戏");

        regretButton.setToolTipText("撤销上一步（玩家+AI各一步）");
        multiRegretButton.setToolTipText("撤销多步棋");
        newGameButton.setToolTipText("重新开始游戏");

        regretButton.addActionListener(e -> regretGame());
        multiRegretButton.addActionListener(e -> showMultiRegretDialog());
        newGameButton.addActionListener(e -> restartGame());

        difficultyComboBox = new JComboBox<>(GomokuAI.Difficulty.values());
        difficultyComboBox.setSelectedItem(GomokuAI.Difficulty.MEDIUM);
        difficultyComboBox.setFont(UIConstants.FONT_PLAIN_12);
        difficultyComboBox.setToolTipText("选择AI难度等级");
        difficultyComboBox.addActionListener(e -> {
            GomokuAI.Difficulty selected = (GomokuAI.Difficulty) difficultyComboBox.getSelectedItem();
            if (selected != null) {
                ai.setDifficulty(selected);
                updateStatusWithDifficulty();

                gameState.difficultyChanged = true;
                dialogPanel.updateFromGameState(gameState);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        buttonPanel.add(new JLabel("AI难度:"));
        buttonPanel.add(difficultyComboBox);
        buttonPanel.add(regretButton);
        buttonPanel.add(multiRegretButton);
        buttonPanel.add(newGameButton);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        statusPanel.add(buttonPanel, BorderLayout.EAST);

        photoPanel = new JPanel(new BorderLayout());
        photoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        photoPanel.setPreferredSize(new Dimension(220, 0));
        photoPanel.setLayout(new BoxLayout(photoPanel, BoxLayout.Y_AXIS));

        JLabel photoLabelW = new JLabel("爱音的状态");
        photoLabelW.setFont(UIConstants.FONT_BOLD_16);
        photoLabelW.setForeground(UIConstants.ACCENT_PINK);
        photoLabelW.setHorizontalAlignment(SwingConstants.CENTER);

        ImageIcon iconCommon = getIcon(1);
        characterPhotoLabel = new SquareImageLabel(iconCommon, 160);
        characterPhotoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.photoPanel = photoPanel;

        dialogPanel = new AyanamiDialogPanel(dialogSystem);
        dialogPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        analysisPanel = new AIAnalysisPanel(ai, board);
        analysisPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        analysisPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        analysisPanel.setPreferredSize(new Dimension(0, Short.MAX_VALUE));

        JPanel topPanel = createCharacterTopPanel(photoLabelW);
        assembleRightPanel(topPanel);

        add(gameBoardPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
        add(photoPanel, BorderLayout.EAST);
    }

    private JPanel createCharacterTopPanel(JLabel titleLabel) {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(UIConstants.PANEL_BG_LIGHT);
        topPanel.add(titleLabel);
        topPanel.add(Box.createVerticalStrut(8));
        topPanel.add(characterPhotoLabel);
        topPanel.add(Box.createVerticalStrut(12));
        return topPanel;
    }

    private void assembleRightPanel(JPanel topPanel) {
        photoPanel.add(topPanel);
        photoPanel.add(Box.createVerticalStrut(8));
        photoPanel.add(dialogPanel);
        photoPanel.add(Box.createVerticalStrut(8));
        photoPanel.add(analysisPanel);
    }

    /**
     * 处理玩家落子请求
     */
    public void handlePlayerMove(int row, int col) {
        if (gameOver) {
            statusLabel.setText("不要嘛～再玩一会儿啦，就一会儿!");
            return;
        }
        if (currentPlayer != Board.PLAYER) {
            statusLabel.setText("请等待爱音落子...");
            return;
        }
        if (!board.placePiece(row, col, Board.PLAYER)) {
            return; // 落子失败（位置无效或已被占用）
        }

        ai.onPlayerMove(row, col);
        dialogSystem.onMove(board.getMoveCount());  // 更新对话系统步数

        // 启动玩家落子动画
        gameBoardPanel.startPieceAnimation(row, col, Board.PLAYER);
        gameBoardPanel.setLastMove(row, col);
        gameBoardPanel.repaint();

        // 检查玩家是否获胜
        if (board.checkWin(row, col, Board.PLAYER)) {
            gameOver = true;
            characterPhotoLabel.setIcon(getIcon(5));
            gameState.playerWon = true;
            dialogPanel.updateFromGameState(gameState);  // 触发胜利对话
            showGameOver("诶～输了？真的假的？下次绝对赢给你看！");
            return;
        }
        // 检查平局
        if (board.isFull()) {
            gameOver = true;
            gameState.isDraw = true;
            dialogPanel.updateFromGameState(gameState);  // 触发平局对话
            showGameOver("居然平手，看来你也挺有一套的嘛！");
            return;
        }

        if (Math.random() < 0.4) {
            dialogPanel.showScene(AyanamiDialogSystem.DialogScene.PLAYER_MOVE);
        }

        updateThreatState();
        gameState.moveCount = board.getMoveCount();
        dialogPanel.updateFromGameState(gameState);

        currentPlayer = Board.AI_PIECE;
        statusLabel.setText("AI 思考中 ... (" + ai.getDifficulty().getDisplayName() + ")");
        statusLabel.setForeground(UIConstants.STATUS_AI_THINKING);

        dialogPanel.showScene(AyanamiDialogSystem.DialogScene.AI_THINKING);

        SwingUtilities.invokeLater(this::handleAIMove);
    }

    /**
     * 处理AI落子
     */
    private void handleAIMove() {
        if (gameOver || currentPlayer != Board.AI_PIECE) return;

        long startTime = System.currentTimeMillis();

        Point bestMove = ai.getBestMove();

        long thinkTime = System.currentTimeMillis() - startTime;

        if (bestMove == null) {
            if (board.isFull()) {
                gameOver = true;
                showGameOver("居然平手，看来你也挺有一套的嘛！");
            }
            return;
        }

        board.placePiece(bestMove.x, bestMove.y, Board.AI_PIECE);
        ai.onAIMove(bestMove.x, bestMove.y);

        // 启动AI落子动画
        gameBoardPanel.startPieceAnimation(bestMove.x, bestMove.y, Board.AI_PIECE);
        gameBoardPanel.setLastMove(bestMove.x, bestMove.y);
        gameBoardPanel.repaint();

        // 更新AI分析面板
        analysisPanel.updateAnalysis(thinkTime);

        // 检查AI是否获胜
        if (board.checkWin(bestMove.x, bestMove.y, Board.AI_PIECE)) {
            gameOver = true;
            characterPhotoLabel.setIcon(getIcon(2));
            gameState.aiWon = true;
            dialogPanel.updateFromGameState(gameState);  // 触发AI胜利对话
            showGameOver("哼，理所当然的结果而已～");
            return;
        }
        // 检查平局
        if (board.isFull()) {
            gameOver = true;
            gameState.isDraw = true;
            dialogPanel.updateFromGameState(gameState);  // 触发平局对话
            showGameOver("居然平手，看来你也挺有一套的嘛！");
            return;
        }

        if (Math.random() < 0.5) {
            dialogPanel.showScene(AyanamiDialogSystem.DialogScene.AI_MOVE);
        }

        updateThreatState();
        gameState.moveCount = board.getMoveCount();
        dialogPanel.updateFromGameState(gameState);

        currentPlayer = Board.PLAYER;
        updateStatusWithDifficulty();
        statusLabel.setForeground(UIConstants.STATUS_PLAYER_TURN);
    }

    /**
     * 更新状态栏（包含难度和分数信息）
     */
    private void updateStatusWithDifficulty() {
        String diffName = ai.getDifficulty().getDisplayName();
        statusLabel.setText(String.format("您的回合 (黑棋) [%s] 趋势分数 ~ %d : %d",
                          diffName,
                          ai.getPlayerTotalScore(),
                          ai.getAITotalScore()));
    }

    private void updateThreatState() {
        ThreatDetector.ThreatResult threats = threatDetector.detectAllThreats();
        gameState.playerLiveThree = threats.playerLiveThree;
        gameState.playerLiveFour = threats.playerLiveFour;
        gameState.playerRushFour = threats.playerRushFour;
        gameState.aiLiveThree = threats.aiLiveThree;
        gameState.aiLiveFour = threats.aiLiveFour;
        gameState.aiRushFour = threats.aiRushFour;
    }

    private void showGameOver(String message) {
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "游戏结束", JOptionPane.INFORMATION_MESSAGE);
    }

    private void restartGame() {
        ai.resetScores();
        board.init();
        gameOver = false;
        currentPlayer = Board.PLAYER;
        statusLabel.setText("您的回合 (黑棋)");
        characterPhotoLabel.setIcon(getIcon(1));
        statusLabel.setForeground(UIConstants.STATUS_PLAYER_TURN);
        gameBoardPanel.clearLastMove();
        gameBoardPanel.repaint();
        analysisPanel.reset();
        dialogPanel.reset();
        gameState.reset();
        gameState.isNewGame = true;
        dialogPanel.updateFromGameState(gameState);
    }

    /**
     * 单步悔棋（撤销玩家+AI各一步）
     */
    private void regretGame() {
        if (board.getMoveCount() < 2) {
            JOptionPane.showMessageDialog(this,
                "没有足够的历史记录可以悔棋！",
                "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 撤销AI的一步
        board.undoLastMove();
        // 撤销玩家的一步
        board.undoLastMove();

        gameOver = false;
        currentPlayer = Board.PLAYER;

        // 关键修复：重新计算AI分数统计（同步悔棋后的实际棋盘状态）
        ai.recalculateScoresAfterUndo();

        updateStatusWithDifficulty();
        statusLabel.setForeground(UIConstants.STATUS_PLAYER_TURN);

        // 更新最后落子标记
        int[] lastMove = board.getLastMove();
        if (lastMove != null) {
            gameBoardPanel.setLastMove(lastMove[0], lastMove[1]);
        } else {
            gameBoardPanel.clearLastMove();
        }
        gameBoardPanel.repaint();

        // 触发悔棋对话（新增！）
        gameState.isRegret = true;
        gameState.regretCount = 1;
        dialogPanel.updateFromGameState(gameState);
    }

    /**
     * 显示多步悔棋对话框（新增功能！）
     */
    private void showMultiRegretDialog() {
        if (board.getMoveCount() < 2) {
            JOptionPane.showMessageDialog(this,
                "没有足够的历史记录可以悔棋！\n当前步数: " + board.getMoveCount(),
                "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 创建自定义对话框
        JPanel panel = new JPanel(new GridLayout(3, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel infoLabel = new JLabel(String.format(
            "当前总步数: %d 步\n最多可撤销: %d 步（玩家+AI各一半）",
            board.getMoveCount(),
            (board.getMoveCount() / 2) * 2
        ));
        infoLabel.setFont(UIConstants.FONT_PLAIN_12);
        panel.add(infoLabel);

        JTextField stepsField = new JTextField("2");
        stepsField.setFont(UIConstants.FONT_PLAIN_14);
        panel.add(stepsField);

        JLabel hintLabel = new JLabel("输入要撤销的回合数（每回合=玩家+AI各一步）");
        hintLabel.setFont(UIConstants.FONT_PLAIN_11);
        hintLabel.setForeground(Color.GRAY);
        panel.add(hintLabel);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "多步悔棋",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                int rounds = Integer.parseInt(stepsField.getText().trim());
                if (rounds <= 0) {
                    JOptionPane.showMessageDialog(this, "请输入大于0的数字！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int maxRounds = board.getMoveCount() / 2;
                if (rounds > maxRounds) {
                    rounds = maxRounds;
                    JOptionPane.showMessageDialog(this,
                        "已自动调整为最大可撤销数: " + rounds + " 回合",
                        "提示", JOptionPane.INFORMATION_MESSAGE);
                }

                // 执行多步撤销（每回合=2步）
                int totalSteps = rounds * 2;
                board.undoMoves(totalSteps);

                gameOver = false;
                currentPlayer = Board.PLAYER;

                // 关键修复：重新计算AI分数统计（同步悔棋后的实际棋盘状态）
                ai.recalculateScoresAfterUndo();

                updateStatusWithDifficulty();
                statusLabel.setForeground(UIConstants.STATUS_PLAYER_TURN);

                // 更新最后落子标记
                int[] lastMove = board.getLastMove();
                if (lastMove != null) {
                    gameBoardPanel.setLastMove(lastMove[0], lastMove[1]);
                } else {
                    gameBoardPanel.clearLastMove();
                }
                gameBoardPanel.repaint();

                // 触发多步悔棋对话（新增！）
                gameState.isRegret = true;
                gameState.regretCount = rounds;
                dialogPanel.updateFromGameState(gameState);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "请输入有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        // 设置FlatLaf现代化主题
        try {
            UIManager.setLookAndFeel(new FlatIntelliJLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Swing组件必须在事件调度线程中创建
        SwingUtilities.invokeLater(GomokuGame::new);
    }

    public ImageIcon getIcon(int i) {
        return PhotoWarehouse.init()[i];
    }

    /**
     * 正方形图片标签 - 保持GIF动画并强制显示为正方形
     */
    private static class SquareImageLabel extends JLabel {
        private final int size;

        public SquareImageLabel(ImageIcon icon, int size) {
            super(icon);
            this.size = size;
            setHorizontalAlignment(CENTER);
            setVerticalAlignment(CENTER);
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            // 清除背景
            g2d.setColor(getBackground());
            g2d.fillRect(0, 0, getWidth(), getHeight());

            // 绘制缩放后的图片（保持动画）
            Icon icon = getIcon();
            if (icon != null) {
                if (icon instanceof ImageIcon) {
                    Image img = ((ImageIcon) icon).getImage();
                    g2d.drawImage(img, 0, 0, size, size, this);
                } else {
                    icon.paintIcon(this, g2d, (size - size) / 2, (size - size) / 2);
                }
            }

            g2d.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(size, size);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(size, size);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(size, size);
        }
    }
}
