package cn.edu.whut.sept.zuul;

/**
 * 游戏命令数据封装类，用于存储用户输入的一条解析后的指令。
 *
 * <p>一条命令目前由两个字符串组成：命令动词（{@code commandWord}）和可选的第二个参数词
 * （{@code secondWord}）。例如用户输入 {@code "go east"} 时，命令词为 {@code "go"}，
 * 第二参数词为 {@code "east"}。</p>
 *
 * <p>如果用户输入了无法识别的命令，则 {@code commandWord} 为 {@code null}，
 * 可通过 {@link #isUnknown()} 进行判断。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Command {
    /** 命令主词（动词），若为未知命令则为 {@code null}。 */
    private String commandWord;
    /** 命令的第二个参数词，若无附加参数则为 {@code null}。 */
    private String secondWord;

    /**
     * 创建一个命令对象。两个参数均允许为 {@code null}。
     *
     * @param firstWord  命令主词；若无法被识别则传入 {@code null}
     * @param secondWord 命令的第二个参数词；若无参数则传入 {@code null}
     */
    public Command(String firstWord, String secondWord) {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取当前命令的主词（第一个单词）。
     *
     * @return 命令主词；若该命令为未知命令则返回 {@code null}
     */
    public String getCommandWord() {
        return commandWord;
    }

    /**
     * 获取当前命令的第二个参数词。
     *
     * @return 第二参数词；若该命令没有附加参数则返回 {@code null}
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断当前命令是否为系统无法识别的未知命令。
     *
     * @return 如果命令主词为 {@code null} 返回 {@code true}，否则返回 {@code false}
     */
    public boolean isUnknown() {
        return (commandWord == null);
    }

    /**
     * 判断当前命令是否包含第二个参数词。
     *
     * @return 如果存在第二参数词返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasSecondWord() {
        return (secondWord != null);
    }
}
