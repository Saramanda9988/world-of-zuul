package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 针对 {@link Player} 类的路径回退栈、随身物品管理与负重上限控制的单元测试。
 */
class PlayerTest {
    private Room outside;
    private Room lab;
    private Room office;
    private Player player;

    @BeforeEach
    void setUp() {
        outside = new Room("outside");
        lab = new Room("in lab");
        office = new Room("in office");
        player = new Player("Alice", outside, 10.0);
    }

    @Test
    void testPlayerValidation() {
        assertThrows(NullPointerException.class, () -> new Player(null, outside));
        assertThrows(IllegalArgumentException.class, () -> new Player("  ", outside));
        assertThrows(NullPointerException.class, () -> new Player("Bob", null));
        assertThrows(IllegalArgumentException.class, () -> new Player("Bob", outside, -1.0));
        assertThrows(IllegalArgumentException.class, () -> player.increaseMaxWeight(-5.0));
    }

    @Test
    void testMultiLevelBackNavigationToStart() {
        assertFalse(player.canGoBack());
        assertEquals(0, player.getHistorySize());
        assertFalse(player.goBack());

        player.moveTo(lab);
        player.moveTo(office);
        assertEquals(office, player.getCurrentRoom());
        assertEquals(2, player.getHistorySize());
        assertTrue(player.canGoBack());

        assertTrue(player.goBack());
        assertEquals(lab, player.getCurrentRoom());
        assertTrue(player.goBack());
        assertEquals(outside, player.getCurrentRoom());
        assertFalse(player.canGoBack());
        assertFalse(player.goBack());
    }

    @Test
    void testInventoryWeightLimitAndCapacityBoost() {
        Item laptop = new Item("laptop", "laptop", 3.0);
        Item heavyBox = new Item("box", "heavy box", 7.0);
        Item extraPen = new Item("pen", "fountain pen", 0.5);

        assertTrue(player.pickUpItem(laptop));
        assertTrue(player.pickUpItem(heavyBox)); // 正好达到 10.0kg 边界上限
        assertEquals(10.0, player.getCurrentWeight(), 1e-6);

        assertFalse(player.canCarry(extraPen));
        assertFalse(player.pickUpItem(extraPen));
        assertEquals(2, player.getInventory().size());

        // 提升负重上限后即可继续拾取
        player.increaseMaxWeight(5.0);
        assertEquals(15.0, player.getMaxWeight(), 1e-6);
        assertTrue(player.pickUpItem(extraPen));
        assertEquals(10.5, player.getCurrentWeight(), 1e-6);
        assertTrue(player.getInventoryDescription().contains("Alice"));
        assertTrue(player.getInventoryDescription().contains("10.5kg / max: 15.0kg"));
    }

    @Test
    void testRemoveAndDropAllItems() {
        Item map = new Item("map", "campus map", 0.5);
        Item mug = new Item("mug", "coffee mug", 0.8);
        player.pickUpItem(map);
        player.pickUpItem(mug);

        assertEquals(map, player.findItem("MAP"));
        assertEquals(map, player.removeItem("map"));
        assertNull(player.removeItem("unknown"));
        assertEquals(1, player.getInventory().size());

        List<Item> dropped = player.dropAllItems();
        assertEquals(1, dropped.size());
        assertEquals(mug, dropped.get(0));
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0.0, player.getCurrentWeight(), 1e-6);
        assertTrue(player.getInventoryDescription().contains("none"));
    }
}
