package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 保存玩家的身份、当前位置、移动历史和随身物品。
 */
public class Player {
    static final String COOKIE_NAME = "cookie";
    private static final int COOKIE_BONUS = 5;

    private final String name;
    private int capacity;
    private final Deque<Room> visited = new ArrayDeque<>();
    private final Map<String, Item> inventory = new LinkedHashMap<>();
    private Room currentRoom;

    /**
     * 创建一个从指定房间出发且随身物品为空的玩家。
     *
     * @param name 玩家姓名
     * @param start 起始房间
     * @param capacity 玩家可以携带的最大总重量
     * @throws IllegalArgumentException 负重上限为负数
     */
    public Player(String name, Room start, int capacity) {
        this.name = Objects.requireNonNull(name, "name");
        currentRoom = Objects.requireNonNull(start, "start");
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity must be non-negative");
        }
        this.capacity = capacity;
    }

    /**
     * @return 玩家姓名
     */
    public String getName() {
        return name;
    }

    /**
     * @return 玩家所在的房间
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * @return 玩家可以携带的最大总重量
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * @return 玩家当前的随身物品总重量
     */
    public int getCarriedWeight() {
        return inventory.values().stream().mapToInt(Item::weight).sum();
    }

    /**
     * @return 按拾取顺序排列的不可修改随身物品快照
     */
    public List<Item> getItems() {
        return List.copyOf(inventory.values());
    }

    boolean go(String direction) {
        Room next = currentRoom.getExit(direction);
        if (next == null) {
            return false;
        }
        visited.push(currentRoom);
        currentRoom = next;
        return true;
    }

    boolean back() {
        // 消费历史记录，连续回退才能逐步抵达起点。
        Room previous = visited.poll();
        if (previous == null) {
            return false;
        }
        currentRoom = previous;
        return true;
    }

    TakeResult take(String name) {
        Item item = currentRoom.getItem(name);
        if (item == null) {
            return TakeResult.NOT_IN_ROOM;
        }
        if (inventory.containsKey(name)) {
            return TakeResult.ALREADY_CARRIED;
        }
        if (item.weight() > capacity - getCarriedWeight()) {
            return TakeResult.TOO_HEAVY;
        }

        currentRoom.removeItem(name);
        inventory.put(name, item);
        return TakeResult.TAKEN;
    }

    DropResult drop(String name) {
        Item item = inventory.get(name);
        if (item == null) {
            return DropResult.NOT_CARRIED;
        }
        if (!currentRoom.addItem(item)) {
            return DropResult.ALREADY_IN_ROOM;
        }
        inventory.remove(name);
        return DropResult.DROPPED;
    }

    int dropAll() {
        int dropped = 0;
        for (Item item : getItems()) {
            if (drop(item.name()) == DropResult.DROPPED) {
                dropped++;
            }
        }
        return dropped;
    }

    boolean eatCookie() {
        if (inventory.remove(COOKIE_NAME) == null) {
            return false;
        }

        capacity = (int) Math.min(Integer.MAX_VALUE, (long) capacity + COOKIE_BONUS);
        return true;
    }

    enum TakeResult {
        TAKEN, NOT_IN_ROOM, ALREADY_CARRIED, TOO_HEAVY
    }

    enum DropResult {
        DROPPED, NOT_CARRIED, ALREADY_IN_ROOM
    }
}
