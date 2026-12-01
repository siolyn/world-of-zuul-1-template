package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class RoomTest {
    @Test
    void storesMultipleItemsWithoutReplacingAnExistingName() {
        Room room = new Room("in a lab");
        Item cable = new Item("cable", "A network cable", 2);
        Item box = new Item("box", "A toolbox", 7);

        assertTrue(room.addItem(cable));
        assertTrue(room.addItem(box));
        assertFalse(room.addItem(new Item("cable", "Another cable", 1)));
        assertEquals(List.of(cable, box), room.getItems());
        assertEquals(cable, room.removeItem("cable"));
        assertNull(room.getItem("cable"));
        assertEquals(List.of(box), room.getItems());
    }

    @Test
    void roomItemListCannotMutateTheRoom() {
        Room room = new Room("in a lab");
        Item cable = new Item("cable", "A network cable", 2);
        room.addItem(cable);
        List<Item> snapshot = room.getItems();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.remove(cable));
        room.removeItem("cable");
        assertEquals(List.of(cable), snapshot);
    }

    @Test
    void rejectsNegativeWeightAndInvalidNames() {
        assertThrows(IllegalArgumentException.class, () -> new Item("map", "Campus map", -1));
        assertThrows(IllegalArgumentException.class, () -> new Item("campus map", "Campus map", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("all", "Reserved name", 1));
    }
}
