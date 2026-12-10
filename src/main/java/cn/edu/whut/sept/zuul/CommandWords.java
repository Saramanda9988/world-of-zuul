package cn.edu.whut.sept.zuul;

/**
 * 合法命令词汇表类，保存《World of Zuul》游戏所支持的全部命令关键字。
 *
 * <p>该类配合 {@link Parser} 使用，用于在用户输入指令时验证其合法性，
 * 并向用户展示全部可用命令。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords {
    /** 定义游戏支持的全部合法命令词常量数组。 */
    private static final String[] validCommands = {
        "go", "quit", "help"
    };

    /**
     * 默认构造方法，初始化命令词汇表对象。
     */
    public CommandWords() {
        // 当前命令列表为静态常量数组，构造时无需额外初始化
    }

    /**
     * 检查给定字符串是否为游戏支持的合法命令词。
     *
     * @param aString 待校验的命令词字符串
     * @return 如果 {@code aString} 存在于合法命令数组中返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString) {
        for (int i = 0; i < validCommands.length; i++) {
            if (validCommands[i].equals(aString)) {
                return true;
            }
        }
        // 未匹配到任何已注册的合法命令
        return false;
    }

    /**
     * 将所有合法命令词依次输出到标准控制台。
     */
    public void showAll() {
        for (String command : validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
