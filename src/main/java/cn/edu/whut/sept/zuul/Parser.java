package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandRegistry;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * 命令解析器类，负责从输入流读取用户键入的文本行并将其解析为 {@link Command} 对象。
 *
 * <p>重构后的解析器支持通过构造方法注入自定义 {@link CommandRegistry}、{@link InputStream}
 * 与 {@link PrintStream}，从而解除对标准终端 I/O 的硬编码依赖，便于自动化单元测试。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Parser {
    /** 已注册的合法命令注册表。 */
    private final CommandRegistry commandRegistry;
    /** 输入流扫描器。 */
    private final Scanner reader;
    /** 输出提示符使用的打印流。 */
    private final PrintStream out;

    /**
     * 使用标准输入输出流构造命令解析器。
     *
     * @param commandRegistry 已注册命令的注册表
     */
    public Parser(CommandRegistry commandRegistry) {
        this(commandRegistry, System.in, System.out);
    }

    /**
     * 使用指定的命令注册表与输入输出流构造命令解析器。
     *
     * @param commandRegistry 已注册命令的注册表
     * @param inputStream     命令文本输入流
     * @param outputStream    提示符输出流
     */
    public Parser(CommandRegistry commandRegistry, InputStream inputStream, PrintStream outputStream) {
        this.commandRegistry = Objects.requireNonNull(commandRegistry, "CommandRegistry must not be null");
        this.reader = new Scanner(Objects.requireNonNull(inputStream, "InputStream must not be null"),
                StandardCharsets.UTF_8);
        this.out = Objects.requireNonNull(outputStream, "PrintStream must not be null");
    }

    /**
     * 读取输入流中的下一行文本并解析为 {@link Command} 对象。
     *
     * <p>命令词会自动转换为小写以实现大小写不敏感匹配；当输入流到达末尾（EOF）时，
     * 返回 {@code quit} 命令以优雅终止游戏循环。</p>
     *
     * @return 解析生成的 {@link Command} 对象
     */
    public Command getCommand() {
        out.print("> ");
        if (!reader.hasNextLine()) {
            return new Command("quit", null);
        }
        return parseLine(reader.nextLine());
    }

    /**
     * 将单行文本解析为 {@link Command} 对象。
     *
     * @param inputLine 待解析的用户输入文本行
     * @return 解析生成的 {@link Command} 对象
     */
    public Command parseLine(String inputLine) {
        String word1 = null;
        String word2 = null;

        if (inputLine != null) {
            try (Scanner tokenizer = new Scanner(inputLine)) {
                if (tokenizer.hasNext()) {
                    word1 = tokenizer.next().toLowerCase(Locale.ROOT);
                    if (tokenizer.hasNext()) {
                        word2 = tokenizer.next().toLowerCase(Locale.ROOT);
                    }
                }
            }
        }

        if (commandRegistry.isCommand(word1)) {
            return new Command(word1, word2);
        }
        return new Command(null, word2);
    }

    /**
     * 向输出流打印当前所有已注册的合法命令词。
     */
    public void showCommands() {
        out.println(commandRegistry.getCommandListString());
    }
}
