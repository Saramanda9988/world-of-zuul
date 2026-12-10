package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.CommandRegistry;
import cn.edu.whut.sept.zuul.command.GoCommand;
import cn.edu.whut.sept.zuul.command.QuitCommand;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * 针对 {@link Command}、{@link CommandRegistry} 与 {@link Parser} 的单元测试。
 */
class CommandRegistryAndParserTest {

    @Test
    void testCommandValueObject() {
        Command cmd = new Command("go", "north");
        assertEquals("go", cmd.getCommandWord());
        assertEquals("north", cmd.getSecondWord());
        assertFalse(cmd.isUnknown());
        assertTrue(cmd.hasSecondWord());

        Command unknown = new Command(null, null);
        assertTrue(unknown.isUnknown());
        assertFalse(unknown.hasSecondWord());
    }

    @Test
    void testCommandRegistryDynamicRegistrationAndLookup() {
        CommandRegistry registry = new CommandRegistry();
        registry.register(new GoCommand());
        registry.register(new QuitCommand());

        assertTrue(registry.isCommand("go"));
        assertTrue(registry.isCommand("GO"));
        assertFalse(registry.isCommand("fly"));
        assertFalse(registry.isCommand(null));
        assertNotNull(registry.getHandler("quit"));
        assertNull(registry.getHandler("missing"));
        assertNull(registry.getHandler(null));
        assertEquals("go  quit", registry.getCommandListString());

        // 验证可动态注册新命令且不需修改已有分发逻辑（开闭原则）
        registry.register(new CommandHandler() {
            @Override
            public String getName() {
                return "status";
            }

            @Override
            public String getUsage() {
                return "status - Custom test command";
            }

            @Override
            public boolean execute(Game game, Command command) {
                game.println("STATUS_OK");
                return false;
            }
        });
        assertTrue(registry.isCommand("status"));
        assertEquals(3, registry.getCommandNames().size());

        assertThrows(NullPointerException.class, () -> registry.register(null));
        assertThrows(IllegalArgumentException.class, () -> registry.register(new CommandHandler() {
            @Override
            public String getName() {
                return "   ";
            }

            @Override
            public String getUsage() {
                return "";
            }

            @Override
            public boolean execute(Game game, Command command) {
                return false;
            }
        }));
    }

    @Test
    void testParserParsesCommandsCaseInsensitivelyAndHandlesEof() {
        CommandRegistry registry = new CommandRegistry();
        registry.register(new GoCommand());
        registry.register(new QuitCommand());

        String script = "GO East extra\nunknownWord arg\n\n";
        ByteArrayInputStream input = new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Parser parser = new Parser(registry, input, new PrintStream(output, true, StandardCharsets.UTF_8));

        Command first = parser.getCommand();
        assertEquals("go", first.getCommandWord());
        assertEquals("east", first.getSecondWord());

        Command second = parser.getCommand();
        assertTrue(second.isUnknown());
        assertEquals("arg", second.getSecondWord());

        Command third = parser.getCommand();
        assertTrue(third.isUnknown());
        assertFalse(third.hasSecondWord());

        // EOF 时自动返回 quit 命令避免抛出 NoSuchElementException
        Command eofCommand = parser.getCommand();
        assertEquals("quit", eofCommand.getCommandWord());
        assertFalse(eofCommand.hasSecondWord());

        parser.showCommands();
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("go  quit"));
    }
}
