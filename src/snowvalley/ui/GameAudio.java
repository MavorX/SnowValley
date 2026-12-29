package snowvalley.ui;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** 首次开声才申请音频设备。声音在独立线程播放，不阻塞答题和移动。 */
final class GameAudio {
    private final Map<String, Clip> clips = new HashMap<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(job -> {
        Thread thread = new Thread(job, "snow-audio");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean enabled;
    private volatile boolean unavailable;

    boolean enabled() { return enabled; }

    String label() {
        return unavailable ? "重试声音" : enabled ? "关闭声音" : "开启声音";
    }

    void toggle() {
        enabled = !enabled;
        unavailable = false;
        worker.execute(() -> {
            if (enabled) {
                Clip music = load("night");
                if (music != null) {
                    music.loop(Clip.LOOP_CONTINUOUSLY);
                } else {
                    unavailable = true;
                    enabled = false;
                }
            } else {
                for (Clip clip : clips.values()) {
                    clip.stop();
                }
            }
        });
    }

    void play(String name) {
        if (!enabled) {
            return;
        }
        worker.execute(() -> {
            Clip clip = load(name);
            if (clip != null && enabled) {
                clip.stop();
                clip.setFramePosition(0);
                clip.start();
            }
        });
    }

    void stop(String name) {
        if(!enabled)return;
        worker.execute(() -> {
            Clip clip=clips.get(name);
            if(clip!=null)clip.stop();
        });
    }

    private Clip load(String name) {
        if (clips.containsKey(name)) {
            return clips.get(name);
        }
        Clip clip = null;
        try (InputStream input = GameAudio.class.getResourceAsStream("/audio/" + name + ".wav")) {
            if (input == null) {
                return null;
            }
            try (AudioInputStream source = AudioSystem.getAudioInputStream(new BufferedInputStream(input))) {
                clip = AudioSystem.getClip();
                clip.open(source);
                clips.put(name, clip);
                return clip;
            }
        } catch (IOException | LineUnavailableException | UnsupportedAudioFileException | RuntimeException ex) {
            if (clip != null) {
                clip.close();
            }
            return null;
        }
    }

    void close() {
        worker.execute(() -> clips.values().forEach(Clip::close));
        worker.shutdown();
    }
}
