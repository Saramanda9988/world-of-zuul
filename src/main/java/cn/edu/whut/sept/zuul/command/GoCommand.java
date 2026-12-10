package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Room;

/**
 * {@code go} 命令处理器，负责将玩家从当前房间沿指定方向移动到相邻房间。
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class GoCommand implements CommandHandler {

    /**
     * 构造 {@code go} 命令处理器实例。
     */
    public GoCommand() {
    }

    @Override
    public String getName() {
        return "go";
    }

    @Override
    public String getUsage() {
        return "go <direction> - Move to the room in the specified direction";
    }

    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            game.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            game.println("There is no door!");
        } else {
            game.setCurrentRoom(nextRoom);
            game.println(game.getCurrentRoom().getLongDescription());
        }
        return false;
    }
}
