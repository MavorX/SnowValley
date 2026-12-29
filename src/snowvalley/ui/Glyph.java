package snowvalley.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** 同一套 24 单位线稿。状态图标跟随窗口分辨率绘制，按键和强调色与文字一致。 */
final class Glyph {
    static final int HEART=0, LEAF=1, COIN=2, MAP=3, BAG=4, MENU=5, SOUND=6, SILENT=7;
    static final int LETTER=8, BOOK=9, STAR=10, ARROW=11, CHECK=12, LOCK=13, COMPASS=14;
    static final int PIN=15, QUILL=16, PHOTO=17, SNOW=18, CUP=19, FIRE=20, PAW=21, STATS=22;
    static final int PINE=23, BELL=24, BACK=25, FLAG=26, DIAMOND=27, CROSS=28;

    private Glyph() {}

    static void spark(Graphics2D g,int x,int y,int r,Color c) {
        double v=r*.23;
        Path2D.Double s=new Path2D.Double();
        s.moveTo(x,y-r);
        s.curveTo(x+v,y-v,x+v,y-v,x+r*.86,y);
        s.curveTo(x+v,y+v,x+v,y+v,x,y+r);
        s.curveTo(x-v,y+v,x-v,y+v,x-r*.86,y);
        s.curveTo(x-v,y-v,x-v,y-v,x,y-r);
        g.setColor(c); g.fill(s);
    }

