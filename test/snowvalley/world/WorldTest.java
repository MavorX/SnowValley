package snowvalley.world;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import snowvalley.core.GameSession;
import snowvalley.core.GameSession.Mode;
import snowvalley.core.GameSession.Phase;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;
import snowvalley.core.Question;
import snowvalley.core.TravelChecks;

/** 开放区域的所有地点两两连通，剧情封闭区不能用键盘或寻路绕开。 */
public final class WorldTest {
    private static int pairs;
    private static int barriers;
    private static int goals;
    private static int leads;

    public static void main(String[] args) {
        for (Region zone : Region.ALL) {
            List<Point> places = new ArrayList<>(Arrays.asList(zone.sites));
            places.add(zone.start);
            for (Point a : places) {
                require(zone.allowed(a.x, a.y), "地点不在地面：" + zone.name + a);
                for (Point b : places) {
                    if (a.equals(b)) { continue; }
                    verifyPath(zone, a, b);
                    pairs++;
                }
            }
        }
        movement();
        bridgeKeys();
        play(false);
        play(true);
        require(leads == goals, "每个主线地点都能由狐狸引路");
        System.out.printf("WORLD PASS  %d directed routes, %d physical block checks, %d main actions%n",
                pairs, barriers, goals);
        System.out.printf("GUIDE PASS  %d arrivals and keyboard interruptions%n", leads);
    }

    /** 同一输入在不同刷新率下都不能出现追上一点、停一帧的循环。 */
    private static void movement() {
        for (int hz : new int[] {30, 40, 60, 120}) {
            for (boolean leading : new boolean[] {false, true}) {
                for (boolean fast : new boolean[] {false, true}) {
                    Explorer pair = new Explorer(2, leading ? 260 : 1200, 610);
                    if (leading) { require(pair.followFox(new Point(1170,610)), "无法开始引导"); }
                    int pauses=0, n=0;
                    double limit=fast ? 2.7 : 4.0;
                    for (int t=0; t<hz*limit; t++) {
                        double before=pair.foxX();
                        pair.update(1.0/hz, leading ? 0 : -1, 0, fast);
                        if (t < hz || (leading && pair.foxX() > 1120)) { continue; }
                        if (Math.abs(pair.foxX()-before) < .01) { pauses++; }
                        n++;
                    }
                    require(n>hz && pauses==0, hz+"Hz 狐狸在直道中途停顿 "+pauses+"/"+n+" 帧");
                }
            }
        }
        boolean[] facing = new boolean[8];
        for (int dx=-1; dx<=1; dx++) {
            for (int dy=-1; dy<=1; dy++) {
                if (dx==0 && dy==0) { continue; }
                Explorer hero=new Explorer(2,720,610);
                for (int i=0;i<30;i++) { hero.update(1.0/60,dx,dy,false); }
                require(Math.abs(Point.distance(720,610,hero.x(),hero.y())-87)<.001, "斜走不应加速");
                facing[hero.frame()/4]=true;
            }
        }
        for (boolean used : facing) { require(used, "八个方向应有独立的行走姿态"); }
        System.out.println("MOTION PASS  16 follow/guide runs at 30/40/60/120 Hz, 8 directions");
    }

    private static void bridgeKeys() {
        int[][] routes={{635,407,1,960},{933,391,-1,599},{503,827,1,820},{800,865,-1,510}};
        int count=0;
        for (int hz : new int[]{30,60,120}) {
            for (boolean fast : new boolean[]{false,true}) {
                for (int[] r : routes) {
                    Explorer pair=new Explorer(1,r[0],r[1]);
                    int direction=r[2];
                    for (int i=0;i<hz*4 && (pair.x()-r[3])*direction<0;i++) {
                        double before=pair.x();
                        pair.update(1.0/hz,direction,0,fast);
                        require((pair.x()-before)*direction>0,"按住左右键时卡在桥面");
                        require(pair.region().allowed(pair.x(),pair.y())
                                && pair.region().allowed(pair.foxX(),pair.foxY()),"越过桥边界");
                        if (i==hz/2) {
                            double x=pair.x(),y=pair.y();
                            pair.update(1.0/hz,0,0,false);
                            require(pair.x()==x && pair.y()==y,"桥上松键后仍在走");
                        }
                    }
                    require((pair.x()-r[3])*direction>=0,"没有走到桥对面");
                    count++;
                }
            }
        }
        System.out.println("BRIDGE PASS  "+count+" two-way crossings including key release");
    }

    private static void verifyPath(Region r, Point a, Point b) {
        List<Point> path = r.route(a, b);
        require(!path.isEmpty() && path.get(path.size() - 1).equals(b), "不可达 " + r.name + a + " -> " + b);
        Point last = a;
        for (Point p : path) {
            require(r.visible(last, p), "路线穿过障碍 " + r.name + last + " -> " + p);
            last = p;
        }
    }

