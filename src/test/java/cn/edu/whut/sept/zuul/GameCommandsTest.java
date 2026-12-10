package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 针对 {@link Game} 及所有命令处理器的集成与功能单元测试。
 */
class GameCommandsTest {
    private ByteArrayOutputStream outBuffer;
    private Game game;

    @BeforeEach
    void setUp() {
        outBuffer = new ByteArrayOutputStream();
        ByteArrayInputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        PrintStream printStream = new PrintStream(outBuffer, true, StandardCharsets.UTF_8);
        // 固定随机种子以保证魔法饼干投放位置与传送行为在单测中可复现
        game = new Game(emptyIn, printStream, new Random(0L));
    }

    private String consumeOutput() {
        String text = outBuffer.toString(StandardCharsets.UTF_8);
        outBuffer.reset();
        return text;
    }

    @Test
    void testHelpAndUnknownAndQuitCommands() {
        assertFalse(game.processCommand(new Command("help", null)));
        String helpOut = consumeOutput();
        assertTrue(helpOut.contains("go"));
        assertTrue(helpOut.contains("back"));
        assertTrue(helpOut.contains("look"));
        assertTrue(helpOut.contains("take"));
        assertTrue(helpOut.contains("drop"));
        assertTrue(helpOut.contains("items"));
        assertTrue(helpOut.contains("eat"));

        assertFalse(game.processCommand(new Command(null, null)));
        assertTrue(consumeOutput().contains("I don't know what you mean"));

        assertFalse(game.processCommand(new Command("unregistered", null)));
        assertTrue(consumeOutput().contains("I don't know what you mean"));

        assertFalse(game.processCommand(null));
        assertTrue(consumeOutput().contains("I don't know what you mean"));

        assertFalse(game.processCommand(new Command("quit", "now")));
        assertTrue(consumeOutput().contains("Quit what?"));

        assertTrue(game.processCommand(new Command("quit", null)));
    }

    @Test
    void testGoLookAndMultiLevelBackCommands() {
        Room startRoom = game.getCurrentRoom();

        game.processCommand(new Command("look", null));
        assertTrue(consumeOutput().contains("outside the main entrance"));

        game.processCommand(new Command("go", null));
        assertTrue(consumeOutput().contains("Go where?"));

        game.processCommand(new Command("go", "north"));
        assertTrue(consumeOutput().contains("There is no door!"));

        game.processCommand(new Command("go", "south")); // -> computing lab
        Room lab = game.getCurrentRoom();
        assertTrue(consumeOutput().contains("computing lab"));

        game.processCommand(new Command("go", "east")); // -> computing admin office
        assertTrue(consumeOutput().contains("computing admin office"));

        // 校验非法参数与合法单步/多步回退
        game.processCommand(new Command("back", "abc"));
        assertTrue(consumeOutput().contains("Back where?"));

        game.processCommand(new Command("back", "0"));
        assertTrue(consumeOutput().contains("positive number"));

        game.processCommand(new Command("back", null));
        assertEquals(lab, game.getCurrentRoom());
        consumeOutput();

        game.processCommand(new Command("back", null));
        assertEquals(startRoom, game.getCurrentRoom());
        consumeOutput();

        game.processCommand(new Command("back", null));
        assertTrue(consumeOutput().contains("already at the starting point"));

        // 连续多步回退测试
        game.processCommand(new Command("go", "south"));
        game.processCommand(new Command("go", "east"));
        consumeOutput();
        game.processCommand(new Command("back", "2"));
        assertEquals(startRoom, game.getCurrentRoom());
        assertTrue(consumeOutput().contains("Moved back 2 rooms"));
    }

