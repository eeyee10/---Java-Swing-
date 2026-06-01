package gomoku;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;

public class AIAnalysisPanel extends JPanel {
    private final GomokuAI ai;
    private final Board board;
    private final ThreatDetector threatDetector;

    private JProgressBar situationBar;
    private JLabel situationLabel;
    private JLabel playerScoreLabel;
    private JLabel aiScoreLabel;
    private JTextArea threatArea;
    private JLabel bestMoveLabel;
    private JLabel thinkTimeLabel;

    public AIAnalysisPanel(GomokuAI ai, Board board) {
        this.ai = ai;
        this.board = board;
        this.threatDetector = new ThreatDetector(board);
        initUI();
    }

    private void initUI() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(UIConstants.PANEL_BG_LIGHT);

        JPanel situationPanel = createSectionPanel(" 局势评估");

        JPanel barContainer = new JPanel(new BorderLayout(5, 5));
        barContainer.setBackground(UIConstants.PANEL_BG_LIGHT);

        situationBar = new JProgressBar(0, 100);
        situationBar.setStringPainted(true);
        situationBar.setString("50% : 50%");
        situationBar.setForeground(UIConstants.ADVANTAGE_NEUTRAL);
        situationBar.setBackground(new Color(220, 220, 220));
        situationBar.setPreferredSize(new Dimension(0, 22));
        barContainer.add(situationBar, BorderLayout.CENTER);

        situationLabel = new JLabel(" 势均力敌");
        situationLabel.setFont(UIConstants.FONT_BOLD_12);
        situationLabel.setHorizontalAlignment(SwingConstants.CENTER);
        situationLabel.setForeground(UIConstants.TEXT_GRAY);

        JPanel scorePanel = new JPanel(new GridLayout(1, 2, 5, 0));
        scorePanel.setBackground(UIConstants.PANEL_BG_LIGHT);
        playerScoreLabel = new JLabel("● 你: 0");
        playerScoreLabel.setFont(UIConstants.FONT_PLAIN_11);
        playerScoreLabel.setForeground(UIConstants.TEXT_DARK);
        aiScoreLabel = new JLabel("○ AI: 0");
        aiScoreLabel.setFont(UIConstants.FONT_PLAIN_11);
        aiScoreLabel.setForeground(UIConstants.TEXT_GRAY);
        aiScoreLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        scorePanel.add(playerScoreLabel);
        scorePanel.add(aiScoreLabel);

        situationPanel.add(barContainer);
        situationPanel.add(Box.createVerticalStrut(4));
        situationPanel.add(situationLabel);
        situationPanel.add(scorePanel);
        add(situationPanel);
        add(Box.createVerticalStrut(10));

        JPanel threatPanel = createSectionPanel(" 威胁检测");

        threatArea = new JTextArea(5, 18);
        threatArea.setEditable(false);
        threatArea.setLineWrap(true);
        threatArea.setWrapStyleWord(true);
        threatArea.setFont(UIConstants.FONT_PLAIN_11);
        threatArea.setBackground(new Color(255, 255, 255));
        threatArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        threatArea.setText("等待开局...");
        JScrollPane threatScroll = new JScrollPane(threatArea);
        threatScroll.setPreferredSize(new Dimension(0, 140));
        threatScroll.setMinimumSize(new Dimension(0, 100));
        threatPanel.add(threatScroll);
        add(threatPanel);

        JPanel infoPanel = createSectionPanel(" AI状态");

        bestMoveLabel = new JLabel("推荐落点: --");
        bestMoveLabel.setFont(UIConstants.FONT_PLAIN_11);
        bestMoveLabel.setToolTipText("AI认为的最佳落子位置");

        thinkTimeLabel = new JLabel(" 思考时间: --ms");
        thinkTimeLabel.setFont(UIConstants.FONT_PLAIN_11);

        JPanel infoGrid = new JPanel(new GridLayout(2, 1, 0, 5));
        infoGrid.setBackground(UIConstants.PANEL_BG_LIGHT);
        infoGrid.add(bestMoveLabel);
        infoGrid.add(thinkTimeLabel);
        infoPanel.add(infoGrid);
        add(infoPanel);

