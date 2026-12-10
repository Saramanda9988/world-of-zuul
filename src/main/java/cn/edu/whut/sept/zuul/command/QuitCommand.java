package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * {@code quit} 命令处理器，用于响应玩家退出游戏的请求。
 *
 * <p>当用户仅输入 {@code quit} 时返回 {@code true} 以终止游戏循环；
 * 若附加多余参数，则输出提示并继续游戏。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class QuitCommand implements CommandHandler {

    /**
     * 构造 {@code quit} 命令处理器实例。
     */
    public QuitCommand() {
    }

    @Override
    public String getName() {
        return "quit";
    }

    @Override
    public String getUsage() {
        return "quit - Exit the game";
    }

    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            game.println("Quit what?");
            return false;
        }
        return true;
    }
}
