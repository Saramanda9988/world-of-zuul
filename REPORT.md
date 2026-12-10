# 软件工程实践一实验报告：World of Zuul 代码规范、重构与功能扩充

## 1. 项目概述与运行指南

### 1.1 项目简介

《World of Zuul》是一款经典的面向对象教学文本冒险游戏样例工程（包名 `cn.edu.whut.sept.zuul`）。玩家可在由多个校园房间组成的迷宫中通过文本指令探索场景。本实训任务围绕该样例工程，完整实践了**代码阅读与 UML 建模、Javadoc 规范标注、编码规范静态检查、面向对象的架构重构、多维度功能扩充、Git 分支版本管理以及 JUnit 5 单元测试与覆盖率度量**等软件工程核心环节。

### 1.2 开发与构建环境

| 环境项 | 版本 / 工具 |
| --- | --- |
| 操作系统 | macOS (Apple Silicon arm64) |
| JDK | OpenJDK 27.0.1.1（Maven 编译目标 `--release 17`） |
| 构建管理 | Apache Maven 3.10.2 |
| 代码规范检查 | Checkstyle 10.21.2 (`maven-checkstyle-plugin` 3.6.0) |
| 文档生成校验 | `maven-javadoc-plugin` 3.11.2 (`failOnWarnings=true`) |
| 单元测试框架 | JUnit Jupiter 5.11.4 (`maven-surefire-plugin` 3.5.2) |
| 覆盖率统计 | JaCoCo 0.8.14 (`jacoco-maven-plugin`) |
| 版本控制 | Git（特性分支工作流 + Conventional Commits） |

### 1.3 构建、检查与运行命令

```bash
# 编译、运行全部单元测试、生成 JaCoCo 覆盖率报告、执行 Checkstyle 与 Javadoc 校验
mvn clean test checkstyle:check javadoc:javadoc

# 启动交互式控制台游戏
java -cp target/classes cn.edu.whut.sept.zuul.Main
```

---

## 2. 个人软件工程与项目管理

### 2.1 任务分解结构（WBS）与迭代计划

为避免“一次性编写、最后集中提交”的反模式，本项目按照个人软件过程（PSP）思路将实训任务拆分为 8 个可独立验证、可独立回滚的小步迭代里程碑：

| 迭代阶段 | 目标与交付物 | 对应 Git 分支 | 验证方式 | 状态 |
| --- | --- | --- | --- | --- |
| M0 环境准备 | 完善 `.gitignore`，搭建 JDK/Maven 工具链 | `master` | `javac` / `mvn -version` | 已完成 |
| M1 代码标注 | 为原始 6 个类补充包、类、字段、方法及行内 Javadoc 注释 | `docs/javadoc-annotations` | `javadoc` 零警告 | 已完成 |
| M2 工程规范化 | 迁移至 Maven 标准目录，配置 Checkstyle 并修复静态缺陷 | `chore/maven-checkstyle` | `mvn compile checkstyle:check` | 已完成 |
| M3 架构重构 | 采用命令模式重构 `processCommand()`，解耦 I/O | `refactor/command-pattern` | 编译 + Checkstyle + 冒烟测试 | 已完成 |
| M4 扩充 1 | 实现 `Item`、房间任意物件存储与 `look` 命令 | `feat/room-items-look` | 交互验证 + 规范校验 | 已完成 |
| M5 扩充 2 & 3 | 抽离 `Player` 类，实现多层 `back` 与 `take`/`drop`/`items` | `feat/player-and-back`、`feat/inventory-commands` | 交互验证 + 负重边界检查 | 已完成 |
| M6 扩充 4 & 5 | 实现随机 `magic cookie` + `eat` 与随机传送室 `TransporterRoom` | `feat/magic-cookie`、`feat/transporter-room` | 传送与增益场景验证 | 已完成 |
| M7 单元测验 | 编写 18 个 JUnit 5 用例并接入 JaCoCo 覆盖率报告 | `test/unit-test-suite` | `mvn clean test` 全绿 | 已完成 |
| M8 报告整理 | 编写 `REPORT.md` 归档开发全过程 | `docs/project-report` | 文档审查与最终回归验证 | 已完成 |

