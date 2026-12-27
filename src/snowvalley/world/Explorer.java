package snowvalley.world;

import java.awt.Point;
import java.util.List;

import snowvalley.core.GameMap;
import snowvalley.core.GameSession;
import snowvalley.core.PostRoute;

/** 连续移动。狐狸跟随玩家的真实轨迹，带路时根据两者的剩余路程平滑调速。 */
public final class Explorer {
    private static final double FOLLOW_GAP = 72, GUIDE_GAP = 94;
    private final Walker hero = new Walker(16);
    private final Walker fox = new Walker(14);
    private Region region;
    private boolean leading, connected, sniffing;
    private double leadDelay;
    private int crossing;

    public Explorer(int area, int x, int y) {
        enter(area >= 0 && area < Region.ALL.length ? area : 0);
        if (region.allowed(x, y)) { stand(x, y); }
    }

    public void enter(int area) {
        region = Region.ALL[area];
        stand(region.start.x, region.start.y);
    }

    public void bind(int area, PostRoute route, boolean reset) {
        region = Region.forJourney(area, route);
        if (reset || !region.allowed(hero.x,hero.y) || region.route(region.start,position()).isEmpty()) {
            stand(region.start.x, region.start.y);
        } else {
            stop();
            if (!region.allowed(fox.x,fox.y) || region.route(fox.position(),position()).isEmpty()) {
                standFox();
            }
        }
    }

    private void stand(int px, int py) {
        hero.place(px,py,2);
        standFox();
        stop();
    }

    private void standFox() {
        int[][] offsets = {{73,14},{-68,14},{48,0},{-48,0},{0,42},{0,-42},{0,0}};
        for (int[] offset : offsets) {
            double fx = hero.x+offset[0], fy = hero.y+offset[1];
            Point spot = new Point((int)fx,(int)fy);
            if (region.allowed(fx,fy) && region.visible(position(),spot)) {
                fox.place(fx,fy,fx>hero.x?4:0);
                return;
            }
        }
    }

    public boolean go(Point target) {
        if (leading || sniffing) { stop(); }
        crossing = 0;
        List<Point> route = region.route(hero.x,hero.y,target);
        hero.plan(route);
        return !route.isEmpty();
    }

    /** 狐狸只在邮差的视野内找最近一片新雪。它单独跑过去，人和镜头留在原地。 */
    public int sniff(GameSession game) {
        stop();
        int nearest = -1;
        double range = 210;
        for (int i = 0; i < Region.SITES; i++) {
            int id = region.id(i);
            Point spot = region.sites[i];
            if (!game.canVisit(id) || game.energyCost(id) < 0) { continue; }
            double distance = spot.distance(hero.x, hero.y);
            if (distance < range && region.visible(position(), spot)) {
                nearest = i;
                range = distance;
            }
        }
        if (nearest >= 0) {
            Point found = region.sites[nearest];
            fox.plan(region.route(fox.x, fox.y, found));
            sniffing = fox.active();
            game.map().observe(region.id(nearest));
        }
        return nearest;
    }

    /** 扫尾时只说大致方位。不会定位某一类奖励，也不会消耗金币。 */
    public String snowDirection(GameSession game) {
        int best = -1;
        double range = Double.MAX_VALUE;
        for (int i = 0; i < Region.SITES; i++) {
            int id = region.id(i);
            double distance = region.sites[i].distanceSq(hero.x, hero.y);
            if (game.canVisit(id) && game.energyCost(id) > 0 && distance < range) {
                range = distance;
                best = i;
            }
        }
        if (best < 0) { return ""; }
        Point target = region.sites[best];
        String[] directions = {"东", "东南", "南", "西南", "西", "西北", "北", "东北"};
        double angle = Math.atan2(target.y - hero.y, target.x - hero.x);
        return directions[((int)Math.round(angle * 4 / Math.PI) + 8) % 8];
    }

    /** 记录亲自走近且没有隔河或隔墙的地名，供邮图回访。 */
    public void lookAround(GameSession game) {
        Point from = position();
        for (int i = 0; i < Region.SITES; i++) {
            int id = region.id(i);
            if (game.map().known(id) || !game.route().accessible(id)) { continue; }
            Point spot = region.sites[i];
            if (spot.distanceSq(hero.x, hero.y) <= 135 * 135 && region.visible(from, spot)) {
                game.map().observe(id);
            }
        }
    }

    public boolean followFox(Point target) {
        stop();
        if (!go(target)) { return false; }
        List<Point> route = region.route(fox.x,fox.y,target);
        if (route.isEmpty()) {
            hero.halt();
            return false;
        }
        fox.plan(route);
        leading = true;
        // 狐狸若已在前方就立即跟上。落在身后时给它一点先行时间。
        double gap = hero.remaining()-fox.remaining();
        leadDelay = Math.max(0, Math.min(.46,(GUIDE_GAP-gap)/245));
        return true;
    }

    public void stop() {
        hero.halt();
        fox.halt();
        leading = connected = sniffing = false;
        crossing = 0;
    }

