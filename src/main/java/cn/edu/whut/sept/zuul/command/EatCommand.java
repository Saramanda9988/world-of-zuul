package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;
import java.util.Locale;

/**
 * {@code eat} 命令处理器，支持玩家食用可食用物品（如 {@code eat cookie}）以提升负重能力。
 *
 * <p>执行时会优先查找玩家随身背包中的目标物品；若背包中未找到，则继续检查当前房间内是否存在该物品。
 * 确认物品可食用后，将其移除并增加玩家最大负重上限。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class EatCommand implements CommandHandler {

    /**
     * 构造 {@code eat} 命令处理器实例。
     */
    public EatCommand() {
    }

    @Override
    public String getName() {
        return "eat";
    }

    @Override
    public String getUsage() {
        return "eat <item> - Eat an edible item (e.g. 'eat cookie') to increase carry capacity";
    }

    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            game.println("Eat what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Player player = game.getPlayer();
        Room currentRoom = player.getCurrentRoom();

        Item item = player.findItem(itemName);
        boolean fromInventory = (item != null);
        if (item == null) {
            item = currentRoom.findItem(itemName);
        }

        if (item == null) {
            game.println("There is no '" + itemName + "' in your bag or in this room.");
            return false;
        }

        if (!item.isEdible()) {
            game.println("You cannot eat '" + item.getName() + "'!");
            return false;
        }

        if (fromInventory) {
            player.removeItem(item.getName());
        } else {
            currentRoom.removeItem(item.getName());
        }

        player.increaseMaxWeight(item.getCapacityBonus());
        game.println(String.format(Locale.ROOT,
                "Yum! You ate the %s. Your max carry weight increased by %.1fkg to %.1fkg!",
                item.getName(), item.getCapacityBonus(), player.getMaxWeight()));
        return false;
    }
}
