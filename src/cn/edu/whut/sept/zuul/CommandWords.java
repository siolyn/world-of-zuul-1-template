package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

/**
 * 登记命令词和对应的处理方法，供解析、帮助和分派共用。
 */
public class CommandWords {
    private static final Map<String, BiPredicate<Game, Command>> HANDLERS = new LinkedHashMap<>();

    static {
        HANDLERS.put("go", continuing(Game::goRoom));
        HANDLERS.put("quit", Game::quit);
        HANDLERS.put("help", continuing(Game::printHelp));
        HANDLERS.put("look", continuing(Game::look));
        HANDLERS.put("back", continuing(Game::back));
        HANDLERS.put("take", continuing(Game::take));
        HANDLERS.put("drop", continuing(Game::drop));
        HANDLERS.put("items", continuing(Game::showItems));
        HANDLERS.put("eat", continuing(Game::eat));
    }

    /**
     * 创建命令注册表的访问对象。
     */
    public CommandWords() {
    }

    /**
     * 检查字符串是否是完整的命令词。
     *
     * @param word 待检查的命令词
     * @return 命令存在时返回 {@code true}
     */
    public boolean isCommand(String word) {
        return HANDLERS.containsKey(word);
    }

    /**
     * 向标准输出打印所有合法命令词。
     */
    public void showAll() {
        showAll(System.out);
    }

    void showAll(PrintStream output) {
        output.println(String.join("  ", HANDLERS.keySet()));
    }

    boolean execute(Game game, Command command) {
        BiPredicate<Game, Command> handler = HANDLERS.get(command.getCommandWord());
        return handler != null && handler.test(game, command);
    }

    private static BiPredicate<Game, Command> continuing(BiConsumer<Game, Command> handler) {
        return (game, command) -> {
            handler.accept(game, command);
            return false;
        };
    }
}
