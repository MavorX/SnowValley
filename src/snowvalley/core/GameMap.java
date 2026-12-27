package snowvalley.core;

import java.util.Random;

/** 先埋藏再探索。线索揭示的内容和随后挖到的事件来自同一格。 */
public final class GameMap {
    public static final int SIZE = 6;
    public static final int TOTAL = SIZE * SIZE;
    public static final int STARS = 3;

    private static final class Cell {
        RandomEvent event;
        boolean hasStar;
        boolean marked;
        boolean dug;
    }

    private final Cell[][] cells = new Cell[SIZE][SIZE];
    private long seen;
    private int layoutSeed;
    private int explored;
    private int stars;

    GameMap(Random random) {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                Cell cell = new Cell();
                cell.event = RandomEvent.draw(random);
                layoutSeed = 31 * layoutSeed + 1 + cell.event.ordinal();
                cells[y][x] = cell;
            }
        }
    }

    // 单独派生布置用的随机序列，不能改变原有事件、谜题或存档的抽取顺序。
    Random layoutRandom() { return new Random(layoutSeed); }

    public boolean known(int id) {
        return id >= 0 && id < TOTAL && (((seen >>> id) & 1L) != 0
                || visibleEvent(id % SIZE, id / SIZE) != null);
    }

    public void observe(int id) {
        if (id >= 0 && id < TOTAL) { seen |= 1L << id; }
    }

    long surveyed() { return seen; }
    void restoreSurvey(long bits) { seen = bits & ((1L << TOTAL) - 1); }

    /** 星片由邮路交接，不会随机落在尚未开放的岔道。 */
    void awardStar(int id) {
        Cell cell = cells[id / SIZE][id % SIZE];
        if (!cell.hasStar) {
            cell.hasStar = true;
            stars++;
        }
    }

    public static boolean contains(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
    }

    public static String position(int x, int y) {
        return String.valueOf((char) ('A' + x)) + (y + 1);
    }

    RandomEvent uncover(int x, int y) {
        Cell cell = cells[y][x];
        if (cell.dug) {
            throw new IllegalStateException("地块已挖过");
        }
        cell.dug = true;
        explored++;
        return cell.event;
    }

    /** 只标出当前可达的地点，优先下一处邮路目标和稀有礼盒。 */
    String revealClue(PostRoute route, int area) {
        int best = -1;
        int targetX = 0;
        int targetY = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                Cell cell = cells[y][x];
                int id = y * SIZE + x;
                if (id / 12 != area || !route.accessible(id) || cell.dug || cell.marked) {
                    continue;
                }
                int priority = route.at(id) && route.stop().buried ? 4 : cell.event == RandomEvent.GIFT ? 3
                        : cell.event == RandomEvent.SCROLL ? 2 : cell.event == RandomEvent.TRAP ? 0 : 1;
                if (priority > best) {
                    best = priority;
                    targetX = x;
                    targetY = y;
                }
            }
        }
        if (best < 0) {
            return "附近的雪地都已查明。";
        }
        return mark(targetX, targetY);
    }

    String mark(int x, int y) {
        Cell target = cells[y][x];
        target.marked = true;
        return position(x, y) + " 有" + (target.hasStar ? "星片和" : "")
                + target.event.label + "。";
    }

    public boolean isDug(int x, int y) {
        return cells[y][x].dug;
    }

    public boolean hasVisibleStar(int x, int y) {
        Cell cell = cells[y][x];
        return cell.hasStar && (cell.marked || cell.dug);
    }

    public RandomEvent visibleEvent(int x, int y) {
        Cell cell = cells[y][x];
        return cell.marked || cell.dug ? cell.event : null;
    }

    public int explored() {
        return explored;
    }

    public int stars() {
        return stars;
    }
}