    @Test
    void testTakeDropItemsAndWeightLimit() {
        // 起点拾取 map (0.5kg)
        game.processCommand(new Command("take", null));
        assertTrue(consumeOutput().contains("Take what?"));

        game.processCommand(new Command("take", "ghost"));
        assertTrue(consumeOutput().contains("no item named 'ghost'"));

        game.processCommand(new Command("take", "map"));
        assertTrue(consumeOutput().contains("Picked up map"));

        // 前往 lecture theater (notebook 1.2kg, projector 8.5kg)
        game.processCommand(new Command("go", "east"));
        consumeOutput();

        game.processCommand(new Command("take", "notebook"));
        consumeOutput();
        // 当前负重 1.7kg，再拿 8.5kg 的 projector 会超过 10.0kg 上限
        game.processCommand(new Command("take", "projector"));
        assertTrue(consumeOutput().contains("Too heavy!"));
        assertEquals(2, game.getPlayer().getInventory().size());

        // 查看 items 输出房间和随身清单
        game.processCommand(new Command("items", null));
        String itemsOut = consumeOutput();
        assertTrue(itemsOut.contains("projector"));
        assertTrue(itemsOut.contains("map"));
        assertTrue(itemsOut.contains("notebook"));

        // 测试 drop 单件与 drop all
        game.processCommand(new Command("drop", null));
        assertTrue(consumeOutput().contains("Drop what?"));

        game.processCommand(new Command("drop", "ghost"));
        assertTrue(consumeOutput().contains("not carrying 'ghost'"));

        game.processCommand(new Command("drop", "map"));
        assertTrue(consumeOutput().contains("Dropped map"));
        assertNotNull(game.getCurrentRoom().findItem("map"));

        game.processCommand(new Command("drop", "all"));
        assertTrue(consumeOutput().contains("Dropped all 1 item(s)"));
        assertTrue(game.getPlayer().getInventory().isEmpty());

        game.processCommand(new Command("drop", "all"));
        assertTrue(consumeOutput().contains("not carrying any items"));
    }

    @Test
    void testMagicCookiePlacementAndEatCommand() {
        // 验证随机投放的魔法饼干一定存在于地图的某个房间中
        Room cookieRoom = game.getRooms().stream()
                .filter(room -> room.findItem("cookie") != null)
                .findFirst()
                .orElse(null);
        assertNotNull(cookieRoom, "A magic cookie should be placed in one of the rooms");

        game.processCommand(new Command("eat", null));
        assertTrue(consumeOutput().contains("Eat what?"));

        game.processCommand(new Command("eat", "map"));
        assertTrue(consumeOutput().contains("cannot eat 'map'"));

        game.processCommand(new Command("eat", "ghost"));
        assertTrue(consumeOutput().contains("There is no 'ghost'"));

        // 移动到含魔法饼干的房间并拾取后食用
        game.setCurrentRoom(cookieRoom);
        double originalMax = game.getPlayer().getMaxWeight();
        game.processCommand(new Command("take", "cookie"));
        consumeOutput();

        game.processCommand(new Command("eat", "cookie"));
        String eatOut = consumeOutput();
        assertTrue(eatOut.contains("Yum!"));
        assertEquals(originalMax + Item.MAGIC_COOKIE_BONUS, game.getPlayer().getMaxWeight(), 1e-6);

        // 也支持直接吃掉房间里的魔法饼干
        game.getCurrentRoom().addItem(Item.createMagicCookie());
        game.processCommand(new Command("eat", "cookie"));
        assertEquals(originalMax + 2 * Item.MAGIC_COOKIE_BONUS, game.getPlayer().getMaxWeight(), 1e-6);
    }

    @Test
    void testTransporterRoomTeleportation() {
        // 从起点向南进入 computing lab，再向南进入随机传送房间
        game.processCommand(new Command("go", "south"));
        Room lab = game.getCurrentRoom();
        consumeOutput();

        game.processCommand(new Command("go", "south"));
        String teleportOut = consumeOutput();
        assertTrue(teleportOut.contains("magically teleported"));
        assertFalse(game.getCurrentRoom().isTransporter());
        assertTrue(game.getRooms().contains(game.getCurrentRoom()));

        // 回退可返回进入传送房前的 computing lab
        game.processCommand(new Command("back", null));
        assertEquals(lab, game.getCurrentRoom());
    }

    @Test
    void testPlayLoopAndDynamicCommandExtension() {
        String script = "look\nping\nquit\n";
        ByteArrayInputStream scriptIn = new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream scriptOut = new ByteArrayOutputStream();
        Game customGame = new Game(scriptIn, new PrintStream(scriptOut, true, StandardCharsets.UTF_8), new Random(1L));

        // 动态注册扩展命令 ping，验证无需修改 Game.processCommand 即可生效
        customGame.getCommandRegistry().register(new CommandHandler() {
            @Override
            public String getName() {
                return "ping";
            }

            @Override
            public String getUsage() {
                return "ping - Health check command";
            }

            @Override
            public boolean execute(Game g, Command c) {
                g.println("PONG!");
                return false;
            }
        });

        customGame.play();
        String fullOutput = scriptOut.toString(StandardCharsets.UTF_8);
        assertTrue(fullOutput.contains("Welcome to the World of Zuul"));
        assertTrue(fullOutput.contains("PONG!"));
        assertTrue(fullOutput.contains("Thank you for playing"));
    }
}
