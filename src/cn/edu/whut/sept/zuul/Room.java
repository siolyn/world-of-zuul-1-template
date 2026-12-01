package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 地图中的房间，保存位置描述及各方向连接的邻居。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /**
     * 创建一个尚无出口的房间。
     * @param description 接在 “You are” 后的位置描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置或替换一个方向的出口。
     * @param direction 玩家行走时输入的方向
     * @param neighbor 该方向到达的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * @return 房间的位置描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * @return 带有出口列表的完整房间描述
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查找从当前房间沿指定方向可以到达的位置。
     * @param direction 玩家输入的行走方向
     * @return 相邻房间，该方向无出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
