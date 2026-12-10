package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 玩家实体类，封装玩家基本信息、当前位置、移动轨迹栈以及随身背包与负重限制。
 *
 * <p>通过将玩家状态从 {@link Game} 中抽离，实现了领域模型的单一职责：</p>
 * <ul>
 *     <li>使用双端队列 {@link Deque} 维护访问过的房间历史栈，支持多层 {@code back} 回退；</li>
 *     <li>维护随身物品列表与最大负重上限，提供拾取、丢弃、负重校验及负重提升能力。</li>
 * </ul>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class Player {
    /** 玩家默认最大负重上限（单位：千克）。 */
    public static final double DEFAULT_MAX_WEIGHT = 10.0;
    /** 浮点数比较容差，避免二进制浮点累加精度误差导致边界判定失误。 */
    private static final double WEIGHT_EPSILON = 1e-6;

    /** 玩家姓名。 */
    private final String name;
    /** 玩家当前所在的房间。 */
    private Room currentRoom;
    /** 玩家历史路径栈，栈顶为上一次停留的房间。 */
    private final Deque<Room> roomHistory;
    /** 玩家随身携带的物品列表。 */
    private final List<Item> inventory;
    /** 玩家允许携带的最大物品总重量（单位：千克）。 */
    private double maxWeight;

    /**
     * 使用默认最大负重构造玩家对象。
     *
     * @param name      玩家姓名，不可为空白
     * @param startRoom 玩家初始所处房间，不可为 {@code null}
     */
    public Player(String name, Room startRoom) {
        this(name, startRoom, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 使用指定最大负重构造玩家对象。
     *
     * @param name      玩家姓名，不可为空白
     * @param startRoom 玩家初始所处房间，不可为 {@code null}
     * @param maxWeight 玩家最大负重上限（单位：kg），不可为负数
     * @throws NullPointerException     如果 {@code name} 或 {@code startRoom} 为 {@code null}
     * @throws IllegalArgumentException 如果 {@code name} 为空白或 {@code maxWeight} 为负数
     */
    public Player(String name, Room startRoom, double maxWeight) {
        String trimmedName = Objects.requireNonNull(name, "Player name must not be null").trim();
        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        if (maxWeight < 0) {
            throw new IllegalArgumentException("Max weight must not be negative");
        }
        this.name = trimmedName;
        this.currentRoom = Objects.requireNonNull(startRoom, "Start room must not be null");
        this.maxWeight = maxWeight;
        this.roomHistory = new ArrayDeque<>();
        this.inventory = new ArrayList<>();
    }

    /**
     * 获取玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取玩家当前所处房间。
     *
     * @return 当前房间对象
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * 将玩家移动到指定房间，并将移动前的房间压入历史轨迹栈以便后续回退。
     *
     * @param nextRoom 目标房间，不可为 {@code null}
     */
    public void moveTo(Room nextRoom) {
        Objects.requireNonNull(nextRoom, "Next room must not be null");
        roomHistory.push(currentRoom);
        currentRoom = nextRoom;
    }

    /**
     * 直接设置玩家当前所在房间（不记录历史轨迹，常用于初始化或特殊状态重置）。
     *
     * @param room 目标房间，不可为 {@code null}
     */
    public void setCurrentRoom(Room room) {
        this.currentRoom = Objects.requireNonNull(room, "Room must not be null");
    }

    /**
     * 判断玩家是否可以回退到上一个房间。
     *
     * @return 若历史轨迹栈非空返回 {@code true}，否则返回 {@code false}
     */
    public boolean canGoBack() {
        return !roomHistory.isEmpty();
    }

    /**
     * 获取当前可回退的历史步数。
     *
     * @return 历史轨迹栈深度
     */
    public int getHistorySize() {
        return roomHistory.size();
    }

    /**
     * 回退到上一个访问过的房间。
     *
     * @return 如果成功回退返回 {@code true}；若已在起点无路可退则返回 {@code false}
     */
    public boolean goBack() {
        if (roomHistory.isEmpty()) {
            return false;
        }
        currentRoom = roomHistory.pop();
        return true;
    }

    /**
     * 获取玩家当前最大负重上限。
     *
     * @return 最大负重（单位：kg）
     */
    public double getMaxWeight() {
        return maxWeight;
    }

    /**
     * 提升玩家的最大负重上限（例如食用魔法饼干后触发）。
     *
     * @param bonus 增加的负重上限值（单位：kg），必须大于等于 0
     * @throws IllegalArgumentException 如果 {@code bonus} 为负数
     */
    public void increaseMaxWeight(double bonus) {
        if (bonus < 0) {
            throw new IllegalArgumentException("Weight capacity bonus must not be negative");
        }
        this.maxWeight += bonus;
    }

    /**
     * 计算玩家当前随身携带所有物品的总重量。
     *
     * @return 当前携带总重量（单位：kg）
     */
    public double getCurrentWeight() {
        double total = 0.0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断玩家在当前负重下是否还能额外携带指定物品。
     *
     * @param item 待校验的物品
     * @return 若拾取后总重不超过最大负重返回 {@code true}，否则返回 {@code false}
     */
    public boolean canCarry(Item item) {
        Objects.requireNonNull(item, "Item must not be null");
        return getCurrentWeight() + item.getWeight() <= maxWeight + WEIGHT_EPSILON;
    }

    /**
     * 尝试拾取指定物品加入玩家背包。
     *
     * @param item 待拾取的物品
     * @return 若未超重且成功加入背包返回 {@code true}；超重则返回 {@code false}
     */
    public boolean pickUpItem(Item item) {
        Objects.requireNonNull(item, "Item must not be null");
        if (!canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 按名称在玩家背包中查找物品（不区分大小写，不移除）。
     *
     * @param itemName 物品名称
     * @return 匹配到的第一件物品；不存在则返回 {@code null}
     */
    public Item findItem(String itemName) {
        if (itemName == null) {
            return null;
        }
        String target = itemName.trim().toLowerCase(Locale.ROOT);
        for (Item item : inventory) {
            if (item.getName().equals(target)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称从玩家背包中移除并返回指定物品（不区分大小写）。
     *
     * @param itemName 待移除的物品名称
     * @return 被移除的物品对象；若背包中无该物品则返回 {@code null}
     */
    public Item removeItem(String itemName) {
        if (itemName == null) {
            return null;
        }
        String target = itemName.trim().toLowerCase(Locale.ROOT);
        Iterator<Item> iterator = inventory.iterator();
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
     * 清空并返回玩家背包中的全部物品。
     *
     * @return 原先携带的全部物品列表副本
     */
    public List<Item> dropAllItems() {
        List<Item> dropped = new ArrayList<>(inventory);
        inventory.clear();
        return dropped;
    }

    /**
     * 获取玩家随身携带物品的不可变列表视图。
     *
     * @return 背包物品列表的只读视图
     */
    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * 生成玩家背包物品清单及负重状态的格式化字符串。
     *
     * @return 格式化后的玩家物品清单
     */
    public String getInventoryDescription() {
        if (inventory.isEmpty()) {
            return String.format(Locale.ROOT,
                    "Items carried by %s: none (total: 0.0kg / max: %.1fkg)", name, maxWeight);
        }
        StringBuilder builder = new StringBuilder("Items carried by ").append(name).append(":\n");
        for (Item item : inventory) {
            builder.append("  - ").append(item).append('\n');
        }
        builder.append(String.format(Locale.ROOT,
                "  Total weight: %.1fkg / max: %.1fkg", getCurrentWeight(), maxWeight));
        return builder.toString();
    }
}
