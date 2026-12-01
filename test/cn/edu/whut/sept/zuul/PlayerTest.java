package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PlayerTest {
    @Test
    void capacityAllowsAnExactFitAndRejectsExcessWithoutLosingItems() {
        Room room = new Room("in a lab");
        Item toolbox = new Item("toolbox", "A toolbox", 9);
        Item cable = new Item("cable", "A cable", 1);
        Item spare = new Item("spare", "A spare part", 1);
        room.addItem(toolbox);
        room.addItem(cable);
        room.addItem(spare);
        Player player = new Player("Ada", room, 10);

        assertEquals(Player.TakeResult.TAKEN, player.take("toolbox"));
        assertEquals(Player.TakeResult.TAKEN, player.take("cable"));
        assertEquals(Player.TakeResult.TOO_HEAVY, player.take("spare"));
        assertEquals(10, player.getCarriedWeight());
        assertEquals(List.of(toolbox, cable), player.getItems());
        assertSame(spare, room.getItem("spare"));
        assertNull(room.getItem("toolbox"));
    }

    @Test
    void droppedItemsStayInTheDestinationRoomAndCanBePickedUpAgain() {
        Room start = new Room("at the entrance");
        Room destination = new Room("in the office");
        start.setExit("east", destination);
        Item map = new Item("map", "A map", 1);
        start.addItem(map);
        Player player = new Player("Ada", start, 10);

        assertFalse(player.go("west"));
        assertEquals(Player.TakeResult.TAKEN, player.take("map"));
        assertTrue(player.go("east"));
        assertEquals(Player.DropResult.DROPPED, player.drop("map"));
        assertSame(map, destination.getItem("map"));
        assertNull(start.getItem("map"));
        assertEquals(0, player.getCarriedWeight());
        assertEquals(Player.TakeResult.TAKEN, player.take("map"));
        assertTrue(player.back());
        assertSame(start, player.getCurrentRoom());
        assertEquals(List.of(map), player.getItems());
    }

    @Test
    void cookieIsConsumedAndRaisesCapacityForSubsequentPickups() {
        Room room = new Room("in a cafe");
        room.addItem(new Item(Player.COOKIE_NAME, "A magic cookie", 1));
        room.addItem(new Item("toolbox", "A toolbox", 12));
        Player player = new Player("Ada", room, 10);

        assertFalse(player.eatCookie());
        assertEquals(Player.TakeResult.TAKEN, player.take(Player.COOKIE_NAME));
        assertEquals(Player.TakeResult.TOO_HEAVY, player.take("toolbox"));
        assertTrue(player.eatCookie());
        assertEquals(15, player.getCapacity());
        assertEquals(0, player.getCarriedWeight());
        assertFalse(player.eatCookie());
        assertEquals(Player.TakeResult.TAKEN, player.take("toolbox"));
    }

    @Test
    void rejectsNameConflictsAndDropAllKeepsItemsThatCouldNotBeMoved() {
        Room start = new Room("at the entrance");
        Room destination = new Room("in the office");
        start.setExit("east", destination);
        Item originalMap = new Item("map", "An original map", 1);
        Item spareMap = new Item("map", "A spare map", 2);
        Item book = new Item("book", "A book", 4);
        start.addItem(originalMap);
        start.addItem(book);
        destination.addItem(spareMap);
        Player player = new Player("Ada", start, 10);

        assertEquals(Player.TakeResult.TAKEN, player.take("map"));
        assertEquals(Player.TakeResult.TAKEN, player.take("book"));
        assertTrue(player.go("east"));
        assertEquals(Player.TakeResult.ALREADY_CARRIED, player.take("map"));
        assertEquals(Player.DropResult.ALREADY_IN_ROOM, player.drop("map"));
        assertEquals(1, player.dropAll());
        assertEquals(List.of(originalMap), player.getItems());
        assertEquals(List.of(spareMap, book), destination.getItems());
    }
}
