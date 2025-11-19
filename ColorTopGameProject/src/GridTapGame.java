import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.sound.sampled.Clip;

public class GridTapGame extends JFrame {

    // 디자인 상수
    public static final Color BACKGROUND_COLOR = new Color(248, 248, 248);
    public static final Color FOREGROUND_COLOR = new Color(30, 30, 30);
    public static final Color ACCENT_COLOR = new Color(0, 110, 180);
    public static final Color NORMAL_BUTTON_BG_COLOR = new Color(220, 220, 220);
    public static final Color NORMAL_BUTTON_FG_COLOR = new Color(30, 30, 30);
    public static final Color ACCENT_BUTTON_FG_COLOR = Color.WHITE;
    public static final Color GAME_TILE_NORMAL_COLOR = Color.WHITE;
    public static final Color GAME_TILE_BORDER_COLOR = new Color(190, 190, 190);
    public static final Color TARGET_COLOR = new Color(255, 60, 60);

    // 사운드 상수
    public static final String CORRECT_SOUND = "correct.wav";
    public static final String WRONG_SOUND = "wrong.wav";
    public static final String FINISH_SOUND = "finish.wav";
    public static final String GAME_BGM = "game_bgm.wav";

    private Clip bgmClip;
    private static final String RANKING_FILE = "tap_game_ranking.ser";

    // 💡 난이도 설정 (5단계 + 특수 규칙 추가)
    public enum Difficulty {
        // gridSize, targetCount, name, targetDuration(ms, -1은 안사라짐), penaltyTime(ms)

        VERY_EASY(4, 10, "입문 (4x4)", -1, 500),

        EASY(6, 15, "초급 (6x6)", -1, 500),

        NORMAL(8, 20, "중급 (8x8)", -1, 500),

        // 상급: 1초 뒤 사라짐 / 20회
        HARD(10, 20, "상급 (사라짐!)", 1000, 500),

        // 최고수: 0.8초 뒤 사라짐 / 20회 / 페널티 1.5초
        EXPERT(10, 20, "최고수 (지옥)", 800, 1500);

        public final int gridSize;
        public final int targetCount;
        public final String displayName;
        public final int targetDuration; // 타겟 유지 시간 (-1: 무제한)
        public final int penaltyTime;    // 오답 페널티 시간

        Difficulty(int gridSize, int targetCount, String displayName, int targetDuration, int penaltyTime) {
            this.gridSize = gridSize;
            this.targetCount = targetCount;
            this.displayName = displayName;
            this.targetDuration = targetDuration;
            this.penaltyTime = penaltyTime;
        }
    }

    public static class RankEntry implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String name;
        public final long timeMillis;

