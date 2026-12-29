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
        // 洇开的鱼腹盖住名字，眼、鳍与碎墨也都能被手势抹掉。
        Color deep=PostInk.INK;
        Path2D fish=new Path2D.Double();
        fish.moveTo(9,106);
        fish.curveTo(68,43,197,21,313,46);
        fish.lineTo(375,18);
        fish.lineTo(364,57);
        fish.curveTo(405,60,446,74,471,87);
        fish.lineTo(531,39);
        fish.quadTo(535,112,516,130);
        fish.lineTo(532,207);
        fish.lineTo(466,183);
        fish.curveTo(388,230,284,244,202,227);
        fish.lineTo(134,271);
        fish.lineTo(152,217);
        fish.curveTo(87,201,33,171,15,141);
        fish.lineTo(63,137);
        fish.closePath();
        g.setColor(deep);g.fill(fish);
        g.setClip(fish);
        g.setColor(new Color(0x103c49));
        g.fill(PostInk.path(130,213,205,201,224,222,184,261,135,272));
        g.fill(PostInk.path(322,43,373,24,359,51));
        g.setColor(PostInk.BRASS);g.fillOval(64,100,21,21);
        g.setColor(deep);g.fillOval(69,104,12,12);
        g.setColor(PostInk.PAPER);g.setStroke(new BasicStroke(3.3f));
        g.drawArc(59,82,91,92,-62,111);
        g.setClip(null);
        Random drops=new Random(7241);
        for (int i=0;i<35;i++) {
            int x=44+drops.nextInt(401),y=203+drops.nextInt(78);
            int r=2+drops.nextInt(7);
            g.setColor(deep);g.fillOval(x,y,r,r);
        }
        g.setStroke(new BasicStroke(2.7f));
        g.drawOval(28,67,15,15);g.drawOval(17,42,10,10);
        g.fillOval(45,35,5,5);
        g.fill(PostInk.path(345,222,355,261,363,237,359,219));
        g.fillOval(348,268,9,13);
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
