package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.BackCommand;
import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.CommandRegistry;
import cn.edu.whut.sept.zuul.command.DropCommand;
import cn.edu.whut.sept.zuul.command.EatCommand;
import cn.edu.whut.sept.zuul.command.GoCommand;
import cn.edu.whut.sept.zuul.command.HelpCommand;
import cn.edu.whut.sept.zuul.command.ItemsCommand;
import cn.edu.whut.sept.zuul.command.LookCommand;
import cn.edu.whut.sept.zuul.command.QuitCommand;
import cn.edu.whut.sept.zuul.command.TakeCommand;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * 该类是“World-of-Zuul”应用程序的主控类。
 *
 * <p>《World of Zuul》是一款文本冒险游戏。重构后的 {@code Game} 类采用命令模式
 * （{@link CommandRegistry} 与 {@link CommandHandler}）实现指令分派，
 * 消除了原有的 {@code if-else} 分支膨胀问题，并通过依赖注入解耦了输入输出流。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Game {
    /** 游戏默认玩家名称。 */
    public static final String DEFAULT_PLAYER_NAME = "Adventurer";

    /** 命令注册表，维护命令名与处理器的映射关系。 */
    private final CommandRegistry commandRegistry;
    /** 命令解析器，负责将用户输入解析为 Command 对象。 */
    private final Parser parser;
    /** 游戏文本输出流，默认为标准输出。 */
    private final PrintStream out;
    /** 随机数生成器，用于魔法饼干随机投放等随机机制（支持测试注入）。 */
    private final Random random;
    /** 地图中的所有普通房间集合。 */
    private final List<Room> rooms = new ArrayList<>();
    /** 当前参与游戏的玩家实体。 */
    private Player player;

    /**
     * 使用标准输入输出流创建并初始化游戏实例。
     */
    public Game() {
        this(System.in, System.out, new Random());
    }

    /**
     * 使用指定的输入输出流创建并初始化游戏实例，便于测试与集成。
     *
     * @param inputStream  用户输入流
     * @param outputStream 游戏输出流
     */
    public Game(InputStream inputStream, PrintStream outputStream) {
        this(inputStream, outputStream, new Random());
    }

    /**
     * 使用指定的输入输出流与随机数生成器创建游戏实例，支持确定性单元测试。
     *
     * @param inputStream  用户输入流
     * @param outputStream 游戏输出流
     * @param random       随机数生成器
     */
    public Game(InputStream inputStream, PrintStream outputStream, Random random) {
        this.out = Objects.requireNonNull(outputStream, "PrintStream must not be null");
        this.random = Objects.requireNonNull(random, "Random must not be null");
        this.commandRegistry = new CommandRegistry();
        registerDefaultCommands();
        this.parser = new Parser(commandRegistry, inputStream, out);
        createRooms();
    }

    /**
     * 注册系统默认支持的游戏命令处理器。
     */
    private void registerDefaultCommands() {
        commandRegistry.register(new GoCommand());
        commandRegistry.register(new BackCommand());
        commandRegistry.register(new LookCommand());
        commandRegistry.register(new TakeCommand());
        commandRegistry.register(new DropCommand());
        commandRegistry.register(new ItemsCommand());
        commandRegistry.register(new EatCommand());
        commandRegistry.register(new HelpCommand());
        commandRegistry.register(new QuitCommand());
    }

    /**
     * 创建所有房间对象并连接其出口，以构建游戏迷宫地图。
     */
    private void createRooms() {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 为各个房间放置初始物件
        outside.addItem(new Item("map", "a folded campus map", 0.5));
        theater.addItem(new Item("notebook", "a spiral lecture notebook", 1.2));
        theater.addItem(new Item("projector", "a heavy classroom projector", 8.5));
        pub.addItem(new Item("mug", "a ceramic coffee mug", 0.8));
        lab.addItem(new Item("laptop", "a silver developer laptop", 2.5));
        lab.addItem(new Item("cable", "a braided USB-C cable", 0.6));
        office.addItem(new Item("textbook", "a thick software engineering textbook", 3.0));
        office.addItem(new Item("keycard", "an admin access keycard", 0.2));

        rooms.add(outside);
        rooms.add(theater);
        rooms.add(pub);
        rooms.add(lab);
        rooms.add(office);

        // 随机在校园某个房间放置一块魔法饼干
        Room cookieRoom = rooms.get(random.nextInt(rooms.size()));
        cookieRoom.addItem(Item.createMagicCookie());

        // 创建随机传送房间并连接到实验室与办公室南侧出口
        TransporterRoom transporter = new TransporterRoom(
                "in a glowing magic transporter chamber", rooms, random);
        lab.setExit("south", transporter);
        office.setExit("south", transporter);

        player = new Player(DEFAULT_PLAYER_NAME, outside);
    }

    /**
     * 游戏主控循环，持续读取并分派执行用户命令，直到退出游戏。
     */
    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        println("Thank you for playing.  Good bye.");
    }

    /**
     * 向输出流打印欢迎信息与初始房间描述。
     */
    private void printWelcome() {
        println("");
        println("Welcome to the World of Zuul, " + player.getName() + "!");
        println("World of Zuul is a new, exciting campus adventure game.");
        println("Type 'help' if you need help.");
        println("");
        println(getCurrentRoom().getLongDescription());
    }

    /**
     * 基于命令注册表动态分派并执行用户输入的游戏指令。
     *
     * @param command 待处理的游戏指令对象
     * @return 如果执行的是退出游戏指令且确认退出，则返回 {@code true}；否则返回 {@code false}
     */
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

    /**
     * 获取当前游戏注册的命令注册表。
     *
     * @return 命令注册表实例
     */
    public CommandRegistry getCommandRegistry() {
        return commandRegistry;
    }

    /**
     * 获取命令解析器实例。
     *
     * @return 命令解析器
     */
    public Parser getParser() {
        return parser;
    }

    /**
     * 获取当前游戏玩家对象。
     *
     * @return 玩家实体
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * 获取地图中全部普通房间的不可变列表。
     *
     * @return 房间列表只读视图
     */
    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    /**
     * 获取玩家当前所处的房间对象。
     *
     * @return 当前房间对象
     */
    public Room getCurrentRoom() {
        return player.getCurrentRoom();
    }

    /**
     * 更新玩家当前所处的房间对象（不记录移动历史）。
     *
     * @param room 新的当前房间对象，不可为 {@code null}
     */
    public void setCurrentRoom(Room room) {
        player.setCurrentRoom(room);
    }

    /**
     * 将玩家移动到目标房间并记录移动历史。
     *
     * <p>如果目标房间为 {@link TransporterRoom}，则会触发随机传送机制，
     * 将玩家自动传送至候选房间池中的随机房间。</p>
     *
     * @param nextRoom 目标房间对象，不可为 {@code null}
     */
    public void movePlayerTo(Room nextRoom) {
        if (nextRoom instanceof TransporterRoom transporter) {
            println("Whoosh! You are " + transporter.getShortDescription()
                    + " and have been magically teleported!");
            Room destination = transporter.selectRandomDestination();
            player.moveTo(destination);
        } else {
            player.moveTo(nextRoom);
        }
    }

    /**
     * 向游戏输出流打印一行文本。
     *
     * @param message 待输出的消息文本
     */
    public void println(String message) {
        out.println(message);
    }
}