        public RankEntry(String name, long timeMillis) {
            this.name = name;
            this.timeMillis = timeMillis;
        }
    }

    private HashMap<Difficulty, ArrayList<RankEntry>> rankingMap;
    private JPanel currentPanel;
    private long startTime;
    private Timer gameTimer;
    private Difficulty currentDifficulty = Difficulty.NORMAL;

    public GridTapGame() {
        setTitle("Color Rush");
        setSize(550, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());

        loadRanking();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveRanking();
                SoundManager.stopBGM(bgmClip);
            }
        });

        currentPanel = new StartPanel(this);
        add(currentPanel);

        // 전체 화면 설정 (전시회용)
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setVisible(true);
    }

    private Image createAppIcon() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ACCENT_COLOR);
        g2.fillOval(0, 0, 64, 64);
        g2.setColor(TARGET_COLOR);
        g2.fillOval(16, 16, 32, 32);
        g2.dispose();
        return image;
    }

    public void switchPanel(JPanel newPanel) {
        getContentPane().removeAll();
        currentPanel = newPanel;
        getContentPane().add(currentPanel);
        revalidate();
        repaint();
    }

    public void startGame(Difficulty difficulty) {
        this.currentDifficulty = difficulty;
        GamePanel panelToStart = new GamePanel(this, difficulty);
        switchPanel(panelToStart);

        startTime = System.currentTimeMillis();
        gameTimer = new Timer(10, e -> {
            long elapsedTime = System.currentTimeMillis() - startTime;
            panelToStart.updateTime(elapsedTime);
        });
        gameTimer.start();
        bgmClip = SoundManager.startBGM(GridTapGame.GAME_BGM);

        panelToStart.nextTarget();
    }

    // 🌟 게임 중단 (홈으로 나가기)
    public void abortGame() {
        if (gameTimer != null) gameTimer.stop();
        SoundManager.stopBGM(bgmClip);
        switchPanel(new StartPanel(this));
    }

    public void addPenaltyTime(long penaltyMillis) {
        this.startTime -= penaltyMillis;
    }

    public void endGame() {
        if (gameTimer != null) gameTimer.stop();
        SoundManager.stopBGM(bgmClip);
        long finalTime = System.currentTimeMillis() - startTime;
        switchPanel(new ResultPanel(this, finalTime, currentDifficulty));
    }

    public void saveRank(Difficulty difficulty, String name, long timeMillis) {
        ArrayList<RankEntry> ranks = rankingMap.get(difficulty);
        ranks.add(new RankEntry(name, timeMillis));
        Collections.sort(ranks, Comparator.comparingLong(r -> r.timeMillis));
        while (ranks.size() > 10) ranks.remove(ranks.size() - 1);
    }

    public ArrayList<RankEntry> getRanking(Difficulty difficulty) {
        return rankingMap.get(difficulty);
    }

    @SuppressWarnings("unchecked")
    private void loadRanking() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RANKING_FILE))) {
            rankingMap = (HashMap<Difficulty, ArrayList<RankEntry>>) ois.readObject();
            // 💡 파일에 없는 새로운 난이도 추가 시 자동 생성 (오류 방지)
            for (Difficulty d : Difficulty.values()) {
                if (!rankingMap.containsKey(d)) rankingMap.put(d, new ArrayList<>());
            }
        } catch (Exception e) {
            initializeRankingMap();
        }
    }

    private void saveRanking() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RANKING_FILE))) {
            oos.writeObject(rankingMap);
        } catch (IOException e) {
            System.err.println("랭킹 저장 오류: " + e.getMessage());
        }
    }

    private void initializeRankingMap() {
        rankingMap = new HashMap<>();
        for (Difficulty d : Difficulty.values()) {
            rankingMap.put(d, new ArrayList<>());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }

        Font defaultFont = new Font("맑은 고딕", Font.PLAIN, 14);
        UIManager.put("Label.font", defaultFont);
        UIManager.put("Button.font", defaultFont);
        UIManager.put("TextField.font", defaultFont);
        UIManager.put("TextArea.font", new Font("맑은 고딕", Font.PLAIN, 16));
        UIManager.put("ComboBox.font", defaultFont);

        SwingUtilities.invokeLater(GridTapGame::new);
    }

    // --- 커스텀 컴포넌트 ---
    public static class ModernButton extends JButton {
        private Color normalColor, hoverColor, pressedColor;
        public ModernButton(String text, Color bgColor, Color fgColor) {
            super(text);
            this.normalColor = bgColor;
            this.hoverColor = bgColor.brighter();
            this.pressedColor = bgColor.darker();
            setFont(new Font("맑은 고딕", Font.BOLD, 20));
            setForeground(fgColor);
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setOpaque(false);
            addChangeListener(e -> repaint());
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isPressed()) g2.setColor(pressedColor);
            else if (getModel().isRollover()) g2.setColor(hoverColor);
            else g2.setColor(normalColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            super.paintComponent(g);
            g2.dispose();
        }
    }

    public static class TileButton extends JButton {
        private static final int ARC_SIZE = 20;
        private static final Color HOVER_COLOR = new Color(240, 240, 240);
        public TileButton() {
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover() && getBackground().equals(GAME_TILE_NORMAL_COLOR)) g2.setColor(HOVER_COLOR);
            else g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC_SIZE, ARC_SIZE);
            g2.dispose();
        }
    }
}