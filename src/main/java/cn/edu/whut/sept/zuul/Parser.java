package cn.edu.whut.sept.zuul;

import java.util.Locale;
import java.util.Scanner;

/**
 * 命令解析器类，负责从标准输入读取用户键入的文本行并将其解析为 {@link Command} 对象。
 *
 * <p>每次调用 {@link #getCommand()} 时，解析器从终端读取一行文本，
 * 提取前两个以空白字符分隔的单词，并借助 {@link CommandWords} 校验第一个单词是否为合法命令。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser {
    /** 保存所有合法命令词的词汇表对象。 */
    private CommandWords commands;
    /** 绑定标准输入流（{@code System.in}）的扫描器，用于读取用户输入。 */
    private Scanner reader;

    /**
     * 构造一个默认命令解析器，初始化合法命令词汇表和标准输入扫描器。
     */
    public Parser() {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取用户输入的下一行文本并解析为 {@link Command} 对象。
     *
     * <p>若输入行包含超过两个单词，其余单词将被忽略；
     * 若第一个单词不在合法命令表中，则返回的命令对象其命令词为 {@code null}。</p>
     *
     * @return 解析生成的 {@link Command} 命令对象
     */
    public Command getCommand() {
        String inputLine;
        String word1 = null;
        String word2 = null;

        // 打印命令行提示符并读取一整行用户输入；若输入流已结束则优雅返回 quit 指令
        System.out.print("> ");
        if (!reader.hasNextLine()) {
            return new Command("quit", null);
        }
        inputLine = reader.nextLine();

        // 使用 try-with-resources 管理分词器，避免资源泄漏
        try (Scanner tokenizer = new Scanner(inputLine)) {
            if (tokenizer.hasNext()) {
                word1 = tokenizer.next().toLowerCase(Locale.ROOT);
                if (tokenizer.hasNext()) {
                    word2 = tokenizer.next().toLowerCase(Locale.ROOT);
                }
            }
        }

        // 校验首词是否为已注册的合法命令，并构造对应 Command 实例
        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        } else {
            return new Command(null, word2);
        }
    }

    /**
     * 向标准输出打印所有当前支持的合法命令词。
     */
    public void showCommands() {
        commands.showAll();
    }
}
