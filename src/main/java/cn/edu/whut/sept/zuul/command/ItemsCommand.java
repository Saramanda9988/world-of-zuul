package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;

/**
 * {@code items} 命令处理器，用于打印当前房间内的全部物品及总重量，
 * 以及玩家随身携带的全部物品、总重量和负重上限。
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class ItemsCommand implements CommandHandler {

    /**
     * 构造 {@code items} 命令处理器实例。
     */
    public ItemsCommand() {
    }

    @Override
    public String getName() {
        return "items";
    }

    @Override
    public String getUsage() {
        return "items - List all items and total weight in the room and in your bag";
    }

    @Override
    public boolean execute(Game game, Command command) {
        Player player = game.getPlayer();
        game.println(player.getCurrentRoom().getItemsDescription());
        game.println(player.getInventoryDescription());
        return false;
    }
}