    private static void closed(Region r, int i) {
        require(r.route(r.start, r.sites[i]).isEmpty(), "越过未修复路段 " + r.name + i);
        barriers++;
    }

    private static void follow(GameSession game, Point from, Point goal) {
        Explorer scout = new Explorer(game.area(), from.x, from.y);
        scout.bind(game.area(), game.route(), false);
        require(scout.followFox(goal), "狐狸没有找到通路");
        scout.update(.03, 0, 0, false);
        scout.update(.03, 1, 0, false);
        require(!scout.leading() && !scout.moving(), "手动方向键应立即取消自动寻路");
        require(scout.followFox(goal), "应能再次引路");
        boolean seenDeck = false;
        for (int tick = 0; tick < 1000 && scout.moving(); tick++) {
            scout.update(.025, 0, 0, tick % 7 == 0);
            require(scout.region().allowed(scout.x(), scout.y()), "自动引路时邮差离开路径");
            if (game.route().stop() == Stop.ARCH) {
                checkArch(scout.x(), scout.y());
                checkArch(scout.foxX(), scout.foxY());
            }
            if (game.route().stop() == Stop.MIRROR && scout.x() > 590 && scout.x() < 690) {
                require(scout.y() >= 818 && scout.y() <= 877, "没有在两道木栏杆之间过桥");
                seenDeck = true;
            }
        }
        require(!scout.moving() && scout.position().distance(goal) <= 81, "未在交互范围停下");
        require(goal.distance(scout.foxX(), scout.foxY()) < 1, "狐狸没有等在目的地");
        require(scout.closestSite(game, 81) == game.route().stop().id % Region.SITES, "到达后应就近交互");
        if (game.route().stop() == Stop.MIRROR) { require(seenDeck, "没有通过木桥"); }
        leads++;
    }

    private static void checkArch(double x, double y) {
        if (x < 698 || x > 892) { return; }
        double surface = 358 + .0019 * (x-794) * (x-794);
        require(Math.abs(y-surface) <= 11, "越过石拱雪面 " + x + ", " + y);
    }

    private static void play(boolean south) {
        GameSession game = new GameSession(Mode.ADVENTURE, Collections.<Question>emptyList(), new Random(5));
        Explorer actor = new Explorer(0, 0, 0);
        for (int i = 0; i < 80 && game.phase() != Phase.END; i++) {
            PostRoute route = game.route();
            if (game.phase() == Phase.LETTER) {
                game.accept(route.stop() == Stop.RANGER && south);
            } else if (game.phase() == Phase.RELAY) {
                game.switchLamp(TravelChecks.lightSwitch(game));
            } else if (game.phase() == Phase.LOCK) {
                game.lightTower("" + route.mark(0) + route.mark(1) + route.mark(2));
            } else {
                if (game.player().energy() < 2) { game.rest(); }
                require(route.objectiveArea() == game.area(), "邮路地点与区域不符");
                actor.bind(game.area(), route, game.area() != actor.region().index);
                Region r = actor.region();
                if (r.index == 1) {
                    if (!route.stoneOpen()) {
                        closed(r,7);
                        require(r.bridgeExit(635,407,1)==null,"键盘不能上冰封石桥");
                    }
                    if (!route.woodOpen()) {
                        closed(r,11);
                        require(r.bridgeExit(503,827,1)==null,"键盘不能上断木桥");
                    }
                }
                if (r.index == 2 && !route.towerOpen()) {
                    closed(r, 8);
                    if (!route.pierOpen()) { closed(r, 7); }
                    if (!route.onIce() && !route.pierOpen()) { closed(r, 4); }
                    if (route.onIce()) {
                        for (int flag : new int[] {4,6,10}) { verifyPath(r, actor.position(), r.sites[flag]); }
                    }
                    require(!r.allowed(810, 603), "冰道旁的未测冰层不应通行");
                    barriers++;
                }
                for (int k = 0; k < Region.SITES; k++) {
                    if (route.accessible(r.id(k))) { verifyPath(r, actor.position(), r.sites[k]); }
                }
                int target = TravelChecks.nextSite(game);
                Point spot = r.sites[target % Region.SITES];
                verifyPath(r, actor.position(), spot);
                if (route.at(target)) { follow(game, actor.position(), spot); }
                Point here = actor.position();
                actor.sniff(game);
                for (int k = 0; k < 90; k++) { actor.update(1.0/60, 0, 0, false); }
                require(actor.position().equals(here) && !actor.leading(), "嗅雪不能移动玩家");
                actor.stop();
                require(actor.go(spot), "不能前往任务地点");
                for (int t = 0; t < 500 && actor.moving(); t++) { actor.update(.035, 0, 0, true); }
                require(actor.position().equals(spot), "玩家未到达指定地点");
                if (route.at(target)) { goals++; }
                game.digAt(target);
            }
        }
        require(game.won(), "无题模式也应能沿合法路径送达");
    }

    private static void require(boolean ok, String message) {
        if (!ok) { throw new AssertionError(message); }
    }
}
