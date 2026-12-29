package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.TexturePaint;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/** 场景、前景、物件和拾取区域共用原画坐标。 */
final class PostInk implements AutoCloseable {
    static final int W=1672, H=941;
    static final Color INK=new Color(0x062737), BLACK=new Color(0x041e2b), DARK=new Color(0x001f30),
        BONE=new Color(0xffedcb), PAPER=new Color(0xffdfaa), BRASS=new Color(0xfcb846),
        SEPIA=new Color(0x72472b), RED=new Color(0x9e2918), VERMILION=new Color(0xe43818);
    static final double TAU=Math.PI*2;
    private static final Font ROMAN=new Font("Georgia",Font.PLAIN,25);
    final PaintKit p;
    final Graphics2D g;
    final PostArt art;
    final double u,top;
    final int mx,my;
    final long t;
    String hover="";
    int labelX,labelY;

    PostInk(PaintKit p,PostArt art) {
        this.p=p;this.art=art;
        u=p.width/(double)W;
        top=(800-H*u)/2;
        mx=(int)Math.round((p.mouseX-p.left)/u);
        my=(int)Math.round((p.mouseY-top)/u);
        t=p.time;
        g=(Graphics2D)p.g.create();
        g.translate(p.left,top);
        g.scale(u,u);
        g.clipRect(0,0,W,H);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
        stroke(2);
    }

    void base(String key) {
        BufferedImage image=art.plate(key);
        p.art.pages.draw(p,image,912,q->{
            q.g.setColor(new Color(0x031e2a));
            q.g.fillRect(q.left,0,q.width,800);
            int h=(int)Math.round(H*q.width/(double)W);
            q.g.drawImage(image,q.left,(800-h)/2,q.width,h,null);
        });
    }

    void closePlate(String key,int sx,int sy,int sw,int sh) {
        BufferedImage image=art.plate(key);
        p.art.pages.draw(p,image,913+sx,q->{
            q.g.setColor(new Color(0x101817));
            q.g.fillRect(q.left,0,q.width,800);
            int h=(int)Math.round(H*q.width/(double)W);
            q.g.drawImage(image,q.left,(800-h)/2,q.right,(800-h)/2+h,sx,sy,sx+sw,sy+sh,null);
        });
    }

    boolean hit(String id,int x,int y,int w,int h) {
        int x1=(int)Math.floor(p.left+x*u),y1=(int)Math.floor(top+y*u);
        int x2=(int)Math.ceil(p.left+(x+w)*u),y2=(int)Math.ceil(top+(y+h)*u);
        return p.hit(id,x1,y1,x2-x1,y2-y1);
    }

    boolean target(String id,int x,int y,int w,int h,String title,boolean help) {
        boolean hot=hit(id,x,y,w,h);
        if (hot) describe(title);
        if (help) {
            int cx=x+w/2,cy=y+h/2;
            disk(cx,cy,11,BLACK);
            ring(cx,cy,10,2,BONE);
            disk(cx,cy,4,BRASS);
        }
        return hot;
    }

    void describe(String s) { hover=s;labelX=mx;labelY=my; }
    void tooltip() {
        if (hover.isEmpty()||mx<0||my<0||mx>W||my>H) return;
        Font f=PaintKit.handwriting(25);
        int width=g.getFontMetrics(f).stringWidth(hover)+36;
        int x=Math.max(12,Math.min(W-width-12,labelX-width/2));
        int y=labelY>=90?labelY-67:labelY+34;
        tag(hover,x+width/2,y+21,f);
    }

    void tag(String s,int cx,int cy,Font f) {
        int w=g.getFontMetrics(f).stringWidth(s)+40,h=f.getSize()+19;
        int x=cx-w/2,y=cy-h/2;
        poly(rgba(DARK,235),x-4,y+1,x+w,y,x+w+2,y+h,x-2,y+h-1);
        line(x+2,y+4,x+2,y+h-5,1.6,rgba(BRASS,171));
        center(s,cx,cy+f.getSize()/3,f,BONE);
    }

