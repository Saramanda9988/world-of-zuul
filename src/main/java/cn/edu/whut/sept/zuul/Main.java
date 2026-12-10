package cn.edu.whut.sept.zuul;

/**
 * 《World of Zuul》应用程序的启动入口类。
 *
 * <p>该类负责实例化 {@link Game} 对象并调用其 {@link Game#play()} 方法，
 * 启动游戏主循环。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public final class Main {

    /**
     * 私有构造方法，防止工具入口类被外部实例化。
     */
    private Main() {
    }

    /**
     * 应用程序主入口方法。
     *
     * @param args 命令行启动参数（当前版本未使用）
     */
    public static void main(String[] args) {
        // 创建游戏实例并启动主控循环
        Game game = new Game();
        game.play();
    }
}
