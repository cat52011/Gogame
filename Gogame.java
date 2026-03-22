import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashSet;
import java.util.Set;
import java.util.Stack; // 新增匯入堆疊類


public class Gogame extends JPanel {
    private static final int SIZE = 19; // 棋盤大小19x19
    private static final int CELL_SIZE = 40; // 每格的像素大小
    private static final int BOARD_SIZE = SIZE * CELL_SIZE; // 棋盤的總大小
    private static final int STONE_SIZE = 36; // 棋子的顯示大小
    private static final Color BOARD_COLOR = new Color(255, 220, 155); // 棋盤顏色
    private final char[][] board = new char[SIZE][SIZE]; // 棋盤陣列
    private final int[][] moveNumbers = new int[SIZE][SIZE]; // 記錄每個棋子的手數
    private int moveCount = 1; // 開始的手數從 1 開始
    private boolean blackTurn = true; // 預設黑棋先行
    private boolean isGomoku = true; // 默認選擇五子棋
    private Set<String> koHistory = new HashSet<>(); // 儲存過去的局面
    private int hoverRow = -1; // 當前鼠標懸浮的行
    private int hoverCol = -1; // 當前鼠標懸浮的列
    private boolean gameOver = false; // 遊戲是否結束
    private JButton Try; // 新增試下按鈕為全域變數
    private JButton endTry; 
    private JButton toggleMoveCountButton; // 新增顯示/隱藏手數的按鈕
    private boolean showMoveCount = false; // 控制是否顯示手數
    private JButton previousButton; // "<" 按鈕變成全域變數
    private JButton nextButton;// ">" 按鈕變成全域變數
    private JButton preten; // "<<" 按鈕變成全域變數
    private JButton nextten;// ">>" 按鈕變成全域變數

    private final Stack<char[][]> boardHistory = new Stack<>(); // 棋局歷史堆疊
    private final Stack<int[][]> moveHistory = new Stack<>(); // 手數歷史堆疊
    private final Stack<char[][]> redoBoardHistory = new Stack<>();
    private final Stack<int[][]> redoMoveHistory = new Stack<>();
    private int offsetX = 0;

    private Stack<char[][]> tempboardHistory = new Stack<>();
    private Stack<int[][]> tempmoveHistory = new Stack<>();
    private Stack<char[][]> tempredoBoardHistory = new Stack<>();
    private Stack<int[][]> tempredoMoveHistory = new Stack<>();
    private final int[][] tempmoveNumbers = new int[SIZE][SIZE];
    private boolean isTryMode = false; // 試下模式標

    private Stack<char[][]>realboardHistory = new Stack<>();
    private Stack<int[][]>realmoveHistory = new Stack<>();

    private char[][] backupBoard = null; // 保存用戶選擇「否」時的棋盤狀態
    private int[][] backupMoveNumbers = null;

    private boolean lastActionWasPass = false;

    boolean istest = false; // 用於記錄當前狀態
    private JButton test;

    private JButton endGameButton;
    private JButton skipTurnButton;
    private JButton Newgame;

