import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class RankingPanel extends JPanel {
    private final GridTapGame parentFrame;
    private JComboBox<GridTapGame.Difficulty> difficultySelector;
    private JTextArea rankingArea;

    public RankingPanel(GridTapGame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(20, 20));
        setBackground(GridTapGame.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // 상단
        JPanel topPanel = new JPanel(new BorderLayout(0, 15));
        topPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        JLabel title = new JLabel("명예의 전당", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 40));
        title.setForeground(GridTapGame.ACCENT_COLOR);
        topPanel.add(title, BorderLayout.NORTH);

        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        selectorPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        JLabel selectLabel = new JLabel("난이도: ");
        selectLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        selectLabel.setForeground(GridTapGame.FOREGROUND_COLOR);

        difficultySelector = new JComboBox<>(GridTapGame.Difficulty.values());
        difficultySelector.setRenderer(new StartPanel.DifficultyRenderer());
        difficultySelector.setSelectedItem(GridTapGame.Difficulty.NORMAL);
        difficultySelector.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        difficultySelector.setPreferredSize(new Dimension(150, 35));
        difficultySelector.setBackground(Color.WHITE);

        selectorPanel.add(selectLabel);
        selectorPanel.add(difficultySelector);
        topPanel.add(selectorPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 중앙 랭킹
        rankingArea = new JTextArea();
        rankingArea.setEditable(false);
        rankingArea.setFont(new Font("Monospaced", Font.BOLD, 16)); // 고정폭 폰트
        rankingArea.setBackground(new Color(245, 245, 245));
        rankingArea.setForeground(GridTapGame.FOREGROUND_COLOR);
        rankingArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(rankingArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        add(scrollPane, BorderLayout.CENTER);

        // 하단
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        GridTapGame.ModernButton backButton = new GridTapGame.ModernButton(
                "메인 화면으로", GridTapGame.NORMAL_BUTTON_BG_COLOR, GridTapGame.NORMAL_BUTTON_FG_COLOR);
        backButton.setPreferredSize(new Dimension(250, 55));
        bottomPanel.add(backButton);
        add(bottomPanel, BorderLayout.SOUTH);

        difficultySelector.addActionListener(e -> updateRankingDisplay((GridTapGame.Difficulty) difficultySelector.getSelectedItem()));
        backButton.addActionListener(e -> {
            SoundManager.playEffect(GridTapGame.CORRECT_SOUND);
            parentFrame.switchPanel(new StartPanel(parentFrame));
        });

        updateRankingDisplay(GridTapGame.Difficulty.NORMAL);
    }

    private void updateRankingDisplay(GridTapGame.Difficulty difficulty) {
        ArrayList<GridTapGame.RankEntry> ranks = parentFrame.getRanking(difficulty);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=== [%s] TOP 10 ===\n\n", difficulty.displayName));

        if (ranks.isEmpty()) {
            sb.append("   아직 등록된 기록이 없습니다.\n");
            sb.append("   가장 먼저 이름을 올려보세요!");
        } else {
            for (int i = 0; i < ranks.size(); i++) {
                GridTapGame.RankEntry entry = ranks.get(i);
                sb.append(String.format("%2d위  |  %-7.3f초  |  %s\n\n", (i + 1), entry.timeMillis / 1000.0, entry.name));
            }
        }
        rankingArea.setText(sb.toString());
        rankingArea.setCaretPosition(0);
    }
}