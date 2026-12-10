package cn.edu.whut.sept.zuul.command;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 命令注册表类，集中管理所有已注册的 {@link CommandHandler} 实例。
 *
 * <p>该类取代了原始版本中基于静态数组线性查找的 {@code CommandWords} 类，
 * 使用 {@link LinkedHashMap} 提供 {@code O(1)} 时间复杂度的命令查找，并保持命令注册顺序，
 * 支持运行期动态扩展新命令。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class CommandRegistry {
    /** 按注册顺序保存命令名与对应处理器的映射表。 */
    private final Map<String, CommandHandler> handlers = new LinkedHashMap<>();

    /**
     * 构造一个空的命令注册表实例。
     */
    public CommandRegistry() {
    }

    /**
     * 向注册表中注册一个命令处理器。
     *
     * @param handler 待注册的命令处理器，不可为 {@code null}
     * @throws NullPointerException     如果 {@code handler} 或其名称为 {@code null}
     * @throws IllegalArgumentException 如果命令名称为空白字符串
     */
    public void register(CommandHandler handler) {
        Objects.requireNonNull(handler, "CommandHandler must not be null");
        String name = Objects.requireNonNull(handler.getName(), "Command name must not be null")
                .trim()
                .toLowerCase(Locale.ROOT);
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Command name must not be blank");
        }
        handlers.put(name, handler);
    }

    /**
     * 判断给定字符串是否为已注册的合法命令词。
     *
     * @param commandWord 待校验的命令词
     * @return 若已注册返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String commandWord) {
        if (commandWord == null) {
            return false;
        }
        return handlers.containsKey(commandWord.toLowerCase(Locale.ROOT));
    }

    /**
     * 根据命令词获取对应的命令处理器。
     *
     * @param commandWord 命令词
     * @return 对应的 {@link CommandHandler} 实例；未注册时返回 {@code null}
     */
    public CommandHandler getHandler(String commandWord) {
        if (commandWord == null) {
            return null;
        }
        return handlers.get(commandWord.toLowerCase(Locale.ROOT));
    }

    /**
     * 获取全部已注册命令名称的不可变集合。
     *
     * @return 命令名称集合（保持注册顺序）
     */
    public Set<String> getCommandNames() {
        return Collections.unmodifiableSet(handlers.keySet());
    }

    /**
     * 获取全部已注册命令处理器的不可变集合。
     *
     * @return 命令处理器集合（保持注册顺序）
     */
    public Collection<CommandHandler> getAllHandlers() {
        return Collections.unmodifiableCollection(handlers.values());
    }

    /**
     * 将全部已注册命令词拼接为空格分隔的字符串，便于向玩家展示。
     *
     * @return 包含所有合法命令词的字符串
     */
    public String getCommandListString() {
        return String.join("  ", handlers.keySet());
    }
}