    public void update(double seconds, int dx, int dy, boolean fast) {
        if (seconds <= 0 || !Double.isFinite(seconds)) { return; }
        boolean manual = dx != 0 || dy != 0;
        if (manual && (leading || sniffing)) { stop(); }
        steer(manual,dx,dy);
        double speed = fast ? 273 : 174;
        // 子步限制碰撞误差；镜头与步态用实际经过的时间，不依赖刷新次数。
        int steps = Math.max(1,(int)Math.ceil(seconds*120));
        double dt = seconds/steps;
        for (int i=0; i<steps; i++) {
            hero.begin();
            fox.begin();
            if (sniffing) {
                fox.advance(212 * dt);
                if (!fox.active()) {
                    sniffing = false;
                    fox.face(hero.x - fox.x, hero.y - fox.y);
                }
            } else if (leading) {
                guide(dt,speed);
            } else {
                follow(dt,speed,dx,dy,manual);
            }
            hero.finish(dt);
            fox.finish(dt);
        }
    }

    private void steer(boolean manual, int dx, int dy) {
        // 按住左右键时沿桥拱走，松手、换向或切换到鼠标时立即终止。
        if (crossing!=0) {
            if (dx==crossing && dy==0 && hero.active()) { return; }
            hero.clearPath();
            crossing=0;
        }
        if (!manual) { return; }
        hero.clearPath();
        if (dy!=0) { return; }
        Point exit=region.bridgeExit(hero.x,hero.y,dx);
        if (exit!=null) {
            hero.plan(region.route(hero.x,hero.y,exit));
            if (hero.active()) { crossing=dx; }
        }
    }

    private void follow(double dt, double speed, int dx, int dy, boolean manual) {
        if (!connected && (manual || hero.active())) {
            fox.plan(region.route(fox.x,fox.y,position()));
            fox.append(hero.x,hero.y);
            connected = true;
        }
        double oldX = hero.x, oldY = hero.y;
        if (manual && crossing==0) {
            double step = speed*dt/Math.hypot(dx,dy);
            if (region.allowed(hero.x+dx*step,hero.y)) { hero.x += dx*step; }
            if (region.allowed(hero.x,hero.y+dy*step)) { hero.y += dy*step; }
        } else {
            hero.advance(speed*dt);
        }
        if (!connected) { return; }
        double walked = Point.distance(oldX,oldY,hero.x,hero.y);
        // 记录每段实际路程，消费到距离邮差约 72 像素的位置，不追逐离散的第 N 个脚印。
        double error = fox.remaining()-FOLLOW_GAP;
        if (walked > 0) {
            if (manual && crossing==0 && hero.x != oldX && hero.y != oldY && !region.allowed(oldX,hero.y)) {
                fox.append(hero.x,oldY);
            }
            fox.append(hero.x,hero.y);
        }
        double correction = error * (1-Math.exp(-dt*7));
        double budget = Math.min(330*dt, Math.max(0, walked+correction));
        fox.advance(budget);
    }

    private void guide(double dt, double speed) {
        Point end = hero.goal();
        if (end != null && end.distance(hero.x,hero.y) <= 56 && region.visible(position(),end)) {
            hero.clearPath();
        }
        double interval = Math.max(0, dt-leadDelay);
        leadDelay = Math.max(0,leadDelay-dt);
        double gap = hero.remaining()-fox.remaining();
        // 间距收敛时匀速并行，不触发“到线停下，掉队再追”的开关式限速。
        double pace = speed + (GUIDE_GAP-gap)*4.5;
        fox.advance(dt*Math.max(.55*speed,Math.min(pace,1.38*speed)));
        hero.advance(speed*interval);
        if (!hero.active() && !fox.active()) {
            leading = false;
            fox.face(hero.x-fox.x,hero.y-fox.y);
        }
    }

    public int closestSite(GameSession game, double range) {
        double x = hero.x, y = hero.y;
        GameMap map = game.map();
        if (game.route().objectiveArea() == region.index && range <= 85) {
            int target = game.route().stop().id % Region.SITES;
            Point goal = region.sites[target];
            if (goal.distance(x, y) <= range && region.visible(position(), goal)) { return target; }
        }
        int best = -1;
        for (int i = 0; i < region.sites.length; i++) {
            int id = region.id(i);
            Point spot = region.sites[i];
            double distance = spot.distance(x, y);
            if (game.route().accessible(id) && (!map.isDug(id % GameMap.SIZE, id / GameMap.SIZE)
                    || game.route().at(id)) && distance <= range
                    && (range > 85 || region.visible(position(), spot))) {
                if (game.route().at(id)) { return i; }
                best = i;
                range = distance;
            }
        }
        return best;
    }

    public Region region() { return region; }
    public Point position() { return hero.position(); }
    public double x() { return hero.x; }
    public double y() { return hero.y; }
    public double foxX() { return fox.x; }
    public double foxY() { return fox.y; }
    public int foxFacing() { return fox.row(); }
    public boolean leading() { return leading; }
    public int foxFrame() { return fox.frame(); }
    public int frame() { return hero.frame(); }
    public double lift() { return hero.lift(); }
    /** 是否有松开按键后仍要走完的自动路线。过桥辅助跟普通按键一样，松手立即停。 */
    public boolean moving() { return leading || (crossing==0 && hero.active()); }
    public Point goal() { return crossing==0 ? hero.goal() : null; }
}