### 2.2 代码版本管理规范

1. **分支管理策略**：每个独立任务点均从 `master` 切出语义化短期分支（`docs/*`、`chore/*`、`refactor/*`、`feat/*`、`test/*`），验证通过后通过 `git merge --no-ff` 合入主干，保留清晰完整的分支演进拓扑。
2. **提交信息规范**：遵循 Conventional Commits 规范（`chore:`、`docs:`、`fix:`、`refactor:`、`feat:`、`test:`），每条提交包含精炼标题与要点列表。
3. **本地提交历史拓扑**（保留完整迭代痕迹，未推送至远端）：

```text
*   Merge branch 'test/unit-test-suite' into master
|\
| * 1f04680 test: add comprehensive JUnit 5 test suite and JaCoCo coverage reporting
|/
*   Merge branch 'feat/transporter-room' into master
|\
| * 4ec1d69 feat: add TransporterRoom subclass for random teleportation
|/
*   Merge branch 'feat/magic-cookie' into master
|\
| * 90f4e83 feat: add random magic cookie and eat command to boost carry capacity
|/
*   Merge branch 'feat/inventory-commands' into master
|\
| * 9437845 feat: add take, drop, and items inventory commands with weight limit checks
|/
*   Merge branch 'feat/player-and-back' into master
|\
| * dfe7fbd feat: introduce Player entity and multi-level back navigation
|/
*   Merge branch 'feat/room-items-look' into master
|\
| * 80baeb7 feat: support arbitrary room items and add look command
|/
* 14c0d80 docs: add explicit documented constructors for command classes to clear Javadoc warnings
*   Merge branch 'refactor/command-pattern' into master
|\
| * e9b02ef refactor: decouple command dispatch with Command Pattern and injectable I/O
|/
*   Merge branch 'chore/maven-checkstyle' into master
|\
| * a72581f fix: resolve Checkstyle violation and static code quality defects
| * 3fd10fe chore: migrate project to Maven layout and configure Checkstyle
|/
*   Merge branch 'docs/javadoc-annotations' into master
|\
| * 3b92196 docs: add complete Javadoc annotations and fix formatting for original codebase
|/
* b36a28e chore: add .gitignore for Java, Maven, and IDE artifacts
* 8629840 Initial commit
```

---

## 3. 样例工程代码结构分析

### 3.1 原始样例工程部件组成

原始工程位于 `cn.edu.whut.sept.zuul` 包下，共包含 6 个类：

| 类名 | 职责说明 |
| --- | --- |
| `Main` | 应用程序启动入口，创建 `Game` 实例并调用 `play()`。 |
| `Game` | 游戏主控类，负责构建校园房间地图、维护当前位置 `currentRoom`、运行命令主循环并硬编码分派 `help`/`go`/`quit` 命令。 |
| `Room` | 房间模型，保存房间简短描述及 `HashMap<String, Room>` 出口表，提供出口查询与房间长描述拼接。 |
| `Parser` | 命令解析器，通过 `Scanner(System.in)` 读取终端输入行，提取前两个单词并借助 `CommandWords` 校验生成 `Command`。 |
| `Command` | 不可变命令值对象（逻辑上），封装主命令词 `commandWord` 和第二参数词 `secondWord`。 |
| `CommandWords` | 合法命令词汇表，使用静态数组 `validCommands` 线性匹配校验命令并打印全部可用命令。 |

### 3.2 原始样例工程 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -createRooms() void
        -printWelcome() void
        -processCommand(Command command) boolean
        -printHelp() void
        -goRoom(Command command) void
        -quit(Command command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class CommandWords {
        -String[] validCommands$
        +CommandWords()
        +isCommand(String aString) boolean
        +showAll() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String description)
        +setExit(String direction, Room neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String direction) Room
    }

    Main ..> Game : creates & starts
    Game --> Parser : uses
    Game --> Room : currentRoom
    Game ..> Command : processes
    Parser --> CommandWords : validates with
    Parser ..> Command : creates
    Room --> Room : exits
