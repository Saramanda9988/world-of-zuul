package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * 针对 {@link Item}、{@link Room} 与 {@link TransporterRoom} 领域模型的单元测试。
 */
class ItemAndRoomTest {

    @Test
    void testItemCreationAndEquality() {
        Item book = new Item("Book", "a clean code textbook", 1.5);
        assertEquals("book", book.getName());
        assertEquals("a clean code textbook", book.getDescription());
        assertEquals(1.5, book.getWeight(), 1e-6);
        assertFalse(book.isEdible());
        assertEquals(0.0, book.getCapacityBonus(), 1e-6);
        assertEquals("book (a clean code textbook, 1.5kg)", book.toString());

        Item sameBook = new Item("book", "a clean code textbook", 1.5);
        assertEquals(book, sameBook);
        assertEquals(book.hashCode(), sameBook.hashCode());
    }

    @Test
    void testMagicCookieFactory() {
        Item cookie = Item.createMagicCookie();
        assertEquals("cookie", cookie.getName());
        assertTrue(cookie.isEdible());
        assertEquals(Item.MAGIC_COOKIE_BONUS, cookie.getCapacityBonus(), 1e-6);
        assertEquals(Item.MAGIC_COOKIE_WEIGHT, cookie.getWeight(), 1e-6);
    }

    @Test
    void testItemValidationRejectsInvalidInputs() {
        assertThrows(NullPointerException.class, () -> new Item(null, "desc", 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Item("   ", "desc", 1.0));
        assertThrows(NullPointerException.class, () -> new Item("key", null, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Item("key", "desc", -0.1));
        assertThrows(IllegalArgumentException.class, () -> new Item("cookie", "desc", 0.2, true, -2.0));
    }

    @Test
    void testRoomExitsAndItemsManagement() {
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the admin office");
        lab.setExit("East", office);

        assertEquals(office, lab.getExit("east"));
        assertEquals(office, lab.getExit("EAST"));
        assertNull(lab.getExit("west"));
        assertNull(lab.getExit(null));
        assertFalse(lab.isTransporter());
        assertFalse(lab.hasItems());
        assertEquals(0.0, lab.getTotalItemWeight(), 1e-6);

        Item laptop = new Item("laptop", "a developer laptop", 2.5);
        Item cable = new Item("cable", "a USB-C cable", 0.5);
        lab.addItem(laptop);
        lab.addItem(cable);

        assertTrue(lab.hasItems());
        assertEquals(2, lab.getItems().size());
        assertEquals(3.0, lab.getTotalItemWeight(), 1e-6);
        assertEquals(laptop, lab.findItem("LAPTOP"));
        assertTrue(lab.getLongDescription().contains("laptop"));
        assertTrue(lab.getLongDescription().contains("3.0kg"));

        Item removed = lab.removeItem("laptop");
        assertEquals(laptop, removed);
        assertNull(lab.removeItem("nonexistent"));
        assertEquals(1, lab.getItems().size());
        assertEquals(0.5, lab.getTotalItemWeight(), 1e-6);
    }

    @Test
    void testTransporterRoomDeterministicSelection() {
        Room r1 = new Room("in room 1");
        Room r2 = new Room("in room 2");
        Room r3 = new Room("in room 3");
        List<Room> pool = List.of(r1, r2, r3);

        TransporterRoom transporter = new TransporterRoom("in a transporter chamber", pool, new Random(42L));
        assertTrue(transporter.isTransporter());
        assertEquals(3, transporter.getDestinationPool().size());

        Room chosen = transporter.selectRandomDestination();
        assertNotNull(chosen);
        assertTrue(pool.contains(chosen));

        assertThrows(IllegalArgumentException.class,
                () -> new TransporterRoom("empty", Collections.emptyList(), new Random(1L)));
    }
}
