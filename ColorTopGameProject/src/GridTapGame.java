import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.sound.sampled.Clip;

public class GridTapGame extends JFrame {

    // 💡 디자인 상수 (더 깔끔하고 심플한 모던 테마로 변경)
    public static final Color BACKGROUND_COLOR = new Color(248, 248, 248); // 아주 밝은 회색
    public static final Color FOREGROUND_COLOR = new Color(30, 30, 30); // 짙은 글자색
    public static final Color ACCENT_COLOR = new Color(0, 110, 180); // 세련된 딥 블루
    public static final Color NORMAL_BUTTON_BG_COLOR = new Color(220, 220, 220); // 일반 버튼 배경
    public static final Color NORMAL_BUTTON_FG_COLOR = new Color(30, 30, 30);
    public static final Color ACCENT_BUTTON_FG_COLOR = Color.WHITE; // 강조 버튼 글자색

    // 게임 타일 색상
    public static final Color GAME_TILE_NORMAL_COLOR = Color.WHITE; // 타일 기본색은 흰색으로
    public static final Color GAME_TILE_BORDER_COLOR = new Color(190, 190, 190);
    public static final Color TARGET_COLOR = new Color(255, 60, 60); // 강렬한 레드 (타겟 명확성 확보)


    // 💡 사운드 파일 상수 (변경 없음)
    public static final String CORRECT_SOUND = "correct.wav";
    public static final String WRONG_SOUND = "wrong.wav";
    public static final String FINISH_SOUND = "finish.wav";
    public static final String GAME_BGM = "game_bgm.wav";

    // BGM 클립을 저장할 필드 추가
    private Clip bgmClip;

    // 랭킹 데이터를 저장할 파일 이름
    private static final String RANKING_FILE = "tap_game_ranking.ser";

    // 난이도 설정 (변경 없음)
    public enum Difficulty {
        EASY(5, 10, "하 (5x5, 10회)"),
        NORMAL(9, 15, "중 (9x9, 15회)"),
        HARD(12, 20, "상 (12x12, 20회)");

        public final int gridSize;
        public final int targetCount;
        public final String displayName;

        Difficulty(int gridSize, int targetCount, String displayName) {
            this.gridSize = gridSize;
            this.targetCount = targetCount;
            this.displayName = displayName;
        }
    }

    // 랭킹 항목 클래스 (변경 없음)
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
        setTitle("반응 속도 게임"); // 💡 제목 변경
        setSize(550, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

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

        setVisible(true);
    }

    // 화면 전환 메서드 (변경 없음)
    public void switchPanel(JPanel newPanel) {
        getContentPane().removeAll();
        currentPanel = newPanel;
        getContentPane().add(currentPanel);
        revalidate();
        repaint();
    }

    // 게임 시작 (타이머 간격 변경: 10ms로 더 부드럽게)
    public void startGame(Difficulty difficulty) {
        this.currentDifficulty = difficulty;

        GamePanel panelToStart = new GamePanel(this, difficulty);

        switchPanel(panelToStart);

        startTime = System.currentTimeMillis();

        // 💡 타이머 간격 100ms -> 10ms로 수정하여 더 부드러운 시간 업데이트 (게임의 깔끔함 향상)
        gameTimer = new Timer(10, e -> {
            long elapsedTime = System.currentTimeMillis() - startTime;
            panelToStart.updateTime(elapsedTime);
        });
        gameTimer.start();
        bgmClip = SoundManager.startBGM(GridTapGame.GAME_BGM);

        panelToStart.nextTarget();
    }

    // 게임 종료 (변경 없음)
    public void endGame() {
        if (gameTimer != null) {
            gameTimer.stop();
        }

        SoundManager.stopBGM(bgmClip);

        long finalTime = System.currentTimeMillis() - startTime;

        switchPanel(new ResultPanel(this, finalTime, currentDifficulty));
    }

    // 랭킹 저장 및 정렬 (변경 없음)
    public void saveRank(Difficulty difficulty, String name, long timeMillis) {
        ArrayList<RankEntry> ranks = rankingMap.get(difficulty);
        ranks.add(new RankEntry(name, timeMillis));

        Collections.sort(ranks, Comparator.comparingLong(r -> r.timeMillis));

        while (ranks.size() > 10) {
            ranks.remove(ranks.size() - 1);
        }
    }

    // 랭킹 리스트 가져오기 (변경 없음)
    public ArrayList<RankEntry> getRanking(Difficulty difficulty) {
        return rankingMap.get(difficulty);
    }

    // 파일 입출력 로직 (변경 없음)
    @SuppressWarnings("unchecked")
    private void loadRanking() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RANKING_FILE))) {
            rankingMap = (HashMap<Difficulty, ArrayList<RankEntry>>) ois.readObject();
        } catch (FileNotFoundException e) {
            initializeRankingMap();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("랭킹 로드 중 오류 발생: " + e.getMessage());
            initializeRankingMap();
        }
    }

    private void saveRanking() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RANKING_FILE))) {
            oos.writeObject(rankingMap);
        } catch (IOException e) {
            System.err.println("랭킹 저장 중 오류 발생: " + e.getMessage());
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
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 폰트 가독성 설정 (폰트 크기 조정)
        Font defaultFont = new Font("맑은 고딕", Font.PLAIN, 14); // 12 -> 14로 키움
        UIManager.put("Label.font", defaultFont);
        UIManager.put("Button.font", defaultFont);
        UIManager.put("TextField.font", defaultFont);
        UIManager.put("TextArea.font", new Font("맑은 고딕", Font.PLAIN, 16)); // 14 -> 16으로 키움
        UIManager.put("ComboBox.font", defaultFont);
        UIManager.put("TitledBorder.font", defaultFont);

        SwingUtilities.invokeLater(GridTapGame::new);
    }
}