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
    private boolean gamePaused;          // 游戏是否暂停
    
    public static void main(String[] args) {
        Main game = new Main();
        game.initialize();
        game.showMainMenu();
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
        gameRunning = false;
        gamePaused = false;
        
        // 初始化棋盘
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = EMPTY;
            }
        }
    }
    
    // 显示主菜单
    private void showMainMenu() {
        while (true) {
            System.out.println("\n=== 井字棋游戏 ===");
            System.out.println("1. 开始新游戏");
            System.out.println("2. 查看当前最高分: " + highScore);
            System.out.println("3. 退出游戏");
            System.out.print("请选择: ");
            
            String input = scanner.nextLine().trim();
            
            switch (input) {
                case "1":
                    startNewGame();
                    break;
                case "2":
                    System.out.println("当前最高分: " + highScore);
                    break;
                case "3":
                    System.out.println("感谢游玩，再见！");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("无效的选择，请重新输入");
            }
        }
    }
    
    // 开始新游戏
    private void startNewGame() {
        initializeBoard();
        gameRunning = true;
        gamePaused = false;
        
        System.out.println("游戏开始！玩家: X, AI: O");
        System.out.println("规则: 输入1-9选择位置，0悔棋，p暂停游戏，q退出游戏");
        startGameLoop();
    }
    
    // 游戏主循环
    private void startGameLoop() {
        while (gameRunning) {
            // 检查游戏是否暂停
            if (gamePaused) {
                showPauseMenu();
                continue;
            }
            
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
                    gameRunning = false;
                    break;
                }
                
                // 检查是否平局
                if (isBoardFull()) {
                    displayBoard();
                    System.out.println("平局！");
                    drawCount++;
                    gameRunning = false;
                    break;
                }
            } else {
                continue; // 用户选择了悔棋、暂停或退出
            }
            
            // AI回合
            System.out.println("AI正在思考...");
            aiMove();
            
            // 检查AI是否获胜
            if (checkWin(AI)) {
                displayBoard();
                System.out.println("AI赢了！");
                aiScore++;
                gameRunning = false;
                break;
            }
            
            // 检查是否平局
            if (isBoardFull()) {
                displayBoard();
                System.out.println("平局！");
                drawCount++;
                gameRunning = false;
                break;
            }
        }
        
        if (gameRunning) {
            // 游戏正常结束
            System.out.println("游戏结束！");
        }
        System.out.println("当前比分 - 玩家: " + playerScore + " AI: " + aiScore + " 平局: " + drawCount);
        System.out.println("按Enter键返回主菜单...");
        scanner.nextLine();
    }
    
    // 显示暂停菜单
    private void showPauseMenu() {
        System.out.println("\n=== 游戏暂停 ===");
        System.out.println("1. 继续游戏");
        System.out.println("2. 重新开始游戏");
        System.out.println("3. 返回主菜单");
        System.out.println("4. 退出游戏");
        System.out.print("请选择: ");
        
        String input = scanner.nextLine().trim();
        
        switch (input) {
            case "1":
                gamePaused = false;
                System.out.println("游戏继续！");
                break;
            case "2":
                initializeBoard();
                gamePaused = false;
                System.out.println("游戏重新开始！");
                break;
            case "3":
                gameRunning = false;
                gamePaused = false;
                break;
            case "4":
                System.out.println("感谢游玩，再见！");
                scanner.close();
                System.exit(0);
                break;
            default:
                System.out.println("无效的选择，请重新输入");
        }
    }
    
    // 玩家移动
    private boolean playerMove() {
        System.out.print("请输入你的选择 (1-9): ");
        String input = scanner.nextLine().trim().toLowerCase();
        
        // 处理特殊命令
        if (input.equals("q")) {
            gameRunning = false;
            return false;
        } else if (input.equals("p")) {
            gamePaused = true;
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
