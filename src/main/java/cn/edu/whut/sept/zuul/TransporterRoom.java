package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * 具备随机传送功能的特殊房间类（继承自 {@link Room}）。
 *
 * <p>每当玩家进入该房间时，系统会从候选目标房间池中随机选择一个房间，
 * 将玩家瞬间传送到该目标位置。随机数生成器支持通过构造方法注入，便于自动化测试。</p>
 *
 * @author World of Zuul Refactoring Team
 * @version 2.0
 */
public class TransporterRoom extends Room {
    /** 允许被随机传送到达的候选目标房间列表。 */
    private final List<Room> destinationPool;
    /** 用于选择随机传送目标的随机数生成器。 */
    private final Random random;

    /**
     * 创建一个随机传送房间实例。
     *
     * @param description     传送房间的文字描述
     * @param destinationPool 候选目标房间列表，不可为空集合
     * @param random          随机数生成器，不可为 {@code null}
     * @throws NullPointerException     如果参数为 {@code null}
     * @throws IllegalArgumentException 如果候选目标房间列表为空
     */
    public TransporterRoom(String description, List<Room> destinationPool, Random random) {
        super(description);
        Objects.requireNonNull(destinationPool, "Destination pool must not be null");
        if (destinationPool.isEmpty()) {
            throw new IllegalArgumentException("Destination pool must not be empty");
        }
        this.destinationPool = new ArrayList<>(destinationPool);
        this.random = Objects.requireNonNull(random, "Random must not be null");
    }

    /**
     * 从候选目标房间池中随机选择一个目的地房间。
     *
     * @return 随机选中的目标 {@link Room}
     */
    public Room selectRandomDestination() {
        int index = random.nextInt(destinationPool.size());
        return destinationPool.get(index);
    }

    /**
     * 获取候选传送目标房间的不可变列表。
     *
     * @return 候选目标房间列表
     */
    public List<Room> getDestinationPool() {
        return Collections.unmodifiableList(destinationPool);
    }

    @Override
    public boolean isTransporter() {
        return true;
    }
}
