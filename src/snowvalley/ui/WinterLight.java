package snowvalley.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

import snowvalley.core.PostRoute;

/** 光斑按需缩放，闪光和微光不需要逐帧修改原图。 */
final class WinterLight {
    private static final BufferedImage WARM=light(0xffb651), COOL=light(0x85ffeb);
    private static final Color PEARL=new Color(0xfff4bc);
    private static final int[] FESTOON={
        1204,227, 1184,323, 1248,330, 1163,374, 1287,398, 1104,428, 1190,455,
        1147,506, 1311,484, 1212,539, 291,251, 377,251, 750,347, 1392,723
    };
    private WinterLight() {}

    private static BufferedImage light(int rgb) {
        BufferedImage img=new BufferedImage(192,192,BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g=img.createGraphics();
        Color c=new Color(rgb);
        g.setPaint(new RadialGradientPaint(96,96,96,new float[]{0,.14f,.42f,1},
            new Color[]{PaintKit.alpha(c,156),PaintKit.alpha(c,90),PaintKit.alpha(c,33),PaintKit.alpha(c,0)}));
        g.fillRect(0,0,192,192);g.dispose();
        return img;
    }

    static void glow(Graphics2D g,int x,int y,int w,int h,boolean gold) {
        g.drawImage(gold?WARM:COOL,x-w/2,y-h/2,w,h,null);
    }

    /** 引灯照在实际的通路上，跟着拱形冰缝穿过湖面。 */
    static BufferedImage pathAcross(BufferedImage original) {
        BufferedImage scene=new BufferedImage(1536,1024,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=scene.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(original,0,0,null);
        Path2D curve=new Path2D.Double();
        curve.moveTo(231,447);curve.curveTo(521,476,790,513,993,413);
        for (int w:new int[]{42,25,15,6,2}) {
            g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setColor(new Color(255,213,119,Math.min(200,460/w)));
            g.draw(curve);
        }
        for(int i=0;i<=18;i++) {
            double a=i/18.0, b=1-a;
            int x=(int)(231*b*b*b+3*521*a*b*b+3*790*a*a*b+993*a*a*a);
            int y=(int)(447*b*b*b+3*476*a*b*b+3*513*a*a*b+413*a*a*a);
            glow(g,x,y,92,64,true);
            Glyph.spark(g,x,y,i%3==0?10:5,PEARL);
        }
        // 引灯在冰面上，旗子和木桩在它的前面。
        java.awt.Polygon flag=new java.awt.Polygon(new int[]{633,641,744,652,649,637},
                new int[]{430,428,461,490,522,522},6);
        g.setClip(flag);
        g.drawImage(original,0,0,null);
        g.dispose();
        return scene;
    }

    static void scene(PaintKit p,int area,PostRoute route) {
        double t=p.time*.001;
        Graphics2D g=p.g;
        if(area==0) {
            glow(g,205,477,(int)(132+7*Math.sin(5*t)),126,true);
            glow(g,344,176,(int)(181+9*Math.sin(1.9*t)),168,true);
            if(route.acquired()>0) { glow(g,343,347,130,155,true); }
            for(int i=0;i<FESTOON.length;i+=2) {
                int x=FESTOON[i],y=FESTOON[i+1];
                double a=Math.pow(Math.max(0,Math.cos(t*1.8+i*3.33)),5);
                if(a>.02) {
                    glow(g,x,y,28,28,true);
                    p.spark(x,y,(int)(3+a*(i==0?21:8)),PaintKit.alpha(PEARL,(int)(198*a)));
                }
            }
            if(route.lit()) {
                for (int i=0;i<24;i++) {
                    int x=870+i*16, y=93+(int)(38*Math.sin(i*.2+t*.38));
                    p.spark(x,y,2+i%4,PaintKit.alpha(PEARL,(int)(105+88*Math.sin(t*2.1+i))));
                }
            }
        } else if(area==1) {
            glow(g,345,460,157,143,true);
            glow(g,486,428,92,110,true);
            shimmer(p,1065,664,207,57,t);
            if(route.stoneOpen()) {
                glow(g,596,391,(int)(146+14*Math.sin(t*8)),149,true);
                embers(p,596,395);
            }
        } else {
            glow(g,160,419,107,106,true);
            glow(g,1340,369,124,119,true);
            shimmer(p,737,567,415,195,t);
            if(route.lit()) { glow(g,1243,124,(int)(265+33*Math.sin(t*2)),212,true); }
        }
    }

    private static void shimmer(PaintKit p,int x,int y,int w,int h,double t) {
        for (int i=0;i<32;i++) {
            double z=Math.cos(i*12.3+t*.92);
            if(z<.77) { continue; }
            int sx=x+(int)(w*Math.sin(i*54.86)), sy=y+(int)(h*Math.cos(i*83.18));
            p.spark(sx,sy,3+i%5,new Color(199,246,255,(int)(645*(z-.77))));
        }
    }

    static void embers(PaintKit p,int x,int y) {
        for(int i=0;i<14;i++) {
            double age=(p.time*.00045+i*.37)%1;
            int dx=(int)(8*Math.sin(i*3.2+age*7)+age*(i-5)*4);
            p.g.setColor(new Color(255,192,80,(int)(236*(1-age))));
            p.g.fillOval(x+dx,(int)(y-100*age),2+i%2,3);
        }
    }
}
