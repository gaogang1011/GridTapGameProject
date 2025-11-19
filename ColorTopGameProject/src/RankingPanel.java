import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class RankingPanel extends JPanel {

    private final GridTapGame parentFrame;
    private JComboBox<GridTapGame.Difficulty> difficultySelector;
    private JTextArea rankingArea;

    public RankingPanel(GridTapGame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(10, 10));
        setBackground(GridTapGame.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. 상단: 제목 및 난이도 선택 (생략)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        JLabel title = new JLabel("* 난이도별 최고 기록 *", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 36));
        title.setForeground(GridTapGame.FOREGROUND_COLOR);
        topPanel.add(title, BorderLayout.NORTH);

        difficultySelector = new JComboBox<>(GridTapGame.Difficulty.values());
        difficultySelector.setRenderer(new StartPanel.DifficultyRenderer());
        difficultySelector.setSelectedItem(GridTapGame.Difficulty.NORMAL);
        difficultySelector.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        difficultySelector.setBackground(GridTapGame.NORMAL_BUTTON_BG_COLOR);
        difficultySelector.setForeground(GridTapGame.NORMAL_BUTTON_FG_COLOR);

        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        selectorPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        JLabel selectLabel = new JLabel("난이도 선택:");
        selectLabel.setForeground(GridTapGame.FOREGROUND_COLOR);
        selectorPanel.add(selectLabel);
        selectorPanel.add(difficultySelector);

        topPanel.add(selectorPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 2. 중앙: 랭킹 디스플레이 영역 (생략)
        rankingArea = new JTextArea(15, 40);
        rankingArea.setEditable(false);
        rankingArea.setFont(new Font("맑은 고딕", Font.PLAIN, 16));
        rankingArea.setBackground(new Color(245, 245, 245));
        rankingArea.setForeground(GridTapGame.FOREGROUND_COLOR);
        rankingArea.setBorder(BorderFactory.createLineBorder(GridTapGame.NORMAL_BUTTON_BG_COLOR));

        JScrollPane scrollPane = new JScrollPane(rankingArea);
        add(scrollPane, BorderLayout.CENTER);

        // 3. 하단: 돌아가기 버튼 (수정: Opaque 설정 추가)
        JButton backButton = new JButton("시작 화면으로 돌아가기");
        backButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        backButton.setPreferredSize(new Dimension(300, 50));
        backButton.setBackground(GridTapGame.NORMAL_BUTTON_BG_COLOR);
        backButton.setForeground(GridTapGame.NORMAL_BUTTON_FG_COLOR);
        backButton.setOpaque(true); // 투명하지 않게 설정

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        bottomPanel.add(backButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- 이벤트 리스너 설정 (생략) ---

        difficultySelector.addActionListener(e -> updateRankingDisplay((GridTapGame.Difficulty) difficultySelector.getSelectedItem()));

        backButton.addActionListener(e -> parentFrame.switchPanel(new StartPanel(parentFrame)));

        updateRankingDisplay(GridTapGame.Difficulty.NORMAL);
    }

    // 랭킹 디스플레이 업데이트 메서드 (생략)
    private void updateRankingDisplay(GridTapGame.Difficulty difficulty) {
        ArrayList<GridTapGame.RankEntry> ranks = parentFrame.getRanking(difficulty);
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("======================================\n"));
        sb.append(String.format("          난이도: %s 랭킹 (Top %d)      \n", difficulty.displayName, 10));
        sb.append(String.format("======================================\n"));
        sb.append(String.format(" %-4s | %-8s | %s\n", "순위", "기록", "이름"));
        sb.append("--------------------------------------\n");

        if (ranks.isEmpty()) {
            sb.append("\n          아직 기록이 없습니다.\n");
        } else {
            for (int i = 0; i < ranks.size(); i++) {
                GridTapGame.RankEntry entry = ranks.get(i);
                double time = entry.timeMillis / 1000.0;
                sb.append(String.format(" %-4d | %7.3f초 | %s\n", i + 1, time, entry.name));
            }
        }
        rankingArea.setText(sb.toString());
        rankingArea.setCaretPosition(0);
    }
}