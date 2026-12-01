package cn.edu.whut.sept.zuul;

/**
 * 提供解析器识别和帮助信息使用的命令词表。
 */
public class CommandWords
{
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令词表。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 检查字符串是否是完整的命令词。
     * @param aString 待检查的命令词
     * @return 命令存在时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 向终端打印所有合法命令词。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
