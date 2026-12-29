package snowvalley.ui;

import java.awt.event.KeyEvent;
import java.util.Set;
import javax.swing.Timer;

/** 使用单调时钟测量实际间隔，界面阻塞时不补发一串过时的输入和重绘请求。 */
final class MotionClock {
    private final Timer timer;
    private long previous;

    MotionClock(Runnable update) {
        timer = new Timer(15, e -> update.run());
        timer.setCoalesce(true);
    }

    void start() { reset(); timer.start(); }
    boolean running() { return timer.isRunning(); }
    void stop() { timer.stop(); }
    void reset() { previous = System.nanoTime(); }

    double elapsed(boolean explore,boolean driving) {
        int delay = explore ? 15 : 33;
        if (timer.getDelay() != delay) { timer.setDelay(delay); }
        long current = System.nanoTime();
        double seconds = (current-previous)/1_000_000_000.0;
        previous = current;
        return Math.max(0, Math.min(driving?.16:.065, seconds));
    }

    static int horizontal(Set<Integer> keys) {
        return (down(keys,KeyEvent.VK_D,KeyEvent.VK_RIGHT,KeyEvent.VK_NUMPAD3,KeyEvent.VK_NUMPAD9) ? 1 : 0)
             - (down(keys,KeyEvent.VK_A,KeyEvent.VK_LEFT,KeyEvent.VK_NUMPAD1,KeyEvent.VK_NUMPAD7) ? 1 : 0);
    }

    static int vertical(Set<Integer> keys) {
        return (down(keys,KeyEvent.VK_S,KeyEvent.VK_DOWN,KeyEvent.VK_NUMPAD1,KeyEvent.VK_NUMPAD3) ? 1 : 0)
             - (down(keys,KeyEvent.VK_W,KeyEvent.VK_UP,KeyEvent.VK_NUMPAD7,KeyEvent.VK_NUMPAD9) ? 1 : 0);
    }

    private static boolean down(Set<Integer> keys,int letter,int arrow,int first,int second) {
        return keys.contains(letter) || keys.contains(arrow) || keys.contains(first) || keys.contains(second);
    }
}
