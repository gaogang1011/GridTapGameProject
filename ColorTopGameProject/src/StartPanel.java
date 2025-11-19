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
        gbc.insets = new Insets(20, 10, 20, 10);

        // 1. HTML 타이틀
        JLabel title = new JLabel("<html><span style='color:#006EB4'>Color</span> <span style='color:#FF3C3C'>Rush</span></html>");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 60));
        gbc.gridy = 0;
        add(title, gbc);

        JLabel subtitle = new JLabel("당신의 반응속도를 테스트하세요!");
        subtitle.setFont(new Font("맑은 고딕", Font.PLAIN, 16));
        subtitle.setForeground(Color.GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 40, 10);
        add(subtitle, gbc);

        // 2. 난이도 선택
        JPanel difficultyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        difficultyPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        difficultySelector = new JComboBox<>(GridTapGame.Difficulty.values());
        difficultySelector.setRenderer(new DifficultyRenderer());
        difficultySelector.setSelectedItem(GridTapGame.Difficulty.NORMAL);
        difficultySelector.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        difficultySelector.setPreferredSize(new Dimension(200, 40));
        difficultySelector.setBackground(Color.WHITE);

        JLabel diffLabel = new JLabel("난이도 선택");
        diffLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        diffLabel.setForeground(GridTapGame.FOREGROUND_COLOR);

        difficultyPanel.add(diffLabel);
        difficultyPanel.add(difficultySelector);
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        add(difficultyPanel, gbc);

        // 3. 시작 버튼 (ModernButton)
        GridTapGame.ModernButton startButton = new GridTapGame.ModernButton(
                "GAME START", GridTapGame.ACCENT_COLOR, Color.WHITE);
        startButton.setPreferredSize(new Dimension(280, 65));
        gbc.gridy = 3;
        gbc.insets = new Insets(30, 10, 15, 10);
        add(startButton, gbc);

        // 4. 랭킹 버튼
        GridTapGame.ModernButton rankingButton = new GridTapGame.ModernButton(
                "RANKING", GridTapGame.NORMAL_BUTTON_BG_COLOR, GridTapGame.NORMAL_BUTTON_FG_COLOR);
        rankingButton.setPreferredSize(new Dimension(280, 50));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 10, 10, 10);
        add(rankingButton, gbc);

        // 이벤트 리스너
        startButton.addActionListener(e -> {
            SoundManager.playEffect(GridTapGame.CORRECT_SOUND);
            parentFrame.startGame((GridTapGame.Difficulty) difficultySelector.getSelectedItem());
        });
        rankingButton.addActionListener(e -> {
            SoundManager.playEffect(GridTapGame.CORRECT_SOUND);
            parentFrame.switchPanel(new RankingPanel(parentFrame));
        });
    }

    public static class DifficultyRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            setHorizontalAlignment(CENTER);
            if (value instanceof GridTapGame.Difficulty) {
                setText(((GridTapGame.Difficulty) value).displayName);
                if (isSelected) {
                    setBackground(GridTapGame.ACCENT_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(GridTapGame.FOREGROUND_COLOR);
                }
            }
            return this;
        }
    }
}