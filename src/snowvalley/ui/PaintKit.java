package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.font.TextAttribute;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 仅排印文字和合成美术资源。点击范围是不可见的逻辑坐标。 */
final class PaintKit {
    static final Color WHITE = new Color(0xfffdf6);
    static final Color GOLD = new Color(0x956323);
    static final Color INK = new Color(0x203c55);
    static final Color MUTED = new Color(0x49657a);
    static final Color GREEN = new Color(0x11645d);
    static final Color RED = new Color(0xaa3d31);
    private static Font body, displayFace, figures;

    static final class Hit {
        final String id;
        final Rectangle bounds;
        Hit(String id, Rectangle bounds) { this.id = id; this.bounds = bounds; }
    }

    final Graphics2D g;
    final Art art;
    final long time;
    final int mouseX, mouseY;
    final List<Hit> hits;

    PaintKit(Graphics2D g, Art art, long time, int mx, int my, List<Hit> hits) {
        this.g = g;
        this.art = art;
        this.time = time;
        mouseX = mx;
        mouseY = my;
        this.hits = hits;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    /** 使用随游戏发布的字库，不在玩家电脑上安装字体。显示用字与答题正文分开排印。 */
    static synchronized void loadType() {
        if (displayFace != null) { return; }
        body = typeface("LXGWWenKaiScreen.ttf");
        figures = typeface("BreeSerif-Regular.ttf");
        displayFace = body.deriveFont(Collections.singletonMap(TextAttribute.TRACKING, .045f));
    }

    private static Font typeface(String name) {
        URL url = PaintKit.class.getResource("/fonts/" + name);
        if (url == null) { throw new IllegalStateException("未找到游戏字体 " + name + "，请完整解压。"); }
        try {
            if ("file".equals(url.getProtocol())) {
                return Font.createFont(Font.TRUETYPE_FONT, new File(url.toURI()));
            }
            try (InputStream input = url.openStream()) { return Font.createFont(Font.TRUETYPE_FONT, input); }
        } catch (FontFormatException | IOException | URISyntaxException ex) {
            throw new IllegalStateException("未能读取游戏字体 " + name + "，请检查临时目录和字体文件。", ex);
        }
    }

    private static Font display(int size) {
        return displayFace.deriveFont((float) size);
    }

    static Font font(int size, boolean strong) {
        return body.deriveFont(strong ? size + 1.0f : (float) size);
    }

    private static Font face(String s, Font f) {
        return f.canDisplayUpTo(s) == -1 ? f : body.deriveFont(f.getSize2D());
    }

    private void print(String s, int x, int y, Font f, Color color) {
        g.setFont(face(s, f));
        g.setColor(color);
        g.drawString(s, x, y);
    }

    void text(String s, int x, int y, int size, Color color, boolean strong) {
        print(s, x, y, font(size, strong), color);
    }

    void title(String s, int x, int y, int size, Color color) {
        print(s, x, y, display(size), color);
    }

    void brush(String s, int x, int y, int size, Color color) {
        align(s, x, y, display(size), color);
    }

    void center(String s, int x, int y, int size, Color color, boolean strong) {
        align(s, x, y, font(size, strong), color);
    }

    private void align(String s, int x, int y, Font font, Color color) {
        FontMetrics m = g.getFontMetrics(face(s, font));
        print(s, x - m.stringWidth(s) / 2, y + (m.getAscent() - m.getDescent()) / 2, font, color);
    }

    void right(String s, int x, int y, int size, Color color, boolean strong) {
        Font f = face(s, font(size, strong));
        print(s, x - g.getFontMetrics(f).stringWidth(s), y, f, color);
    }

    List<String> wrap(String value, int width, int size, boolean bold) {
        FontMetrics f = g.getFontMetrics(face(value.replace("\n", ""), font(size, bold)));
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        int length = 0;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            int w = f.charWidth(c);
            if (c == '\n' || (length > 0 && length + w > width && "。！？），、；：”.,".indexOf(c) < 0)) {
                lines.add(line.toString());
                line.setLength(0);
                length = 0;
            }
            if (c != '\n') { line.append(c); length += w; }
        }
        if (line.length() > 0) { lines.add(line.toString()); }
        return lines;
    }

