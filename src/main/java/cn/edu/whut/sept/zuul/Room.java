package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 房间类，表示《World of Zuul》游戏世界中的一个场景位置。
 *
 * <p>每个 {@code Room} 对象包含一段场景描述、若干通往相邻房间的出口映射，
 * 以及存放在该房间内的任意数量 {@link Item} 物品列表。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Room {
    /** 房间的简短文字描述。 */
    private final String description;
    /** 存储房间出口的有序映射表，键为方向字符串，值为该方向连接的相邻房间对象。 */
    private final Map<String, Room> exits;
    /** 存放在当前房间中的物品列表。 */
    private final List<Item> items;

    /**
     * 创建一个具有指定描述的房间实例，初始状态下不包含任何出口与物品。
     *
     * @param description 房间的文字描述（如 "in a computing lab"）
     */
    public Room(String description) {
        this.description = Objects.requireNonNull(description, "Room description must not be null");
        this.exits = new LinkedHashMap<>();
        this.items = new ArrayList<>();
    }

    /**
     * 为当前房间定义一个通往相邻房间的出口。
     *
     * @param direction 出口方向名称（如 "north"、"east"、"south"、"west"）
     * @param neighbor  该方向所连接的相邻房间对象
     */
    public void setExit(String direction, Room neighbor) {
        Objects.requireNonNull(direction, "Direction must not be null");
        Objects.requireNonNull(neighbor, "Neighbor room must not be null");
        exits.put(direction.toLowerCase(Locale.ROOT), neighbor);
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
     * 获取房间的完整详细描述，包含位置说明、所有可用出口以及房间内的物品信息。
     *
     * @return 房间的完整详细描述字符串
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemsDescription();
    }

    /**
     * 生成包含当前房间所有出口方向的字符串表示。
     *
     * @return 形如 {@code "Exits: north west"} 的出口汇总字符串
     */
    private String getExitString() {
        StringBuilder builder = new StringBuilder("Exits:");
        Set<String> keys = exits.keySet();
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
        if (direction == null) {
            return null;
        }
        return exits.get(direction.toLowerCase(Locale.ROOT));
    }

    /**
     * 向当前房间添加一件物品。
     *
     * @param item 待放入房间的物品对象，不可为 {@code null}
     */
    public void addItem(Item item) {
        items.add(Objects.requireNonNull(item, "Item must not be null"));
    }

    /**
     * 按名称从当前房间查找一件物品（不区分大小写，不移除）。
     *
     * @param itemName 物品名称
     * @return 匹配到的第一件物品；若不存在则返回 {@code null}
     */
    public Item findItem(String itemName) {
        if (itemName == null) {
            return null;
        }
        String target = itemName.trim().toLowerCase(Locale.ROOT);
        for (Item item : items) {
            if (item.getName().equals(target)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称从当前房间移除并返回一件物品（不区分大小写）。
     *
     * @param itemName 待移除的物品名称
     * @return 被移除的物品对象；若房间中不存在该物品则返回 {@code null}
     */
    public Item removeItem(String itemName) {
        if (itemName == null) {
            return null;
        }
        String target = itemName.trim().toLowerCase(Locale.ROOT);
        Iterator<Item> iterator = items.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (item.getName().equals(target)) {
                iterator.remove();
                return item;
            }
        }
        return null;
    }

    /**
     * 获取当前房间内全部物品的不可变列表。
     *
     * @return 物品列表的只读视图
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * 判断当前房间是否包含至少一件物品。
     *
     * @return 有物品返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasItems() {
        return !items.isEmpty();
    }

    /**
     * 计算当前房间内所有物品的总重量。
     *
     * @return 房间物品总重量（单位：kg）
     */
    public double getTotalItemWeight() {
        double total = 0.0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断当前房间是否具备随机传送功能。
     *
     * @return 普通房间固定返回 {@code false}；传送房间子类返回 {@code true}
     */
    public boolean isTransporter() {
        return false;
    }

    /**
     * 生成当前房间所有物品的格式化描述文本，包含各物品名称、描述、单重与总重。
     *
     * @return 房间物品清单字符串
     */
    public String getItemsDescription() {
        if (items.isEmpty()) {
            return "Items in room: none (total: 0.0kg)";
        }
        StringBuilder builder = new StringBuilder("Items in room:\n");
        for (Item item : items) {
            builder.append("  - ").append(item).append('\n');
        }
        builder.append(String.format(Locale.ROOT, "  Total weight: %.1fkg", getTotalItemWeight()));
        return builder.toString();
    }
}