```

### 3.3 原始样例工程命令执行时序图

```mermaid
sequenceDiagram
    actor Player as 玩家
    participant Main
    participant Game
    participant Parser
    participant CommandWords
    participant Room

    Main->>Game: new Game() & play()
    Game->>Room: createRooms() 初始化5个房间及出口
    loop 直到 finished == true
        Game->>Parser: getCommand()
        Parser->>Player: 输出 "> " 并读取输入行
        Parser->>CommandWords: isCommand(word1)
        CommandWords-->>Parser: true / false
        Parser-->>Game: Command(word1, word2)
        Game->>Game: processCommand(command) (if-else 分支判断)
        alt commandWord == "go"
            Game->>Room: getExit(direction)
            Room-->>Game: nextRoom
            Game->>Room: getLongDescription()
        else commandWord == "help"
            Game->>Parser: showCommands()
        else commandWord == "quit"
            Game-->>Game: wantToQuit = true
        end
    end
```

---

## 4. 代码注释与编码规范实践

### 4.1 Javadoc 规范标注

在重构前（分支 `docs/javadoc-annotations`），项目对原始全部 6 个类以及新增的包说明文件 `package-info.java` 完成了标准化 Javadoc 注释：
- **包级注释**：新增 `cn.edu.whut.sept.zuul/package-info.java` 与 `cn.edu.whut.sept.zuul/command/package-info.java`；
- **类级与字段级注释**：说明类的核心职责、设计意图、作者与版本号，并为所有成员变量添加字段说明；
- **方法级注释**：完整标注 `@param`、`@return`、`@throws`，并使用 `{@code ...}` 与 `{@link ...}` 建立文档交叉引用；
- **语句级注释**：在核心算法与分支处补充意图说明注释。

### 4.2 静态分析与原代码质量缺陷汇总（PSP 缺陷记录表）

通过精读源码、运行 Checkstyle (`config/checkstyle/checkstyle.xml`) 及 `javadoc` 工具，共识别并修复了以下 8 项典型代码规范与质量缺陷：

| 缺陷编号 | 所在位置 | 发现方式 | 问题描述 | 修复方案 |
| --- | --- | --- | --- | --- |
| D-01 | `Game.java` | 代码审查 / Javadoc | 类级 Javadoc 误写在 `package` 声明之前，导致 `javadoc` 工具无法将其绑定到 `Game` 类 | 移至 `package` 声明之后、类声明之前 |
| D-02 | `Main.java` | Javadoc / Checkstyle | 工具入口类使用隐式默认构造器，触发 `use of default constructor` 警告及 `HideUtilityClassConstructor` 隐患 | 将 `Main` 声明为 `final` 并添加私有构造方法 |
| D-03 | `CommandWords.java` | Checkstyle (`ConstantName`) | 静态常量数组 `validCommands` 采用驼峰命名，违反全大写下划线常量规范 | 重命名为 `VALID_COMMANDS`（后在重构中升级为 `CommandRegistry`） |
| D-04 | `Parser.java` | 静态审查 | `new Scanner(inputLine)` 未关闭造成资源泄漏风险 | 使用 `try-with-resources` 自动关闭分词扫描器 |
| D-05 | `Parser.java` | 边界分析 | 未检查 `reader.hasNextLine()`，输入流遇到 EOF 时抛出 `NoSuchElementException` | 增加 EOF 判断，流结束时优雅返回 `quit` 命令 |
| D-06 | `Parser.java` | 可用性分析 | 命令与参数区分大小写（如 `GO East` 无法识别） | 统一使用 `toLowerCase(Locale.ROOT)` 标准化输入 |
| D-07 | `Room.java` | 性能与稳定性审查 | `getExitString()` 在循环中使用 `+=` 拼接字符串，且 `HashMap` 导致出口输出顺序不稳定 | 改用 `StringBuilder` 拼接并将出口表改为 `LinkedHashMap` |
| D-08 | `Player.java` / `BackCommand.java` | Javadoc (`doclint`) | HTML5 doclint 不允许在 `<p>` 标签内部嵌套 `<ul>` 后再闭合 `</p>` | 在 `<ul>` 前正确闭合 `</p>`，达成 0 警告构建 |

### 4.3 Checkstyle 与 Javadoc 校验结果

项目在 `config/checkstyle/checkstyle.xml` 中参考 Google Java Style 与阿里巴巴 Java 开发手册，启用了命名规范、缩进与空白、禁止通配符导入、代码块花括号、隐藏工具类构造器、Javadoc 完整性等规则。最终验证结果：
- `mvn checkstyle:check`：**0 Checkstyle violations**；
- `mvn javadoc:javadoc`（已开启 `failOnWarnings=true`）：**0 errors, 0 warnings**。

---

## 5. 软件项目设计改进与架构重构

### 5.1 原始 `Game.processCommand()` 设计缺陷分析

原始 `Game.processCommand()` 中存在集中式的 `if / else if` 分支判断：

```java
if (commandWord.equals("help")) {
    printHelp();
} else if (commandWord.equals("go")) {
    goRoom(command);
} else if (commandWord.equals("quit")) {
    wantToQuit = quit(command);
}
```

从面向对象设计原则审视，该设计存在 4 个明显缺陷：
1. **违背开闭原则（OCP）**：每新增一条命令（如 `look`、`back`、`take`、`drop`、`items`、`eat`），都必须同时修改 `CommandWords.VALID_COMMANDS` 和 `Game.processCommand()`，并不断向 `Game` 塞入新的私有处理方法。
2. **违背单一职责原则（SRP）**：`Game` 同时承担地图初始化、游戏主循环、玩家状态维护、全部命令的业务执行以及控制台输出，极易演化为“上帝类（God Class）”。
3. **命令查找效率低且紧耦合**：`CommandWords` 采用数组线性查找，且命令名与命令行为分散在两个类中维护，容易产生不一致。
4. **难以进行自动化单元测试**：`Game` 与 `Parser` 直接硬编码依赖 `System.in` 与 `System.out`，无法在 JUnit 中隔离验证命令执行结果。

### 5.2 改进方案与设计模式应用

1. **命令模式（Command Pattern）+ 注册表模式（Registry Pattern）**：
   - 在新子包 `cn.edu.whut.sept.zuul.command` 中抽象 `CommandHandler` 接口，定义 `getName()`、`getUsage()` 和 `execute(Game game, Command command)`；
   - 引入 `CommandRegistry` 取代 `CommandWords`，内部以 `LinkedHashMap<String, CommandHandler>` 存储命令映射，将命令校验与查找复杂度优化至 `O(1)`，同时保持帮助列表展示顺序；
   - 将每个命令拆分为独立处理器类（`GoCommand`、`BackCommand`、`LookCommand`、`TakeCommand`、`DropCommand`、`ItemsCommand`、`EatCommand`、`HelpCommand`、`QuitCommand`）；
   - 重构后的 `Game.processCommand()` 彻底消除 `if-else` 分支，后续扩充 6 个新命令时 `processCommand()` **一行代码未改**：

   ```java
   public boolean processCommand(Command command) {
       if (command == null || command.isUnknown()) {
           println("I don't know what you mean...");
           return false;
       }
       CommandHandler handler = commandRegistry.getHandler(command.getCommandWord());
       if (handler == null) {
           println("I don't know what you mean...");
           return false;
       }
       return handler.execute(this, command);
   }
   ```

2. **依赖注入（Dependency Injection）解耦 I/O 与随机性**：
   - 为 `Parser` 和 `Game` 提供可注入 `InputStream`、`PrintStream` 和 `Random` 的构造方法，默认无参构造委托至 `System.in`、`System.out` 和 `new Random()`；
   - 使得交互运行与 JUnit 确定性测试无缝兼容。

3. **领域实体分离与多态扩展**：
   - 抽离 `Player` 实体集中管理玩家姓名、当前位置、路径回退栈、背包与负重上限；
   - 引入 `Item` 物品实体及静态工厂 `Item.createMagicCookie()`；
   - 通过继承 `Room` 实现 `TransporterRoom` 子类，利用多态钩子 `isTransporter()` 实现随机传送。

### 5.3 重构及扩充后的系统 UML 类图

```mermaid
classDiagram
    class Main {
        -Main()
        +main(String[] args)$ void
    }

    class Game {
        +String DEFAULT_PLAYER_NAME$
        -CommandRegistry commandRegistry
        -Parser parser
        -PrintStream out
        -Random random
        -List~Room~ rooms
        -Player player
        +Game()
        +Game(InputStream, PrintStream)
        +Game(InputStream, PrintStream, Random)
        +play() void
        +processCommand(Command) boolean
        +getPlayer() Player
        +getCurrentRoom() Room
        +movePlayerTo(Room) void
        +getCommandRegistry() CommandRegistry
        +println(String) void
    }

    class Parser {
        -CommandRegistry commandRegistry
        -Scanner reader
        -PrintStream out
        +Parser(CommandRegistry)
        +Parser(CommandRegistry, InputStream, PrintStream)
        +getCommand() Command
        +parseLine(String) Command
        +showCommands() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class Player {
        +double DEFAULT_MAX_WEIGHT$
        -String name
        -Room currentRoom
        -Deque~Room~ roomHistory
        -List~Item~ inventory
        -double maxWeight
        +moveTo(Room) void
        +goBack() boolean
        +canCarry(Item) boolean
        +pickUpItem(Item) boolean
        +removeItem(String) Item
        +dropAllItems() List~Item~
        +increaseMaxWeight(double) void
        +getInventoryDescription() String
    }

    class Room {
        -String description
        -Map~String, Room~ exits
        -List~Item~ items
        +setExit(String, Room) void
        +getExit(String) Room
        +addItem(Item) void
        +findItem(String) Item
        +removeItem(String) Item
        +getTotalItemWeight() double
        +getLongDescription() String
        +isTransporter() boolean
    }

    class TransporterRoom {
        -List~Room~ destinationPool
        -Random random
        +selectRandomDestination() Room
        +getDestinationPool() List~Room~
        +isTransporter() boolean
    }

    class Item {
        +double MAGIC_COOKIE_BONUS$
        +double MAGIC_COOKIE_WEIGHT$
        -String name
        -String description
        -double weight
        -boolean edible
        -double capacityBonus
        +createMagicCookie()$ Item
        +getName() String
        +getWeight() double
        +isEdible() boolean
        +getCapacityBonus() double
    }

    class CommandRegistry {
        -Map~String, CommandHandler~ handlers
        +register(CommandHandler) void
        +isCommand(String) boolean
        +getHandler(String) CommandHandler
        +getCommandListString() String
    }

    class CommandHandler {
        <<interface>>
        +getName() String
        +getUsage() String
        +execute(Game, Command) boolean
    }

    class GoCommand
    class BackCommand
    class LookCommand
    class TakeCommand
    class DropCommand
    class ItemsCommand
    class EatCommand
    class HelpCommand
    class QuitCommand

    Main ..> Game
    Game --> Parser
    Game --> CommandRegistry
    Game --> Player
    Game o-- Room : rooms
    Parser --> CommandRegistry
    Parser ..> Command
    Player --> Room : currentRoom / history
    Player o-- Item : inventory
    Room o-- Item : items
    Room <|-- TransporterRoom
    CommandRegistry o-- CommandHandler
    CommandHandler <|.. GoCommand
    CommandHandler <|.. BackCommand
    CommandHandler <|.. LookCommand
    CommandHandler <|.. TakeCommand
    CommandHandler <|.. DropCommand
    CommandHandler <|.. ItemsCommand
    CommandHandler <|.. EatCommand
    CommandHandler <|.. HelpCommand
    CommandHandler <|.. QuitCommand
```

---

## 6. 功能扩充设计与实现说明

本项目在保持校园冒险主题连贯性的前提下，完整实现了 5 项功能扩充，扩展后的校园地图拓扑如下：

```mermaid
flowchart LR
    pub["Campus Pub<br/>(mug 0.8kg)"] <-->|"east / west"| outside["Outside Main Entrance<br/>(起点, map 0.5kg)"]
    outside <-->|"east / west"| theater["Lecture Theater<br/>(notebook 1.2kg, projector 8.5kg)"]
    outside <-->|"south / north"| lab["Computing Lab<br/>(laptop 2.5kg, cable 0.6kg)"]
    lab <-->|"east / west"| office["Admin Office<br/>(textbook 3.0kg, keycard 0.2kg)"]
    lab -->|"south"| transporter["Magic Transporter Chamber<br/>(随机传送至任意普通房间)"]
    office -->|"south"| transporter
```

### 6.1 扩充点一：房间任意数量物件与 `look` 命令

- **设计实现**：
  - 新增 `Item` 类，封装物品标准名称、描述、重量（非负校验）以及可选的可食用属性与增益值；
  - 在 `Room` 中维护 `List<Item> items`，提供 `addItem`、`findItem`、`removeItem`、`getTotalItemWeight` 和 `getItemsDescription`，并集成到 `Room.getLongDescription()`；
  - 新增 `LookCommand`，注册指令 `look`，玩家随时可查看当前房间的描述、出口与全部物件清单及总重。

### 6.2 扩充点二：多层 `back` 路径回退导航

- **设计实现**：
  - 在 `Player` 中引入基于 `ArrayDeque<Room>` 的历史路径栈 `roomHistory`；每次调用 `moveTo(nextRoom)` 时将当前房间压栈；
  - 新增 `BackCommand`，支持：
    - `back`：回退 1 个房间，重复输入可逐层回退直至游戏起点；
    - `back <steps>`：连续回退指定正整数步数（超出历史深度时自动停在起点）；
    - 若已处于起点或参数非法，输出明确提示信息。

### 6.3 扩充点三：独立 `Player` 类、负重上限与 `take` / `drop` / `items` 命令

- **设计实现**：
  - `Player` 类封装玩家姓名（默认 `"Adventurer"`）、当前位置、随身背包 `inventory` 与最大负重 `maxWeight`（默认 `10.0kg`），并采用 `WEIGHT_EPSILON = 1e-6` 规避浮点累加边界误差；
  - `TakeCommand`（`take <item>`）：检查房间是否存在指定物品以及 `canCarry(item)`；超重时拒绝拾取并打印物品重量、当前负重与负重上限；
  - `DropCommand`（`drop <item>` / `drop all`）：支持丢弃单件指定物品或一次性将背包中所有物品放回当前房间；
  - `ItemsCommand`（`items`）：同时输出当前房间所有物品及总重量，以及玩家随身携带的所有物品、总重量与负重上限。

### 6.4 扩充点四：随机 `magic cookie` 与 `eat cookie` 命令

- **设计实现**：
  - 在 `Item` 中提供静态工厂方法 `Item.createMagicCookie()`，创建重量 `0.2kg`、可食用、负重增益 `+5.0kg` 的 `cookie` 物品；
  - `Game.createRooms()` 借助可注入的 `Random` 将魔法饼干随机投放至校园中的某个普通房间；
  - `EatCommand`（`eat <item>`）：支持吃掉随身背包中或当前房间内的可食用物品，消耗该物品后调用 `player.increaseMaxWeight(bonus)` 永久提升玩家负重上限（例如默认 `10.0kg` 提升至 `15.0kg` 后即可携带沉重的 `projector` + `laptop` + `textbook`）。

### 6.5 扩充点五：随机传送房间 `TransporterRoom`

- **设计实现**：
  - 新增 `TransporterRoom extends Room`，持有候选目的地列表 `destinationPool` 与可注入的 `Random`，重写 `isTransporter()` 返回 `true`，并提供 `selectRandomDestination()` 随机选取目标房间；
  - 将传送室连接至计算机实验室与行政办公室的南侧出口；
  - 在 `Game.movePlayerTo(Room nextRoom)` 中识别到 `TransporterRoom` 时，输出传送提示并将玩家自动传送至随机目标房间，同时保留进入传送室前的来源房间于历史栈中，确保 `back` 命令语义自洽。

---

## 7. 单元测试与代码质量度量

### 7.1 测试用例设计

项目在 `src/test/java/cn/edu/whut/sept/zuul/` 下编写了 4 个 JUnit 5 测试类，共 **18 个自动化测试方法**，覆盖正常路径、异常边界、参数校验与完整游戏主循环：

| 测试类 | 用例数 | 核心测试内容 |
| --- | --- | --- |
| `ItemAndRoomTest` | 5 | `Item` 构造与值相等、`createMagicCookie()`、非法参数异常、`Room` 出口与多物品总重、`TransporterRoom` 确定性随机传送与空池校验 |
| `PlayerTest` | 4 | `Player` 参数校验、多层 `back` 回退至起点、精确负重上限边界（10.0kg）与超重拦截、负重提升、`removeItem` 与 `dropAllItems` |
| `CommandRegistryAndParserTest` | 3 | `Command` 状态判断、`CommandRegistry` 动态注册新命令（验证 OCP）与空白名校验、`Parser` 大小写无关解析及 EOF 优雅退出 |
| `GameCommandsTest` | 6 | `help`/`quit`/未知命令、`go`/`look`/单步及多步 `back`、`take`/`drop`/`drop all`/`items` 超重控制、`cookie` 随机投放与背包/房间两种 `eat` 方式、`TransporterRoom` 传送与回退、完整 `play()` 脚本仿真与动态扩展 `ping` 命令 |

### 7.2 测试执行与 JaCoCo 覆盖率统计

执行 `mvn clean test checkstyle:check javadoc:javadoc` 全部通过（**18 run, 0 failures, 0 errors, 0 skipped**），JaCoCo 0.8.14 实测覆盖率如下：

| 指标维度 | 覆盖数 / 总数 | 覆盖率 |
| --- | --- | --- |
| 指令覆盖率（Instruction） | 1909 / 1955 | **97.65%** |
| 分支覆盖率（Branch） | 142 / 156 | **91.03%** |
| 行覆盖率（Line） | 469 / 486 | **96.50%** |
| 方法覆盖率（Method） | 113 / 118 | **95.76%** |

其中 `CommandRegistry`、`GoCommand`、`HelpCommand`、`DropCommand`、`QuitCommand`、`EatCommand`、`TakeCommand`、`LookCommand`、`ItemsCommand`、`TransporterRoom`、`Command` 等 11 个核心类均达到 **100% 指令覆盖率与 100% 行覆盖率**（未覆盖行主要为交互入口 `Main.main()` 及默认标准流便捷构造函数）。

---

## 8. 总结与反思

1. **规范与工具先行的价值**：在动手写新功能之前引入 Maven、Checkstyle 与严格 Javadoc 校验，第一时间暴露了原始样例代码中的常量命名、Javadoc 错位、未关闭 `Scanner` 等隐患，也避免了后续扩充引入技术债。
2. **设计模式带来的可维护性飞跃**：通过命令模式将 `Game.processCommand()` 解耦后，后续新增 `look`、`back`、`take`、`drop`、`items`、`eat` 6 个命令以及测试中动态注入 `ping` 命令时，主控分派逻辑始终保持零修改，深刻体会了开闭原则和单一职责原则的工程价值。
3. **可测试性是设计出来的**：将 `InputStream`、`PrintStream` 和 `Random` 通过构造方法注入后，原本强依赖人工终端交互和随机行为的冒险游戏变得完全可自动化测试，轻松达成超过 96% 的行覆盖率。
4. **小步迭代与清晰的版本痕迹**：坚持“一个功能点一个特性分支、一次独立验证与提交”，不仅大幅降低了排错成本，也让仓库的 Git 历史本身成为一份可读、可追溯的工程演化记录。
