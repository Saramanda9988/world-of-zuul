/**
 * 游戏命令处理子包，基于命令模式（Command Pattern）实现指令的模块化封装与动态注册。
 *
 * <p>新增游戏指令时只需实现 {@link cn.edu.whut.sept.zuul.command.CommandHandler} 接口
 * 并在 {@link cn.edu.whut.sept.zuul.command.CommandRegistry} 中注册，无需修改
 * {@link cn.edu.whut.sept.zuul.Game} 的分发逻辑，满足开闭原则（OCP）。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
package cn.edu.whut.sept.zuul.command;