    void stroke(double size) {
        g.setStroke(new BasicStroke((float)size,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
    }
    void line(int x,int y,int ex,int ey,double weight,Color ink) {
        stroke(weight);g.setColor(ink);g.drawLine(x,y,ex,ey);
    }
    void ring(int cx,int cy,int radius,double weight,Color ink) {
        stroke(weight);g.setColor(ink);g.drawOval(cx-radius,cy-radius,radius*2,radius*2);
    }
    void disk(int cx,int cy,int radius,Color ink) {
        g.setColor(ink);g.fillOval(cx-radius,cy-radius,radius*2,radius*2);
    }
    void oval(double x,double y,double rx,double ry,Color ink) {
        g.setColor(ink);g.fill(new Ellipse2D.Double(x-rx,y-ry,rx*2,ry*2));
    }
    void rim(double x,double y,double rx,double ry,double weight,Color ink) {
        stroke(weight);g.setColor(ink);g.draw(new Ellipse2D.Double(x-rx,y-ry,rx*2,ry*2));
    }
    void paint(Shape shape,Color fill,Color edge,double weight) {
        if (fill!=null) { g.setColor(fill);g.fill(shape); }
        if (edge!=null) { stroke(weight);g.setColor(edge);g.draw(shape); }
    }
    void poly(Color ink,int... points) {
        g.setColor(ink);g.fill(path(points));
    }
    void outline(Color ink,double weight,int... points) {
        stroke(weight);g.setColor(ink);g.draw(path(points));
    }
    static Path2D path(int... points) {
        Path2D shape=new Path2D.Double();
        shape.moveTo(points[0],points[1]);
        for (int i=2;i<points.length;i+=2) shape.lineTo(points[i],points[i+1]);
        shape.closePath();
        return shape;
    }

    /** 用书页本身的纸纹做信纸，短边轻微不齐。 */
    void paper(int x,int y,int w,int h) {
        Shape paper=path(x,y+2,x+w/3,y-1,x+w-2,y,x+w+1,y+h-3,x+w/2,y+h,x,y+h-1,x+2,y+h/4);
        g.translate(9,12);g.setColor(rgba(BLACK,190));g.fill(paper);g.translate(-9,-12);
        Paint old=g.getPaint();
        g.setPaint(new TexturePaint(art.paper(),new Rectangle(x,y,w,h)));
        g.fill(paper);g.setPaint(old);
        g.setColor(BLACK);stroke(2.3);g.draw(paper);
    }

    void print(String s,int x,int y,Font font,Color ink) {
        g.setColor(ink);
        g.setFont(font.canDisplayUpTo(s)<0?font:PaintKit.handwriting(font.getSize()));
        g.drawString(s,x,y);
    }
    void center(String s,int x,int y,Font font,Color ink) {
        print(s,x-g.getFontMetrics(font).stringWidth(s)/2,y,font,ink);
    }
    void hand(String s,int x,int y,int size,Color ink) { print(s,x,y,PaintKit.handwriting(size),ink); }
    void title(String s,int x,int y,int size,Color ink) { center(s,x,y,PaintKit.display(size),ink); }
    void middle(String s,int x,int y,int size,Color ink) { center(s,x,y,PaintKit.handwriting(size),ink); }
    void latin(String s,int x,int y,int size,Color ink) { center(s,x,y,roman(size),ink); }
    static Font roman(int size) { return ROMAN.deriveFont((float)size); }

    void image(BufferedImage image,int cx,int cy,int width) {
        int height=(int)Math.round((double)image.getHeight()*width/image.getWidth());
        g.drawImage(image,cx-width/2,cy-height/2,width,height,null);
    }
    void prop(int i,int x,int y,int size) {
        BufferedImage im=art.item(i);
        int w=(int)Math.round(size*Math.min(1.0,im.getWidth()/(double)im.getHeight()));
        // 旋转会改变每个轴在屏幕上的投影，但轴本身的长度并不会随角度缩短。
        AffineTransform view=g.getTransform();
        double scale=Math.hypot(view.getScaleX(),view.getShearY());
        image(p.art.detailLevel(im,size*scale),x,y,w);
    }
    void shade(int index,int x,int y,int size,double opacity) {
        BufferedImage im=art.shade(index);
        int w=(int)Math.round(size*Math.min(1,im.getWidth()/(double)im.getHeight()));
        Composite old=tint(opacity);
        image(im,x,y,w);g.setComposite(old);
    }
    void dateMark(int x,int y,int diameter,int year,double angle,boolean waves) {
        AffineTransform save=g.getTransform();
        g.translate(x,y);g.rotate(angle);g.scale(diameter/200.,diameter/200.);
        Color stamp=rgba(RED,227);
        ring(0,0,95,4.5,stamp);
        ring(0,0,86,1.9,stamp);
        line(-82,-23,82,-23,3,stamp);line(-82,23,82,23,3,stamp);
        latin(year+".12.24",0,10,31,stamp);
        title("雪 谷",0,-40,31,stamp);
        middle("湖岸邮路",0,58,23,stamp);
        if (waves) for (int j=-2;j<=2;j++) {
            Path2D wave=new Path2D.Double();
            wave.moveTo(94,j*16);
            wave.curveTo(150,j*16-25,163,j*16+23,220,j*16-1);
            stroke(2.5);g.setColor(stamp);g.draw(wave);
        }
        g.setTransform(save);
    }

    void chevron(int x,int y,int sign,int r,Color color) {
        int delta=r*sign;
        poly(color,x-delta/2,y-r,x+delta/2+sign*3,y,x-delta/2,y+r,x-delta/2,y+r-5,
                x+delta/2-sign*5,y,x-delta/2,y-r+5);
    }
    Composite tint(double a) {
        Composite old=g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive((float)clamp(a)));
        return old;
    }
    static Color rgba(Color c,int a) { return new Color(c.getRed(),c.getGreen(),c.getBlue(),Math.max(0,Math.min(255,a))); }
    static double clamp(double k) { return Math.max(0,Math.min(1,k)); }
    static double ease(double k) { k=clamp(k);return k*k*(3-2*k); }
    static int lerp(int a,int b,double k) { return (int)Math.round(a+(b-a)*k); }
    @Override public void close() { g.dispose(); }
}
