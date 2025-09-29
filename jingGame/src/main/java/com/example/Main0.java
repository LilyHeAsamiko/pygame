import java.io.*;
import java.util.*;

public class Main {
    // 游戏常量
    private static final char EMPTY = ' ';
    private static final char PLAYER = 'X';
    private static final char AI = 'O';
    private static final int BOARD_SIZE = 3;
    
    // 游戏状态
    private char[][] board;
    private Stack<char[][]> historyStack; // 用于悔棋的历史记录
    private int playerScore;             // 玩家分数
    private int aiScore;                 // AI分数
    private int drawCount;               // 平局次数
    private int highScore;               // 最高分
    private Scanner scanner;             // 输入扫描器
    private boolean gameRunning;         // 游戏是否正在运行
    
    public static void main(String[] args) {
        Main game = new Main();
        game.initialize();
        game.startGame();
    }
    
    // 初始化游戏
    private void initialize() {
        board = new char[BOARD_SIZE][BOARD_SIZE];
        historyStack = new Stack<>();
        playerScore = 0;
        aiScore = 0;
        drawCount = 0;
        highScore = loadHighScore();
        scanner = new Scanner(System.in);
        gameRunning = true;
        
        // 初始化棋盘
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = EMPTY;
            }
        }
        
        System.out.println("=== 井字棋游戏 ===");
        System.out.println("当前最高分: " + highScore);
        System.out.println("规则: 输入1-9选择位置，0悔棋，q退出游戏");
    }
    
    // 启动游戏主循环
    private void startGame() {
        while (gameRunning) {
            displayBoard();
            
            // 玩家回合
            if (playerMove()) {
                // 检查玩家是否获胜
                if (checkWin(PLAYER)) {
                    displayBoard();
                    System.out.println("恭喜你赢了！");
                    playerScore++;
                    updateHighScore();
                    saveHighScore();
                    restartGame();
                    continue;
                }
                
                // 检查是否平局
                if (isBoardFull()) {
                    displayBoard();
                    System.out.println("平局！");
                    drawCount++;
                    restartGame();
                    continue;
                }
            } else {
                continue; // 用户选择了悔棋或退出
            }
            
            // AI回合
            System.out.println("AI正在思考...");
            aiMove();
            
            // 检查AI是否获胜
            if (checkWin(AI)) {
                displayBoard();
                System.out.println("AI赢了！");
                aiScore++;
                restartGame();
                continue;
            }
            
            // 检查是否平局
            if (isBoardFull()) {
                displayBoard();
                System.out.println("平局！");
                drawCount++;
                restartGame();
                continue;
            }
        }
        
        System.out.println("游戏结束！");
        System.out.println("最终比分 - 玩家: " + playerScore + " AI: " + aiScore + " 平局: " + drawCount);
        scanner.close();
    }
    
    // 玩家移动
    private boolean playerMove() {
        System.out.print("请输入你的选择 (1-9): ");
        String input = scanner.nextLine().trim().toLowerCase();
        
        // 处理特殊命令
        if (input.equals("q")) {
            gameRunning = false;
            return false;
        } else if (input.equals("0")) {
            if (undoMove()) {
                System.out.println("已悔棋，请重新移动");
                return false;
            } else {
                System.out.println("无法悔棋，没有历史记录");
                return false;
            }
        }
        
        try {
            int position = Integer.parseInt(input);
            if (position < 1 || position > 9) {
                System.out.println("请输入1-9之间的数字");
                return false;
            }
            
            // 将位置转换为行列坐标
            int row = (position - 1) / BOARD_SIZE;
            int col = (position - 1) % BOARD_SIZE;
            
            if (board[row][col] != EMPTY) {
                System.out.println("该位置已被占用，请选择其他位置");
                return false;
            }
            
            // 保存当前状态到历史记录
            saveState();
            
            // 执行移动
            board[row][col] = PLAYER;
            return true;
        } catch (NumberFormatException e) {
            System.out.println("无效输入，请输入数字");
            return false;
        }
    }
    
    // AI移动 - 有策略性的AI
    private void aiMove() {
        // 保存当前状态到历史记录
        saveState();
        
        // 1. 检查AI是否能一步获胜
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    board[i][j] = AI;
                    if (checkWin(AI)) {
                        return; // AI赢了，直接返回
                    }
                    board[i][j] = EMPTY; // 撤销尝试
                }
            }
        }
        
        // 2. 检查玩家是否即将获胜，如果是，阻止玩家
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    board[i][j] = PLAYER;
                    if (checkWin(PLAYER)) {
                        board[i][j] = AI; // 阻止玩家获胜
                        return;
                    }
                    board[i][j] = EMPTY; // 撤销尝试
                }
            }
        }
        
        // 3. 优先占领中心
        if (board[1][1] == EMPTY) {
            board[1][1] = AI;
            return;
        }
        
        // 4. 占领角落
        int[][] corners = {{0, 0}, {0, 2}, {2, 0}, {2, 2}};
        for (int[] corner : corners) {
            if (board[corner[0]][corner[1]] == EMPTY) {
                board[corner[0]][corner[1]] = AI;
                return;
            }
        }
        
        // 5. 占领边缘
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    board[i][j] = AI;
                    return;
                }
            }
        }
    }
    
    // 显示棋盘
    private void displayBoard() {
        System.out.println("\n   |   |");
        System.out.println(" " + board[0][0] + " | " + board[0][1] + " | " + board[0][2]);
        System.out.println("   |   |");
        System.out.println("-----------");
        System.out.println("   |   |");
        System.out.println(" " + board[1][0] + " | " + board[1][1] + " | " + board[1][2]);
        System.out.println("   |   |");
        System.out.println("-----------");
        System.out.println("   |   |");
        System.out.println(" " + board[2][0] + " | " + board[2][1] + " | " + board[2][2]);
        System.out.println("   |   |");
        System.out.println("\n当前比分 - 玩家: " + playerScore + " AI: " + aiScore + " 平局: " + drawCount);
    }
    
    // 检查是否获胜
    private boolean checkWin(char player) {
        // 检查行
        for (int i = 0; i < BOARD_SIZE; i++) {
            if (board[i][0] == player && board[i][1] == player && board[i][2] == player) {
                return true;
            }
        }
        
        // 检查列
        for (int j = 0; j < BOARD_SIZE; j++) {
            if (board[0][j] == player && board[1][j] == player && board[2][j] == player) {
                return true;
            }
        }
        
        // 检查对角线
        if ((board[0][0] == player && board[1][1] == player && board[2][2] == player) ||
            (board[0][2] == player && board[1][1] == player && board[2][0] == player)) {
            return true;
        }
        
        return false;
    }
    
    // 检查棋盘是否已满
    private boolean isBoardFull() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
    
    // 保存当前状态到历史记录（用于悔棋）
    private void saveState() {
        char[][] stateCopy = new char[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            stateCopy[i] = Arrays.copyOf(board[i], BOARD_SIZE);
        }
        historyStack.push(stateCopy);
    }
    
    // 悔棋功能
    private boolean undoMove() {
        if (historyStack.isEmpty()) {
            return false;
        }
        
        // 连续弹出两个状态，因为AI也下了一步
        if (historyStack.size() >= 2) {
            historyStack.pop(); // 弹出AI的移动
            historyStack.pop(); // 弹出玩家的移动
            
            if (!historyStack.isEmpty()) {
                char[][] previousState = historyStack.peek();
                for (int i = 0; i < BOARD_SIZE; i++) {
                    board[i] = Arrays.copyOf(previousState[i], BOARD_SIZE);
                }
                return true;
            } else {
                // 如果历史记录为空，重新初始化棋盘
                initializeBoard();
                return true;
            }
        }
        
        return false;
    }
    
    // 重新初始化棋盘
    private void initializeBoard() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = EMPTY;
            }
        }
        historyStack.clear();
    }
    
    // 重新开始游戏
    private void restartGame() {
        System.out.print("按Enter键继续游戏...");
        scanner.nextLine();
        initializeBoard();
    }
    
    // 更新最高分
    private void updateHighScore() {
        if (playerScore > highScore) {
            highScore = playerScore;
            System.out.println("恭喜你创造了新的最高分！");
        }
    }
    
    // 加载最高分
    private int loadHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader("tic_tac_toe_highscore.txt"))) {
            String line = reader.readLine();
            if (line != null) {
                return Integer.parseInt(line);
            }
        } catch (IOException | NumberFormatException e) {
            // 文件不存在或格式错误，返回0
        }
        return 0;
    }
    
    // 保存最高分
    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("tic_tac_toe_highscore.txt"))) {
            writer.write(Integer.toString(highScore));
        } catch (IOException e) {
            System.out.println("保存最高分失败: " + e.getMessage());
        }
    }
}
