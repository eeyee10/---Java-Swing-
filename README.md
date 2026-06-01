# 🎮 GomokuGame - 五子棋对弈

一个基于 Java Swing 的五子棋人机对弈游戏，搭载多级 AI 引擎和 Galgame 风格的角色对话系统。

## ✨ 功能特点

### 🤖 多级 AI 对战

- **简单模式**：贪心算法，单步评估最优落子
- **普通模式**：2 层 Minimax 搜索，带 Alpha-Beta 剪枝
- **困难模式**：4 层 Alpha-Beta 剪枝搜索，含快速胜负检测
- **专家模式**：6 层 Alpha-Beta 剪枝深度搜索

### 🎭 Galgame 风格对话系统

- 角色互动：傲娇少女"爱音"全程陪伴对弈
- 智能台词：根据游戏局势（胜负、活三/活四、悔棋等）自动触发对应台词
- 打字机效果：逐字显示台词，还原 Galgame 文字渐显体验
- 互动按钮：可回应角色台词，增强沉浸感

### 📊 AI 实时分析面板

- 局势评估：可视化进度条展示双方优劣势
- 威胁检测：实时显示棋盘上的活四、冲四、活三等危险棋型
- AI 状态：展示推荐落点（简单/普通模式可见）和思考耗时

### 🎨 精美棋盘渲染

- 仿木纹渐变棋盘背景
- 带光泽和阴影的立体棋子
- 落子弹性缩放动画
- 鼠标悬停半透明预览
- 最后落子红色标记

### 🔄 其他功能

- 悔棋（单步/多步）
- 难度实时切换
- FlatLaf 现代化 UI 主题

## 🛠️ 技术栈

| 技术 | 说明 |
|------|------|
| Java | 核心开发语言 |
| Java Swing | GUI 框架 |
| FlatLaf 3.7.1 | 现代化 Look & Feel 主题 |
| Java Module System | 模块化组织（JPMS） |

## 📦 安装步骤

### 环境要求

- **JDK 17** 或更高版本
- Git

### 获取项目

```bash
git clone https://github.com/<你的用户名>/GomokuGame.git
cd GomokuGame
```

### 依赖说明

项目依赖 [FlatLaf](https://www.formdev.com/flatlaf/) 3.7.1，JAR 文件位于 `lib/flatlaf-3.7.1.jar`。

> 如果 JAR 文件缺失，请从 [FlatLaf Releases](https://github.com/JFormDesigner/FlatLaf/releases) 下载并放入 `lib/` 目录。

## 🚀 使用方法

### 编译运行

**方式一：命令行编译运行**

```bash
# 编译
javac --module-path lib -d out src/module-info.java src/gomoku/*.java

# 运行
java --module-path lib;out -m GomokuGame/gomoku.GomokuGame
```

**方式二：IDE 导入**

1. 使用 IntelliJ IDEA 或 Eclipse 导入项目
2. 将 `lib/flatlaf-3.7.1.jar` 添加为项目依赖
3. 运行 `gomoku.GomokuGame` 主类

### 游戏操作

1. **落子**：鼠标点击棋盘空位放置黑棋
2. **AI 回合**：AI 自动落白棋并显示思考耗时
3. **悔棋**：点击"悔棋"按钮撤销上一步（同时撤销 AI 的一步）
4. **切换难度**：通过下拉框实时切换 AI 难度
5. **新游戏**：点击"新游戏"重新开始

## 📁 目录结构

```
GomokuGame/
├── src/
│   ├── module-info.java          # Java 模块描述文件
│   ├── gomoku/
│   │   ├── GomokuGame.java       # 主控制器/入口类
│   │   ├── Board.java            # 棋盘数据模型
│   │   ├── BoardUtils.java       # 棋盘工具类（方向常量/位置判断）
│   │   ├── GomokuAI.java         # AI 决策引擎（多级难度）
│   │   ├── ThreatDetector.java   # 威胁检测器（棋型分析）
│   │   ├── GameBoardPanel.java   # 棋盘绘制面板（渲染/交互）
│   │   ├── AyanamiDialogSystem.java  # 对话系统引擎（台词库/触发逻辑）
│   │   ├── AyanamiDialogPanel.java   # 对话面板 UI（气泡/打字机效果）
│   │   ├── AIAnalysisPanel.java  # AI 分析面板（局势/威胁/状态）
│   │   ├── PhotoWarehouse.java   # 图片资源管理器
│   │   └── UIConstants.java      # UI 常量定义（字体/颜色）
│   └── images/                   # 角色表情图片资源
│       ├── common.png
│       ├── leisure.gif
│       ├── badsmile.gif
│       ├── confusion.gif
│       ├── cry.gif
│       ├── dissatisfaction.gif
│       └── surrender.gif
├── lib/
│   └── flatlaf-3.7.1.jar        # FlatLaf 依赖库
├── .gitignore
└── README.md
```

## 🏗️ 架构设计

项目采用 MVC 变体架构：

```
┌─────────────────────────────────────────────────┐
│              GomokuGame (Controller)             │
│  ┌──────────┐  ┌──────────────┐  ┌───────────┐ │
│  │   Board   │  │  GomokuAI    │  │  Threat   │ │
│  │  (Model)  │  │  (Strategy)  │  │ Detector  │ │
│  └──────────┘  └──────────────┘  └───────────┘ │
│  ┌──────────────┐  ┌──────────────────────────┐ │
│  │GameBoardPanel│  │  AyanamiDialogPanel      │ │
│  │   (View)     │  │  AyanamiDialogSystem     │ │
│  └──────────────┘  └──────────────────────────┘ │
│  ┌──────────────┐  ┌──────────────────────────┐ │
│  │AIAnalysisPanel│ │    PhotoWarehouse         │ │
│  │   (View)     │  │    UIConstants            │ │
│  └──────────────┘  └──────────────────────────┘ │
└─────────────────────────────────────────────────┘
```

- **Model**：`Board` 管理棋盘状态和游戏规则
- **View**：`GameBoardPanel`、`AyanamiDialogPanel`、`AIAnalysisPanel` 负责界面渲染
- **Controller**：`GomokuGame` 协调所有组件交互
- **Strategy**：`GomokuAI` 根据难度枚举选择不同算法；`AyanamiDialogSystem` 根据场景枚举选择台词

## 🤝 贡献指南

欢迎对本项目做出贡献！

1. **Fork** 本仓库
2. 创建功能分支：`git checkout -b feature/your-feature`
3. 提交更改：`git commit -m 'Add some feature'`
4. 推送分支：`git push origin feature/your-feature`
5. 提交 **Pull Request**

### 贡献方向

- 🎯 优化 AI 算法（如加入蒙特卡洛树搜索）
- 🎨 改进 UI 界面和动画效果
- 🌐 添加多语言支持
- 🐛 修复 Bug
- 📝 完善文档

## 📄 许可证

本项目仅供学习交流使用。
