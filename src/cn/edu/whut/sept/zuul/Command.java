package cn.edu.whut.sept.zuul;

/**
 * 保存解析后的命令词和可选参数。
 */
public class Command {
    private final String commandWord;
    private final String secondWord;

    /**
     * 创建一条命令。
     *
     * @param firstWord 合法命令词，未知命令用 {@code null} 表示
     * @param secondWord 命令参数，省略时为 {@code null}
     */
    public Command(String firstWord, String secondWord) {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * @return 命令词，未知命令返回 {@code null}
     */
    public String getCommandWord() {
        return commandWord;
    }

    /**
     * @return 命令参数，省略时返回 {@code null}
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * @return 命令词未被识别时返回 {@code true}
     */
    public boolean isUnknown() {
        return commandWord == null;
    }

    /**
     * @return 命令带有参数时返回 {@code true}
     */
    public boolean hasSecondWord() {
        return secondWord != null;
    }
}
