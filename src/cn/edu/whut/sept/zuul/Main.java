package cn.edu.whut.sept.zuul;

/**
 * 从命令行启动 World of Zuul。
 */
public class Main {
    /**
     * 创建并运行一个游戏会话。
     *
     * @param args 启动参数，游戏当前不读取这些参数
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
