package cn.edu.whut.sept.zuul;

import java.util.Objects;

/**
 * 可放在房间内的物品。
 *
 * @param name 玩家在命令中输入的单词
 * @param description 物品描述
 * @param weight 物品的非负重量
 */
public record Item(String name, String description, int weight) {
    /**
     * 创建并验证物品。
     *
     * @param name 由字母开头的小写命令词，可包含数字和连字符，{@code all} 为保留词
     * @param description 物品描述
     * @param weight 物品的非负重量
     * @throws IllegalArgumentException 命令词格式不合法或重量为负数
     */
    public Item {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
        if (!name.matches("[a-z][a-z0-9-]*") || name.equals("all")) {
            throw new IllegalArgumentException("Invalid item name: " + name);
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Item weight must be non-negative");
        }
    }

    /**
     * @return 同时包含命令词、描述和重量的显示文本
     */
    public String details() {
        return name + " (" + weight + "): " + description;
    }
}
