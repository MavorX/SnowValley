package snowvalley.world;

import java.awt.Point;
import java.util.List;

import snowvalley.core.GameMap;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;

/** 三个区域各有十二处埋藏点。坐标采用场景原图的 1536×1024 坐标系。 */
public final class Region {
    public static final int SITES = 12;
    public static final Region[] ALL = {station(), woodland(), lake()};

    public final int index;
    public final String name;
    public final Point start;
    public final Point[] sites;
    public final String[] names;
    private final Footpaths paths = new Footpaths();

    private Region(int index, String name, Point start, Point[] sites, String labels) {
        this.index = index;
        this.name = name;
        this.start = start;
        this.sites = sites;
        this.names = labels.split(" ");
    }

    /** 不修改图册原图。分支变化时重建一份当前邮差可以通行的道路。 */
    public static Region forJourney(int area, PostRoute route) {
        Region r = area == 0 ? station() : area == 1 ? woodland() : lake();
        if (area == 1) {
            if (!route.stoneOpen()) { r.paths.block(656, 325, 899, 489); }
            if (!route.woodOpen()) { r.paths.block(602, 780, 698, 920); }
            // 背风岸的积雪隔开两条支路；取得工具后巡林人会清出横向通道。
            if (!route.visited(2)) { r.paths.block(768, 495, 1535, 589); }
        } else if (area == 2 && !route.lit()) {
            r.icePassage(route);
        }
        return r;
    }

    /** 薄冰不能抄近路。北线沿引灯过湖，南线可以踏上三面旗之间的整条冰纹，仍不能直达灯塔。 */
    private void icePassage(PostRoute route) {
        if (route.towerOpen()) {
            // 岸边的水缝只能从栈桥跨过，到达塔门并点灯后再开放全图。
            paths.block(951, 0, 1151, 1024);
            paths.road(24, 923,411, 1031,411, 1219,403);
            return;
        }
        paths.block(427, 0, 1536, 1024);
        Stop stop = route.stop();
        if (stop == Stop.PIER) {
            paths.road(24, 235,445, 442,465, 639,475, 803,469, 922,444, 995,413, 1031,411);
        } else if (route.way() == PostRoute.Way.SPIKES) {
            paths.road(26, 355,661, 452,687);
            paths.road(31, 452,687, 338,653, 349,606, 454,570, 647,526);
            paths.road(28, 647,526, 746,483, 857,450, 911,416, 873,383, 744,356);
        }
    }

    private static Point[] points(int... xy) {
        Point[] values = new Point[xy.length / 2];
        for (int i = 0; i < values.length; i++) { values[i] = new Point(xy[2 * i], xy[2 * i + 1]); }
        return values;
    }

    private static Region station() {
        Region r = new Region(0, "钟楼驿站", new Point(935, 747),
                points(821,749, 411,395, 576,727, 288,726, 95,803, 237,807,
                        716,805, 589,508, 967,444, 1164,594, 1330,619, 1366,792),
                "红邮筒 钟楼石阶 雪人 小石桥 水桶 竹篮 礼物盒 木路牌 鸟屋 圣诞树 红雪橇 圣诞袜");
        // 雪原由几块相交的开阔地组成，留出邮筒、树和河床。
        r.paths.field(753,579,611,196);
        r.paths.field(998,729,473,164);
        r.paths.road(42, 385,399, 524,456, 724,524, 962,443);
        r.paths.road(43, 206,544, 430,519, 622,635, 591,733);
        r.paths.road(36, 1190,615, 1393,622, 1440,777, 1355,820);
        r.paths.road(30, 535,740, 421,755, 296,721, 177,758, 95,803, 176,840, 237,807);
        r.paths.road(45, 731,816, 847,866, 1132,859, 1290,791);
        r.paths.block(672,509,806,738);
        r.paths.block(606,640,669,737);
        r.paths.block(1062,301,1385,557);
        r.paths.block(1240,535,1390,596);
        return r;
    }

