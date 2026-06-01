package gomoku;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseMotionListener;
import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * 五子棋棋盘绘制面板
 * 负责绘制棋盘、棋子、版权信息和处理鼠标点击事件
 */
public class GameBoardPanel extends JPanel {
    // UI常量
    public static final int CELL_SIZE = 35;    // 格子大小(像素)
    public static final int MARGIN = 40;       // 棋盘边距
    public static final int COORDINATE_MARGIN = 25; // 坐标轴额外边距（参考GitHub开源项目：五子棋坐标轴实现）
    public static final int BOARD_WIDTH = (Board.BOARD_SIZE - 1) * CELL_SIZE + 2 * MARGIN;
    public static final int BOARD_HEIGHT = (Board.BOARD_SIZE - 1) * CELL_SIZE + 2 * MARGIN;

    // 坐标轴字母标识（A-O，参考国际象棋和围棋标准记谱法）
    private static final String[] COLUMN_LABELS = {
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O"
    };

    // 版权信息常量
    public static final int COPYRIGHT_ICON_SIZE = 28;    // 图标尺寸
    public static final int COPYRIGHT_MARGIN_TOP = 18;   // 棋盘底部到版权区距离
    private static final String COPYRIGHT_TEXT = "© 2026 Anon Gomoku Game Created By SCU 谢宇轩 秦浩源";

    private final Board board;
    private final GomokuGame gameController;
    private Image copyrightIcon; // 版权图标（可选）

    // 落子动画相关变量（参考GitHub开源项目：GoBangBangBang）
    private int animRow = -1;           // 动画棋子行坐标
    private int animCol = -1;           // 动画棋子列坐标
    private float animScale = 0f;       // 动画缩放比例 (0.0 -> 1.0)
    private int animPiece = Board.EMPTY; // 动画棋子类型
    private Timer animationTimer;       // 动画定时器
    private static final int ANIMATION_DURATION = 200; // 动画时长(ms)
    private static final int ANIMATION_INTERVAL = 16;  // 刷新间隔(ms) ≈60FPS

    // 鼠标悬停预览相关变量（参考GitHub开源项目：五子棋人机对战）
    private int hoverRow = -1;          // 悬停行坐标
    private int hoverCol = -1;          // 悬停列坐标
    private static final float HOVER_ALPHA = 0.4f;  // 预览透明度（40%不透明）

    // 最后落子位置标记（参考GitHub开源项目：五子棋最后落子高亮实现）
    private int lastMoveRow = -1;       // 最后落子行坐标
    private int lastMoveCol = -1;       // 最后落子列坐标
    private static final Color LAST_MOVE_COLOR = new Color(255, 80, 80);  // 红色标记
    private static final BasicStroke LAST_MOVE_STROKE = new BasicStroke(2.5f);  // 线宽2.5像素

    // #1 性能优化：Cursor 对象缓存（避免每帧 new）
    private static final Cursor CURSOR_HAND = new Cursor(Cursor.HAND_CURSOR);
    private static final Cursor CURSOR_DEFAULT = new Cursor(Cursor.DEFAULT_CURSOR);

    // #2 性能优化：棋子绘制颜色常量（避免每帧 new Color / GradientPaint）
    private static final Color SHADOW_COLOR = new Color(0, 0, 0, 50);
    private static final Color BLACK_LIGHT = new Color(60, 60, 60);
    private static final Color BLACK_DARK = new Color(20, 20, 20);
    private static final Color BLACK_BORDER = new Color(100, 100, 100);
    private static final Color WHITE_LIGHT = new Color(255, 255, 255);
    private static final Color WHITE_DARK = new Color(220, 220, 220);
    private static final Color WHITE_BORDER = new Color(180, 180, 180);

