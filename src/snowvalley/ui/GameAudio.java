package snowvalley.ui;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** 首次开声才申请音频设备。声音在独立线程播放，不阻塞答题和移动。 */
final class GameAudio {
    private final Map<String, Clip> clips = new HashMap<>();
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(job -> {
        Thread thread = new Thread(job, "snow-audio");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean enabled;
    private volatile boolean unavailable;
    private volatile String score="night";
    private volatile long mix;
    private Clip current;

    boolean enabled() { return enabled; }

    String label() {
        return unavailable ? "重试声音" : enabled ? "关闭声音" : "开启声音";
    }

    void toggle() {
        enabled = !enabled;
        unavailable = false;
        apply();
    }

    void score(String name) {
        if (name.equals(score)) return;
        score=name;
        if (enabled) apply();
    }

    /** 换年代时两条乐轨交叠半秒。保留各自的播放位置，不打断钟声和水声。 */
    private void apply() {
        final long revision=++mix;
        worker.execute(() -> {
            if (revision!=mix) return;
            if (!enabled) {
                for (Clip clip:clips.values()) clip.stop();
                current=null;
                return;
            }
            Clip next=load(score);
            if (revision!=mix) return;
            if (next==null) {
                unavailable=true;
                enabled=false;
                for (Clip clip:clips.values()) clip.stop();
                current=null;
                return;
            }
            Clip from=current;
            for (String song:new String[]{"post-theme","post-evening","night"}) {
                Clip other=clips.get(song);
                if (other!=null&&other!=next&&other!=from) other.stop();
            }
            current=next;
            if (from==null||from==next||!canFade(from)||!canFade(next)) {
                if (from!=null&&from!=next) from.stop();
                gain(next,1);next.loop(Clip.LOOP_CONTINUOUSLY);
                return;
            }
            gain(next,0);next.loop(Clip.LOOP_CONTINUOUSLY);
            for (int i=1;i<=24;i++) {
                final int step=i;
                worker.schedule(()->{
                    if (revision!=mix) return;
                    double phase=Math.PI*.5*step/24;
                    gain(next,Math.sin(phase));gain(from,Math.cos(phase));
                    if (step==24) from.stop();
                },i*25L,TimeUnit.MILLISECONDS);
            }
        });
    }

    private boolean canFade(Clip clip) { return clip.isControlSupported(FloatControl.Type.MASTER_GAIN); }
    private void gain(Clip clip,double level) {
        if (!canFade(clip)) return;
        FloatControl control=(FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
        float gain=(float)(20*Math.log10(Math.max(.0001,level)));
        control.setValue(Math.max(control.getMinimum(),Math.min(control.getMaximum(),gain)));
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
        ++mix;
        enabled=false;
        worker.execute(() -> {
            clips.values().forEach(Clip::close);
            worker.shutdown();
        });
    }
}