        add(Box.createVerticalGlue());
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIConstants.PANEL_BG_LIGHT);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            UIConstants.FONT_BOLD_12,
            UIConstants.TEXT_GRAY
        ));
        return panel;
    }

    /**
     * 更新所有分析数据（每步落子后调用）
     * @param thinkTimeMs AI本次思考耗时（毫秒）
     */
    public void updateAnalysis(long thinkTimeMs) {
        // 1. 计算局势评估
        updateSituationEvaluation();

        // 2. 检测威胁和棋型
        updateThreatDetection();

        // 3. 更新AI信息
        thinkTimeLabel.setText("⏱ 思考时间: " + thinkTimeMs + "ms");

        // 4. 获取最佳落点提示
        updateBestMoveHint();
    }

    /**
     * 更新局势评估（参考GitHub cstackess/Gobang的评分逻辑）
     */
    private void updateSituationEvaluation() {
        // 使用AI内部的评估函数获取双方总分
        int playerScore = ai.getPlayerTotalScore();
        int aiScore = ai.getAITotalScore();

        // 更新分数显示
        playerScoreLabel.setText("● 你: " + formatScore(playerScore));
        aiScoreLabel.setText("○ AI: " + formatScore(aiScore));

        // 计算优势百分比
        int total = playerScore + aiScore;
        if (total == 0) {
            situationBar.setValue(50);
            situationBar.setString("50% : 50%");
            situationLabel.setText(" 势均力敌");
            situationBar.setForeground(new Color(70, 130, 180));  // 中性蓝
        } else {
            int playerPercent = (int) ((playerScore * 100.0) / total);
            situationBar.setValue(playerPercent);
            situationBar.setString(playerPercent + "% : " + (100 - playerPercent) + "%");

            // 根据优势程度更新颜色和文字
            if (playerPercent > 60) {
                situationLabel.setText(" 你占优！");
                situationLabel.setForeground(new Color(0, 128, 0));  // 绿色
                situationBar.setForeground(new Color(46, 139, 87));  // 海绿色
            } else if (playerPercent > 52) {
                situationLabel.setText(" 你略优");
                situationLabel.setForeground(new Color(0, 100, 0));
                situationBar.setForeground(new Color(60, 179, 113));
            } else if (playerPercent < 40) {
                situationLabel.setText(" AI占优！");
                situationLabel.setForeground(new Color(200, 0, 0));  // 红色
                situationBar.setForeground(new Color(178, 34, 34));  // 红色
            } else if (playerPercent < 48) {
                situationLabel.setText(" AI略优");
                situationLabel.setForeground(new Color(180, 0, 0));
                situationBar.setForeground(new Color(205, 92, 92));
            } else {
                situationLabel.setText(" 势均力敌");
                situationLabel.setForeground(new Color(80, 80, 80));
                situationBar.setForeground(new Color(70, 130, 180));
            }
        }

        repaint();
    }

    private void updateThreatDetection() {
        List<String> threats = threatDetector.detectThreatDescriptions();

        if (threats.isEmpty()) {
            if (board.getMoveCount() == 0) {
                threatArea.setText("等待开局...");
            } else {
                threatArea.setText("暂无明显威胁\n局势平稳发展");
            }
        } else {
            StringBuilder sb = new StringBuilder();
            for (String threat : threats) {
                sb.append("• ").append(threat).append("\n");
            }
            threatArea.setText(sb.toString().trim());
        }

        threatArea.setCaretPosition(threatArea.getDocument().getLength());
    }

    private void updateBestMoveHint() {
        // 这里可以预计算下一步的最佳位置并显示
        // 为了性能考虑，只在简单模式下实时计算
        if (ai.getDifficulty() == GomokuAI.Difficulty.EASY ||
            ai.getDifficulty() == GomokuAI.Difficulty.MEDIUM) {

            try {
                java.awt.Point hint = ai.getBestMove();
                if (hint != null) {
                    char colChar = (char) ('A' + hint.x);
                    int rowNum = hint.y + 1;
                    bestMoveLabel.setText("推荐落点: " + colChar + rowNum);
                    bestMoveLabel.setToolTipText("AI推荐在 (" + colChar + ", " + rowNum + ") 落子");
                } else {
                    bestMoveLabel.setText("推荐落点: --");
                }
            } catch (Exception e) {
                bestMoveLabel.setText("推荐落点: --");
            }
        } else {
            // 困难/专家模式不预显示（保持神秘感）
            bestMoveLabel.setText("推荐落点: ");
            bestMoveLabel.setToolTipText("困难模式下隐藏推荐");
        }
    }

    private String formatScore(int score) {
        if (score >= 1000000) {
            return String.format("%.1fM", score / 1000000.0);
        } else if (score >= 1000) {
            return String.format("%.1fK", score / 1000.0);
        }
        return String.valueOf(score);
    }

    /**
     * 重置分析面板（游戏重新开始时调用）
     */
    public void reset() {
        situationBar.setValue(50);
        situationBar.setString("50% : 50%");
        situationLabel.setText(" 势均力敌");
        situationLabel.setForeground(new Color(80, 80, 80));
        situationBar.setForeground(new Color(70, 130, 180));

        playerScoreLabel.setText("● 你: 0");
        aiScoreLabel.setText("○ AI: 0");

        threatArea.setText("等待开局...");
        bestMoveLabel.setText("推荐落点: --");
        thinkTimeLabel.setText(" 思考时间: --ms");

        repaint();
    }
}
