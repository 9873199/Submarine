# 潜水艇猎手 (Submarine Hunter)

一款俯视角2D反潜模拟游戏，玩家操控驱逐舰，使用声呐探测水下潜艇并投掷深水炸弹。

## 游戏简介

你是一名驱逐舰舰长，任务是清除海域中的敌方潜艇。使用声呐探测潜艇位置，然后投掷深水炸弹将其击沉。但要小心，潜艇也会发射鱼雷攻击你！

## 核心玩法

### 游戏区域
- 20×20 网格海洋
- 潜艇初始随机分布或从预设关卡加载

### 操作方式
- **WASD / 方向键**: 移动驱逐舰
- **鼠标左键**: 在目标格子释放声呐
- **鼠标右键**: 在目标格子投掷深水炸弹
- **ESC**: 暂停游戏

### 游戏系统

#### 声呐系统
- 点击格子释放声呐脉冲
- 返回与最近潜艇的**切比雪夫距离**提示
- 距离提示分为四个等级：
  - 灼热 (0-2格)
  - 温暖 (3-5格)
  - 寒冷 (6-9格)
  - 很冷 (10格以上)

#### 深水炸弹
- 圆形爆炸半径：1.5格
- 可一次炸沉爆炸范围内的多艘潜艇
- 有数量限制，可通过补给舰补充

#### 潜艇AI
- 每回合自动移动一格
- 随机移动或朝向玩家方向移动
- 部分潜艇会下潜（声呐无法探测）
- 会向玩家发射鱼雷（鱼雷沿直线移动）

#### 资源管理
- **燃料**: 每移动一格消耗1燃料
- **声呐次数**: 初始15次（简单难度）
- **深水炸弹**: 初始10枚（简单难度）
- 补给舰可随机出现，提供资源补充

## 游戏难度

| 难度 | 潜艇数量 | 声呐次数 | 深弹数量 | 初始燃料 | 鱼雷概率 |
|------|----------|----------|----------|----------|----------|
| 简单 | 3艘      | 20次     | 15枚     | 100      | 30%      |
| 中等 | 5艘      | 15次     | 10枚     | 80       | 50%      |
| 困难 | 8艘      | 10次     | 8枚      | 60       | 70%      |

## 计分系统

- 每击沉一艘潜艇：+100分
- 剩余声呐次数：每发 +5分（游戏结束时结算）
- 剩余深水炸弹：每枚 +10分（游戏结束时结算）

## 胜利与失败条件

### 胜利条件
- 击沉所有潜艇

### 失败条件
- 驱逐舰被鱼雷击中
- 燃料耗尽且无法继续战斗
- 声呐和深弹全部耗尽无法击沉剩余潜艇

## 预设关卡

游戏内置3个预设关卡：

1. **新手海域** - 适合新手练习的简单海域
2. **危险水域** - 中等难度，潜艇数量增加，有障碍物
3. **死亡海域** - 困难模式，潜艇众多，需要高超战术

## 关卡编辑器

游戏包含关卡编辑器，支持：

- 自定义潜艇位置
- 自定义补给舰位置
- 自定义障碍物位置
- 设置玩家起始位置
- 保存和加载自定义关卡
- 选择关卡难度

## 技术栈

- **Java 17**
- **JavaFX 17** (Canvas绘图, GridPane布局)
- **Maven** (项目构建)
- **org.json** (JSON解析)
- **AnimationTimer** (游戏循环, 60fps)

## 项目结构

```
Submarine/
├── pom.xml                    # Maven配置
├── README.md                  # 本文档
├── src/
│   └── main/
│       └── java/
│           ├── module-info.java              # Java模块配置
│           └── com/
│               └── submarinehunter/
│                   ├── Main.java             # 主应用入口
│                   ├── model/                 # 数据模型
│                   │   ├── Position.java     # 位置坐标
│                   │   ├── Difficulty.java   # 难度枚举
│                   │   ├── GameState.java    # 游戏状态枚举
│                   │   ├── Submarine.java    # 潜艇
│                   │   ├── Destroyer.java    # 驱逐舰
│                   │   ├── Torpedo.java      # 鱼雷
│                   │   ├── DepthCharge.java  # 深水炸弹
│                   │   ├── SupplyShip.java   # 补给舰
│                   │   ├── SonarResult.java  # 声呐结果
│                   │   └── Level.java        # 关卡数据
│                   ├── engine/                # 游戏引擎
│                   │   ├── GameEngine.java   # 核心游戏逻辑
│                   │   └── GameLoop.java     # 游戏循环
│                   ├── ui/                    # 用户界面
│                   │   ├── MainMenu.java     # 主菜单
│                   │   ├── GameUI.java       # 游戏界面
│                   │   └── LevelEditor.java  # 关卡编辑器
│                   └── util/                  # 工具类
│                       └── DataStorage.java   # JSON数据存储
└── data/                       # 运行时数据目录
    ├── highscores.json         # 最高分记录
    └── custom_levels.json      # 自定义关卡
```

## 构建与运行

### 环境要求
- JDK 17 或更高版本
- Maven 3.6 或更高版本

### 编译运行

```bash
# 进入项目目录
cd Submarine

# 使用Maven编译并运行
mvn clean compile javafx:run
```

### 打包为可执行JAR

```bash
mvn clean package
```

打包后的JAR文件位于 `target/SubmarineHunter-1.0.0-shaded.jar`

运行打包后的JAR：
```bash
java -jar target/SubmarineHunter-1.0.0-shaded.jar
```

### 打包为EXE (Windows)

可以使用以下工具将JAR打包为EXE：
- **Launch4j**
- **jpackage** (Java 14+)
- **GraalVM Native Image**

使用jpackage示例：
```bash
jpackage --input target/ \
         --name "SubmarineHunter" \
         --main-jar SubmarineHunter-1.0.0-shaded.jar \
         --main-class com.submarinehunter.Main \
         --type exe \
         --win-dir-chooser \
         --win-menu \
         --win-shortcut
```

## 本地存储

游戏数据保存在 `data/` 目录下：

- **highscores.json**: 存储最高分记录（前10名）
- **custom_levels.json**: 存储用户创建的自定义关卡

## 核心算法

### 声呐反馈
计算点击格与最近未下潜潜艇的**切比雪夫距离**：
```java
distance = max(|x1-x2|, |y1-y2|)
```
根据距离值映射为对应的文字提示。

### 鱼雷移动
鱼雷沿直线（水平或垂直）移动，每帧更新位置，超出边界或击中目标后失效。

### 深弹爆炸
对爆炸范围内（欧几里得距离 ≤ 1.5格）的所有潜艇标记为摧毁。

## 性能指标

- 帧率：60fps（由AnimationTimer保证）
- 声呐响应：<50ms（实时计算，无阻塞）
- 内存占用：<100MB

## 开发说明

### 添加新关卡

1. 通过关卡编辑器创建并保存
2. 或修改 `Level.createPresetLevels()` 方法添加预设关卡

### 修改游戏参数

主要参数位于 `GameEngine.java` 的常量定义区：
```java
public static final double DEPTH_CHARGE_RADIUS = 1.5;
public static final int FUEL_SUPPLY_AMOUNT = 30;
public static final int POINTS_PER_SUBMARINE = 100;
// ...
```

## 许可证

MIT License

## 更新日志

### v1.0.0
- 初始版本发布
- 完整的游戏核心功能
- 关卡编辑器
- 本地存储系统
- 3个预设关卡
