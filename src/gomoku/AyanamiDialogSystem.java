package gomoku;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 爱音对话系统 - 核心引擎
 * 根据游戏状态自动触发不同的爱音台词
 * 参考GitHub NPC对话系统架构 + Galgame对话树设计
 */
public class AyanamiDialogSystem {

    // ==================== 对话场景枚举 ====================
    public enum DialogScene {
        // 游戏流程类
        GAME_START("开局"),
        PLAYER_MOVE("玩家落子"),
        AI_MOVE("AI落子"),
        PLAYER_WIN("玩家获胜"),
        AI_WIN("AI获胜"),
        DRAW_GAME("平局"),

        // 棋型提示类
        PLAYER_LIVE_THREE("玩家活三"),
        PLAYER_LIVE_FOUR("玩家活四"),
        PLAYER_RUSH_FOUR("玩家冲四"),
        AI_LIVE_THREE("AI活三"),
        AI_LIVE_FOUR("AI活四"),
        AI_RUSH_FOUR("AI冲四"),

        // 操作反馈类
        REGRET_SINGLE("单步悔棋"),
        REGRET_MULTI("多步悔棋"),
        NEW_GAME("新游戏"),
        DIFFICULTY_CHANGE("难度切换"),

        // 时间/状态类
        AI_THINKING("AI思考中"),
        LONG_GAME("长局对弈"),
        IDLE("空闲等待");

        private final String displayName;