    private static Path2D.Double path(double... xy) {
        Path2D.Double p=new Path2D.Double();
        p.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2) { p.lineTo(xy[i],xy[i+1]); }
        return p;
    }

    static void draw(Graphics2D g,int type,int x,int y,int size,Color c) {
        AffineTransform before=g.getTransform();
        g.translate(x,y);
        g.scale(size/24.0,size/24.0);
        g.translate(-12,-12);
        g.setStroke(new BasicStroke(1.65f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(c);
        Path2D.Double p;
        switch (type) {
            case HEART:
                p=path(12,21);
                p.curveTo(10,19,2,14,2,8.5);
                p.curveTo(2,3,9,1,12,6.5);
                p.curveTo(15,1,22,3,22,8.5);
                p.curveTo(22,14,14,19,12,21); p.closePath();
                g.fill(p);
                break;
            case LEAF:
                p=path(5,19);
                p.curveTo(0,11,6,6,12,5);
                p.quadTo(18,4,21,1);
                p.curveTo(20,13,18,21,5,19);
                g.fill(p);
                g.drawLine(2,22,10,14);
                g.setColor(PaintKit.alpha(PaintKit.NIGHT,150));
                g.drawLine(6,18,16,9);
                break;
            case COIN:
                g.drawOval(2,2,20,20); spark(g,12,12,7,c); break;
            case MAP:
                g.draw(path(2,5,9,2.5,15.5,5.5,22,3,22,19,15.5,21.5,9,18.5,2,21,2,5));
                g.drawLine(9,3,9,18);g.drawLine(16,6,16,21);break;
            case BAG:
                g.drawRoundRect(2,6,20,15,4,4);g.draw(path(8,6,9,3,15,3,16,6));
                g.draw(path(2,10,5,13,10,13));g.draw(path(14,13,19,13,22,10));
                g.drawRoundRect(10,11,4,5,1,1);break;
            case MENU:
                g.drawLine(2,5,22,5);g.drawLine(2,12,22,12);g.drawLine(2,19,16,19);break;
            case SOUND: case SILENT:
                g.draw(path(2,9,6,9,12,4,12,20,6,15,2,15,2,9));
                if(type==SILENT) {
                    g.drawLine(16,9,22,15);g.drawLine(22,9,16,15);
                } else { g.drawArc(10,7,8,10,-53,106);g.drawArc(9,3,13,18,-48,96); }
                break;
            case LETTER:
                g.drawRoundRect(1,5,22,15,3,3);
                g.draw(path(2,6,12,13.5,22,6));
                g.drawLine(2,19,8,12);g.drawLine(22,19,16,12);break;
            case BOOK:
                p=path(12,21);p.quadTo(8,18,2,19);p.lineTo(2,4);
                p.quadTo(8,3,12,6);p.quadTo(16,3,22,4);
                p.lineTo(22,19);p.quadTo(16,18,12,21);g.draw(p);g.drawLine(12,6,12,21);break;
            case STAR:
                spark(g,12,12,12,c);break;
            case BACK: case ARROW:
                if(type==BACK) { g.rotate(Math.PI,12,12); }
                g.draw(path(13,5,21,12,13,19));g.drawLine(2,12,21,12);break;
            case CHECK:
                g.setStroke(new BasicStroke(2.4f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.draw(path(3,12,9,18,21,5));break;
            case CROSS:
                g.drawLine(5,5,19,19);g.drawLine(19,5,5,19);break;
            case LOCK:
                g.drawRoundRect(4,10,16,12,3,3);g.drawArc(7,2,10,11,0,180);
                g.drawLine(7,8,7,10);g.drawLine(17,8,17,10);g.drawLine(12,15,12,18);break;
            case COMPASS:
                g.drawOval(2,2,20,20);g.draw(path(7,17,10,10,17,7,14,14,7,17));
                g.fill(path(10,10,17,7,14,14)); break;
            case PIN:
                p=path(12,22);p.curveTo(10,19,4,14,4,9);p.curveTo(4,-1,20,-1,20,9);
                p.curveTo(20,14,14,19,12,22);g.draw(p);g.drawOval(9,6,6,6);break;
            case QUILL:
                p=path(5,18);p.curveTo(5,8,11,3,22,2);
                p.quadTo(20,8,17,11);p.lineTo(13,12);p.lineTo(16,13);
                p.quadTo(13,17,5,18);g.draw(p);g.drawLine(2,22,15,9);break;
            case PHOTO:
                g.drawRect(2,4,20,16);g.drawOval(14,7,4,4);
                g.draw(path(3,17,9,10,14,16,17,13,21,17));break;
            case SNOW:
                for(int i=0;i<6;i++) {
                    g.drawLine(12,1,12,12);g.draw(path(9,4,12,7,15,4));g.rotate(Math.PI/3,12,12);
                } break;
            case CUP:
                g.draw(path(3,9,18,9,17,17,14,20,7,20,4,17,3,9));g.drawArc(14,10,8,7,-80,185);
                g.drawLine(3,22,19,22);g.drawLine(8,3,8,6);g.drawLine(13,1,13,5);break;
            case FIRE:
                p=path(12,22);p.curveTo(1,22,1,10,8,7);p.quadTo(7,11,10,12);
                p.quadTo(15,7,11,1);p.curveTo(24,10,23,22,12,22);g.draw(p);
                p=path(12,15);p.curveTo(6,21,16,24,15,19);p.quadTo(15,17,12,15);g.fill(p);
                break;
            case PAW:
                g.fillOval(1,7,5,6);g.fillOval(6,2,5,7);g.fillOval(13,2,5,7);g.fillOval(18,7,5,6);
                p=path(4,18);p.quadTo(12,3,20,18);p.curveTo(20,25,14,19,12,20);
                p.curveTo(9,19,4,25,4,18);g.fill(p);break;
            case STATS:
                g.draw(path(4,3,4,21,21,21));g.drawLine(9,12,9,17);g.drawLine(14,7,14,17);g.drawLine(19,4,19,17);break;
            case PINE:
                g.draw(path(12,1,6,9,9,9,4,15,8,15,3,20,21,20,16,15,20,15,15,9,18,9,12,1));
                g.drawLine(12,20,12,23);break;
            case BELL:
                p=path(3,18);p.curveTo(7,14,3,5,12,4);p.curveTo(21,5,17,14,21,18);
                p.closePath();g.draw(p);g.drawLine(12,2,12,4);g.drawArc(9,17,6,5,195,150);break;
            case FLAG:
                g.draw(path(5,22,5,2,21,7,5,13));break;
            case DIAMOND:
                g.draw(path(12,1,22,12,12,23,2,12,12,1));spark(g,12,12,6,c);break;
            default: throw new IllegalArgumentException("Unknown symbol "+type);
        }
        g.setTransform(before);
    }
}
