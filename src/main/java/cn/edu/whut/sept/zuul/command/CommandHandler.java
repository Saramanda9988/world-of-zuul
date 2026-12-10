package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 游戏命令处理器接口（命令模式核心抽象）。
 *
 * <p>每个具体游戏指令均应实现本接口，以将命令的语义定义、使用说明与执行逻辑
 * 从 {@link Game} 主控类中解耦，从而消除冗长的 {@code if-else} 分支判断。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public interface CommandHandler {

    /**
     * 获取该命令对应的唯一关键字（小写）。
     *
     * @return 命令关键字，例如 {@code "go"}、{@code "help"}、{@code "quit"}
     */
    String getName();

    /**
     * 获取该命令的简短用法说明，用于在 {@code help} 指令中向玩家展示。
     *
     * @return 命令用法说明文本
     */
    String getUsage();

    /**
     * 执行当前命令逻辑。
     *
     * @param game    当前游戏上下文实例
     * @param command 解析后的用户输入命令对象
     * @return 如果执行该命令后应当退出游戏主循环则返回 {@code true}，否则返回 {@code false}
     */
    boolean execute(Game game, Command command);
}