        DialogScene(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ==================== 台词库（核心数据） ====================
    private static final Map<DialogScene, List<String>> DIALOG_LIBRARY = new HashMap<>();

    static {
        // ===== 开局台词 =====
        DIALOG_LIBRARY.put(DialogScene.GAME_START, Arrays.asList(
            "来吧，让本小姐陪你玩玩～",
            "哼，今天心情不错，就陪你下几盘吧",
            "五子棋？本小姐可是很厉害的哦～",
            "准备好了吗？可别输得太惨哭鼻子哦♪",
            "嘿嘿，今天也要全力以赴呢～"
        ));

        // ===== 玩家落子（随机鼓励） =====
        DIALOG_LIBRARY.put(DialogScene.PLAYER_MOVE, Arrays.asList(
            "嗯...这步棋嘛...还行吧",
            "哦？有点意思...",
            "继续继续，让我看看你的实力",
            "这步棋...本小姐看懂了哦",
            "哼，还算有模有样的嘛"
        ));

        // ===== AI落子（得意/挑衅） =====
        DIALOG_LIBRARY.put(DialogScene.AI_MOVE, Arrays.asList(
            "怎么样？本小姐这步不错吧～",
            "嘿嘿，发现了吗？这可是好位置",
            "这步棋的深意...你懂吗？",
            "哼哼，本小姐可是认真的",
            "别急别急，好戏还在后面呢～"
        ));

        // ===== 玩家获胜（惊讶+不甘） =====
        DIALOG_LIBRARY.put(DialogScene.PLAYER_WIN, Arrays.asList(
            "诶？！居然输了？！",
            "不可能！一定是哪里出错了...",
            "呜...这次算你运气好！",
            "哼，下次绝对不会输给你了！",
            "好厉害...本小姐居然输了..."
        ));

        // ===== AI获胜（得意） =====
        DIALOG_LIBRARY.put(DialogScene.AI_WIN, Arrays.asList(
            "哼，理所当然的结果而已～",
            "嘿嘿，赢了呢～谢谢指教♪",
            "本小姐果然是最强的！",
            "啊啦啊啦，又赢了～",
            "还要再来吗？本小姐随时奉陪哦"
        ));

        // ===== 平局 =====
        DIALOG_LIBRARY.put(DialogScene.DRAW_GAME, Arrays.asList(
            "居然平手...你也不赖嘛",
            "哇，势均力敌呢！",
            "平局？那再来一局分胜负吧～",
            "哼，看来你也下了功夫呢"
        ));

        // ===== 玩家形成危险棋型 =====
        DIALOG_LIBRARY.put(DialogScene.PLAYER_LIVE_THREE, Arrays.asList(
            "哇！你有活三了！危险危险",
            "咦？！这...这个是...活三？！",
            "不好不好！你要连成三个了！",
            "喂喂，太狡猾了吧！"
        ));
        DIALOG_LIBRARY.put(DialogScene.PLAYER_LIVE_FOUR, Arrays.asList(
            "啊啊啊！活四了！！完了完了！",
            "等等等等！这是活四吧？！",
            "不、不会吧...居然让你做出活了四..."
        ));
        DIALOG_LIBRARY.put(DialogScene.PLAYER_RUSH_FOUR, Arrays.asList(
            "冲四了！要小心...",
            "嗯？你在做冲四吗？"
        ));

        // ===== AI形成危险棋型 =====
        DIALOG_LIBRARY.put(DialogScene.AI_LIVE_THREE, Arrays.asList(
            "嘿嘿，本小姐也有活三哦～",
            "发现了吗？这里有个活三♪",
            "哼哼，该轮到本小姐进攻了"
        ));
        DIALOG_LIBRARY.put(DialogScene.AI_LIVE_FOUR, Arrays.asList(
            "啊哈哈！活四了！你挡不住的～",
            "看到了吗？这就是实力的差距！",
            "活四～接下来该怎么办呢？"
        ));
        DIALOG_LIBRARY.put(DialogScene.AI_RUSH_FOUR, Arrays.asList(
            "冲四形成！你在紧张吗？",
            "嘿嘿，冲四了哦～"
        ));

        // ===== 悔棋反应 =====
        DIALOG_LIBRARY.put(DialogScene.REGRET_SINGLE, Arrays.asList(
            "哼，犯规！...算了原谅你啦",
            "诶？要悔棋吗...好吧好吧",
            "又悔棋...你这样永远长不大的哦",
            "行吧行吧，让你一步"
        ));
        DIALOG_LIBRARY.put(DialogScene.REGRET_MULTI, Arrays.asList(
            "哇！一下子撤销这么多步！",
            "你是想重新来过吗？真拿你没办法...",
            "多步悔棋...你是想改写历史吗？"
        ));

        // ===== 新游戏 =====
        DIALOG_LIBRARY.put(DialogScene.NEW_GAME, Arrays.asList(
            "新的一局！这次可别再输了哦",
            "好嘞！重新开始！打起精神来！",
            "Round 2！Fight！♪",
            "又要开始了呢～加油加油"
        ));

        // ===== 难度切换 =====
        DIALOG_LIBRARY.put(DialogScene.DIFFICULTY_CHANGE, Arrays.asList(
            "哦？调整难度了吗？有意思",
            "哼，不管什么难度本小姐都能应对",
            "改变策略了吗？那就来吧"
        ));

        // ===== AI思考 =====
        DIALOG_LIBRARY.put(DialogScene.AI_THINKING, Arrays.asList(
            "嗯...让我想想...",
            "这步棋该怎么下呢...",
            "思考中...♫",
            "稍等一下下哦～"
        ));

        // ===== 长局对弈 =====
        DIALOG_LIBRARY.put(DialogScene.LONG_GAME, Arrays.asList(
            "哇，已经下了好多步了呢",
            "这场对局好激烈啊～",
            "坚持住！还没分出胜负呢"
        ));

        // ===== 空闲等待 =====
        DIALOG_LIBRARY.put(DialogScene.IDLE, Arrays.asList(
            "轮到你啦，快点下嘛～",
            "在想什么呢？我都等急了",
            "发呆可是会输的哦？",
            "快点快点～本小姐等不及了",
            "嗯？怎么还不动呀？"
        ));
    }

    // ==================== 状态追踪 ====================
    private final Random random = ThreadLocalRandom.current();
    private String lastDialog = "";
    private int moveCount = 0;
    private long lastDialogTime = 0;

    // 防止重复：同一场景短时间内不重复相同台词
    private static final long MIN_DIALOG_INTERVAL_MS = 3000;  // 最小间隔3秒

    /**
     * 获取指定场景的随机台词
     */
    public String getDialog(DialogScene scene) {
        List<String> dialogs = DIALOG_LIBRARY.get(scene);
        if (dialogs == null || dialogs.isEmpty()) {
            return "...";
        }

        // 过滤掉上次说过的台词（如果有多条的话）
        List<String> available = new ArrayList<>(dialogs);
        if (available.size() > 1) {
            available.remove(lastDialog);
        }

        String selected = available.get(random.nextInt(available.size()));
        lastDialog = selected;
        lastDialogTime = System.currentTimeMillis();

        return selected;
    }

    /**
     * 根据游戏状态智能选择最佳台词
     */
    public String getSmartDialog(GameState state) {
        // 优先级1：胜负结果（最高优先级）
        if (state.playerWon) return getDialog(DialogScene.PLAYER_WIN);
        if (state.aiWon) return getDialog(DialogScene.AI_WIN);
        if (state.isDraw) return getDialog(DialogScene.DRAW_GAME);

        // 优先级2：危险棋型检测
        if (state.playerLiveFour) return getDialog(DialogScene.PLAYER_LIVE_FOUR);
        if (state.aiLiveFour) return getDialog(DialogScene.AI_LIVE_FOUR);
        if (state.playerRushFour) return getDialog(DialogScene.PLAYER_RUSH_FOUR);
        if (state.aiRushFour) return getDialog(DialogScene.AI_RUSH_FOUR);
        if (state.playerLiveThree) return getDialog(DialogScene.PLAYER_LIVE_THREE);
        if (state.aiLiveThree) return getDialog(DialogScene.AI_LIVE_THREE);

        // 优先级3：特殊事件
        if (state.isNewGame) return getDialog(DialogScene.NEW_GAME);
        if (state.isRegret) return getDialog(state.regretCount > 1 ? DialogScene.REGRET_MULTI : DialogScene.REGRET_SINGLE);
        if (state.difficultyChanged) return getDialog(DialogScene.DIFFICULTY_CHANGE);

        // 优先级4：长局检测
        if (state.moveCount > 30 && random.nextInt(10) == 0) {
            return getDialog(DialogScene.LONG_GAME);
        }

        // 默认返回null（由调用方决定）
        return null;
    }

    /**
     * 更新移动计数
     */
    public void onMove(int count) {
        this.moveCount = count;
    }

    /**
     * 获取空闲台词（用于等待时显示）
     */
    public String getIdleDialog() {
        long elapsed = System.currentTimeMillis() - lastDialogTime;
        if (elapsed > 8000) {  // 等待超过8秒才显示空闲台词
            return getDialog(DialogScene.IDLE);
        }
        return null;  // 不频繁刷新
    }

    // ==================== 游戏状态数据结构 ====================

    /**
     * 游戏状态快照（用于传递给对话引擎）
     */
    public static class GameState {
        public boolean playerWon;
        public boolean aiWon;
        public boolean isDraw;
        public boolean isNewGame;
        public boolean isRegret;
        public boolean difficultyChanged;

        // 棋型检测
        public boolean playerLiveThree;
        public boolean playerLiveFour;
        public boolean playerRushFour;
        public boolean aiLiveThree;
        public boolean aiLiveFour;
        public boolean aiRushFour;

        // 统计
        public int moveCount;
        public int regretCount;

        public GameState() {
            reset();
        }

        public void reset() {
            playerWon = false;
            aiWon = false;
            isDraw = false;
            isNewGame = false;
            isRegret = false;
            difficultyChanged = false;
            playerLiveThree = false;
            playerLiveFour = false;
            playerRushFour = false;
            aiLiveThree = false;
            aiLiveFour = false;
            aiRushFour = false;
            moveCount = 0;
            regretCount = 0;
        }
    }
}
