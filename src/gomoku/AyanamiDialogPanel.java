package gomoku;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.LineBorder;

/**
 * 爱音对话面板 - UI组件
 * 显示气泡样式的对话内容 + 互动按钮
 * 参考Galgame对话框设计 + GitHub NPC对话UI
 */
public class AyanamiDialogPanel extends JPanel {
    private final AyanamiDialogSystem dialogSystem;

    // UI组件
    private JTextArea dialogTextArea;      // 对话文本区域
    private JLabel speakerLabel;           // 说话人标签
    private JPanel buttonPanel;            // 互动按钮区域
    private JButton likeButton;            //  好的按钮
    private JButton disagreeButton;       //  不服按钮

    // 动画相关
    private Timer typewriterTimer;         // 打字机效果定时器
    private String currentFullText = "";   // 当前完整文本
    private StringBuilder displayText = new StringBuilder();  // 已显示文本
    private int charIndex = 0;             // 当前字符索引

    public AyanamiDialogPanel(AyanamiDialogSystem dialogSystem) {
        this.dialogSystem = dialogSystem;
        initUI();
        initTypewriterEffect();
    }

    /**
     * 初始化对话面板UI（Galgame风格）
     */
    private void initUI() {
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(255, 250, 245));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 150, 180), 2),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        // ==================== 上部：说话人标签 ====================
        speakerLabel = new JLabel(" 爱音说:");
        speakerLabel.setFont(new Font("微软雅黑", Font.BOLD, 13));
        speakerLabel.setForeground(new Color(180, 50, 120));  // 深粉色
        add(speakerLabel, BorderLayout.NORTH);

        // ==================== 中部：对话文本区（气泡样式）====================
        JPanel bubblePanel = new JPanel(new BorderLayout());
        bubblePanel.setBackground(new Color(255, 255, 255));
        bubblePanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 180, 200), 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        bubblePanel.setBackground(new Color(252, 248, 250));

        dialogTextArea = new JTextArea(3, 20);
        dialogTextArea.setEditable(false);
        dialogTextArea.setLineWrap(true);
        dialogTextArea.setWrapStyleWord(true);
        dialogTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dialogTextArea.setForeground(new Color(60, 40, 50));
        dialogTextArea.setBackground(new Color(252, 248, 250));
        dialogTextArea.setText("来吧，让本小姐陪你玩玩～");

        bubblePanel.add(dialogTextArea, BorderLayout.CENTER);
        add(bubblePanel, BorderLayout.CENTER);

        // ==================== 下部：互动按钮 ====================
        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setBackground(new Color(255, 250, 245));

        likeButton = createStyledButton(" 好的好的");
        disagreeButton = createStyledButton(" 不服！再来");

        ActionListener buttonListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (e.getSource() == likeButton) {
                    showDialog("嘿嘿，乖孩子～那继续加油哦♪");
                } else {
                    showDialog("哼！不服的话就拿出实力来证明吧！");
                }
                // 按钮点击后短暂禁用防止连击
                setButtonsEnabled(false);
                Timer enableTimer = new Timer(1000, evt -> setButtonsEnabled(true));
                enableTimer.setRepeats(false);
                enableTimer.start();
            }
        };

        likeButton.addActionListener(buttonListener);
        disagreeButton.addActionListener(buttonListener);

        buttonPanel.add(likeButton);
        buttonPanel.add(disagreeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // 设置首选大小（宽度设为0让BoxLayout自动填充父容器宽度）
        setPreferredSize(new Dimension(0, 150));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
    }

    /**
     * 创建样式化按钮
     */
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBackground(new Color(240, 220, 230));
        btn.setForeground(new Color(100, 50, 80));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 悬停效果
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(255, 210, 225));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(240, 220, 230));
            }
        });

        return btn;
    }

    /**
     * 初始化打字机效果
     */
    private void initTypewriterEffect() {
        typewriterTimer = new Timer(35, e -> {
            if (charIndex < currentFullText.length()) {
                displayText.append(currentFullText.charAt(charIndex));
                dialogTextArea.setText(displayText.toString());
                charIndex++;
                // 自动滚动到底部
                dialogTextArea.setCaretPosition(displayText.length());
            } else {
                typewriterTimer.stop();
            }
        });
        typewriterTimer.setRepeats(true);
    }

    /**
     * 显示新对话（带打字机动画效果）
     */
    public void showDialog(String text) {
        // 停止之前的动画
        typewriterTimer.stop();

        // 重置状态
        currentFullText = text;
        displayText = new StringBuilder();
        charIndex = 0;
        dialogTextArea.setText("");

        // 开始打字机效果
        typewriterTimer.start();
    }

    /**
     * 直接显示对话（无动画，用于快速切换）
     */
    public void showImmediate(String text) {
        typewriterTimer.stop();
        dialogTextArea.setText(text);
        currentFullText = text;
    }

    /**
     * 根据游戏状态更新对话（核心方法）
     */
    public void updateFromGameState(AyanamiDialogSystem.GameState state) {
        String dialog = dialogSystem.getSmartDialog(state);
        if (dialog != null) {
            showDialog(dialog);
        }
    }

    /**
     * 显示指定场景的对话
     */
    public void showScene(AyanamiDialogSystem.DialogScene scene) {
        String dialog = dialogSystem.getDialog(scene);
        showDialog(dialog);
    }

    /**
     * 检查并显示空闲台词
     */
    public void checkIdleDialog() {
        String idle = dialogSystem.getIdleDialog();
        if (idle != null) {
            showDialog(idle);
        }
    }

    /**
     * 设置按钮启用/禁用状态
     */
    private void setButtonsEnabled(boolean enabled) {
        likeButton.setEnabled(enabled);
        disagreeButton.setEnabled(enabled);
    }

    /**
     * 重置面板状态
     */
    public void reset() {
        typewriterTimer.stop();
        showImmediate("来吧，让本小姐陪你玩玩～");
        setButtonsEnabled(true);
    }
}