    // 悬停预览颜色（预计算 alpha 值，HOVER_ALPHA=0.4f）
    private static final int HOVER_ALPHA_INT = (int)(255 * HOVER_ALPHA);  // 102
    private static final Color HOVER_SHADOW = new Color(0, 0, 0, (int)(50 * HOVER_ALPHA));
    private static final Color HOVER_BLACK_LIGHT = new Color(60, 60, 60, HOVER_ALPHA_INT);
    private static final Color HOVER_BLACK_DARK = new Color(20, 20, 20, HOVER_ALPHA_INT);
    private static final Color HOVER_BLACK_BORDER = new Color(100, 100, 100, HOVER_ALPHA_INT);
    private static final Color HOVER_WHITE_LIGHT = new Color(255, 255, 255, HOVER_ALPHA_INT);
    private static final Color HOVER_WHITE_DARK = new Color(220, 220, 220, HOVER_ALPHA_INT);
    private static final Color HOVER_WHITE_BORDER = new Color(180, 180, 180, HOVER_ALPHA_INT);

    public GameBoardPanel(Board board, GomokuGame gameController) {
        this.board = board;
        this.gameController = gameController;

        // 面板高度：棋盘高度 + 版权区高度
        int totalHeight = BOARD_HEIGHT + COPYRIGHT_ICON_SIZE + COPYRIGHT_MARGIN_TOP + 10;
        setPreferredSize(new Dimension(BOARD_WIDTH, totalHeight));
        // 使用渐变木色背景
        setBackground(new Color(222, 184, 135));
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 可选：加载版权图标（resources目录下放 copyright.png）
        try {
            // 先获取ImageIcon，再拿到Image，再缩放
            ImageIcon icon = new ImageIcon(getClass().getResource("/copyright.png"));
            copyrightIcon = icon.getImage().getScaledInstance(COPYRIGHT_ICON_SIZE, COPYRIGHT_ICON_SIZE, Image.SCALE_SMOOTH);
        } catch (Exception e) {
            copyrightIcon = null;
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e);
            }
        });

        // 添加鼠标移动监听器（参考GitHub开源项目：五子棋人机对战）
        // 实现鼠标悬停时显示半透明棋子预览效果
        addMouseMotionListener(new MouseMotionListener() {
            @Override
            public void mouseDragged(MouseEvent e) {
                // 拖拽时不处理
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                // 将像素坐标转换为棋盘坐标（参考jb51.net开源实现）
                int x = e.getX();
                int y = e.getY();

                // 计算最近的交叉点（四舍五入）
                int newHoverRow = Math.round((float) (x - MARGIN) / CELL_SIZE);
                int newHoverCol = Math.round((float) (y - MARGIN) / CELL_SIZE);

                // 验证坐标是否在有效范围内且位置为空
                boolean isValidHover = (newHoverRow >= 0 && newHoverRow < Board.BOARD_SIZE &&
                                       newHoverCol >= 0 && newHoverCol < Board.BOARD_SIZE &&
                                       board.getPieceAt(newHoverRow, newHoverCol) == Board.EMPTY);

                if (isValidHover) {
                    // 更新悬停位置并重绘
                    if (hoverRow != newHoverRow || hoverCol != newHoverCol) {
                        hoverRow = newHoverRow;
                        hoverCol = newHoverCol;
                        repaint();  // 触发重绘以显示预览
                    }
                    // 设置手型光标提示可落子（参考jb51.net开源代码）
                    setCursor(CURSOR_HAND);
                } else {
                    // 清除悬停状态
                    if (hoverRow != -1 || hoverCol != -1) {
                        hoverRow = -1;
                        hoverCol = -1;
                        repaint();  // 清除预览
                    }
                    // 设置默认光标
                    setCursor(CURSOR_DEFAULT);
                }
            }
        });
    }

    /**
     * 启动落子缩放动画（参考GitHub开源项目GoBangBangBang的ScaleTransition实现）
     * 使用javax.swing.Timer实现平滑的弹性放大效果，时长200ms
     * @param row 落子行坐标
     * @param col 落子列坐标
     * @param piece 棋子类型 (Board.PLAYER 或 Board.AI_PIECE)
     */
    public void startPieceAnimation(int row, int col, int piece) {
        // 停止之前的动画（如果有）
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        // 初始化动画参数
        this.animRow = row;
        this.animCol = col;
        this.animPiece = piece;
        this.animScale = 0f;

        // 创建并启动动画定时器（基于GitHub开源代码的Timer模式）
        animationTimer = new Timer(ANIMATION_INTERVAL, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 更新缩放比例：使用缓动函数让动画更自然
                animScale += 1.0f / (ANIMATION_DURATION / ANIMATION_INTERVAL);

                // 动画结束判断
                if (animScale >= 1.0f) {
                    animScale = 1.0f;
                    ((Timer) e.getSource()).stop();
                    // 动画结束后清除动画状态
                    animRow = -1;
                    animCol = -1;
                    animPiece = Board.EMPTY;
                }

                // 触发重绘
                repaint();
            }
        });

        // 启动动画
        animationTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 绘制渐变背景
        GradientPaint gradient = new GradientPaint(0, 0, new Color(235, 197, 148),
                0, getHeight(), new Color(210, 172, 123));
        g2d.setPaint(gradient);
        g2d.fill(new RoundRectangle2D.Float(5f, 5f, (float)(getWidth() - 10), (float)(getHeight() - 10), 15f, 15f));

        drawGrid(g2d);      // 绘制棋盘网格
        drawCoordinates(g2d); // 绘制坐标轴（参考GitHub开源项目：基于Java+Swing的五子棋坐标实现）
        drawStars(g2d);     // 绘制星位
        drawPieces(g2d);    // 绘制棋子
        drawLastMoveMarker(g2d); // 绘制最后落子位置标记（参考GitHub开源项目：最后落子高亮）
        drawCopyright(g2d); // 绘制版权信息（新增）
    }

    /**
     * 绘制棋盘网格线
     */
    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            // 横线
            int startX = MARGIN;
            int startY = MARGIN + i * CELL_SIZE;
            int endX = MARGIN + (Board.BOARD_SIZE - 1) * CELL_SIZE;
            g2d.drawLine(startX, startY, endX, startY);

            // 竖线
            startX = MARGIN + i * CELL_SIZE;
            startY = MARGIN;
            int endY = MARGIN + (Board.BOARD_SIZE - 1) * CELL_SIZE;
            g2d.drawLine(startX, startY, startX, endY);
        }
    }

    /**
     * 绘制棋盘坐标轴（参考GitHub开源项目：基于Java+Swing的五子棋游戏设计与实现）
     * 顶部显示A-O字母标识，左侧显示1-15数字标识
     * 采用专业棋类记谱法，便于复盘和交流
     */
    private void drawCoordinates(Graphics2D g2d) {
        // 设置坐标轴字体样式（参考开源代码：使用清晰的无衬线字体）
        g2d.setColor(new Color(60, 60, 60));  // 深灰色，不抢眼但清晰可读
        Font coordinateFont = new Font("微软雅黑", Font.BOLD, 12);
        g2d.setFont(coordinateFont);
        FontMetrics fm = g2d.getFontMetrics();

        // 绘制顶部列坐标（A-O字母）
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            String label = COLUMN_LABELS[i];
            int x = MARGIN + i * CELL_SIZE;
            int y = MARGIN - 8;  // 在网格线上方8像素处

            // 居中绘制字母（参考GitHub代码：使用FontMetrics计算文字宽度实现居中）
            int labelWidth = fm.stringWidth(label);
            g2d.drawString(label, x - labelWidth / 2, y);
        }

        // 绘制左侧行坐标（1-15数字）
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            String label = String.valueOf(i + 1);  // 使用1-based编号，更符合人类习惯
            int x = MARGIN - 18;  // 在网格线左侧18像素处
            int y = MARGIN + i * CELL_SIZE;

            // 垂直居中绘制数字（参考开源实现：基线调整实现垂直居中）
            int labelHeight = fm.getHeight();
            int baselineOffset = labelHeight / 3;  // 调整基线使视觉上垂直居中
            g2d.drawString(label, x, y + baselineOffset);
        }
    }

    /**
     * 绘制棋盘星位（天元和小目）
     */
    private void drawStars(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        int center = Board.BOARD_SIZE / 2;
        drawStar(g2d, center, center); // 天元

        if (Board.BOARD_SIZE == 15) {
            drawStar(g2d, 3, 3);
            drawStar(g2d, 11, 3);
            drawStar(g2d, 3, 11);
            drawStar(g2d, 11, 11);
            drawStar(g2d, 7, 7);
            drawStar(g2d, 7, 3);
            drawStar(g2d, 3, 7);
            drawStar(g2d, 11, 7);
            drawStar(g2d, 7, 11);
        } else {
            drawStar(g2d, 3, 3);
            drawStar(g2d, Board.BOARD_SIZE - 4, 3);
            drawStar(g2d, 3, Board.BOARD_SIZE - 4);
            drawStar(g2d, Board.BOARD_SIZE - 4, Board.BOARD_SIZE - 4);
        }
    }

    private void drawStar(Graphics2D g, int row, int col) {
        int x = MARGIN + row * CELL_SIZE;
        int y = MARGIN + col * CELL_SIZE;
        g.fillOval(x - 4, y - 4, 8, 8);
    }

    /**
     * 绘制所有棋子（包含落子动画效果）
     */
    private void drawPieces(Graphics2D g2d) {
        for (int i = 0; i < Board.BOARD_SIZE; i++) {
            for (int j = 0; j < Board.BOARD_SIZE; j++) {
                int piece = board.getPieceAt(i, j);

                // 检查是否是正在动画的棋子
                boolean isAnimating = (i == animRow && j == animCol && animPiece != Board.EMPTY);

                // 如果既没有棋子也不是动画状态，跳过
                if (piece == Board.EMPTY && !isAnimating) continue;

                int x = MARGIN + i * CELL_SIZE;
                int y = MARGIN + j * CELL_SIZE;
                int baseRadius = CELL_SIZE / 2 - 2;

                // 如果是动画状态，使用缩放后的半径（参考GitHub开源项目的ScaleTransition）
                int radius = isAnimating ? (int)(baseRadius * animScale) : baseRadius;

                // 跳过缩放比例为0的帧（避免绘制错误）
                if (radius <= 0) continue;

                // 添加阴影效果（仅对非动画或动画接近完成时的棋子）
                if (!isAnimating || animScale > 0.5f) {
                    g2d.setColor(SHADOW_COLOR);
                    int shadowRadius = isAnimating ? (int)(baseRadius * animScale) : baseRadius;
                    g2d.fillOval(x - shadowRadius + 3, y - shadowRadius + 3, 2 * shadowRadius, 2 * shadowRadius);
                }

                // 确定要绘制的棋子类型：优先使用动画棋子类型，否则使用棋盘上的棋子
                int pieceToDraw = isAnimating ? animPiece : piece;

                if (pieceToDraw == Board.PLAYER) {
                    g2d.setPaint(new GradientPaint(
                            x - radius, y - radius, BLACK_LIGHT,
                            x + radius, y + radius, BLACK_DARK));
                    g2d.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
                    g2d.setColor(BLACK_BORDER);
                    g2d.drawOval(x - radius, y - radius, 2 * radius, 2 * radius);
                } else {
                    g2d.setPaint(new GradientPaint(
                            x - radius, y - radius, WHITE_LIGHT,
                            x + radius, y + radius, WHITE_DARK));
                    g2d.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
                    g2d.setColor(WHITE_BORDER);
                    g2d.drawOval(x - radius, y - radius, 2 * radius, 2 * radius);
                }
            }
        }

        // 绘制鼠标悬停预览棋子（参考GitHub开源项目和PingCode透明度文档）
        // 使用AlphaComposite实现半透明效果，让玩家预览落子位置
        if (hoverRow >= 0 && hoverCol >= 0 && hoverRow < Board.BOARD_SIZE && hoverCol < Board.BOARD_SIZE) {
            int x = MARGIN + hoverRow * CELL_SIZE;
            int y = MARGIN + hoverCol * CELL_SIZE;
            int radius = CELL_SIZE / 2 - 2;

            // 保存当前的Composite设置（重要：避免影响后续绘制）
            Composite originalComposite = g2d.getComposite();

            // 设置半透明效果（参考PingCode文档：AlphaComposite.SRC_OVER + 0.4f透明度）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, HOVER_ALPHA));

            // 绘制半透明阴影
            g2d.setColor(HOVER_SHADOW);
            g2d.fillOval(x - radius + 3, y - radius + 3, 2 * radius, 2 * radius);

            // 根据当前玩家绘制对应颜色的半透明棋子
            boolean isPlayerTurn = gameController.getCurrentPlayer() == Board.PLAYER;

            if (isPlayerTurn) {
                g2d.setPaint(new GradientPaint(
                        x - radius, y - radius, HOVER_BLACK_LIGHT,
                        x + radius, y + radius, HOVER_BLACK_DARK));
                g2d.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
                g2d.setColor(HOVER_BLACK_BORDER);
                g2d.drawOval(x - radius, y - radius, 2 * radius, 2 * radius);
            } else {
                g2d.setPaint(new GradientPaint(
                        x - radius, y - radius, HOVER_WHITE_LIGHT,
                        x + radius, y + radius, HOVER_WHITE_DARK));
                g2d.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
                g2d.setColor(HOVER_WHITE_BORDER);
                g2d.drawOval(x - radius, y - radius, 2 * radius, 2 * radius);
            }

            // 恢复原始Composite设置（关键步骤！）
            g2d.setComposite(originalComposite);
        }
    }

    /**
     * 绘制最后落子位置标记（参考GitHub开源项目：基于Java+Swing的五子棋游戏设计与实现）
     * 使用红色圆环标记最后一手落子位置，便于复盘和追踪
     * 实现方式：在棋子外围绘制一个红色空心圆环
     */
    private void drawLastMoveMarker(Graphics2D g2d) {
        // 检查是否有有效的最后落子位置
        if (lastMoveRow < 0 || lastMoveCol < 0 ||
            lastMoveRow >= Board.BOARD_SIZE || lastMoveCol >= Board.BOARD_SIZE) {
            return;  // 无效坐标，跳过绘制
        }

        // 计算棋子中心坐标
        int x = MARGIN + lastMoveRow * CELL_SIZE;
        int y = MARGIN + lastMoveCol * CELL_SIZE;
        int radius = CELL_SIZE / 2 - 2;  // 与棋子半径一致

        // 保存原始Stroke设置
        Stroke originalStroke = g2d.getStroke();

        // 设置红色圆环样式（参考GitHub代码：使用BasicStroke控制线宽）
        g2d.setColor(LAST_MOVE_COLOR);
        g2d.setStroke(LAST_MOVE_STROKE);

        // 绘制红色圆环标记（在棋子外围3像素处）
        int markerRadius = radius + 4;  // 圆环比棋子大4像素
        g2d.drawOval(x - markerRadius, y - markerRadius,
                     2 * markerRadius, 2 * markerRadius);

        // 恢复原始Stroke设置
        g2d.setStroke(originalStroke);
    }

    /**
     * 设置最后落子位置（供GomokuGame控制器调用）
     * @param row 最后落子的行坐标
     * @param col 最后落子的列坐标
     */
    public void setLastMove(int row, int col) {
        this.lastMoveRow = row;
        this.lastMoveCol = col;
        repaint();  // 触发重绘以显示新标记
    }

    /**
     * 清除最后落子标记（用于悔棋或重新开始游戏时）
     */
    public void clearLastMove() {
        this.lastMoveRow = -1;
        this.lastMoveCol = -1;
        repaint();
    }

    /**
     * 绘制版权信息：棋盘正下方居中
     */
    private void drawCopyright(Graphics2D g2d) {
        int boardBottomY = MARGIN + (Board.BOARD_SIZE - 1) * CELL_SIZE;
        int centerX = BOARD_WIDTH / 2;
        int iconY = boardBottomY + COPYRIGHT_MARGIN_TOP;

        // 绘制图标（如有）
        if (copyrightIcon != null) {
            int iconX = centerX - COPYRIGHT_ICON_SIZE / 2;
            g2d.drawImage(copyrightIcon, iconX, iconY, null);
        }

        // 绘制版权文字
        g2d.setColor(new Color(80, 80, 80)); // 深灰，不刺眼
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = centerX - fm.stringWidth(COPYRIGHT_TEXT) / 2;
        int textY = copyrightIcon != null
                ? iconY + COPYRIGHT_ICON_SIZE + 4
                : iconY + 12;

        g2d.drawString(COPYRIGHT_TEXT, textX, textY);
    }

    /**
     * 处理鼠标点击事件，转换为棋盘坐标并传递给控制器
     */
    private void handleMouseClick(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        int row = Math.round((float) (x - MARGIN) / CELL_SIZE);
        int col = Math.round((float) (y - MARGIN) / CELL_SIZE);
        gameController.handlePlayerMove(row, col);
    }
}

