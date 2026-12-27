package snowvalley.world;

import java.awt.Point;
import java.awt.geom.Line2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * 以 8 个场景像素为采样间隔。可走的街道由折线及各自的半宽描述，
 * 冰面用椭圆描述。键盘碰撞、点击寻路、狐狸引路共用同一份通行数据。
 */
final class Footpaths {
    private static final int STEP = 8;
    private static final int COLS = 1536 / STEP, ROWS = 1024 / STEP;
    private final boolean[] open = new boolean[COLS * ROWS];

    void block(int left, int top, int right, int bottom) {
        for (int i = 0; i < open.length; i++) {
            int x = center(i % COLS), y = center(i / COLS);
            if (left <= x && x <= right && top <= y && y <= bottom) {
                open[i] = false;
            }
        }
    }

    void road(int width, int... xy) {
        for (int i = 2; i < xy.length; i += 2) {
            int x1 = xy[i - 2], y1 = xy[i - 1], x2 = xy[i], y2 = xy[i + 1];
            int minX = Math.max(0, (Math.min(x1, x2) - width) / STEP);
            int minY = Math.max(0, (Math.min(y1, y2) - width) / STEP);
            int maxX = Math.min(COLS - 1, (Math.max(x1, x2) + width) / STEP);
            int maxY = Math.min(ROWS - 1, (Math.max(y1, y2) + width) / STEP);
            for (int row = minY; row <= maxY; row++) {
                for (int col = minX; col <= maxX; col++) {
                    if (Line2D.ptSegDist(x1, y1, x2, y2, center(col), center(row)) <= width) {
                        open[row * COLS + col] = true;
                    }
                }
            }
        }
    }

    void field(int cx, int cy, int rx, int ry) {
        for (int i = 0; i < open.length; i++) {
            double dx = (center(i % COLS) - cx) / (double) rx;
            double dy = (center(i / COLS) - cy) / (double) ry;
            if (dx * dx + dy * dy <= 1) { open[i] = true; }
        }
    }

    private static int center(int cell) { return cell * STEP + STEP / 2; }
    private static Point point(int index) { return new Point(center(index % COLS), center(index / COLS)); }

    boolean allowed(double x, double y) {
        return x >= 0 && x < 1536 && y >= 0 && y < 1024
                && open[(int) y / STEP * COLS + (int) x / STEP];
    }

    private int closest(int x, int y, int range) {
        int nearest = -1, best = range * range + 1;
        int margin = range / STEP + 1;
        for (int j = Math.max(0, y / STEP - margin); j <= Math.min(ROWS - 1, y / STEP + margin); j++) {
            for (int i = Math.max(0, x / STEP - margin); i <= Math.min(COLS - 1, x / STEP + margin); i++) {
                int dx = center(i) - x, dy = center(j) - y;
                int distance = dx * dx + dy * dy;
                if (open[j * COLS + i] && distance < best) {
                    best = distance;
                    nearest = j * COLS + i;
                }
            }
        }
        return nearest;
    }

    boolean clear(Point a, Point b) { return clear(a.x, a.y, b.x, b.y); }

    /** 逐格走到下一个水平或垂直边界。斜穿网格角点时两侧都须可通行。 */
    boolean clear(double ax, double ay, double bx, double by) {
        if (!allowed(ax,ay) || !allowed(bx,by)) { return false; }
        int x=(int)ax/STEP, y=(int)ay/STEP, endX=(int)bx/STEP, endY=(int)by/STEP;
        int sx=Integer.compare(endX,x), sy=Integer.compare(endY,y);
        double dx=Math.abs(bx-ax), dy=Math.abs(by-ay);
        double toX = sx>0 ? (x+1)*STEP-ax : ax-x*STEP;
        double toY = sy>0 ? (y+1)*STEP-ay : ay-y*STEP;
        while (x!=endX || y!=endY) {
            boolean nextX = x!=endX && (y==endY || toX*dy <= toY*dx);
            boolean nextY = y!=endY && (x==endX || toY*dx <= toX*dy);
            if (nextX && nextY && (!open[y*COLS+x+sx] || !open[(y+sy)*COLS+x])) { return false; }
            if (nextX) { x+=sx; toX+=STEP; }
            if (nextY) { y+=sy; toY+=STEP; }
            if (!open[y*COLS+x]) { return false; }
        }
        return true;
    }

    /** 广度优先找一条可达路径，再跳过能直线通行的中间节点。 */
    List<Point> route(Point from, Point to) {
        int start = closest(from.x, from.y, 24);
        int end = closest(to.x, to.y, 54);
        if (start < 0 || end < 0) { return Collections.emptyList(); }
        Point goal = allowed(to.x, to.y) ? to : point(end);
        if (clear(from, goal)) { return Collections.singletonList(goal); }
        int[] previous = new int[open.length];
        Arrays.fill(previous, -1);
        Deque<Integer> queue = new ArrayDeque<>();
        previous[start] = start;
        queue.add(start);
        while (!queue.isEmpty() && previous[end] == -1) {
            int index = queue.removeFirst();
            int cx = index % COLS, cy = index / COLS;
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    int x = cx + dx, y = cy + dy;
                    if (x < 0 || x >= COLS || y < 0 || y >= ROWS) { continue; }
                    int next = y * COLS + x;
                    if (!open[next] || previous[next] != -1) { continue; }
                    if (dx != 0 && dy != 0 && (!open[cy * COLS + x] || !open[y * COLS + cx])) {
                        continue;
                    }
                    previous[next] = index;
                    queue.addLast(next);
                }
            }
        }
        if (previous[end] < 0) { return Collections.emptyList(); }
        List<Point> path = new ArrayList<>();
        path.add(goal);
        for (int i = end; i != start; i = previous[i]) { path.add(point(i)); }
        path.add(point(start));
        Collections.reverse(path);
        List<Point> result = new ArrayList<>();
        Point anchor = from;
        for (int i = 0; i < path.size(); i++) {
            int last = path.size() - 1;
            while (last > i && !clear(anchor, path.get(last))) { last--; }
            anchor = path.get(last);
            result.add(anchor);
            i = last;
        }
        return result;
    }
}
