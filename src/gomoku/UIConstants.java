package gomoku;

import java.awt.*;

public class UIConstants {
    public static final String FONT_NAME = "微软雅黑";
    public static final Font FONT_BOLD_16 = new Font(FONT_NAME, Font.BOLD, 16);
    public static final Font FONT_BOLD_14 = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font FONT_BOLD_13 = new Font(FONT_NAME, Font.BOLD, 13);
    public static final Font FONT_BOLD_12 = new Font(FONT_NAME, Font.BOLD, 12);
    public static final Font FONT_PLAIN_14 = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font FONT_PLAIN_12 = new Font(FONT_NAME, Font.PLAIN, 12);
    public static final Font FONT_PLAIN_11 = new Font(FONT_NAME, Font.PLAIN, 11);

    public static final Color TEXT_DARK = new Color(50, 50, 50);
    public static final Color TEXT_GRAY = new Color(80, 80, 80);
    public static final Color TEXT_MEDIUM = new Color(60, 60, 60);

    public static final Color STATUS_PLAYER_TURN = new Color(50, 50, 50);
    public static final Color STATUS_AI_THINKING = new Color(100, 100, 200);

    public static final Color PANEL_BG_LIGHT = new Color(250, 248, 245);
    public static final Color PANEL_BG_WARM = new Color(255, 250, 245);
    public static final Color DIALOG_BUBBLE_BG = new Color(252, 248, 250);

    public static final Color ACCENT_PINK = new Color(185, 15, 215);
    public static final Color ACCENT_PINK_DEEP = new Color(180, 50, 120);
    public static final Color BORDER_PINK = new Color(200, 150, 180);
    public static final Color BORDER_PINK_LIGHT = new Color(220, 180, 200);

    public static final Color ADVANTAGE_STRONG_GREEN = new Color(0, 128, 0);
    public static final Color ADVANTAGE_WEAK_GREEN = new Color(0, 100, 0);
    public static final Color ADVANTAGE_STRONG_RED = new Color(200, 0, 0);
    public static final Color ADVANTAGE_WEAK_RED = new Color(180, 0, 0);
    public static final Color ADVANTAGE_NEUTRAL = new Color(70, 130, 180);

    private UIConstants() {
    }

    public static Font createBoldFont(int size) {
        return new Font(FONT_NAME, Font.BOLD, size);
    }

    public static Font createPlainFont(int size) {
        return new Font(FONT_NAME, Font.PLAIN, size);
    }
}
