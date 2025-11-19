import javax.swing.*;
import java.awt.*;

public class StartPanel extends JPanel {
    private final GridTapGame parentFrame;
    private JComboBox<GridTapGame.Difficulty> difficultySelector;

    public StartPanel(GridTapGame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new GridBagLayout());
        setBackground(GridTapGame.BACKGROUND_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 10, 15, 10);

        // 1. 제목
        JLabel title = new JLabel("Color Rush");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 40));
        title.setForeground(GridTapGame.FOREGROUND_COLOR);
        gbc.gridy = 0;
        add(title, gbc);

        // 2. 난이도 설정 (생략)
        difficultySelector = new JComboBox<>(GridTapGame.Difficulty.values());
        difficultySelector.setRenderer(new DifficultyRenderer());
        difficultySelector.setSelectedItem(GridTapGame.Difficulty.NORMAL);
        difficultySelector.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        difficultySelector.setBackground(GridTapGame.NORMAL_BUTTON_BG_COLOR);
        difficultySelector.setForeground(GridTapGame.NORMAL_BUTTON_FG_COLOR);

        JPanel difficultyPanel = new JPanel();
        difficultyPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        JLabel diffLabel = new JLabel("난이도 설정:");
        diffLabel.setForeground(GridTapGame.FOREGROUND_COLOR);

        difficultyPanel.add(diffLabel);
        difficultyPanel.add(difficultySelector);

        gbc.gridy = 1;
        add(difficultyPanel, gbc);

        // 3. 시작 버튼 (수정: Opaque/Border Painted 설정 추가)
        JButton startButton = new JButton("게임 시작");
        startButton.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        startButton.setPreferredSize(new Dimension(250, 60));
        startButton.setBackground(GridTapGame.ACCENT_COLOR);
        startButton.setForeground(GridTapGame.ACCENT_BUTTON_FG_COLOR);

        startButton.setOpaque(true); // 투명하지 않게 설정 (핵심)
        startButton.setBorderPainted(false); // L&F 테두리 제거 (핵심)

        gbc.gridy = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        add(startButton, gbc);

        // 4. 랭킹 보기 버튼 (일반 버튼: Opaque 설정만 추가)
        JButton rankingButton = new JButton("랭킹 보기");
        rankingButton.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        rankingButton.setPreferredSize(new Dimension(250, 40));
        rankingButton.setBackground(GridTapGame.NORMAL_BUTTON_BG_COLOR);
        rankingButton.setForeground(GridTapGame.NORMAL_BUTTON_FG_COLOR);
        rankingButton.setOpaque(true); // 투명하지 않게 설정

        gbc.gridy = 3;
        gbc.insets = new Insets(10, 10, 10, 10);
        add(rankingButton, gbc);

        // --- 이벤트 리스너 설정 ---

        startButton.addActionListener(e -> {
            GridTapGame.Difficulty selectedDifficulty = (GridTapGame.Difficulty) difficultySelector.getSelectedItem();
            parentFrame.startGame(selectedDifficulty);
        });

        rankingButton.addActionListener(e -> {
            parentFrame.switchPanel(new RankingPanel(parentFrame));
        });
    }

    // JComboBox 렌더러 (변경 없음)
    public static class DifficultyRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof GridTapGame.Difficulty) {
                GridTapGame.Difficulty difficulty = (GridTapGame.Difficulty) value;
                setText(difficulty.displayName);

                if (isSelected) {
                    setBackground(GridTapGame.ACCENT_COLOR);
                    setForeground(GridTapGame.ACCENT_BUTTON_FG_COLOR);
                } else {
                    setBackground(GridTapGame.BACKGROUND_COLOR);
                    setForeground(GridTapGame.FOREGROUND_COLOR);
                }
            }
            return this;
        }
    }
}