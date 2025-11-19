import javax.swing.*;
import java.awt.*;

public class ResultPanel extends JPanel {
    private final GridTapGame parentFrame;
    private final long finalTimeMillis;
    private final GridTapGame.Difficulty difficulty;
    private final JTextField nameField;
    private boolean isSaved = false;

    public ResultPanel(GridTapGame parentFrame, long finalTimeMillis, GridTapGame.Difficulty difficulty) {
        this.parentFrame = parentFrame;
        this.finalTimeMillis = finalTimeMillis;
        this.difficulty = difficulty;

        setLayout(new GridBagLayout());
        setBackground(GridTapGame.BACKGROUND_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 10, 15, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 타이틀
        JLabel title = new JLabel("MISSION COMPLETE!");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 40));
        title.setForeground(GridTapGame.FOREGROUND_COLOR);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        // 기록
        double finalSeconds = finalTimeMillis / 1000.0;
        JLabel timeLabel = new JLabel("당신의 기록");
        timeLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        timeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timeLabel.setForeground(Color.GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 10, 0, 10);
        add(timeLabel, gbc);

        JLabel timeDisplay = new JLabel(String.format("%.3f초", finalSeconds));
        timeDisplay.setFont(new Font("맑은 고딕", Font.BOLD, 50));
        timeDisplay.setForeground(GridTapGame.ACCENT_COLOR);
        timeDisplay.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 10, 30, 10);
        add(timeDisplay, gbc);

        // 입력
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        inputPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        JLabel nameLabel = new JLabel("이름: ");
        nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        nameField = new JTextField(10);
        nameField.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GridTapGame.ACCENT_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 30, 10);
        add(inputPanel, gbc);

        // 버튼
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        btnPanel.setBackground(GridTapGame.BACKGROUND_COLOR);

        GridTapGame.ModernButton saveButton = new GridTapGame.ModernButton(
                "기록 저장", GridTapGame.ACCENT_COLOR, Color.WHITE);
        GridTapGame.ModernButton homeButton = new GridTapGame.ModernButton(
                "처음으로", GridTapGame.NORMAL_BUTTON_BG_COLOR, GridTapGame.NORMAL_BUTTON_FG_COLOR);
        saveButton.setPreferredSize(new Dimension(0, 60));
        homeButton.setPreferredSize(new Dimension(0, 60));

        btnPanel.add(saveButton);
        btnPanel.add(homeButton);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(btnPanel, gbc);

        // 이벤트
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (!isSaved && !name.isEmpty()) {
                SoundManager.playEffect(GridTapGame.CORRECT_SOUND);
                parentFrame.saveRank(difficulty, name, finalTimeMillis);
                isSaved = true;
                saveButton.setEnabled(false);
                saveButton.setText("저장 완료");
                JOptionPane.showMessageDialog(this, "기록이 저장되었습니다!");
                parentFrame.switchPanel(new StartPanel(parentFrame));
            } else if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "이름을 입력해주세요.");
            }
        });
        homeButton.addActionListener(e -> {
            SoundManager.playEffect(GridTapGame.CORRECT_SOUND);
            parentFrame.switchPanel(new StartPanel(parentFrame));
        });
        nameField.addActionListener(e -> saveButton.doClick());
    }
}