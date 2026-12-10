package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;
import java.util.List;
import java.util.Locale;

/**
 * {@code drop} 命令处理器，用于将玩家随身携带的某件或全部物品丢弃到当前房间。
 *
 * <p>支持 {@code drop <item>} 丢弃指定单件物品，以及 {@code drop all} 一次性丢弃全部物品。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class DropCommand implements CommandHandler {

    /**
     * 构造 {@code drop} 命令处理器实例。
     */
    public DropCommand() {
    }

    @Override
    public String getName() {
        return "drop";
    }

    @Override
    public String getUsage() {
        return "drop <item|all> - Drop a carried item or all carried items into the room";
    }

    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            game.println("Drop what?");
            return false;
        }

        String target = command.getSecondWord();
        Player player = game.getPlayer();
        Room currentRoom = player.getCurrentRoom();

        if ("all".equalsIgnoreCase(target)) {
            List<Item> droppedItems = player.dropAllItems();
            if (droppedItems.isEmpty()) {
                game.println("You are not carrying any items to drop.");
                return false;
            }
            for (Item item : droppedItems) {
                currentRoom.addItem(item);
            }
            game.println("Dropped all " + droppedItems.size() + " item(s) into the room.");
            return false;
        }

        Item removed = player.removeItem(target);
        if (removed == null) {
            game.println("You are not carrying '" + target + "'.");
            return false;
        }

        currentRoom.addItem(removed);
        game.println(String.format(Locale.ROOT,
                "Dropped %s. Current load: %.1fkg / %.1fkg.",
                removed, player.getCurrentWeight(), player.getMaxWeight()));
        return false;
    }
}
