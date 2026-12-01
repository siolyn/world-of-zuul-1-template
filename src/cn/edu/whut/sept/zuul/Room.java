package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 地图中的房间，保存位置描述、各方向的出口和房间内的物品。
 */
public class Room {
    private final String description;
    private final Map<String, Room> exits = new LinkedHashMap<>();
    private final Map<String, Item> items = new LinkedHashMap<>();

    /**
     * 创建一个没有出口和物品的房间。
     *
     * @param description 接在 “You are” 后的位置描述
     */
    public Room(String description) {
        this.description = description;
    }

    /**
     * 设置或替换一个方向的出口。
     *
     * @param direction 玩家行走时输入的方向
     * @param neighbor 该方向到达的房间
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * @return 房间的位置描述
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * @return 带有出口列表的完整房间描述
     */
    public String getLongDescription() {
        return "You are " + description + ".\nExits:"
                + (exits.isEmpty() ? "" : " " + String.join(" ", exits.keySet()));
    }

    /**
     * 查找从当前房间沿指定方向可以到达的位置。
     *
     * @param direction 玩家输入的行走方向
     * @return 相邻房间，该方向无出口时返回 {@code null}
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }

    /**
     * 将物品放入房间。命令按名称查找物品，因此同名物品只能有一件。
     *
     * @param item 要放入的物品
     * @return 放入成功时返回 {@code true}
     */
    public boolean addItem(Item item) {
        return items.putIfAbsent(item.name(), item) == null;
    }

    /**
     * 查找房间中的物品。
     *
     * @param name 物品的命令词
     * @return 找到的物品，不存在时返回 {@code null}
     */
    public Item getItem(String name) {
        return items.get(name);
    }

    /**
     * 从房间移除指定的物品。
     *
     * @param name 物品的命令词
     * @return 移除的物品，不存在时返回 {@code null}
     */
    public Item removeItem(String name) {
        return items.remove(name);
    }

    /**
     * @return 按放入顺序排列的不可修改物品快照
     */
    public List<Item> getItems() {
        return List.copyOf(items.values());
    }
}
