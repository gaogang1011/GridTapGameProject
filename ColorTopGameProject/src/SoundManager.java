import javax.sound.sampled.*;
import java.io.File;

public class SoundManager {

    public static void playEffect(String soundFileName) {
        new Thread(() -> {
            try {
                File soundFile = new File(soundFileName);
                if (!soundFile.exists()) return;

                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) clip.close();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static Clip startBGM(String soundFileName) {
        try {
            File soundFile = new File(soundFileName);
            if (!soundFile.exists()) return null;

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
            return clip;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void stopBGM(Clip clip) {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
        }
    }
}