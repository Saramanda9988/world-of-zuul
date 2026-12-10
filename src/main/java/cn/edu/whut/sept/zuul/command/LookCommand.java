package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * {@code look} 命令处理器，用于查看当前房间的完整信息、出口方向以及房间内的所有物品。
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class LookCommand implements CommandHandler {

    /**
     * 构造 {@code look} 命令处理器实例。
     */
    public LookCommand() {
    }

    @Override
    public String getName() {
        return "look";
    }

    @Override
    public String getUsage() {
        return "look - Inspect the current room, exits, and all items inside";
    }

    @Override
    public boolean execute(Game game, Command command) {
        game.println(game.getCurrentRoom().getLongDescription());
        return false;
    }
}
