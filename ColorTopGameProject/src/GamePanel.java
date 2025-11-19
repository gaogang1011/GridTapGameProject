import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {
    private final GridTapGame parentFrame;
    private final GridTapGame.Difficulty difficulty;
    private final int GRID_SIZE;
    private final int totalTargets;

    private GridTapGame.TileButton[][] gridButtons;
    private GridTapGame.TileButton currentTargetButton;
    private int targetsRemaining;

    private final JLabel statusLabel;
    private final JLabel timeLabel;

    // 타겟 이동 타이머 (상급/최고수용)
    private Timer autoMoveTimer;

    public GamePanel(GridTapGame parentFrame, GridTapGame.Difficulty difficulty) {
        this.parentFrame = parentFrame;
        this.difficulty = difficulty;
        this.GRID_SIZE = difficulty.gridSize;
        this.totalTargets = difficulty.targetCount;
        this.targetsRemaining = totalTargets;

        setLayout(new GridBagLayout());
        setBackground(GridTapGame.BACKGROUND_COLOR);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int gameBoardSize = (int) (screenSize.height * 0.85);

        JPanel mainContainer = new JPanel(new BorderLayout(0, 20));
        mainContainer.setBackground(GridTapGame.BACKGROUND_COLOR);
        mainContainer.setPreferredSize(new Dimension(gameBoardSize, gameBoardSize + 80)); // 상단 공간 확보

        // --- 상단 정보 패널 (홈 버튼 추가) ---
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // 1. 홈 버튼 (왼쪽)
        GridTapGame.ModernButton homeButton = new GridTapGame.ModernButton("나가기", Color.LIGHT_GRAY, Color.BLACK);
        homeButton.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        homeButton.setPreferredSize(new Dimension(100, 40));
        homeButton.addActionListener(e -> {
            // 게임 중단: 타이머 끄고 메인으로
            if (autoMoveTimer != null) autoMoveTimer.stop();
            parentFrame.abortGame();
        });
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        leftPanel.add(homeButton);
        leftPanel.add(new JLabel("  ")); // 간격

        // 2. 정보 라벨 (오른쪽)
        statusLabel = new JLabel("남은 타겟: " + targetsRemaining + "  ", SwingConstants.RIGHT);
        timeLabel = new JLabel(" 0.00초", SwingConstants.RIGHT);

        statusLabel.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        timeLabel.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        statusLabel.setForeground(GridTapGame.FOREGROUND_COLOR);
        timeLabel.setForeground(GridTapGame.ACCENT_COLOR);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        rightPanel.add(statusLabel);
        rightPanel.add(timeLabel);

        infoPanel.add(leftPanel, BorderLayout.WEST);
        infoPanel.add(rightPanel, BorderLayout.EAST);

        mainContainer.add(infoPanel, BorderLayout.NORTH);

        // --- 중앙 격자 패널 ---
        JPanel gridPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE, 6, 6)); // 간격 살짝 줄임
        gridPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        gridButtons = new GridTapGame.TileButton[GRID_SIZE][GRID_SIZE];

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                GridTapGame.TileButton button = new GridTapGame.TileButton();
                button.setBackground(GridTapGame.GAME_TILE_NORMAL_COLOR);
                button.addActionListener(this);
                gridButtons[i][j] = button;
                gridPanel.add(button);
            }
        }
        mainContainer.add(gridPanel, BorderLayout.CENTER);
        add(mainContainer);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        GridTapGame.TileButton clickedButton = (GridTapGame.TileButton) e.getSource();

        if (clickedButton == currentTargetButton) {
            // [정답]
            if (autoMoveTimer != null) autoMoveTimer.stop(); // 이동 타이머 정지

            SoundManager.playEffect(GridTapGame.CORRECT_SOUND);
            clickedButton.setBackground(GridTapGame.GAME_TILE_NORMAL_COLOR);
            targetsRemaining--;
            statusLabel.setText("남은 타겟: " + targetsRemaining + "  ");
            currentTargetButton = null;

            if (targetsRemaining <= 0) {
                SoundManager.playEffect(GridTapGame.FINISH_SOUND);
                parentFrame.endGame();
            } else {
                nextTarget();
            }
        } else if (currentTargetButton != null) {
            // [오답]
            SoundManager.playEffect(GridTapGame.WRONG_SOUND);

            // 💡 난이도별 페널티 시간 적용 (최고수=1500ms, 그외=500ms)
            parentFrame.addPenaltyTime(difficulty.penaltyTime);

            JButton wrongButton = clickedButton;
            wrongButton.setBackground(Color.RED);
            Timer flashTimer = new Timer(100, evt -> {
                wrongButton.setBackground(GridTapGame.GAME_TILE_NORMAL_COLOR);
                ((Timer)evt.getSource()).stop();
            });
            flashTimer.setRepeats(false);
            flashTimer.start();
        }
    }

    public void nextTarget() {
        // 기존 타이머가 있다면 정지
        if (autoMoveTimer != null && autoMoveTimer.isRunning()) {
            autoMoveTimer.stop();
        }

        // 이전 타겟 색상 초기화 (자동 이동 시 필요)
        if (currentTargetButton != null) {
            currentTargetButton.setBackground(GridTapGame.GAME_TILE_NORMAL_COLOR);
        }

        Random rand = new Random();
        GridTapGame.TileButton nextTarget;
        do {
            int row = rand.nextInt(GRID_SIZE);
            int col = rand.nextInt(GRID_SIZE);
            nextTarget = gridButtons[row][col];
        } while (nextTarget == currentTargetButton || nextTarget.getBackground().equals(GridTapGame.TARGET_COLOR));

        currentTargetButton = nextTarget;
        currentTargetButton.setBackground(GridTapGame.TARGET_COLOR);

        // 💡 상급/최고수 난이도: 타겟이 일정 시간 후 자동으로 이동
        if (difficulty.targetDuration > 0) {
            autoMoveTimer = new Timer(difficulty.targetDuration, e -> {
                // 시간이 다 되면 자동으로 다음 타겟으로 이동 (점수 변화 없음)
                nextTarget();
            });
            autoMoveTimer.setRepeats(false);
            autoMoveTimer.start();
        }
    }

    public void updateTime(long elapsedTimeMillis) {
        double seconds = elapsedTimeMillis / 1000.0;
        timeLabel.setText(String.format(" %.2f초", seconds));
    }
}