    private static Region woodland() {
        Region r = new Region(1, "白桦旧林", new Point(381, 595),
                points(155,607, 191,747, 315,545, 454,528, 552,467, 795,358,
                        1011,354, 1247,289, 323,684, 463,801, 655,851, 1158,682),
                "松果树 伐木斧 木料堆 巡林人木屋 桥边火盆 石拱桥 旧围巾 铜铃拱门 白桦木 干草车 木板桥 冰下邮包");
        r.paths.field(323,623,190,102);
        r.paths.road(36, 147,597, 282,548, 452,545, 576,467, 647,414);
        r.paths.road(31, 157,613, 181,742, 368,768, 475,806, 543,836);
        r.paths.road(48, 287,656, 415,734, 477,812);
        r.paths.road(20, 522,837, 654,847, 764,861, 863,845);
        r.paths.road(40, 910,388, 1048,350, 1226,292, 1288,304);
        r.paths.road(50, 893,844, 979,743, 1074,711, 1161,680);
        r.paths.field(1110,593,238,210);
        r.paths.road(51, 902,399, 917,558, 971,684, 841,845);
        r.paths.road(45, 1323,332, 1341,528, 1240,734);
        r.paths.block(228,309,512,511);
        // 清掉两岸近似通行区在桥拱上的交叠，再沿雪面中心限定脚下的窄路。
        r.paths.block(656, 300, 920, 466);
        r.paths.road(7, 635,407, 655,393, 706,374, 746,363, 778,359, 795,358,
                824,360, 866,368, 904,381, 933,391);
        return r;
    }

    private static Region lake() {
        Region r = new Region(2, "极光冰湖", new Point(346, 573),
                points(139,509, 415,400, 195,751, 238,454, 744,356, 869,401,
                        647,526, 1031,411, 1311,389, 1237,568, 452,687, 864,798),
                "木箱 小船 冰钓竿 红门船库 星星旗 石头堆 雪花旗 木栈桥 灯塔 救生圈 松树旗 旧雪橇");
        r.paths.field(723,612,624,255);
        r.paths.road(24, 338,405, 514,381, 758,364, 870,405, 980,415, 1218,409, 1322,387);
        r.paths.road(41, 137,514, 225,477, 345,448, 494,411);
        r.paths.road(41, 166,716, 306,807, 552,862, 878,864, 1121,795);
        r.paths.road(44, 1043,482, 1280,523, 1361,695, 1257,767);
        r.paths.road(28, 1299,397, 1348,419, 1261,555);
        r.paths.block(54,248,269,438);
        r.paths.block(1161,0,1430,371);
        return r;
    }

    /** 仅在已开放的桥面及两端生效，封桥时中心格不可通行。 */
    Point bridgeExit(double x, double y, int direction) {
        if (index!=1 || direction==0) { return null; }
        if (y>=330 && y<=476 && paths.allowed(795,358)) {
            if (direction>0 && x>=548 && x<928) { return new Point(965,385); }
            if (direction<0 && x>631 && x<=966) { return new Point(588,439); }
        }
        if (y>=775 && y<=897 && paths.allowed(655,851)) {
            if (direction>0 && x>=461 && x<795) { return new Point(845,846); }
            if (direction<0 && x>516 && x<=851) { return new Point(464,803); }
        }
        return null;
    }

    public int id(int local) { return index * SITES + local; }
    public boolean allowed(double x, double y) { return paths.allowed(x, y); }
    public List<Point> route(Point from, Point goal) { return paths.route(from, goal); }
    List<Point> route(double x, double y, Point goal) {
        Point origin = new Point((int)x, (int)y);
        List<Point> result = paths.route(origin,goal);
        if (!result.isEmpty() && !paths.clear(x,y,result.get(0).x,result.get(0).y)) {
            // 起点有小数部分且贴着障碍时，先回本格的整数位置再接上整条路线。
            result = new java.util.ArrayList<>(result);
            result.add(0,origin);
        }
        return result;
    }

    public boolean visible(Point from, Point goal) { return paths.clear(from, goal); }

    public int explored(GameMap map) {
        int count = 0;
        for (int i = 0; i < SITES; i++) {
            if (map.isDug(id(i) % GameMap.SIZE, id(i) / GameMap.SIZE)) { count++; }
        }
        return count;
    }

    public boolean recovered(GameMap map) {
        for (int i = 0; i < SITES; i++) {
            int x = id(i) % GameMap.SIZE, y = id(i) / GameMap.SIZE;
            if (map.isDug(x, y) && map.hasVisibleStar(x, y)) { return true; }
        }
        return false;
    }

    public static String location(int id) {
        Region r = ALL[id / SITES];
        return r.name + " · " + r.names[id % SITES];
    }
}
