package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * 读取一行终端输入并把前两个词解析为命令和参数。
 */
public class Parser {
    private final CommandWords commands;
    private final Scanner reader;
    private final PrintStream output;

    /**
     * 创建一个从标准输入读取命令的解析器。
     */
    public Parser() {
        this(new Scanner(System.in), System.out, new CommandWords());
    }

    Parser(Scanner reader, PrintStream output, CommandWords commands) {
        this.reader = reader;
        this.output = output;
        this.commands = commands;
    }

    /**
     * 显示提示符并读取下一条命令。
     *
     * @return 解析后的命令，首词无效时返回未知命令，输入结束时返回 {@code null}
     */
    public Command getCommand() {
        output.print("> ");
        output.flush();
        if (!reader.hasNextLine()) {
            return null;
        }

        try (Scanner tokenizer = new Scanner(reader.nextLine())) {
            String firstWord = tokenizer.hasNext() ? tokenizer.next() : null;
            String secondWord = tokenizer.hasNext() ? tokenizer.next() : null;
            return new Command(commands.isCommand(firstWord) ? firstWord : null, secondWord);
        }
    }

    /**
     * 向终端打印解析器接受的命令。
     */
    public void showCommands() {
        commands.showAll(output);
    }
}
