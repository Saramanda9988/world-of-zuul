package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 房间类，表示《World of Zuul》游戏世界中的一个场景位置。
 *
 * <p>每个 {@code Room} 对象包含一段场景描述以及若干通往其他房间的出口映射，
 * 出口通过方向名称（如 {@code "north"}、{@code "east"}）与目标房间关联。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Room {
    /** 房间的简短文字描述。 */
    private final String description;
    /** 存储房间出口的有序映射表，键为方向字符串，值为该方向连接的相邻房间对象。 */
    private final Map<String, Room> exits;

    /**
     * 创建一个具有指定描述的房间实例，初始状态下不包含任何出口。
     *
     * @param description 房间的文字描述（如 "in a computing lab"）
     */
    public Room(String description) {
        this.description = description;
        this.exits = new LinkedHashMap<>();
    }

    /**
     * 为当前房间定义一个通往相邻房间的出口。
     *
     * @param direction 出口方向名称（如 "north"、"east"、"south"、"west"）
     * @param neighbor  该方向所连接的相邻房间对象
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述（即构造时传入的描述文本）。
     *
     * @return 房间简短描述字符串
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * 获取房间的完整详细描述，包含位置说明和所有可用出口列表。
     *
     * @return 形如 {@code "You are in a computing lab.\nExits: north east"} 的详细描述字符串
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 生成包含当前房间所有出口方向的字符串表示。
     *
     * @return 形如 {@code "Exits: north west"} 的出口汇总字符串
     */
    private String getExitString() {
        StringBuilder builder = new StringBuilder("Exits:");
        Set<String> keys = exits.keySet();
        // 使用 StringBuilder 拼接出口方向，避免循环内重复创建 String 对象
        for (String exit : keys) {
            builder.append(' ').append(exit);
        }
        return builder.toString();
    }

    /**
     * 根据指定方向获取相邻的房间对象。
     *
     * @param direction 出口方向名称
     * @return 对应方向的相邻房间；若该方向不存在出口，则返回 {@code null}
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }
}
