package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;
import java.util.Locale;

/**
 * {@code take} 命令处理器，用于将当前房间内的指定物品拾取到玩家背包中。
 *
 * <p>拾取前会校验物品是否存在于当前房间以及拾取后是否超出玩家最大负重上限；
 * 若超出负重，则拒绝拾取并向玩家输出当前负重、物品重量与负重上限提示。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class TakeCommand implements CommandHandler {

    /**
     * 构造 {@code take} 命令处理器实例。
     */
    public TakeCommand() {
    }

    @Override
    public String getName() {
        return "take";
    }

    @Override
    public String getUsage() {
        return "take <item> - Pick up an item from the current room";
    }

    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            game.println("Take what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Player player = game.getPlayer();
        Room currentRoom = player.getCurrentRoom();

        Item item = currentRoom.findItem(itemName);
        if (item == null) {
            game.println("There is no item named '" + itemName + "' in this room.");
            return false;
        }

        if (!player.canCarry(item)) {
            game.println(String.format(Locale.ROOT,
                    "Too heavy! Cannot carry '%s' (%.1fkg). Current load: %.1fkg / %.1fkg.",
                    item.getName(), item.getWeight(),
                    player.getCurrentWeight(), player.getMaxWeight()));
            return false;
        }

        currentRoom.removeItem(item.getName());
        player.pickUpItem(item);
        game.println(String.format(Locale.ROOT,
                "Picked up %s. Current load: %.1fkg / %.1fkg.",
                item, player.getCurrentWeight(), player.getMaxWeight()));
        return false;
    }
}
