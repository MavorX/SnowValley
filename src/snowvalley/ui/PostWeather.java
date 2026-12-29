package snowvalley.ui;

import static snowvalley.ui.PostInk.*;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/** 只在玻璃、水面和天空的遮挡范围内绘制。所有位置根据场景时间计算。 */
final class PostWeather {
    private PostWeather() {}
    private static int sample(int i,int salt) {
        int n=0x54162b^(i+1148)*1253+salt*3281327;
        n^=n<<13;n^=n>>>17;n^=n<<5;
        return n&65535;
    }
    private static double mod(double x,double size) { return x-size*Math.floor(x/size); }
    static void snow(PostInk k,int x,int y,int w,int h,int count,int scale) {
        Shape save=k.g.getClip();
        k.g.clipRect(x,y,w,h);
        for (int i=0;i<count;i++) {
            int size=1+sample(i,2)%scale;
            double speed=(.025+size*.012)*(1+(sample(i,7)%15)/30.);
            double a=x-7+mod(sample(i,1)+k.t*speed*.48+11*Math.sin(k.t/1760.+i),w+10);
            double b=y-5+mod(sample(i,8)+k.t*speed,h+9.);
            k.g.setColor(rgba(BONE,100+sample(i,4)%114));
            if (size<=2) k.g.fill(new Rectangle2D.Double(a,b,size,size));
            else k.g.fillOval((int)a,(int)b,size,size+1);
        }
        k.g.setClip(save);
    }
    static void birds(PostInk k,int x,int y,int width,int count,double speed) {
        for (int i=0;i<count;i++) {
            double t=k.t/260.;
            double center=x+mod(k.t*speed+i*40,width);
            int cx=(int)center,cy=(int)(y+Math.sin(t*.25+i*.16)*14+Math.abs(count/2-i)*11+(i%3)*5);
            int n=7+(i%3),swing=(int)(Math.sin(t+i*.72)*5);
            Path2D wing=new Path2D.Double();
            wing.moveTo(cx-n,cy-2-swing);
            wing.quadTo(cx-n*.33,cy-4,cx,cy+1);
            wing.quadTo(cx+n*.3,cy-6,cx+n,cy-4-swing);
            double fade=Math.min(1,Math.min(center-x,x+width-center)/80.);
            k.g.setColor(rgba(INK,(int)(210*fade)));
            k.g.setStroke(new BasicStroke(1.55f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            k.g.draw(wing);
        }
    }
    static void water(PostInk k,int x,int y,int w,int h,int count) {
        for (int i=0;i<count;i++) {
            int yy=y+sample(i,33)%h;
            double f=k.t*.00083+sample(i,12);
            int a=sample(i,11)%w,xx=(int)(x+a+12*Math.sin(f*.73));
            int len=(int)((13+sample(i,2)%61)*(.55+.44*Math.cos(f*.9)));
            int alpha=(int)((i%4==0?96:145)*Math.pow(Math.sin(f),2));
            k.line(xx-len/2,yy,xx+len/2,yy,.75+(yy-y)/(double)h,
                rgba(i%4==0?INK:BONE,alpha));
        }
    }
    static void rings(PostInk k,int cx,int cy,int size,double progress,Color color) {
        for (int j=0;j<4;j++) {
            double t=progress-.09*j;
            if (t<0||t>=1) continue;
            int w=(int)(size*Math.sqrt(t)),h=(int)(w*.17);
            k.g.setColor(rgba(color,(int)((1-t)*168)));
            k.stroke(2.4-1.3*t);
            k.g.drawArc(cx-w,cy-h,w*2,h*2,5+j*17,123+j*15);
            k.g.drawArc(cx-w,cy-h,w*2,h*2,185+j*9,139);
        }
    }
    static void blink(PostInk k,int x,int y,int size,boolean red) {
        double t=Math.max(0,Math.sin(k.t/674.));
        double a=Math.pow(t,9);
        if (a<.004) return;
        Color c=red?new Color(0xef502b):BONE;
        k.disk(x,y,size*3,rgba(c,(int)(39*a)));
        k.disk(x,y,size,rgba(c,(int)(240*a)));
        k.line(x-size*3,y,x+size*3,y,1.3,rgba(c,(int)(218*a)));
    }
    static void bubbles(PostInk k,int left,int width,int count) {
        for (int i=0;i<count;i++) {
            double t=k.t*(.045+sample(i,6)%81/1000.);
            int y=(int)(H+15-mod(t+sample(i,27),H+28));
            int x=(int)(left+sample(i,17)%width+11.*Math.sin(i+y/63.));
            int r=2+sample(i,39)%7;
            int a=64+sample(i,11)%86;
            k.ring(x,y,r,1.1,rgba(PAPER,a));k.disk(x-r/3,y-r/2,Math.max(1,r/5),rgba(BONE,a+22));
        }
    }
    static void steam(PostInk k,int cx,int cy,int width) {
        for (int i=0;i<3;i++) {
            double life=mod(k.t/3150.+i/3.0,1);
            int y=cy-(int)(life*65),x=cx+(int)(width*Math.sin(life*5.6+i)*.3);
            Path2D curl=new Path2D.Double();
            curl.moveTo(x-3,y);
            curl.curveTo(x+width,y-12,x-width,y-20,x+4,y-34);
            k.g.setColor(rgba(BONE,(int)(Math.sin(life*Math.PI)*130)));
            k.stroke(1.6);k.g.draw(curl);
        }
    }
    static void waterline(PostInk k,double amount,Color tint,boolean fill) {
        int y=(int)(H-(H+40)*amount+20);
        Path2D path=new Path2D.Double();
        path.moveTo(-2,H+1);
        for (int i=-2;i<=W+10;i+=6) {
            double offset=5*Math.sin(i*.031+k.t*.004)+4*Math.sin(i*.015-k.t*.003);
            path.lineTo(i,y+offset);
        }
        path.lineTo(W+2,H+1);
        if (fill) {k.g.setColor(tint);k.g.fill(path);}
        else k.g.clip(path);
    }
    static void dive(PostInk k,PostGame game) {
        if (game.motion==PostGame.Motion.DIVE) {
            waterline(k,ease(game.progress),new Color(0x112f2d),true);
            Composite old=k.tint(game.progress);
            bubbles(k,0,W,43);k.g.setComposite(old);
        } else if (game.now-game.passage<990) {
            double power=ease((game.now-game.passage)/990.);
            k.g.setColor(rgba(new Color(0x112f2d),(int)((1-power)*255)));
            k.g.fillRect(0,0,W,H);
            Composite old=k.tint(1-power);
            bubbles(k,0,W,52);k.g.setComposite(old);
        }
    }
}