    // 複製棋盤狀態（char 類型）
    private char[][] copyBoardState(char[][] source) {
        char[][] copy = new char[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, SIZE);
        }
        return copy;
    }


    // 複製手數狀態（int 類型）
    private int[][] copyBoardState(int[][] source) {
        int[][] copy = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, SIZE);
        }
        return copy;
    }


    public Gogame(JButton test, JButton Try, JButton endTry, JButton toggleMoveCountButton, JButton previousButton, JButton nextButton, JButton nextten, JButton preten, JButton endGameButton, JButton skipTurnButton, JButton Newgame) {
        this.previousButton = previousButton;
        this.nextButton = nextButton;
        this.preten = preten;
        this.nextten = nextten;
        this.Try = Try;
        this.test = test;
        this.endTry = endTry;
        this.toggleMoveCountButton = toggleMoveCountButton; // 初始化新按鈕
        this.endGameButton = endGameButton;
        this.skipTurnButton = skipTurnButton;
        this.Newgame = Newgame;
        // 初始化棋盤
        initializeBoard();

        test.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!istest) {
                    // 進入對局研究模式
                    istest = true;
                    test.setText("研究結束"); // 切換按鈕文字
                    Try.setEnabled(true); // 啟用試下按鈕
                } else {
                    // 結束對局研究模式
                    istest = false;
                    test.setText("對局研究"); // 切換回原文字
                    Try.setEnabled(false); // 禁用試下按鈕
        
                    if (backupBoard != null && backupMoveNumbers != null) {
                        for (int i = 0; i < SIZE; i++) {
                            System.arraycopy(backupBoard[i], 0, board[i], 0, SIZE);
                            System.arraycopy(backupMoveNumbers[i], 0, moveNumbers[i], 0, SIZE);
                        }
                        moveCount--; // 恢復手數
                        blackTurn = (moveCount % 2 == 1); // 確定輪到哪方下棋
                    }
                }
            }
        });

        Try.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!isTryMode) {
                    isTryMode = true; // 進入試下模式
        
                    // 保存當前棋盤與手數狀態
                    realboardHistory.push(copyBoardState(board));
                    realmoveHistory.push(copyBoardState(moveNumbers));
        
                    // 清空臨時堆疊
                    tempboardHistory.clear();
                    tempmoveHistory.clear();
                    tempredoBoardHistory.clear();
                    tempredoMoveHistory.clear();
        
                    // 更新按鈕狀態
                    Try.setEnabled(false);
                    endTry.setEnabled(true);
                    test.setEnabled(false);
                }
            }
        });
        

        endTry.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isTryMode) {
                    isTryMode = false; // 結束試下模式
                    
                    // 復原試下前的棋盤與手數狀態
                    if (!realboardHistory.isEmpty() && !realmoveHistory.isEmpty()) {
                        char[][] originalBoard = realboardHistory.pop();
                        int[][] originalMoveNumbers = realmoveHistory.pop();
        
                        // 將原始狀態復原到當前棋盤
                        for (int i = 0; i < SIZE; i++) {
                            System.arraycopy(originalBoard[i], 0, board[i], 0, SIZE);
                            System.arraycopy(originalMoveNumbers[i], 0, moveNumbers[i], 0, SIZE);
                        }
        
                        moveCount--; // 恢復手數
                        blackTurn = (moveCount % 2 == 1); // 確定輪到哪方下棋
                    }
        
                    // 清空試下期間的所有臨時資料
                    tempboardHistory.clear();
                    tempmoveHistory.clear();
                    tempredoBoardHistory.clear();
                    tempredoMoveHistory.clear();
        
                    // 更新按鈕狀態
                    endTry.setEnabled(false);
                    Try.setEnabled(true);
                    previousButton.setEnabled(!boardHistory.isEmpty());
                    nextButton.setEnabled(!redoBoardHistory.isEmpty());
                    nextten.setEnabled(!boardHistory.isEmpty());
                    preten.setEnabled(!redoBoardHistory.isEmpty());
        
                    repaint(); // 重繪棋盤
                }
            }
        });
        
        

        // 初始化 ">" 按鈕事件
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(isTryMode){
                    if (!tempredoBoardHistory.isEmpty() && !tempredoMoveHistory.isEmpty()) {
                        // 保存當前狀態到 boardHistory
                        tempboardHistory.push(copyBoardState(board));
                        tempmoveHistory.push(copyBoardState(tempmoveNumbers));

                        // 恢復撤銷的狀態
                        char[][] nextBoard = tempredoBoardHistory.pop();
                        int[][] nexttempMoveNumbers = tempredoMoveHistory.pop();
                        for (int i = 0; i < SIZE; i++) {
                            System.arraycopy(nextBoard[i], 0, board[i], 0, SIZE);
                            System.arraycopy(nexttempMoveNumbers[i], 0, tempmoveNumbers[i], 0, SIZE);
                        }
                        moveCount++;
                        blackTurn = (moveCount % 2 == 1);
                        repaint();

                        // 啟用 "<" 按鈕
                        previousButton.setEnabled(true);
                        nextten.setEnabled(true); // 同步鎖定狀態

                        // 如果無法再撤銷，禁用 ">" 按鈕
                        if (tempredoBoardHistory.isEmpty()) {
                            nextButton.setEnabled(false);
                            preten.setEnabled(false); // 同步鎖定狀態
                        }
                    }
                }else{
                    if (!redoBoardHistory.isEmpty() && !redoMoveHistory.isEmpty()) {
                        // 保存當前狀態到 boardHistory
                        boardHistory.push(copyBoardState(board));
                        moveHistory.push(copyBoardState(moveNumbers));

                        // 恢復撤銷的狀態
                        char[][] nextBoard = redoBoardHistory.pop();
                        int[][] nextMoveNumbers = redoMoveHistory.pop();
                        for (int i = 0; i < SIZE; i++) {
                            System.arraycopy(nextBoard[i], 0, board[i], 0, SIZE);
                            System.arraycopy(nextMoveNumbers[i], 0, moveNumbers[i], 0, SIZE);
                        }
                        moveCount++;
                        blackTurn = (moveCount % 2 == 1);
                        repaint();

                        // 啟用 "<" 按鈕
                        previousButton.setEnabled(true);
                        nextten.setEnabled(true); // 同步鎖定狀態

                        // 如果無法再撤銷，禁用 ">" 按鈕
                        if (redoBoardHistory.isEmpty()) {
                            nextButton.setEnabled(false);
                            preten.setEnabled(false); // 同步鎖定狀態
                        }
                    }
                }
            }
        });

        // 初始化 ">> " 按鈕事件，改為運行十次 ">"
        preten.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(isTryMode){
                    for (int i = 0; i < 10; i++) {
                        if (!tempredoBoardHistory.isEmpty() && !tempredoMoveHistory.isEmpty()) {
                            // 保存當前狀態到 boardHistory
                            tempboardHistory.push(copyBoardState(board));
                            tempmoveHistory.push(copyBoardState(tempmoveNumbers));

                            // 恢復撤銷的狀態
                            char[][] nextBoard = tempredoBoardHistory.pop();
                            int[][] nexttempMoveNumbers = tempredoMoveHistory.pop();
                            for (int j = 0; j < SIZE; j++) {
                                System.arraycopy(nextBoard[j], 0, board[j], 0, SIZE);
                                System.arraycopy(nexttempMoveNumbers[j], 0, tempmoveNumbers[j], 0, SIZE);
                            }
                            moveCount++;
                            blackTurn = (moveCount % 2 == 1);
                            repaint();

                            // 啟用 "<" 按鈕
                            previousButton.setEnabled(true);
                            nextten.setEnabled(true); // 同步鎖定狀態

                            // 如果無法再撤銷，禁用 ">" 按鈕
                            if (tempredoBoardHistory.isEmpty()) {
                                nextButton.setEnabled(false);
                                preten.setEnabled(false); // 同步鎖定狀態
                            }
                        }
                    }
                }else{
                    for (int i = 0; i < 10; i++) {
                        if (!redoBoardHistory.isEmpty() && !redoMoveHistory.isEmpty()) {
                            // 保存當前狀態到 boardHistory
                            boardHistory.push(copyBoardState(board));
                            moveHistory.push(copyBoardState(moveNumbers));

                            // 恢復撤銷的狀態
                            char[][] nextBoard = redoBoardHistory.pop();
                            int[][] nextMoveNumbers = redoMoveHistory.pop();
                            for (int j = 0; j < SIZE; j++) {
                                System.arraycopy(nextBoard[j], 0, board[j], 0, SIZE);
                                System.arraycopy(nextMoveNumbers[j], 0, moveNumbers[j], 0, SIZE);
                            }
                            moveCount++;
                            blackTurn = (moveCount % 2 == 1);
                            repaint();

                            // 啟用 "<" 按鈕
                            previousButton.setEnabled(true);
                            nextten.setEnabled(true); // 同步鎖定狀態

                            // 如果無法再撤銷，禁用 ">" 按鈕
                            if (redoBoardHistory.isEmpty()) {
                                nextButton.setEnabled(false);
                                preten.setEnabled(false); // 同步鎖定狀態
                            }
                        }
                    }
                }
            }
        });

        // 初始化 "<" 按鈕事件
        previousButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(isTryMode){
                    if (!tempboardHistory.isEmpty() && !tempmoveHistory.isEmpty()) {
                        // 保存當前狀態到重做堆疊
                        tempredoBoardHistory.push(copyBoardState(board));
                        tempredoMoveHistory.push(copyBoardState(tempmoveNumbers));
        
                        // 從歷史堆疊中取出上一狀態
                        char[][] previousBoard = tempboardHistory.pop();
                        int[][] previousMoveNumbers = tempmoveHistory.pop();
        
                        // 復原棋盤與手數
                        for (int i = 0; i < SIZE; i++) {
                            System.arraycopy(previousBoard[i], 0, board[i], 0, SIZE);
                            System.arraycopy(previousMoveNumbers[i], 0, tempmoveNumbers[i], 0, SIZE);
                        }
        
                        moveCount--; // 減少手數
                        blackTurn = (moveCount % 2 == 1); // 確定輪到哪方
                        repaint(); // 更新棋盤
        
                        // 更新按鈕狀態
                        nextButton.setEnabled(true);
                        preten.setEnabled(true);
                        if (tempboardHistory.isEmpty()) {
                            previousButton.setEnabled(false);
                            nextten.setEnabled(false);
                        }
                    }
                }else{
                    if (!boardHistory.isEmpty() && !moveHistory.isEmpty()) {
                        redoBoardHistory.push(copyBoardState(board));
                        redoMoveHistory.push(copyBoardState(moveNumbers));
            
                        char[][] previousBoard = boardHistory.pop();
                        int[][] previousMoveNumbers = moveHistory.pop();
                        for (int i = 0; i < SIZE; i++) {
                            for (int j = 0; j < SIZE; j++) {
                                // 保護讓子棋子
                                if (moveNumbers[i][j] != 0) {
                                    board[i][j] = previousBoard[i][j];
                                    moveNumbers[i][j] = previousMoveNumbers[i][j];
                                }
                            }
                        }
                        moveCount--;
                        blackTurn = (moveCount % 2 == 1);
                        repaint();
            
                        nextButton.setEnabled(true);
                        preten.setEnabled(true);
            
                        if (boardHistory.isEmpty()) {
                            previousButton.setEnabled(false);
                            nextten.setEnabled(false);
                        }
                    }
                }
            }
        });

        // 初始化 "<< " 按鈕事件，改為運行十次 "<"
        nextten.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(isTryMode){
                    for (int m = 0; m < 10; m++) {
                        if (!tempboardHistory.isEmpty() && !tempmoveHistory.isEmpty()) {
                            // 保存當前狀態到重做堆疊
                            tempredoBoardHistory.push(copyBoardState(board));
                            tempredoMoveHistory.push(copyBoardState(tempmoveNumbers));
            
                            // 從歷史堆疊中取出上一狀態
                            char[][] previousBoard = tempboardHistory.pop();
                            int[][] previousMoveNumbers = tempmoveHistory.pop();
            
                            // 復原棋盤與手數
                            for (int i = 0; i < SIZE; i++) {
                                System.arraycopy(previousBoard[i], 0, board[i], 0, SIZE);
                                System.arraycopy(previousMoveNumbers[i], 0, tempmoveNumbers[i], 0, SIZE);
                            }
            
                            moveCount--; // 減少手數
                            blackTurn = (moveCount % 2 == 1); // 確定輪到哪方
                            repaint(); // 更新棋盤
            
                            // 更新按鈕狀態
                            nextButton.setEnabled(true);
                            preten.setEnabled(true);
                            if (tempboardHistory.isEmpty()) {
                                previousButton.setEnabled(false);
                                nextten.setEnabled(false);
                            }
                        }
                    }
                }else{
                    for (int i = 0; i < 10; i++) {
                        if (!boardHistory.isEmpty() && !moveHistory.isEmpty()) {
                            // 保存當前狀態到 redoStack
                            redoBoardHistory.push(copyBoardState(board));
                            redoMoveHistory.push(copyBoardState(moveNumbers));

                            // 恢復歷史狀態
                            char[][] previousBoard = boardHistory.pop();
                            int[][] previousMoveNumbers = moveHistory.pop();
                            for (int j = 0; j < SIZE; j++) {
                                System.arraycopy(previousBoard[j], 0, board[j], 0, SIZE);
                                System.arraycopy(previousMoveNumbers[j], 0, moveNumbers[j], 0, SIZE);
                            }
                            moveCount--;
                            blackTurn = (moveCount % 2 == 1);
                            repaint();

                            // 啟用 ">" 按鈕
                            nextButton.setEnabled(true);
                            preten.setEnabled(true); // 同步鎖定狀態

                            // 如果無法再撤回，禁用 "<" 按鈕
                            if (boardHistory.isEmpty()) {
                                previousButton.setEnabled(false);
                                nextten.setEnabled(false); // 同步鎖定狀態
                            }
                        }
                    }
                }
            }
        });
    
        // 初始化顯示手數按鈕的事件
        toggleMoveCountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showMoveCount = !showMoveCount; // 切換顯示手數的狀態
                repaint();
            }
        });


        while (true) {
            // 彈出對話框讓玩家選擇遊戲模式
            int gameChoice = JOptionPane.showOptionDialog(null, "選擇遊戲模式", "遊戲選擇",
                    JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                    new String[]{"五子棋", "圍棋"}, "五子棋");
        
            // 如果玩家直接關閉對話框，則重新顯示遊戲模式選擇對話框
            if (gameChoice == JOptionPane.CLOSED_OPTION) {
                System.exit(0); // 結束程式
            }
        
            // 根據選擇來決定遊戲類型
            isGomoku = (gameChoice == JOptionPane.YES_OPTION); // 如果選擇五子棋，isGomoku為true
        
            // 如果選擇五子棋，直接開始遊戲
            if (isGomoku) {
                blackTurn = true;
                break; // 跳出循環，開始五子棋遊戲
            }
        
            // 如果選擇圍棋，彈出下拉選單選擇讓子
            if (!isGomoku) {
                String[] options = {"分先", "讓先", "讓二子", "讓三子", "讓四子", "讓五子", "讓六子", "讓七子", "讓八子", "讓九子"};
                JComboBox<String> comboBox = new JComboBox<>(options);
                JPanel panel = new JPanel();
                panel.add(new JLabel("選擇讓子設定："));
                panel.add(comboBox);
        
                int result = JOptionPane.showConfirmDialog(null, panel, "圍棋設定", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
                // 如果玩家按取消或關閉對話框，返回遊戲模式選擇
                if (result != JOptionPane.OK_OPTION) {
                    continue; // 返回選擇遊戲模式
                }
        
                // 確定讓子選項並初始化棋盤
                String selectedOption = (String) comboBox.getSelectedItem();
                initializeBoard(); // 重置棋盤
                blackTurn = true;  // 默認黑棋先行
        
                if (selectedOption.equals("讓二子")) {
                    board[3][3] = 'B'; moveNumbers[3][3] = 0;
                    board[15][15] = 'B'; moveNumbers[15][15] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓三子")) {
                    board[3][3] = 'B'; moveNumbers[3][3] = 0;
                    board[15][15] = 'B'; moveNumbers[15][15] = 0;
                    board[15][3] = 'B'; moveNumbers[15][3] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓四子")) {
                    board[3][3] = 'B'; moveNumbers[3][3] = 0;
                    board[15][15] = 'B'; moveNumbers[15][15] = 0;
                    board[15][3] = 'B'; moveNumbers[15][3] = 0;
                    board[3][15] = 'B'; moveNumbers[3][15] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓五子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][9] = 'B';
                    moveNumbers[9][9] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓六子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓七子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    board[9][9] = 'B';
                    moveNumbers[9][9] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓八子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    board[3][9] = 'B';
                    moveNumbers[3][9] = 0; 
                    board[15][9] = 'B';
                    moveNumbers[15][9] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓九子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    board[3][9] = 'B';
                    moveNumbers[3][9] = 0; 
                    board[15][9] = 'B';
                    moveNumbers[15][9] = 0;
                    board[9][9] = 'B';
                    moveNumbers[9][9] = 0;
                    blackTurn = false;
                }
                break; // 完成選擇後跳出循環，開始遊戲
            }
        }

        Try.setEnabled(false); // 選擇遊戲模式後鎖定按鈕

        // 添加鼠標點擊事件監聽器
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {

                // 清空 redoStack
                redoBoardHistory.clear();
                redoMoveHistory.clear();
                tempredoBoardHistory.clear();
                tempredoMoveHistory.clear();
                nextButton.setEnabled(false); // 禁用 ">" 按鈕
                preten.setEnabled(false);

                if (gameOver) {
                    JOptionPane.showMessageDialog(null, "遊戲已結束，請按『試下』按鈕繼續遊戲。");
                    return;
                }
           
                int col = (e.getX() - offsetX) / CELL_SIZE; // 考慮偏移量
                int row = e.getY() / CELL_SIZE;


                // 確保點擊位置在棋盤內且該位置沒有棋子
                if (row >= 0 && row < SIZE && col >= 0 && col < SIZE && board[row][col] == '.') {
                    lastActionWasPass = false; // 玩家成功落子，重置跳過狀態
                    if(isTryMode){                
                        // 保存當前狀態
                        tempboardHistory.push(copyBoardState(board));
                        tempmoveHistory.push(copyBoardState(tempmoveNumbers));
                        previousButton.setEnabled(true); // 啟用 "<" 按鈕
                        nextten.setEnabled(true); // 啟用 "<<" 按鈕

                        board[row][col] = blackTurn ? 'B' : 'W'; // 根據輪到哪方放棋子

                        tempmoveNumbers[row][col] = moveCount++; // 記錄手數
                        // 如果是五子棋，檢查是否有連續五顆棋子
                        if (isGomoku) {
                            if (checkWin(row, col)) {
                                repaint();
                                String winner = blackTurn ? "黑棋" : "白棋";
                                JOptionPane.showMessageDialog(null, winner + " 獲勝了！");
                            
                                askForNewGame(); // 遊戲結束後詢問是否重新開始
                                gameOver = true; // 遊戲結束

                            }
                        } else {
                            // 如果是圍棋，這裡可以添加圍棋的提子、劫爭邏輯等
                            char currentStone = blackTurn ? 'B' : 'W';
                            board[row][col] = currentStone;
    
                            // 檢查是否是無效的劫爭
                            String currentState = boardToString();
                            if (koHistory.contains(currentState)) {
                                board[row][col] = '.'; // 撤銷此次落子
                                JOptionPane.showMessageDialog(null, "無法下此步！");
                                return;
                            }
    
                            // 提子邏輯
                            if (captureOpponentStones(row, col, currentStone)) {
                                koHistory.add(currentState); // 記錄合法局面
                            } else if (!hasLiberty(row, col, currentStone)) {
                                // 若無氣則撤銷
                                board[row][col] = '.';
                                JOptionPane.showMessageDialog(null, "無法下此步！");
                                return;
                            }
                        }


                        blackTurn = !blackTurn; // 換手
                        repaint(); // 重繪棋盤
                    }else{                   
                        // 保存當前狀態
                        boardHistory.push(copyBoardState(board));
                        moveHistory.push(copyBoardState(moveNumbers));
                        previousButton.setEnabled(true); // 啟用 "<" 按鈕
                        nextten.setEnabled(true); // 啟用 "<<" 按鈕

                        board[row][col] = blackTurn ? 'B' : 'W'; // 根據輪到哪方放棋子


                        moveNumbers[row][col] = moveCount++; // 記錄手數
                        // 如果是五子棋，檢查是否有連續五顆棋子
                        if (isGomoku) {
                            if (checkWin(row, col)) {
                                repaint();
                                String winner = blackTurn ? "黑棋" : "白棋";
                                JOptionPane.showMessageDialog(null, winner + " 獲勝了！");
                             
                                askForNewGame(); // 遊戲結束後詢問是否重新開始
                                gameOver = true; // 遊戲結束
    
                            }
                        } else {
                            // 如果是圍棋，這裡可以添加圍棋的提子、劫爭邏輯等
                            char currentStone = blackTurn ? 'B' : 'W';
                            board[row][col] = currentStone;
    
                            // 檢查是否是無效的劫爭
                            String currentState = boardToString();
                            if (koHistory.contains(currentState)) {
                                board[row][col] = '.'; // 撤銷此次落子
                                JOptionPane.showMessageDialog(null, "無法下此步！");
                                return;
                            }
    
                            // 提子邏輯
                            if (captureOpponentStones(row, col, currentStone)) {
                                koHistory.add(currentState); // 記錄合法局面
                            } else if (!hasLiberty(row, col, currentStone)) {
                                // 若無氣則撤銷
                                board[row][col] = '.';
                                JOptionPane.showMessageDialog(null, "無法下此步！");
                                return;
                            }
                        }


                        blackTurn = !blackTurn; // 換手
                        repaint(); // 重繪棋盤
                    }
                }
            }


            // 複製棋盤狀態的方法
            private char[][] copyBoardState(char[][] source) {
                char[][] copy = new char[SIZE][SIZE];
                for (int i = 0; i < SIZE; i++) {
                    System.arraycopy(source[i], 0, copy[i], 0, SIZE);
                }
                return copy;
            }


            private int[][] copyBoardState(int[][] source) {
                int[][] copy = new int[SIZE][SIZE];
                for (int i = 0; i < SIZE; i++) {
                    System.arraycopy(source[i], 0, copy[i], 0, SIZE);
                }
                return copy;
            }


        });


        // 添加鼠標移動事件監聽器
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = (e.getX() - offsetX) / CELL_SIZE; // 考慮偏移量
                int row = e.getY() / CELL_SIZE;


                if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
                    hoverRow = row;
                    hoverCol = col;
                } else {
                    hoverRow = -1;
                    hoverCol = -1;
                }
                repaint();
            }
        });
    }


    // 初始化棋盤
    private void initializeBoard() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = '.'; // 空格
                moveNumbers[i][j] = 0;
            }
        }
    }

    private void NewGame(){
     
        if (isTryMode) {
            isTryMode = false; // 結束試下模式
            
            // 復原試下前的棋盤與手數狀態
            if (!realboardHistory.isEmpty() && !realmoveHistory.isEmpty()) {
                char[][] originalBoard = realboardHistory.pop();
                int[][] originalMoveNumbers = realmoveHistory.pop();

                // 將原始狀態復原到當前棋盤
                for (int i = 0; i < SIZE; i++) {
                    System.arraycopy(originalBoard[i], 0, board[i], 0, SIZE);
                    System.arraycopy(originalMoveNumbers[i], 0, moveNumbers[i], 0, SIZE);
                }

                moveCount--; // 恢復手數
                blackTurn = (moveCount % 2 == 1); // 確定輪到哪方下棋
            }
        }
        
        initializeBoard(); // 清空棋盤
        moveCount = 1; // 重置手數
        koHistory.clear(); // 清除局面歷史
        blackTurn = true; // 重置黑棋先行
        repaint(); // 重繪棋盤
        // 再次讓玩家選擇遊戲模式
        while (true) {
            // 彈出對話框讓玩家選擇遊戲模式
            int gameChoice = JOptionPane.showOptionDialog(null, "選擇遊戲模式", "遊戲選擇",
                    JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                    new String[]{"五子棋", "圍棋"}, "五子棋");
        
            // 如果玩家直接關閉對話框，則重新顯示遊戲模式選擇對話框
            if (gameChoice == JOptionPane.CLOSED_OPTION) {
                System.exit(0); // 結束程式
            }
        
            // 根據選擇來決定遊戲類型
            isGomoku = (gameChoice == JOptionPane.YES_OPTION); // 如果選擇五子棋，isGomoku為true
        
            // 如果選擇五子棋，直接開始遊戲
            if (isGomoku) {
                blackTurn = true;
                break; // 跳出循環，開始五子棋遊戲
            }
        
            // 如果選擇圍棋，彈出下拉選單選擇讓子
            if (!isGomoku) {
                String[] options = {"分先", "讓先", "讓二子", "讓三子", "讓四子", "讓五子", "讓六子", "讓七子", "讓八子", "讓九子"};
                JComboBox<String> comboBox = new JComboBox<>(options);
                JPanel panel = new JPanel();
                panel.add(new JLabel("選擇讓子設定："));
                panel.add(comboBox);
        
                int result = JOptionPane.showConfirmDialog(null, panel, "圍棋設定", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
                // 如果玩家按取消或關閉對話框，返回遊戲模式選擇
                if (result != JOptionPane.OK_OPTION) {
                    continue; // 返回選擇遊戲模式
                }
        
                // 確定讓子選項並初始化棋盤
                String selectedOption = (String) comboBox.getSelectedItem();
                initializeBoard(); // 重置棋盤
                blackTurn = true;  // 默認黑棋先行
        
                if (selectedOption.equals("讓二子")) {
                    board[3][3] = 'B'; moveNumbers[3][3] = 0;
                    board[15][15] = 'B'; moveNumbers[15][15] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓三子")) {
                    board[3][3] = 'B'; moveNumbers[3][3] = 0;
                    board[15][15] = 'B'; moveNumbers[15][15] = 0;
                    board[15][3] = 'B'; moveNumbers[15][3] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓四子")) {
                    board[3][3] = 'B'; moveNumbers[3][3] = 0;
                    board[15][15] = 'B'; moveNumbers[15][15] = 0;
                    board[15][3] = 'B'; moveNumbers[15][3] = 0;
                    board[3][15] = 'B'; moveNumbers[3][15] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓五子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][9] = 'B';
                    moveNumbers[9][9] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓六子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓七子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    board[9][9] = 'B';
                    moveNumbers[9][9] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓八子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    board[3][9] = 'B';
                    moveNumbers[3][9] = 0; 
                    board[15][9] = 'B';
                    moveNumbers[15][9] = 0;
                    blackTurn = false;
                } else if (selectedOption.equals("讓九子")) {
                    // 在指定位置初始化讓子棋子（以黑棋表示 'B'）
                    board[3][3] = 'B'; // 左上角星位
                    moveNumbers[3][3] = 0; // 手數為0
                    board[15][15] = 'B'; // 右下角星位
                    moveNumbers[15][15] = 0; // 手數為0
                    board[15][3] = 'B';
                    moveNumbers[15][3] = 0; 
                    board[3][15] = 'B';
                    moveNumbers[3][15] = 0;
                    board[9][3] = 'B';
                    moveNumbers[9][3] = 0; 
                    board[9][15] = 'B';
                    moveNumbers[9][15] = 0;
                    board[3][9] = 'B';
                    moveNumbers[3][9] = 0; 
                    board[15][9] = 'B';
                    moveNumbers[15][9] = 0;
                    board[9][9] = 'B';
                    moveNumbers[9][9] = 0;
                    blackTurn = false;
                }
                break; // 完成選擇後跳出循環，開始遊戲
            }
        }

        Try.setEnabled(false); // 遊戲重新開始時鎖定按鈕
        endTry.setEnabled(false); // 遊戲重新開始時鎖定按鈕
        test.setEnabled(false); // 遊戲重新開始時鎖定按鈕
        boardHistory.clear();
        moveHistory.clear();
        redoBoardHistory.clear();
        redoMoveHistory.clear();
        tempboardHistory.clear();
        tempmoveHistory.clear();
        tempredoBoardHistory.clear();
        tempredoMoveHistory.clear();
        previousButton.setEnabled(false);
        nextten.setEnabled(false);
        gameOver = false; // 重置遊戲結束狀態
    }

    // 提示是否重新開始遊戲
    private void askForNewGame() {
        backupBoard = copyBoardState(board);
        backupMoveNumbers = copyBoardState(moveNumbers);
        test.setEnabled(true);
        gameOver = true;
        endGameButton.setEnabled(false); // 禁用「認輸」按鈕
        skipTurnButton.setEnabled(false); // 禁用「跳過一手」按鈕
        Newgame.setEnabled(true); // 啟用「新遊戲」按鈕
    }


    // 五子棋勝利檢查
    private boolean checkWin(int row, int col) {
        char stone = board[row][col];
        return checkDirection(row, col, stone, 1, 0)  // 橫向
            || checkDirection(row, col, stone, 0, 1)  // 縱向
            || checkDirection(row, col, stone, 1, 1)  // 右下斜線
            || checkDirection(row, col, stone, 1, -1); // 左下斜線
    }


    private boolean checkDirection(int row, int col, char stone, int dr, int dc) {
        int count = 1;
        for (int i = 1; i < 5; i++) {
            int r = row + dr * i, c = col + dc * i;
            if (r < 0 || r >= SIZE || c < 0 || c >= SIZE || board[r][c] != stone) break;
            count++;
        }
        for (int i = 1; i < 5; i++) {
            int r = row - dr * i, c = col - dc * i;
            if (r < 0 || r >= SIZE || c < 0 || c >= SIZE || board[r][c] != stone) break;
            count++;
        }
        return count >= 5; // 若有五顆連線棋子，視為勝利
    }


    // 檢查是否有氣（規則五）
    private boolean hasLiberty(int row, int col, char stone) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        return dfsCheckLiberty(row, col, stone, visited);
    }


    private boolean dfsCheckLiberty(int row, int col, char stone, boolean[][] visited) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE || visited[row][col]) return false;
        if (board[row][col] == '.') return true; // 有氣
        if (board[row][col] != stone) return false; // 非本方棋子


        visited[row][col] = true;
        return dfsCheckLiberty(row - 1, col, stone, visited) ||
               dfsCheckLiberty(row + 1, col, stone, visited) ||
               dfsCheckLiberty(row, col - 1, stone, visited) ||
               dfsCheckLiberty(row, col + 1, stone, visited);
    }


    // 提子邏輯（規則六）
    private boolean captureOpponentStones(int row, int col, char currentStone) {
        char opponentStone = (currentStone == 'B') ? 'W' : 'B';
        boolean[][] visited = new boolean[SIZE][SIZE];
        boolean captured = false;


        // 檢查四個方向是否有對方棋塊，且無氣則提子
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (newRow >= 0 && newRow < SIZE && newCol >= 0 && newCol < SIZE &&
                board[newRow][newCol] == opponentStone) {
                if (!hasLiberty(newRow, newCol, opponentStone)) {
                    removeStones(newRow, newCol, opponentStone, visited);
                    captured = true;
                }
            }
        }
        return captured;
    }


    private void removeStones(int row, int col, char stone, boolean[][] visited) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE || visited[row][col] || board[row][col] != stone) return;
        visited[row][col] = true;
        board[row][col] = '.';
        removeStones(row - 1, col, stone, visited);
        removeStones(row + 1, col, stone, visited);
        removeStones(row, col - 1, stone, visited);
        removeStones(row, col + 1, stone, visited);
    }


    // 將棋盤轉換為字串（規則七）
    private String boardToString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                sb.append(board[i][j]);
            }
        }
        return sb.toString();
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(BOARD_COLOR);
        g.fillRect(offsetX, 0, BOARD_SIZE, BOARD_SIZE); // 設置棋盤背景顏色

        // 計算棋盤的偏移量，使中心對齊視窗中心
        offsetX = (getWidth() - BOARD_SIZE) / 2;

        g.setColor(Color.BLACK);
        for (int i = 0; i < SIZE; i++) {
            g.drawLine(offsetX + CELL_SIZE / 2, i * CELL_SIZE + CELL_SIZE / 2,
                    offsetX + BOARD_SIZE - CELL_SIZE / 2, i * CELL_SIZE + CELL_SIZE / 2); // 畫水平線
            g.drawLine(offsetX + i * CELL_SIZE + CELL_SIZE / 2, CELL_SIZE / 2,
                    offsetX + i * CELL_SIZE + CELL_SIZE / 2, BOARD_SIZE - CELL_SIZE / 2); // 畫垂直線
        }

        drawStarPoints(g);
        drawCoordinates(g);

        // 繪製棋盤上的棋子
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j] == 'B' || board[i][j] == 'W') {
                    boolean isBlack = board[i][j] == 'B';
                    g.setColor(isBlack ? Color.BLACK : Color.WHITE);
                    int x = offsetX + j * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2;
                    int y = i * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2;
                    g.fillOval(x, y, STONE_SIZE, STONE_SIZE);
    
                    // 繪製藍色實心三角形
                    g.setColor(Color.BLUE);
                    int r = STONE_SIZE / 2;
                    int[] triangleX = {x + r, x + STONE_SIZE, x + r};
                    int[] triangleY = {y + r, y + r, y + STONE_SIZE};
                    g.fillPolygon(triangleX, triangleY, 3);
    
                    if (showMoveCount && moveNumbers[i][j] != 0) {
                        g.setColor(isBlack ? Color.WHITE : Color.BLACK);
                        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
                        String moveCountStr = String.valueOf(moveNumbers[i][j]);
                        FontMetrics metrics = g.getFontMetrics();
                        int textWidth = metrics.stringWidth(moveCountStr);
                        int textHeight = metrics.getHeight();
                        int textX = x + (STONE_SIZE - textWidth) / 2;
                        int textY = y + (STONE_SIZE + textHeight) / 2 - 3;
                        g.drawString(moveCountStr, textX, textY);
                    }
                }
                if (board[i][j] == 'B') {
                    g.setColor(Color.BLACK);
                    g.fillOval(offsetX + j * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2,
                            i * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2, STONE_SIZE, STONE_SIZE);
                    // 顯示黑棋的手數
                    if (showMoveCount && moveNumbers[i][j] != 0) {
                        g.setColor(Color.WHITE);
                        g.setFont(new Font("SansSerif", Font.PLAIN, 18)); // 增大字型大小
                        // 顯示手數於棋子正中央
                        String moveCountStr = String.valueOf(moveNumbers[i][j]);
                        FontMetrics metrics = g.getFontMetrics();
                        int textWidth = metrics.stringWidth(moveCountStr);
                        int textHeight = metrics.getHeight();
                        int x = offsetX + j * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2 + (STONE_SIZE - textWidth) / 2;
                        int y = i * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2 + (STONE_SIZE + textHeight) / 2 - 3;
                        g.drawString(moveCountStr, x, y);
                    }
                } else if (board[i][j] == 'W') {
                    g.setColor(Color.WHITE);
                    g.fillOval(offsetX + j * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2,
                            i * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2, STONE_SIZE, STONE_SIZE);
                    // 顯示白棋的手數
                    if (showMoveCount && moveNumbers[i][j] != 0) {
                        g.setColor(Color.BLACK);
                        g.setFont(new Font("SansSerif", Font.PLAIN, 18)); // 增大字型大小
                        // 顯示手數於棋子正中央
                        String moveCountStr = String.valueOf(moveNumbers[i][j]);
                        FontMetrics metrics = g.getFontMetrics();
                        int textWidth = metrics.stringWidth(moveCountStr);
                        int textHeight = metrics.getHeight();
                        int x = offsetX + j * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2 + (STONE_SIZE - textWidth) / 2;
                        int y = i * CELL_SIZE + (CELL_SIZE - STONE_SIZE) / 2 + (STONE_SIZE + textHeight) / 2 - 3;
                        g.drawString(moveCountStr, x, y);
                    }
                }
            }
        }

        if (hoverRow != -1 && hoverCol != -1 && board[hoverRow][hoverCol] == '.') {
            g.setColor(blackTurn ? Color.BLACK : Color.WHITE);
            int x = offsetX + hoverCol * CELL_SIZE + CELL_SIZE / 4;
            int y = hoverRow * CELL_SIZE + CELL_SIZE / 4;
            g.fillRect(x, y, CELL_SIZE / 2, CELL_SIZE / 2);
        }

        // 繪製右側的 10x2 表格，位置以棋盤為基準
        int tableX = offsetX + BOARD_SIZE + 130; // 表格的起始 X 座標，相對於棋盤的右邊
        int tableY = 110; // 表格的起始 Y 座標，距離棋盤頂部一定距離
        int cellWidth = 80; // 表格格子的寬度
        int cellHeight = 30; // 表格格子的高度

        // 畫表格邊框
        g.setColor(Color.BLACK);
        for (int i = 0; i <= 10; i++) {
            g.drawLine(tableX, tableY + i * cellHeight, tableX + cellWidth * 2, tableY + i * cellHeight); // 畫水平線
        }
        for (int i = 0; i <= 2; i++) {
            g.drawLine(tableX + i * cellWidth, tableY, tableX + i * cellWidth, tableY + 10 * cellHeight); // 畫垂直線
        }
        g.drawLine(tableX, tableY + -1 * cellHeight, tableX + cellWidth * 2, tableY + -1 * cellHeight); // 畫水平線
        g.drawLine(tableX + 0 * cellWidth, tableY, tableX + 0 * cellWidth, tableY + -1 * cellHeight);
        g.drawLine(tableX + 2 * cellWidth, tableY, tableX + 2 * cellWidth, tableY + -1 * cellHeight);

        // 填寫表格內容
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "    圍棋勝利規則" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + -1 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "   分先" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 0 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑185目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 0 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "   讓先" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 1 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑181目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 1 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓二子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 2 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑182目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 2 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓三子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 3 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑182目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 3 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓四子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 4 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑183目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 4 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓五子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 5 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑183目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 5 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓六子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 6 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑184目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 6 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓七子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 7 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑184目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 7 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓八子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 8 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑185目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 8 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = " 讓九子" ;
            g.drawString(content, tableX + 0 * cellWidth + 5, tableY + 9 * cellHeight + 20);
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));{ 
            g.setColor(Color.BLACK);
            String content = "黑185目" ;
            g.drawString(content, tableX + 1 * cellWidth + 5, tableY + 9 * cellHeight + 20);
        }
    }

    private void drawStarPoints(Graphics g) {
        int[] starPositions = {3, 9, 15}; // 星位
        g.setColor(Color.BLACK);
        for (int row : starPositions) {
            for (int col : starPositions) {
                int x = offsetX + col * CELL_SIZE + CELL_SIZE / 2 - 3;
                int y = row * CELL_SIZE + CELL_SIZE / 2 - 3;
                g.fillOval(x, y, 6, 6); // 畫小圓點
            }
        }
    }


    private void drawCoordinates(Graphics g) {
        String[] letters = {"A", "B", "C", "D", "E", "F", "G", "H", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T"};
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
    
        // 繪製下方坐標 (字母)
        for (int i = 0; i < SIZE; i++) {
            String letter = letters[i];
            int x = offsetX + i * CELL_SIZE + CELL_SIZE / 2 - 5;
            g.drawString(letter, x, BOARD_SIZE + 20); // 下方坐標
        }
    
        // 繪製右側坐標 (數字)，相對於棋盤位置
        for (int i = 0; i < SIZE; i++) {
            String number = String.valueOf(SIZE - i);
            // 根據棋盤位置計算右側坐標的 x 和 y
            int x = offsetX + BOARD_SIZE + 5; // 右側坐標 X 座標，根據棋盤位置
            int y = i * CELL_SIZE + CELL_SIZE / 2 + 5; // 右側坐標 Y 座標，根據棋盤位置
            g.drawString(number, x, y); // 右側坐標
        }
    }
    

    public static void main(String[] args) {
        JFrame frame = new JFrame("五子棋 圍棋");
        JPanel buttonPanel = new JPanel();
        // 定義按鍵
        JButton Newgame = new JButton("新遊戲");
        JButton endGameButton = new JButton("認輸");
        JButton skipTurnButton = new JButton("停一手");
        JButton test = new JButton("對局研究");
        JButton Try = new JButton("試下"); // 新增試下按鍵
        JButton endTry = new JButton("試下結束");
        JButton toggleMoveCountButton = new JButton("顯示手數"); // 顯示/隱藏手數按鈕
        JButton preten = new JButton("<<"); // 新增 "<<" 按鈕
        JButton previousButton = new JButton("<"); // 新增 "<" 按鈕
        JButton nextButton = new JButton(">"); // 新增 ">" 按鈕
        JButton nextten = new JButton(">>"); // 新增 ">>" 按鈕
        
        test.setEnabled(false); // 初始鎖定按鈕
        Try.setEnabled(false); // 初始鎖定按鈕
        endTry.setEnabled(false); // 初始鎖定按鈕
        previousButton.setEnabled(false);
        nextButton.setEnabled(false);
        preten.setEnabled(false);
        nextten.setEnabled(false);
        Newgame.setEnabled(false);
   
        // 確保按鈕已正確初始化
        Gogame game = new Gogame(test, Try, endTry, toggleMoveCountButton, previousButton, nextButton, preten, nextten, endGameButton, skipTurnButton, Newgame);// 傳遞新按鈕

        Newgame.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                endGameButton.setEnabled(true); 
                skipTurnButton.setEnabled(true); 
                Newgame.setEnabled(false);
                game.NewGame();
            }
        });
        
        // 結束遊戲按鈕
        endGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null, (!game.blackTurn ? "黑棋" : "白棋")+ "中盤勝" );
                endGameButton.setEnabled(false); 
                skipTurnButton.setEnabled(false); 
                Newgame.setEnabled(true);
                game.askForNewGame();
            }
        });
   
        // 跳過一手按鈕
        skipTurnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game.lastActionWasPass) {
                    // 如果上一個行為也是跳過一手，則遊戲結束
                    JOptionPane.showMessageDialog(null, "遊戲結束");
                    game.askForNewGame();
                    endGameButton.setEnabled(false); 
                    skipTurnButton.setEnabled(false); 
                    Newgame.setEnabled(true);
                    game.lastActionWasPass = false; // 重置狀態
                } else {
                    // 記錄此次行為為跳過一手
                    game.lastActionWasPass = true;
                    game.blackTurn = !game.blackTurn; // 換手
                    JOptionPane.showMessageDialog(null, "已跳過一手，輪到 " + (game.blackTurn ? "黑棋" : "白棋"));
                }
            }
        });
        
        
   
        // 試下按鍵
        Try.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.gameOver = false; // 重新設置遊戲狀態為可繼續
                Try.setEnabled(false); // 試下一次後，再次鎖定按鍵
                endTry.setEnabled(true);
            }
        });

        endTry.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.gameOver = true; // 重新設置遊戲狀態為可繼續
                test.setEnabled(true);
                endTry.setEnabled(false); // 試下一次後，再次鎖定按鍵
                Try.setEnabled(true);
            }
        });
   
        // 新增按鍵到介面
        frame.setLayout(new BorderLayout());
        frame.add(game, BorderLayout.CENTER);
        buttonPanel.add(Newgame);
        buttonPanel.add(endGameButton);
        buttonPanel.add(skipTurnButton);
        buttonPanel.add(toggleMoveCountButton); // 新增顯示手數的按鈕
        buttonPanel.add(test);
        buttonPanel.add(Try);
        buttonPanel.add(endTry);
        buttonPanel.add(preten); // 加入 "<<" 按鈕
        buttonPanel.add(previousButton); // 加入 "<" 按鈕
        buttonPanel.add(nextButton); // 加入 ">" 按鈕
        buttonPanel.add(nextten); // 加入 ">>" 按鈕


        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
