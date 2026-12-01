package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;
import java.util.random.RandomGenerator;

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
    private final Player player;

    /**
     * 创建从标准输入读取命令并向标准输出写入的游戏。
     */
    public Game() {
        this(new Scanner(System.in), System.out, RandomGenerator.getDefault());
    }

    Game(Scanner input, PrintStream output, RandomGenerator random) {
        this.output = output;
        parser = new Parser(input, output, commands);
        player = new Player("Adventurer", createRooms(random), 10);
    }

    /**
     * 创建五个房间并登记方向出口。
     *
     * @param random 用于选择魔法饼干所在的房间
     * @return 玩家开局所在的校门房间
     */
    private Room createRooms(RandomGenerator random) {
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

        List<Room> cookieRooms = List.of(pub, office, theater);
        Room cookieRoom = cookieRooms.get(random.nextInt(cookieRooms.size()));
        cookieRoom.addItem(new Item(Player.COOKIE_NAME, "A magic cookie that increases carrying capacity", 1));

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
        output.println(player.getCurrentRoom().getLongDescription());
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

        if (!player.go(command.getSecondWord())) {
            output.println("There is no door!");
            return;
        }

        output.println(player.getCurrentRoom().getLongDescription());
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

        if (!player.back()) {
            output.println("There are no rooms to go back to.");
            return;
        }

        output.println(player.getCurrentRoom().getLongDescription());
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

        output.println(player.getCurrentRoom().getLongDescription());
        output.println("Room items:");
        printItems(player.getCurrentRoom().getItems());
    }

    /**
     * 从当前位置拾取指定物品，检查物品和可用负重。
     *
     * @param command 参数为物品名称的命令
     */
    void take(Command command) {
        if (!command.hasSecondWord()) {
            output.println("Take what?");
            return;
        }

        String name = command.getSecondWord();
        String message = switch (player.take(name)) {
            case TAKEN -> "You took " + name + ".";
            case NOT_IN_ROOM -> "There is no " + name + " here.";
            case ALREADY_CARRIED -> "You already carry " + name + ".";
            case TOO_HEAVY -> "You cannot carry " + name + ": weight limit exceeded.";
        };
        output.println(message);
    }

    /**
     * 把一个指定物品或全部随身物品放入当前房间。
     *
     * @param command 参数为物品名称或 {@code all} 的命令
     */
    void drop(Command command) {
        if (!command.hasSecondWord()) {
            output.println("Drop what?");
            return;
        }

        String name = command.getSecondWord();
        if (name.equals("all")) {
            int carried = player.getItems().size();
            if (carried == 0) {
                output.println("You are not carrying anything.");
                return;
            }

            int dropped = player.dropAll();
            output.printf("Dropped %d of %d carried item(s).%n", dropped, carried);
            return;
        }

        String message = switch (player.drop(name)) {
            case DROPPED -> "You dropped " + name + ".";
            case NOT_CARRIED -> "You are not carrying " + name + ".";
            case ALREADY_IN_ROOM -> "There is already a " + name + " here.";
        };
        output.println(message);
    }

    /**
     * 显示房间与随身物品列表及各自的总重量。
     *
     * @param command 玩家输入的物品列表命令
     */
    void showItems(Command command) {
        if (command.hasSecondWord()) {
            output.println("Use 'items' without an argument.");
            return;
        }

        List<Item> roomItems = player.getCurrentRoom().getItems();
        long roomWeight = roomItems.stream().mapToLong(Item::weight).sum();
        output.printf("Room items (total weight: %d):%n", roomWeight);
        printItems(roomItems);
        output.printf("Carried items (total weight: %d/%d):%n",
                player.getCarriedWeight(), player.getCapacity());
        printItems(player.getItems());
    }

    /**
     * 吃掉随身携带的魔法饼干并显示新的负重上限。
     *
     * @param command 参数为 {@code cookie} 的命令
     */
    void eat(Command command) {
        if (!Player.COOKIE_NAME.equals(command.getSecondWord())) {
            output.println("Use 'eat cookie' to eat a magic cookie.");
            return;
        }
        if (!player.eatCookie()) {
            output.println("You are not carrying a cookie.");
            return;
        }

        output.printf("You ate the magic cookie. Carrying capacity: %d.%n", player.getCapacity());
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
