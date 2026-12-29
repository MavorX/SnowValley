package snowvalley.ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

import snowvalley.core.GameSession;

/** 纸飞机、放大镜、雪铲、手套和锁使用各自的点击点。原生光标由系统移动，不依赖游戏帧率。 */
final class Pointers {
    static final int ARROW = 0, LOOK = 1, DIG = 2, HAND = 3, LOCKED = 4, HOLD = 5;
    private static final String[] LABELS = {"走到这里", "查看", "挖掘", "操作", "暂未开放", "按下"};
    private static final double[] TIP_X = {.04, .40, .06, .42, .04, .42};
    private static final double[] TIP_Y = {.04, .39, .06, .05, .04, .10};
    private final Cursor[] cursors = new Cursor[LABELS.length];
    private final BufferedImage[] images = new BufferedImage[LABELS.length];
    private final Point[] tips = new Point[LABELS.length];
    private final boolean offscreen = GraphicsEnvironment.isHeadless();

    Pointers(Art art) {
        Toolkit toolkit = offscreen ? null : Toolkit.getDefaultToolkit();
        Dimension nativeSize = offscreen ? new Dimension() : toolkit.getBestCursorSize(32, 32);
        boolean supported = nativeSize.width > 0 && nativeSize.height > 0;
        int w = supported ? nativeSize.width : 32;
        int h = supported ? nativeSize.height : 32;
        for (int i = 0; i < LABELS.length; i++) {
            BufferedImage source = art.pointers[i];
            int side = (int) Math.round(Math.min(w,h) * (i == ARROW ? .83 : .96));
            double scale = (double) side / Math.max(source.getWidth(), source.getHeight());
            int iw = Math.max(1, (int) Math.round(source.getWidth() * scale));
            int ih = Math.max(1, (int) Math.round(source.getHeight() * scale));
            images[i] = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = images[i].createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(art.detailLevel(source,side),0,0,iw,ih,null);
            g.dispose();
            tips[i] = new Point((int) Math.round(TIP_X[i]*iw),(int) Math.round(TIP_Y[i]*ih));
            cursors[i] = Cursor.getPredefinedCursor(i == ARROW ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR);
            if (supported) {
                try {
                    cursors[i] = toolkit.createCustomCursor(images[i],tips[i],LABELS[i]);
                } catch (IllegalArgumentException | SecurityException | IndexOutOfBoundsException ex) {
                    // 远程桌面若不支持自定义光标，沿用系统箭头或手形。
                    supported = false;
                }
            }
        }
    }

    static int kind(String hit, GameSession game) {
        if ("snow".equals(hit)||"mapLand".equals(hit))return ARROW;
        if (hit.isEmpty() || "terrain".equals(hit)) { return ARROW; }
        if ((hit.startsWith("site") || hit.startsWith("mapSpot")) && game != null) {
            int id = game.area()*12 + Integer.parseInt(hit.substring(hit.startsWith("site")?4:7));
            if (SceneSites.finished(game,id)) { return LOOK; }
            if (SceneSites.closed(game,id)) { return LOCKED; }
            if (game.route().onIce() && snowvalley.core.PostRoute.flagSite(id)) { return HAND; }
            int cost=game.energyCost(id);
            return cost>0 && cost<=game.player().energy() ? DIG : HAND;
        }
        if ("places".equals(hit) || "atlas".equals(hit) || hit.startsWith("pin")) { return LOOK; }
        return HAND;
    }

    Cursor get(int index) { return cursors[index]; }

    /** 无显示器时把同一枚光标合成到录制画面，真实窗口只显示一枚系统光标。 */
    void snapshot(Graphics2D g, int index, int x, int y) {
        if (offscreen && x >= 0 && y >= 0) {
            g.drawImage(images[index],x-tips[index].x,y-tips[index].y,null);
        }
    }
}
