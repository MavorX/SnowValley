package snowvalley.ui;

import java.awt.event.KeyEvent;

import snowvalley.core.GameSession;
import snowvalley.core.PostRoute.Stop;

/** 只处理一局中的离散按键。持续走路由 MotionClock 读取按住的方向键。 */
final class JourneyKeys {
    private JourneyKeys() {
    }

    static String action(GameSession game, int code, boolean choice) {
        boolean enter = code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE;
        switch (game.phase()) {
            case EXPLORE: return field(code);
            case LETTER:
                Stop stop = game.route().stop();
                boolean decision = stop == Stop.RANGER || stop == Stop.REPLY;
                if (code == KeyEvent.VK_1 || (!decision && enter)) { return "accept"; }
                if (decision && code == KeyEvent.VK_2) { return "alt"; }
                break;
            case RELAY:
                if (code == KeyEvent.VK_R) { return "resetLamps"; }
                return numbered("switch", code);
            case LOCK:
                if (code == KeyEvent.VK_BACK_SPACE) { return "erase"; }
                if (code == KeyEvent.VK_B || code == KeyEvent.VK_H) { return "hint"; }
                return numbered("seal", code);
            case QUESTION:
                if (choice && code >= KeyEvent.VK_A && code <= KeyEvent.VK_D) {
                    return "opt" + (code - KeyEvent.VK_A);
                }
                if (code == KeyEvent.VK_ENTER) { return "submit"; }
                break;
            case FEEDBACK:
                if (enter) { return "next"; }
                if (code == KeyEvent.VK_R && game.needsPass() && !game.lastAnswer().correct()
                        && game.player().life() > 0) { return "retryGate"; }
                break;
            case END:
                if (code == KeyEvent.VK_ENTER) { return "again"; }
                break;
            default: break;
        }
        return "";
    }

    private static String field(int code) {
        switch (code) {
            case KeyEvent.VK_TAB: case KeyEvent.VK_V: return "places";
            case KeyEvent.VK_E: case KeyEvent.VK_SPACE: return "dig";
            case KeyEvent.VK_Q: return "sniff";
            case KeyEvent.VK_R: return "rest";
            case KeyEvent.VK_H: return "heal";
            case KeyEvent.VK_M: return "atlas";
            case KeyEvent.VK_B: return "bag";
            case KeyEvent.VK_T: return "score";
            case KeyEvent.VK_F: return "scout";
            default: return "";
        }
    }

    private static String numbered(String name, int key) {
        if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_3) { return name + (key - KeyEvent.VK_1); }
        if (key >= KeyEvent.VK_NUMPAD1 && key <= KeyEvent.VK_NUMPAD3) {
            return name + (key - KeyEvent.VK_NUMPAD1);
        }
        return "";
    }
}
