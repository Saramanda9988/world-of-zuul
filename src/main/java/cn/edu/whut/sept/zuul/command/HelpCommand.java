package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * {@code help} 命令处理器，向玩家输出游戏背景提示及所有已注册命令的用法说明。
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class HelpCommand implements CommandHandler {

    /**
     * 构造 {@code help} 命令处理器实例。
     */
    public HelpCommand() {
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getUsage() {
        return "help - Show available commands and usage";
    }

    @Override
    public boolean execute(Game game, Command command) {
        game.println("You are lost. You are alone. You wander");
        game.println("around at the university.");
        game.println("");
        game.println("Your command words are:");
        game.println("  " + game.getCommandRegistry().getCommandListString());
        game.println("");
        game.println("Command usage:");
        for (CommandHandler handler : game.getCommandRegistry().getAllHandlers()) {
            game.println("  " + handler.getUsage());
        }
        return false;
    }
}
