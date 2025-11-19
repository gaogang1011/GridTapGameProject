import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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

        double finalSeconds = finalTimeMillis / 1000.0;

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. 결과 타이틀
        JLabel title = new JLabel("* 게임 완료! *", SwingConstants.CENTER); // 이모티콘 대체
        title.setFont(new Font("맑은 고딕", Font.BOLD, 40));
        title.setForeground(GridTapGame.FOREGROUND_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        // 2. 난이도 및 기록 표시 (생략)
        JLabel diffLabel = new JLabel("난이도: " + difficulty.displayName, SwingConstants.CENTER);
        diffLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        diffLabel.setForeground(GridTapGame.FOREGROUND_COLOR);
        gbc.gridy = 1;
        add(diffLabel, gbc);

        JLabel timeDisplay = new JLabel(String.format("기록: %.3f초", finalSeconds), SwingConstants.CENTER);
        timeDisplay.setFont(new Font("맑은 고딕", Font.BOLD, 30));
        timeDisplay.setForeground(GridTapGame.ACCENT_COLOR);
        gbc.gridy = 2;
        add(timeDisplay, gbc);

        // 3. 이름 입력 칸 (생략)
        JLabel nameLabel = new JLabel("이름 입력:", SwingConstants.CENTER);
        nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        nameLabel.setForeground(GridTapGame.FOREGROUND_COLOR);
        nameField = new JTextField(5);
        nameField.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        nameField.setBackground(Color.WHITE);
        nameField.setForeground(GridTapGame.FOREGROUND_COLOR);
        nameField.setBorder(BorderFactory.createLineBorder(GridTapGame.NORMAL_BUTTON_BG_COLOR));

        gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0.3;
        add(nameLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        add(nameField, gbc);

        // 4. 버튼 패널
        JButton saveButton = new JButton("기록 저장");
        saveButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        saveButton.setBackground(GridTapGame.ACCENT_COLOR);
        saveButton.setForeground(GridTapGame.ACCENT_BUTTON_FG_COLOR); // 강조 버튼 글자색
        saveButton.setOpaque(true); // 투명하지 않게 설정 (핵심)
        saveButton.setBorderPainted(false); // L&F 테두리 제거 (핵심)

        JButton homeButton = new JButton("시작 화면으로");
        homeButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        homeButton.setBackground(GridTapGame.NORMAL_BUTTON_BG_COLOR);
        homeButton.setForeground(GridTapGame.NORMAL_BUTTON_FG_COLOR);
        homeButton.setOpaque(true); // 투명하지 않게 설정

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(20, 10, 10, 10);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(GridTapGame.BACKGROUND_COLOR);
        buttonPanel.add(saveButton);
        buttonPanel.add(homeButton);
        add(buttonPanel, gbc);

        // --- 이벤트 리스너 (생략) ---

        saveButton.addActionListener(e -> {
            if (!isSaved) {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "이름을 입력해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                parentFrame.saveRank(difficulty, name, finalTimeMillis);
                isSaved = true;
                saveButton.setEnabled(false);

                JOptionPane.showMessageDialog(this, name + "님의 기록이 저장되었습니다!", "저장 완료", JOptionPane.INFORMATION_MESSAGE);

                parentFrame.switchPanel(new StartPanel(parentFrame));
            }
        });

        homeButton.addActionListener(e -> {
            parentFrame.switchPanel(new StartPanel(parentFrame));
        });

        nameField.addActionListener(e -> saveButton.doClick());
    }
}