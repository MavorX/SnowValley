package snowvalley.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** 雪地里两类发现并存。普通战利品仍按原概率抽取，任务物品每局一定有解。 */
public final class TreasureTrail {
    private final GameMap map;
    private final int westTicket;
    private final int eastTicket;
    private final int resin;
    private final int[] boards = new int[2];
    private final int[] photos = new int[3];
    private final int lampStart;

    TreasureTrail(GameMap map, Random layout) {
        this.map = map;
        westTicket = layout.nextBoolean() ? 2 : 3;
        eastTicket = layout.nextBoolean() ? 9 : 10;
        List<Integer> woodland = Arrays.asList(12, 13, 20, 21);
        Collections.shuffle(woodland, layout);
        resin = woodland.get(0);
        boards[0] = woodland.get(1);
        boards[1] = woodland.get(2);
        photos[0] = layout.nextBoolean() ? 4 : 11;
        photos[1] = woodland.get(3);
        photos[2] = layout.nextBoolean() ? 24 : 26;
        int[] starts = {2, 3, 5, 6};
        lampStart = starts[layout.nextInt(starts.length)];
    }

    private boolean found(int id) { return map.isDug(id % GameMap.SIZE, id / GameMap.SIZE); }
    private int taken(int id) { return found(id) ? 1 : 0; }
    public int tickets() { return taken(westTicket) + taken(eastTicket); }
    public int boards() { return taken(boards[0]) + taken(boards[1]); }
    public boolean hasResin() { return found(resin); }
    public boolean photo(int area) { return found(photos[area]); }
    public int photos() { return taken(photos[0]) + taken(photos[1]) + taken(photos[2]); }
    public int woodCost() { return 2 - boards(); }
    /** 图片线索用于认物，不改变发现记录，也不替邮差选中目的地。 */
    public int ticketPlace(boolean east) { return east ? eastTicket : westTicket; }
    public int resinPlace() { return resin; }
    public int boardPlace(int index) { return boards[index]; }
    public int photoPlace(int area) { return photos[area]; }
    int lampStart() { return lampStart; }

    /** 已经挖过的地点天然计入任务，先探索再看信也不会丢失物品。 */
    public String pickup(int id) {
        if (id == westTicket || id == eastTicket) { return "雪橇票残角"; }
        if (id == resin) { return "松脂"; }
        if (id == boards[0] || id == boards[1]) { return "桥板"; }
        if (isPhoto(id)) { return "合影碎片"; }
        return "";
    }

    boolean isPhoto(int id) {
        return id >= 0 && id < GameMap.TOTAL && photos[id / 12] == id;
    }

    public String discovery(int id) {
        if (isPhoto(id)) { return "合影 " + photos() + "/3，护身铃 +1"; }
        if (id == resin) { return "拾到松脂，可在北桥引火"; }
        if (id == boards[0] || id == boards[1]) { return "捡回桥板 " + boards() + "/2"; }
        if (id == westTicket || id == eastTicket) {
            return tickets() == 2 ? "雪橇票拼好了，去钟楼" : "找到半张票，再找另一半";
        }
        return "";
    }

    /** 线索都指向画面中已有的景物。提示方向，不自动选中目标。 */
    public String ticketHint() {
        if (!found(westTicket)) {
            return westTicket == 2 ? "它围着青围巾，站在邮筒左边。" : "弯着背的小石桥，桥下有溪水。";
        }
        if (!found(eastTicket)) {
            return eastTicket == 9 ? "树顶有颗星，树根下压着另一半。" : "没有轮子的红车，车尾埋着另一半。";
        }
        return "带着整张雪橇票，去钟楼石阶挖钥匙。";
    }

    public String photoHint(int area) {
        if (photo(area)) { return "这片已收好，找到时获得了护身铃。"; }
        int site = photos[area];
        if (area == 0) { return site == 4 ? "小石桥左边的旧水桶，钓竿还在里面。" : "红雪橇下面，树枝上挂着红袜子。"; }
        if (area == 1) { return woodlandHint(site); }
        return site == 24 ? "船库左下角，积雪压在箱盖上。" : "找到西岸冰窟窿旁的那支钓竿。";
    }

    public String resinHint() { return woodlandHint(resin); }

    public String boardHint() {
        if (boards() == 2) { return "桥板已齐，回木屋左边的木料堆。"; }
        return woodlandHint(found(boards[0]) ? boards[1] : boards[0]);
    }

    private String woodlandHint(int id) {
        switch (id) {
            case 12: return "松树下落了几枚松果。";
            case 13: return "一把斧子还留在树桩上。";
            case 20: return "白桦木旁边落了两片红叶。";
            default: return "木桥左边，干草装满了小车。";
        }
    }
}
