import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class SoundManager {

    /**
     * 짧은 효과음 재생 (단발성)
     */
    public static void playEffect(String soundFileName) {
        // 효과음은 UI 스레드를 막지 않도록 새 스레드에서 실행
        new Thread(() -> {
            try {
                File soundFile = new File(soundFileName);
                if (!soundFile.exists()) {
                    System.err.println("사운드 파일을 찾을 수 없습니다: " + soundFileName);
                    return;
                }

                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);

                clip.start();

                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });

            } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
                System.err.println("효과음 재생 중 오류 발생: " + soundFileName);
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * 배경 음악(BGM)을 로드하고 반복 재생을 시작합니다.
     * @param soundFileName BGM 파일 이름
     * @return 재생 중인 Clip 객체, 로드 실패 시 null
     */
    public static Clip startBGM(String soundFileName) {
        try {
            File soundFile = new File(soundFileName);
            if (!soundFile.exists()) {
                System.err.println("BGM 파일을 찾을 수 없습니다: " + soundFileName);
                return null;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);

            // 🌟 반복 재생 설정 (무한 반복)
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();

            return clip;

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("BGM 재생 중 오류 발생: " + soundFileName);
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 재생 중인 BGM을 멈추고 닫습니다.
     */
    public static void stopBGM(Clip clip) {
        if (clip != null) {
            clip.stop();
            clip.close();
        }
    }
}