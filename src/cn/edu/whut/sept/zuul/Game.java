package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Scanner;

/**
 * 初始化 World of Zuul 的房间与游戏规则，并运行命令循环。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    private final CommandWords commands = new CommandWords();
    private final Parser parser;
    private final PrintStream output;
    private final Deque<Room> visited = new ArrayDeque<>();
    private Room currentRoom;

    /**
     * 创建从标准输入读取命令并向标准输出写入的游戏。
     */
    public Game() {
        this(new Scanner(System.in), System.out);
    }

    Game(Scanner input, PrintStream output) {
        this.output = output;
        parser = new Parser(input, output, commands);
        currentRoom = createRooms();
    }

    /**
     * 创建五个房间并登记方向出口。
     *
     * @return 玩家开局所在的校门房间
     */
    private Room createRooms() {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        // 出口是有方向的，返程出口也需要显式登记。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        outside.addItem(new Item("map", "A map of the campus", 1));
        theater.addItem(new Item("book", "A book about Java", 4));
        pub.addItem(new Item("mug", "An empty ceramic mug", 2));
        lab.addItem(new Item("toolbox", "A heavy box of tools", 7));
        lab.addItem(new Item("cable", "A spare network cable", 2));

        return outside;
    }

    /**
     * 读取并执行命令，直到玩家退出或输入结束。
     */
    public void play() {
        printWelcome();

        Command command = parser.getCommand();
        while (command != null && !processCommand(command)) {
            command = parser.getCommand();
        }
        output.println("Thank you for playing.  Good bye.");
    }

    private void printWelcome() {
        output.println();
        output.println("Welcome to the World of Zuul!");
        output.println("World of Zuul is a new, incredibly boring adventure game.");
        output.println("Type 'help' if you need help.");
        output.println();
        output.println(currentRoom.getLongDescription());
    }

    /**
     * 执行解析后的命令。
     *
     * @param command 解析器生成的命令
     * @return 命令要求结束游戏时返回 {@code true}
     */
    private boolean processCommand(Command command) {
        if (command.isUnknown()) {
            output.println("I don't know what you mean...");
            return false;
        }

        return commands.execute(this, command);
    }

    /**
     * 打印游戏介绍和当前登记的命令词。
     *
     * @param command 玩家输入的帮助命令
     */
    void printHelp(Command command) {
        output.println("You are lost. You are alone. You wander");
        output.println("around at the university.");
        output.println();
        output.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 沿指定出口移动，缺少方向或出口时提示玩家。
     *
     * @param command 参数为行走方向的命令
     */
    void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            output.println("Go where?");
            return;
        }

        Room nextRoom = currentRoom.getExit(command.getSecondWord());
        if (nextRoom == null) {
            output.println("There is no door!");
            return;
        }

        visited.push(currentRoom);
        currentRoom = nextRoom;
        output.println(currentRoom.getLongDescription());
    }

    /**
     * 从移动历史中返回上一处房间。
     *
     * @param command 玩家输入的回退命令
     */
    void back(Command command) {
        if (command.hasSecondWord()) {
            output.println("Use 'back' without an argument.");
            return;
        }

        Room previous = visited.poll();
        if (previous == null) {
            output.println("There are no rooms to go back to.");
            return;
        }

        // 回退消费一条历史记录，不把离开的房间重新放回栈。
        currentRoom = previous;
        output.println(currentRoom.getLongDescription());
    }

    /**
     * 显示当前位置、出口和物品。
     *
     * @param command 玩家输入的查看命令
     */
    void look(Command command) {
        if (command.hasSecondWord()) {
            output.println("Use 'look' without an argument.");
            return;
        }

        output.println(currentRoom.getLongDescription());
        output.println("Room items:");
        printItems(currentRoom.getItems());
    }

    private void printItems(List<Item> items) {
        if (items.isEmpty()) {
            output.println("  (none)");
        }
        for (Item item : items) {
            output.println("  " + item.details());
        }
    }

    /**
     * 接受不带参数的退出命令。
     *
     * @param command 玩家输入的退出命令
     * @return 命令无参数且游戏应退出时返回 {@code true}
     */
    boolean quit(Command command) {
        if (command.hasSecondWord()) {
            output.println("Quit what?");
            return false;
        }
        return true;
    }
}
