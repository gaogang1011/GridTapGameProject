import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import java.awt.event.ActionEvent;

public class GamePanel extends JPanel implements ActionListener {
    private final GridTapGame parentFrame;
    private final GridTapGame.Difficulty difficulty;

    private final int GRID_SIZE;
    private final int totalTargets;

    private JButton[][] gridButtons;
    private JButton currentTargetButton;

    private int targetsRemaining;

    private final JLabel statusLabel;
    private final JLabel timeLabel;

    public GamePanel(GridTapGame parentFrame, GridTapGame.Difficulty difficulty) {
        this.parentFrame = parentFrame;
        this.difficulty = difficulty;
        this.GRID_SIZE = difficulty.gridSize;
        this.totalTargets = difficulty.targetCount;
        this.targetsRemaining = totalTargets;

        setLayout(new BorderLayout());
        setBackground(GridTapGame.BACKGROUND_COLOR);

        // 1. 상태 표시 패널 (상단)
        JPanel infoPanel = new JPanel(new GridLayout(1, 2));
        infoPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        statusLabel = new JLabel(String.format("남은 횟수: %d / %d ", targetsRemaining, totalTargets), SwingConstants.CENTER);
        timeLabel = new JLabel("경과 시간: 0.000초", SwingConstants.CENTER);

        statusLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        timeLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        statusLabel.setForeground(GridTapGame.FOREGROUND_COLOR);
        timeLabel.setForeground(GridTapGame.FOREGROUND_COLOR);

        infoPanel.add(statusLabel);
        infoPanel.add(timeLabel);
        add(infoPanel, BorderLayout.NORTH);

        // 2. 격자 패널 (중앙)
        int buttonSize = (GRID_SIZE <= 9) ? 50 : 35;

        JPanel gridPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE, 5, 5));
        gridPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        gridButtons = new JButton[GRID_SIZE][GRID_SIZE];

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(buttonSize, buttonSize));

                // --- 타일 색상 강제 적용 및 테두리 완전히 제거 ---
                button.setBackground(GridTapGame.GAME_TILE_NORMAL_COLOR);
                button.setOpaque(true);
                button.setContentAreaFilled(true); // 내용 영역을 배경색으로 채우도록 강제 (핵심)

                // 잔상을 남길 수 있는 모든 테두리 제거
                button.setBorderPainted(false); // L&F 테두리 렌더링을 끔 (핵심)
                button.setBorder(null); // 버튼의 Border 객체를 null로 설정하여 잔상 제거 (가장 강력한 방법)
                button.setFocusPainted(false); // 포커스 테두리 제거
                // ------------------------------------------

                button.addActionListener(this);

                gridButtons[i][j] = button;
                gridPanel.add(button);
            }
        }
        add(gridPanel, BorderLayout.CENTER);
    }

    // 타겟 클릭 처리 로직
    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();

        if (clickedButton == currentTargetButton) {
            // --- 1. 정답 클릭 처리 ---
            SoundManager.playEffect(GridTapGame.CORRECT_SOUND); // 정답 사운드 재생

            clickedButton.setBackground(GridTapGame.GAME_TILE_NORMAL_COLOR);
            targetsRemaining--;
            statusLabel.setText(String.format("남은 횟수: %d / %d ", targetsRemaining, totalTargets));

            currentTargetButton = null;

            if (targetsRemaining <= 0) {
                // 게임 종료
                SoundManager.playEffect(GridTapGame.FINISH_SOUND); // 종료 사운드 재생
                parentFrame.endGame();
            } else {
                nextTarget();
            }
        } else if (currentTargetButton != null) {
            // --- 2. 오답 클릭 처리 (게임이 진행 중일 때) ---
            SoundManager.playEffect(GridTapGame.WRONG_SOUND); // 오답 사운드 재생

            // 시각적 피드백: 잘못 클릭한 타일을 잠깐 깜빡이게
            JButton wrongButton = clickedButton;

            // 임시로 잘못 클릭한 타일을 빨간색으로 표시 (오답 피드백 색상)
            wrongButton.setBackground(Color.RED);

            // 100ms 후 원래의 일반 타일 색상으로 원상 복귀
            Timer flashTimer = new Timer(100, flashE -> {
                // 원래의 일반 타일 색상으로 돌립니다.
                wrongButton.setBackground(GridTapGame.GAME_TILE_NORMAL_COLOR);
                ((Timer)flashE.getSource()).stop();
            });
            flashTimer.setRepeats(false);
            flashTimer.start();
        }
    }


    // 다음 타겟 위치를 랜덤으로 설정
    public void nextTarget() {
        Random rand = new Random();
        JButton nextTarget;

        do {
            int row = rand.nextInt(GRID_SIZE);
            int col = rand.nextInt(GRID_SIZE);
            nextTarget = gridButtons[row][col];

        } while (nextTarget == currentTargetButton || nextTarget.getBackground().equals(GridTapGame.TARGET_COLOR));

        currentTargetButton = nextTarget;
        // setBackground() 호출이 L&F에 의해 무시되지 않도록 위에서 설정했습니다.
        currentTargetButton.setBackground(GridTapGame.TARGET_COLOR);
    }

    // 🌟 시간 업데이트 메서드 (누락되었을 경우를 대비하여 다시 확인)
    public void updateTime(long elapsedTimeMillis) {
        double seconds = elapsedTimeMillis / 1000.0;
        timeLabel.setText(String.format("경과 시간: %.3f초", seconds));
    }
}