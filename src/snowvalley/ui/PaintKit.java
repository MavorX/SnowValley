package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.GradientPaint;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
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

/** 界面的文字、分隔线、画幅和按钮统一在 800 高的逻辑画布上排版。 */
final class PaintKit {
    static final Color WHITE = new Color(0xfffbef), INK = new Color(0xf7f3e8);
    static final Color GOLD = new Color(0xffda98), MUTED = new Color(0xbdceda);
    static final Color GREEN = new Color(0x8be4cb), RED = new Color(0xff9f8a);
    static final Color NIGHT = new Color(0x061524), DEEP = new Color(0x07111d);
    static final Color LINE = new Color(0x55b9cad5,true);
    private static Font writing, body, strongFace, displayFace, figures, smallCaps;
    final int wing, left, right, width;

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

    PaintKit(Graphics2D g, Art art, long time, int mx, int my, List<Hit> hits, int wing) {
        this.wing=wing;
        left=-wing;
        right=1200+wing;
        width=right-left;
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

    static synchronized void loadType() {
        if (displayFace!=null) { return; }
        writing=typeface("LXGWWenKaiScreen.ttf");
        body=local("Microsoft YaHei UI",writing);
        strongFace=body.deriveFont(Font.BOLD);
        Font serif=local("Noto Serif SC",writing);
        displayFace=serif.deriveFont(Font.BOLD).deriveFont(Collections.singletonMap(TextAttribute.TRACKING,.062f));
        figures=local("Georgia",typeface("BreeSerif-Regular.ttf"));
        smallCaps=figures.deriveFont(Collections.singletonMap(TextAttribute.TRACKING,.23f));
    }

    private static Font local(String name,Font backup) {
        Font candidate=new Font(name,Font.PLAIN,20);
        return Font.DIALOG.equalsIgnoreCase(candidate.getFamily()) ? backup : candidate;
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

    static Font handwriting(int size) { return writing.deriveFont((float)size); }

    static Font display(int size) {
        return displayFace.deriveFont((float) size);
    }

    static Font font(int size, boolean strong) {
        return (strong?strongFace:body).deriveFont((float)size);
    }

    private static Font face(String s, Font f) {
        return f.canDisplayUpTo(s) == -1 ? f : writing.deriveFont(f.getSize2D());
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

    void script(String value,int x,int baseline,int size,Color color) {
        print(value,x,baseline,writing.deriveFont((float)size),color);
    }

    void caps(String value,int x,int baseline,int size,Color color) {
        print(value,x,baseline,smallCaps.deriveFont((float)size),color);
    }

    void spaced(String value,int x,int cy,int size,Color color) {
        align(value,x,cy,smallCaps.deriveFont((float)size),color);
    }

    int measure(String value,int size,boolean strong) {
        return g.getFontMetrics(face(value,font(size,strong))).stringWidth(value);
    }

    void rect(int x,int y,int w,int h,Color c) { g.setColor(c); g.fillRect(x,y,w,h); }

    void line(int x,int y,int tx,int ty,Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(x,y,tx,ty);
    }

    void fade(int x,int y,int w,int h,Color start,Color end,boolean across) {
        if (w<=0 || h<=0) { return; }
        g.setPaint(new GradientPaint(x,y,start,across?x+w:x,across?y:y+h,end));
        g.fillRect(x,y,w,h);
    }

    static Color alpha(Color c,int a) { return new Color(c.getRed(),c.getGreen(),c.getBlue(),Math.min(255,Math.max(0,a))); }

    void spark(int x,int y,int r,Color color) {
        Glyph.spark(g,x,y,r,color);
    }

    void gem(int x,int y,int r,Color color,boolean fill) {
        g.setColor(color);
        int[] xx={x,x+r,x,x-r}, yy={y-r,y,y+r,y};
        if(fill) { g.fillPolygon(xx,yy,4); }
        else { g.setStroke(new BasicStroke(1)); g.drawPolygon(xx,yy,4); }
    }

    void rule(int x,int y,int length) {
        gem(x+3,y,3,GOLD,true);
        fade(x+12,y,length-12,1,alpha(GOLD,156),alpha(GOLD,15),true);
    }

    void glyph(int type,int x,int y,int size,Color color) { Glyph.draw(g,type,x,y,size,color); }

    /** 覆盖画框，留出人物或文字所在的一侧，不把原画横向拉长。 */
    void cover(BufferedImage source,int x,int y,int w,int h,double alignX,double alignY) {
        double scale=Math.max(w/(double)source.getWidth(),h/(double)source.getHeight());
        int sw=(int)Math.round(w/scale), sh=(int)Math.round(h/scale);
        int sx=(int)Math.round((source.getWidth()-sw)*alignX), sy=(int)Math.round((source.getHeight()-sh)*alignY);
        g.drawImage(source,x,y,x+w,y+h,sx,sy,sx+sw,sy+sh,null);
    }

    void plain(BufferedImage source) {
        hits.clear();
        art.pages.draw(this,source,0,p->p.cover(source,left,0,width,800,.5,.5));
    }

    void background(BufferedImage source) {
        hits.clear();
        art.pages.draw(this,source,1,p->p.softBackdrop(source));
    }

    private void softBackdrop(BufferedImage source) {
        // 从同一场景的低分辨率层取柔焦底色，避免雪纹、窗棂与细字叠在一起。
        cover(art.detailLevel(source,64),left,0,width,800,.5,.5);
        Composite old=g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(.26f));
        cover(source,left,0,width,800,.5,.5);
        g.setComposite(old);
        fade(left,0,width,800,alpha(NIGHT,172),alpha(DEEP,229),false);
        fade(left,0,width,147,alpha(DEEP,117),alpha(DEEP,0),false);
    }

    void page(int scene,String label,String heading) {
        background(art.station(scene));
        caps(label,62,60,14,GOLD);
        title(heading,60,114,38,WHITE);
        line(62,145,1138,145,LINE);
        gem(64,145,3,GOLD,true);
    }

    void tab(String id,String label,int cx,int w,boolean current) {
        boolean hover=hit(id,cx-w/2,74,w,72);
        if (current) {
            fade(cx-w/2+4,77,w-8,68,alpha(GOLD,0),alpha(GOLD,29),false);
            rect(cx-w/2+4,144,w-8,2,GOLD);
            gem(cx,145,5,GOLD,true);
        }
        center(label,cx,105,21,current?GOLD:hover?WHITE:MUTED,current);
    }

    void frame(int x,int y,int w,int h,Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(1));
        g.draw(new Rectangle2D.Double(x+.5,y+.5,w-1,h-1));
    }

    /** 线框照片不能改变地标在原画中的相对位置。 */
    void plate(BufferedImage image,int x,int y,int w,int h,boolean hot) {
        cover(image,x,y,w,h,.5,.5);
        frame(x-4,y-4,w+8,h+8,alpha(hot?GOLD:MUTED,hot?235:104));
        for (int xx:new int[]{x-4,x+w+3}) {
            for (int yy:new int[]{y-4,y+h+3}) {
                line(xx,yy,xx+(xx<x?11:-11),yy,GOLD);
                line(xx,yy,xx,yy+(yy<y?11:-11),GOLD);
            }
        }
    }

    boolean hit(String id, int x, int y, int w, int h) {
        Rectangle area = new Rectangle(x, y, w, h);
        hits.add(new Hit(id, area));
        return area.contains(mouseX, mouseY);
    }

    void action(String id,String label,int cx,int cy,int w,boolean primary) {
        if(primary) { button(id,label,"",cx,cy,w); return; }
        boolean hot=hit(id,cx-w/2,cy-28,w,56);
        if(hot) { stroke(cx,cy,w,50,alpha(GOLD,23),alpha(GOLD,140)); }
        int size=20;
        while(size>15 && measure(label,size,false)>w-29) { size--; }
        center(label,cx,cy,size,hot?GOLD:INK,false);
    }

    private static Shape bevel(int cx,int cy,int w,int h) {
        int l=cx-w/2,r=cx+w/2,t=cy-h/2,b=cy+h/2,k=Math.min(9,h/5);
        Path2D shape=new Path2D.Double();
        shape.moveTo(l+k,t); shape.lineTo(r-k,t); shape.lineTo(r,t+k); shape.lineTo(r,b-k);
        shape.lineTo(r-k,b); shape.lineTo(l+k,b); shape.lineTo(l,b-k); shape.lineTo(l,t+k);
        shape.closePath();
        return shape;
    }

    void stroke(int cx,int cy,int w,int h,Color fill,Color border) {
        Shape shape=bevel(cx,cy,w,h);
        g.setColor(fill); g.fill(shape);
        g.setStroke(new BasicStroke(1)); g.setColor(border); g.draw(shape);
    }

    void keycap(String key,int x,int y,Color ink) {
        int w=Math.max(25,measure(key,14,false)+14);
        g.setColor(alpha(ink,126));
        g.setStroke(new BasicStroke(1.1f));
        g.drawRoundRect(x-w/2,y-12,w,24,6,6);
        center(key,x,y-1,14,ink,false);
    }

    void button(String id,String label,String key,int x,int y,int w) {
        boolean hot=hit(id,x-w/2,y-30,w,60);
        int cy=y-(hot?2:0);
        Shape body=bevel(x,cy,w,50);
        g.setPaint(new GradientPaint(x-w/2,cy-25,hot?WHITE:new Color(0xffe6b2),
                x+w/2,cy+25,hot?GOLD:new Color(0xe4b674)));
        g.fill(body);
        g.setColor(hot?WHITE:alpha(GOLD,158)); g.setStroke(new BasicStroke(1f));
        g.draw(bevel(x,cy,w+8,58));
        int size=20;
        while(size>15 && measure(label,size,true)>w-(key.isEmpty()?56:74)) { size--; }
        if(!key.isEmpty()) { keycap(key,x-w/2+33,cy,NIGHT); }
        else { spark(x-w/2+23,cy,6,alpha(NIGHT,155)); }
        center(label,x+(key.isEmpty()?0:12),cy-1,size,NIGHT,true);
        spark(x+w/2-23,cy,6,alpha(NIGHT,155));
    }

    boolean over(int x,int y,int w,int h) {
        return mouseX>=x && mouseX<x+w && mouseY>=y && mouseY<y+h;
    }

    void exit(String id,String label,String key) {
        int x=1140;
        boolean hot=hit(id,x-161,33,167,50);
        Color c=hot?GOLD:INK;
        right(label,x-60,64,17,c,false);
        keycap(key,x-22,57,c);
    }

    void toast(String value) {
        int w=Math.min(1100,measure(value,17,true)+56);
        stroke(600,762,w,42,alpha(NIGHT,247),alpha(GOLD,144));
        center(value,600,761,17,GOLD,true);
    }

    void displaySwitch(boolean active) {
        int x=right-126;
        boolean hot=hit("fullscreen",x-71,701,159,48);
        Color c=hot?GOLD:WHITE;
        stroke(x+9,725,157,41,alpha(DEEP,hot?207:145),alpha(c,hot?151:66));
        keycap("F11",x-32,725,c);
        center(active?"退出全屏":"全屏显示",x+35,724,16,c,false);
    }

    void snow(int count) {
        for (int i=0;i<count;i++) {
            double phase=(time*.00045+i*3.9);
            double speed=.013+.0043*(i%8);
            double t=time*speed;
            int x=Math.floorMod((int)(i*389L-t*.42+22*Math.sin(phase)),width+110)+left-55;
            int y=(int)((i*211L+t)%872)-36;
            int d=i%13==0?5:i%4==0?3:2;
            g.setColor(alpha(WHITE, (int)(110+60*Math.sin(phase*2.4))));
            g.fillOval(x,y,d,d);
        }
    }
}
