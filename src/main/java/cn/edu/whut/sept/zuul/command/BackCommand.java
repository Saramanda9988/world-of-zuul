package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;

/**
 * {@code back} 命令处理器，支持单步及连续多层回退至先前访问的房间，直至回到游戏起点。
 *
 * <p>支持以下两种用法：</p>
 * <ul>
 *     <li>{@code back}：回退 1 个房间，重复执行可逐层回到初始起点；</li>
 *     <li>{@code back <steps>}：连续回退指定正整数步数（若步数超过历史深度则回退至起点）。</li>
 * </ul>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class BackCommand implements CommandHandler {

    /**
     * 构造 {@code back} 命令处理器实例。
     */
    public BackCommand() {
    }

    @Override
    public String getName() {
        return "back";
    }

    @Override
    public String getUsage() {
        return "back [steps] - Return to the previous room (repeatable back to the start)";
    }

    @Override
    public boolean execute(Game game, Command command) {
        Player player = game.getPlayer();
        int steps = 1;

        if (command.hasSecondWord()) {
            try {
                steps = Integer.parseInt(command.getSecondWord());
                if (steps <= 0) {
                    game.println("Please specify a positive number of steps to go back.");
                    return false;
                }
            } catch (NumberFormatException ex) {
                game.println("Back where? Please use 'back' or 'back <positive integer>'.");
                return false;
            }
        }

        if (!player.canGoBack()) {
            game.println("You are already at the starting point and cannot go back further!");
            return false;
        }

        int actualSteps = 0;
        while (actualSteps < steps && player.goBack()) {
            actualSteps++;
        }

        if (actualSteps > 1) {
            game.println("Moved back " + actualSteps + " rooms.");
        }
        game.println(player.getCurrentRoom().getLongDescription());
        return false;
    }
}
