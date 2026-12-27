package snowvalley.core;

import snowvalley.core.GameSession.Phase;
import snowvalley.core.PostRoute.Stop;

/** 仅供回归测试使用的操作脚本。生产代码不给玩家返回任何未发现的目标坐标。 */
public final class TravelChecks {
    private TravelChecks() {
    }

    public static int nextSite(GameSession game) {
        Stop stop = game.route().stop();
        if (game.obstruction(stop.id).isEmpty()) { return stop.id; }
        String need = stop == Stop.CLOCK ? "雪橇票残角" : stop == Stop.TIMBER ? "桥板" : "松脂";
        for (int id = game.area() * 12; id < game.area() * 12 + 12; id++) {
            if (game.canVisit(id) && game.trail().pickup(id).equals(need)) { return id; }
        }
        throw new AssertionError("缺少可达材料 " + need);
    }

    public static int lightSwitch(GameSession game) {
        SignalLamps lamps = game.lamps();
        int mask = 0;
        for (int i = 0; i < 3; i++) { if (lamps.lit(i)) { mask |= 1 << i; } }
        for (int presses = 1; presses <= 7; presses++) {
            int result = mask;
            if ((presses & 1) != 0) { result ^= 3; }
            if ((presses & 2) != 0) { result ^= 7; }
            if ((presses & 4) != 0) { result ^= 6; }
            if (result == 7) { return Integer.numberOfTrailingZeros(presses); }
        }
        throw new AssertionError("没有可接通的引灯组合 " + mask);
    }

    static void checkBlocked(GameSession g, int id) {
        int energy = g.player().energy(), coins = g.player().coins(), digs = g.map().explored();
        Stop stop = g.route().stop();
        g.digAt(id);
        if (energy != g.player().energy() || coins != g.player().coins() || digs != g.map().explored()
                || g.phase() != Phase.EXPLORE || g.route().stop() != stop) {
            throw new AssertionError("条件未满足却推进任务或扣除了物资 " + stop);
        }
    }
}
