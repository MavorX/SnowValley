package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/** 墨迹有自己的透明层。擦拭沿实际的鼠标轨迹露出纸上的字。 */
final class PostBlot {
    private BufferedImage ink;
    private long page=-1;
    private int prevX=-1,prevY;
    private void spill() {
        ink=new BufferedImage(540,480,BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g=ink.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Random rnd=new Random(7241);
        for (int j=0;j<6;j++) {
            Path2D shape=new Path2D.Double();
            for (int i=0;i<213;i++) {
                double t=2*Math.PI*i/213;
                double r=.91+.05*Math.sin(t*9.5+j)+.054*Math.cos(t*7)+.067*rnd.nextDouble();
                double x=270+Math.copySign(Math.pow(Math.abs(Math.cos(t)),.47)*249,Math.cos(t))*r;
                double y=180+Math.copySign(Math.pow(Math.abs(Math.sin(t)),.48)*155,Math.sin(t))*r;
                if (i==0) shape.moveTo(x,y);else shape.lineTo(x,y);
            }
            shape.closePath();
            g.setColor(new Color(31+j*2,54+j*2,52+j*3,134));
            g.fill(shape);
        }
        for (int i=0;i<4800;i++) {
            int x=rnd.nextInt(530),y=rnd.nextInt(386);
            int r=rnd.nextDouble()<.034?rnd.nextInt(6)+1:1;
            boolean salt=x>61&&x<473&&y>51&&y<317&&rnd.nextDouble()<.43;
            g.setColor(salt?new Color(243,209,151,45):new Color(26,37,39,50+rnd.nextInt(65)));
            g.fillOval(x,y,r,r);
        }
        for (int i=0;i<16;i++) {
            int r=2+rnd.nextInt(11);
            g.fillOval(30+rnd.nextInt(431),324+rnd.nextInt(119),r,r);
        }
        g.dispose();
    }
    void wipe(int x,int y) {
        if (ink==null) return;
        Graphics2D g=ink.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        for (int n=0;n<4;n++) {
            g.setComposite(AlphaComposite.DstOut.derive(.35f+n*.18f));
            g.setStroke(new BasicStroke(131-n*16,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.drawLine(prevX<0?x:prevX,prevX<0?y:prevY,x,y);
        }
        prevX=x;prevY=y;g.dispose();
    }
    void paint(PostInk k,PostGame a) {
        if (ink==null||page!=a.entered) {page=a.entered;prevX=-1;spill();}
        if (!a.drag) prevX=-1;
        double remaining=a.motion==PostGame.Motion.WIPE?1-PostInk.ease(a.progress):1;
        Composite saved=k.tint((1-.51*a.rub)*remaining);
        k.g.drawImage(ink,880,228,null);
        k.g.setComposite(saved);
    }
}
