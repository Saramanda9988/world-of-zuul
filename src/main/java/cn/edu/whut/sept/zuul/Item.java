package cn.edu.whut.sept.zuul;

import java.util.Locale;
import java.util.Objects;

/**
 * 物品实体类，表示游戏世界中可放置在房间或由玩家随身携带的物件。
 *
 * <p>每件物品均具有唯一短名称（用于命令交互，如 {@code "book"}）、详细描述和重量值（单位：kg）。
 * 部分特殊物品（如魔法饼干）还可标记为可食用，并在食用后提升玩家负重上限。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class Item {
    /** 魔法饼干默认提供的负重上限增益（单位：千克）。 */
    public static final double MAGIC_COOKIE_BONUS = 5.0;
    /** 魔法饼干默认重量（单位：千克）。 */
    public static final double MAGIC_COOKIE_WEIGHT = 0.2;

    /** 物品名称（标准化为小写，用于命令参数匹配）。 */
    private final String name;
    /** 物品的详细描述文本。 */
    private final String description;
    /** 物品重量（单位：千克，非负）。 */
    private final double weight;
    /** 标记该物品是否可被食用。 */
    private final boolean edible;
    /** 食用该物品后为玩家增加的负重上限值（单位：千克）。 */
    private final double capacityBonus;

    /**
     * 构造一件普通的不可食用物品。
     *
     * @param name        物品名称，不可为空白
     * @param description 物品描述，不可为 {@code null}
     * @param weight      物品重量（单位：kg），不可为负数
     * @throws NullPointerException     如果 {@code name} 或 {@code description} 为 {@code null}
     * @throws IllegalArgumentException 如果 {@code name} 为空白或 {@code weight} 小于 0
     */
    public Item(String name, String description, double weight) {
        this(name, description, weight, false, 0.0);
    }

    /**
     * 构造一件可配置是否可食用及负重增益的物品。
     *
     * @param name          物品名称，不可为空白
     * @param description   物品描述，不可为 {@code null}
     * @param weight        物品重量（单位：kg），不可为负数
     * @param edible        是否可食用
     * @param capacityBonus 食用后增加的负重上限（单位：kg），不可为负数
     * @throws NullPointerException     如果 {@code name} 或 {@code description} 为 {@code null}
     * @throws IllegalArgumentException 如果 {@code name} 为空白，或 {@code weight} / {@code capacityBonus} 小于 0
     */
    public Item(String name, String description, double weight, boolean edible, double capacityBonus) {
        String normalizedName = Objects.requireNonNull(name, "Item name must not be null")
                .trim()
                .toLowerCase(Locale.ROOT);
        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        Objects.requireNonNull(description, "Item description must not be null");
        if (weight < 0) {
            throw new IllegalArgumentException("Item weight must not be negative");
        }
        if (capacityBonus < 0) {
            throw new IllegalArgumentException("Capacity bonus must not be negative");
        }
        this.name = normalizedName;
        this.description = description;
        this.weight = weight;
        this.edible = edible;
        this.capacityBonus = capacityBonus;
    }

    /**
     * 创建一块标准的魔法饼干物品，食用后可提升玩家负重上限。
     *
     * @return 魔法饼干 {@link Item} 实例
     */
    public static Item createMagicCookie() {
        return new Item(
                "cookie",
                "a glowing magic cookie that boosts carry capacity",
                MAGIC_COOKIE_WEIGHT,
                true,
                MAGIC_COOKIE_BONUS);
    }

    /**
     * 获取物品的标准小写名称。
     *
     * @return 物品名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取物品的详细描述。
     *
     * @return 物品描述字符串
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取物品的重量值。
     *
     * @return 物品重量（单位：kg）
     */
    public double getWeight() {
        return weight;
    }

    /**
     * 判断该物品是否可食用。
     *
     * @return 可食用返回 {@code true}，否则返回 {@code false}
     */
    public boolean isEdible() {
        return edible;
    }

    /**
     * 获取食用该物品可提供的负重上限增益值。
     *
     * @return 负重上限增益（单位：kg）
     */
    public double getCapacityBonus() {
        return capacityBonus;
    }

    /**
     * 返回物品的可读字符串表示，包含名称、描述和重量。
     *
     * @return 格式化后的物品信息
     */
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s, %.1fkg)", name, description, weight);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Item other)) {
            return false;
        }
        return Double.compare(other.weight, weight) == 0
                && edible == other.edible
                && Double.compare(other.capacityBonus, capacityBonus) == 0
                && name.equals(other.name)
                && description.equals(other.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, weight, edible, capacityBonus);
    }
}