    void paragraph(String value, int x, int y, int width, int size, int lineHeight, Color color, boolean strong) {
        for (String line : wrap(value, width, size, strong)) {
            text(line, x, y, size, color, strong);
            y += lineHeight;
        }
    }

    void fit(String s, int x, int y, int width, int size, Color color, boolean strong) {
        while (size > 14 && g.getFontMetrics(face(s, font(size, strong))).stringWidth(s) > width) { size--; }
        FontMetrics f = g.getFontMetrics(face(s, font(size, strong)));
        if (f.stringWidth(s) > width) {
            int end = Math.min(250, s.length());
            while (end > 1 && f.stringWidth(s.substring(0, end) + "…") > width) { end--; }
            s = s.substring(0, end) + "…";
        }
        text(s, x, y, size, color, strong);
    }

    void icon(int id, int cx, int cy, int size) { sprite(art.items[id], cx, cy, size); }

    void sprite(BufferedImage image, int cx, int cy, int size) {
        double scale = (double) size / Math.max(image.getWidth(), image.getHeight());
        int w = (int) Math.round(image.getWidth() * scale);
        int h = (int) Math.round(image.getHeight() * scale);
        image = art.detailLevel(image, size * g.getTransform().getScaleX());
        g.drawImage(image, cx - w / 2, cy - h / 2, w, h, null);
    }

    void number(String value, int x, int baseline, int size, Color color) {
        print(value, x, baseline, figures.deriveFont((float) size), color);
    }

    void digits(String value, int cx, int cy, int size, Color color) {
        align(value, cx, cy, figures.deriveFont((float) size), color);
    }

    void sheet() { sheet(art.letter.get()); }

    void sheet(BufferedImage stationery) {
        hits.clear();
        g.drawImage(stationery, 0, 0, null);
    }

    boolean hit(String id, int x, int y, int w, int h) {
        Rectangle area = new Rectangle(x, y, w, h);
        hits.add(new Hit(id, area));
        return area.contains(mouseX, mouseY);
    }

    /** 星芒标记主动作。次要操作只在悬停时提亮，不给插画叠加色板。 */
    void action(String id, String label, int cx, int cy, int width, boolean primary) {
        boolean over = hit(id, cx-width/2, cy-28, width, 56);
        int size = primary ? 27 : 24;
        Font f = face(label, display(size));
        while (size > 17 && g.getFontMetrics(f).stringWidth(label) > width - 40) {
            f = face(label, display(--size));
        }
        int star = primary || over ? 1 : 0;
        int offset = over ? -3 : 0;
        if (star == 1) {
            icon(Art.GLINT, cx - g.getFontMetrics(f).stringWidth(label)/2 - 12,
                    cy + offset, over ? 26 : 21);
        }
        align(label, cx + 9*star, cy + offset, f, over ? GREEN : primary ? RED : INK);
    }

    /** 装入专用的珐琅按钮原画，只有可执行操作才调用此方法。 */
    void button(String id, String label, String key, int x, int y, int width) {
        boolean hover = hit(id,x-width/2,y-30,width,60);
        int top = y - (hover ? 2 : 0);
        g.drawImage(art.buttons[hover?1:0],x-width/2,top-28,width,56,null);
        if (!key.isEmpty()) {
            sprite(art.buttons[hover?3:2],x-width/2+49,top,28);
            digits(key,x-width/2+49,top-1,16,INK);
        }
        brush(label,x+(key.isEmpty()?0:18),top-1,21,WHITE);
    }

    boolean over(int x,int y,int w,int h) {
        return mouseX>=x && mouseX<x+w && mouseY>=y && mouseY<y+h;
    }

    void link(String id, String label, int x, int y, int width, boolean light) {
        boolean over = hit(id, x, y, width, 40);
        center(label, x + width/2, y + (over ? 18 : 20), 17,
                over ? RED : light ? WHITE : INK, over);
    }

    void snow(int count) {
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(.50f));
        for (int i = 0; i < count; i++) {
            double t = time * (.017 + .01 * (i % 3));
            int x = Math.floorMod((int) (i*389L - t*.24 + 11*Math.sin(time / 1600.0 + i)), 1260) - 30;
            int y = (int) ((i*211L + t) % 880) - 40;
            sprite(art.details[3], x, y, 3 + i%5);
        }
        g.setComposite(old);
    }
}
