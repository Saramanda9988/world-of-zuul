package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 *
 * <p>《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 可以通过扩展该游戏的功能使它更有趣。</p>
 *
 * <p>如果想开始执行这个游戏，用户需要创建 {@code Game} 类的一个实例并调用 {@link #play()} 方法。
 * {@code Game} 类的实例将创建并初始化所有其他类：它创建所有房间，并将它们连接成迷宫；
 * 它创建解析器接收用户输入，并将用户输入转换成命令后开始运行游戏。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /** 命令解析器，负责读取并解析用户在控制台输入的指令。 */
    private Parser parser;
    /** 记录玩家当前所处的房间对象。 */
    private Room currentRoom;

    /**
     * 创建游戏并初始化内部房间地图数据和命令解析器。
     */
    public Game() {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接其出口，以构建游戏迷宫地图。
     */
    private void createRooms() {
        Room outside;
        Room theater;
        Room pub;
        Room lab;
        Room office;

        // 创建校园迷宫中的各个房间实例
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 初始化各房间之间的方向出口连接关系
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 设置游戏初始起点为大学主入口外
        currentRoom = outside;
    }

    /**
     * 游戏主控循环，持续读取并执行用户命令，直到用户输入退出命令后结束程序。
     */
    public void play() {
        printWelcome();

        // 进入命令处理主循环：不断获取用户输入并分派执行，直到游戏结束
        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向终端输出游戏欢迎信息及初始房间描述。
     */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 解析并分派执行用户输入的游戏指令。
     *
     * @param command 待处理的游戏指令对象，由解析器根据用户输入生成
     * @return 如果执行的是游戏退出指令且确认退出，则返回 {@code true}；否则返回 {@code false}
     */
    private boolean processCommand(Command command) {
        boolean wantToQuit = false;

        // 若指令无法被词汇表识别，提示用户并保持游戏继续运行
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        // 根据主命令词分派到对应的处理方法
        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        } else if (commandWord.equals("go")) {
            goRoom(command);
        } else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }
        return wantToQuit;
    }

    /**
     * 执行 {@code help} 指令，在终端打印游戏背景提示与所有可用命令列表。
     */
    private void printHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 {@code go} 指令，尝试沿指定方向移动到相邻房间。
     *
     * <p>如果该出口连接了有效房间，则切换当前房间并输出新房间描述；
     * 否则向用户输出错误提示信息。</p>
     *
     * @param command 包含移动方向（第二参数词）的游戏指令对象
     */
    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            // 缺少方向参数时无法确定移动目标
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // 查询当前房间在指定方向上的相邻房间
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行 {@code quit} 指令以退出游戏。
     *
     * <p>如果用户在 {@code quit} 后附加了多余参数，则拒绝直接退出并向用户反问确认。</p>
     *
     * @param command 退出指令对象
     * @return 如果确认退出游戏则返回 {@code true}，否则返回 {@code false}
     */
    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        } else {
            return true;
        }
    }
}
