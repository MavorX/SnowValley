package snowvalley.world;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** 一名角色和其尚未走完的折线。以实际路程推进步态，保留小数坐标。 */
final class Walker {
    // 从东顺时针的八个方向，按原画图集的行号查找。
    private static final int[] ROW = {3, 5, 0, 4, 2, 6, 1, 7};
    private final Deque<Point2D.Double> path = new ArrayDeque<>();
    private final double step;
    private int direction;
    private double stride, idle, length;
    private double lastX, lastY;
    double x, y;

    Walker(double step) { this.step = step; }

    void place(double px, double py, int angle) {
        x = px;
        y = py;
        direction = angle;
        stride = 0;
        halt();
    }

    void halt() {
        clearPath();
        idle = 1;
    }

    void clearPath() {
        path.clear();
        length = 0;
    }

    void plan(List<Point> points) {
        clearPath();
        for (Point point : points) { append(point.x, point.y); }
    }

    void append(double px, double py) {
        Point2D.Double end = path.peekLast();
        double delta = end == null ? Point.distance(x,y,px,py) : end.distance(px,py);
        if (delta > 1e-7) {
            path.addLast(new Point2D.Double(px,py));
            length += delta;
        }
    }

    // 按剩余距离跨越任意数量的路点。到达一个路点时，本次尚未走完的距离不丢失。
    void advance(double distance) {
        while (!path.isEmpty() && distance > 0) {
            Point2D.Double to = path.peekFirst();
            double gap = to.distance(x,y);
            if (gap <= distance) {
                x = to.x;
                y = to.y;
                path.removeFirst();
                distance -= gap;
                length -= gap;
            } else {
                x += (to.x-x)*distance/gap;
                y += (to.y-y)*distance/gap;
                length -= distance;
                break;
            }
        }
        if (path.isEmpty()) { length = 0; }
    }

    void begin() { lastX = x; lastY = y; }

    void finish(double seconds) {
        double dx = x-lastX, dy = y-lastY;
        double distance = Math.hypot(dx,dy);
        if (distance < 1e-6) {
            idle += seconds;
        } else {
            idle = 0;
            stride = (stride + distance / step) % 4;
            face(dx,dy);
        }
    }

    void face(double dx, double dy) {
        if (Math.abs(dx) + Math.abs(dy) < .001) { return; }
        double octant = Math.atan2(dy,dx) * 4 / Math.PI;
        // 在朝向分界线保留一小段余量，避免沿弧形桥面时频繁翻转。
        double turn = Math.abs((octant - direction + 20) % 8 - 4);
        if (turn > .61) { direction = ((int) Math.round(octant) + 8) % 8; }
    }

    int row() { return ROW[direction]; }
    int frame() { return row()*4 + (idle >= .065 ? 1 : (int)stride); }
    double lift() {
        double phase = Math.cos(Math.PI * stride);
        return (1 - Math.min(1, idle/.065)) * (1 - phase) * .8;
    }
    double remaining() { return Math.max(0,length); }
    boolean active() { return !path.isEmpty(); }
    Point position() { return new Point((int)Math.floor(x+1e-7), (int)Math.floor(y+1e-7)); }
    Point goal() {
        Point2D.Double last = path.peekLast();
        return last == null ? null : new Point((int)last.x,(int)last.y);
    }
}
