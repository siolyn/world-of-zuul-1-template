package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 读取一行终端输入并把前两个词解析为命令和参数。
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /**
     * 创建一个从标准输入读取命令的解析器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 显示提示符并读取下一条命令。
     * @return 解析后的命令，首词无效时返回未知命令
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 向终端打印解析器接受的命令。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
