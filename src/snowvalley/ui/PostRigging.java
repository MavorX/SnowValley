package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGrip.*;
import static snowvalley.ui.PostGame.Motion.*;
import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;

import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import snowvalley.core.DeadLetter.Item;

/** 雾钟的吊轴、舌锤和两股织带共用一只吊环。摆角以吊轴为原点，长度用原画像素表示。 */
final class PostRigging {
    static final int PIN_X=465,PIN_Y=320;
    private static final int HINGE=63, ARM=106;
    private static final Color GOLD=new Color(0xf1a12c), COPPER=new Color(0xb96a14);
    private static final Color TWILL=new Color(0xf4411b), HEM=new Color(0x811e17);
    private static final Color STITCH=new Color(0xff8961);
    private final Strand shortEnd=new Strand(191),longEnd=new Strand(246);
    private long stepped=-1;
    private boolean forest;
    private int direction=1;
    double body,hammer,ringX,ringY;
    private double anchorX,anchorY;

    void tick(PostGame a) {
        if (a.view!=PostGame.View.ROOM||a.story==null||(a.story.here()!=PIER&&a.story.here()!=WOODS)) {
            stepped=-1;return;
        }
        boolean tree=a.story.here()==WOODS;
        if (forest!=tree) stepped=-1;
        forest=tree;
        if (!tree) pose(a);
        anchorX=tree?601:ringX;anchorY=tree?347:ringY+12;
        if (tree?a.is(SCARF):!a.is(TIED)&&a.motion!=LASH) {stepped=-1;return;}
        if (stepped<0||a.now-stepped>900||a.now<stepped) {
            stepped=a.now;
            shortEnd.reset(anchorX+8,anchorY,1);longEnd.reset(anchorX-8,anchorY,-1);
        }
        // 固定步长，绘制两段年代时也只推进一次。约束相邻节点的距离，不把织带拉成长橡皮筋。
        long begin=stepped;
        double startX=longEnd.x[0]+8,startY=longEnd.y[0];
        while (stepped+10<=a.now) {
            stepped+=10;
            double gust=73*Math.sin(stepped*.0015)+53*Math.sin(stepped*.0037);
            double tug=a.down("pull")&&a.drag?1:a.motion==STRIKE?1-ease(a.progress):0;
            double mx=a.down("pull")?a.mx:a.grip.x,my=a.down("pull")?a.my:a.grip.y;
            double start=a.down("pull")?a.my-a.dy:a.grip.y-a.grip.dy;
            double progress=(stepped-begin)/(double)(a.now-begin);
            double x=mix(startX,anchorX,progress),y=mix(startY,anchorY,progress);
            shortEnd.advance(x+8,y,1,gust,tug*.28,mx+23,my,start);
            longEnd.advance(x-8,y,-1,gust,tug,mx,my,start);
        }
        shortEnd.follow(anchorX+8,anchorY);
        longEnd.follow(anchorX-8,anchorY);
    }

    void strike(PostGrip grip) { direction=grip.from("pull")&&grip.dx < -20?-1:1; }

    private void pose(PostGame a) {
        boolean held=a.drag&&a.down("pull");
        double t=Math.max(0,(a.now-a.resonating)*.001);
        double side=Math.max(-1,Math.min(1,(held?a.dx:a.grip.dx)/158));
        double force=held?a.pull:a.grip.pull;
        double angle=-.21*side+.063*force, tongue=-.19*side-.15*force;
        if (a.motion==STRIKE) {
            double swing=ease(a.progress);
            body=mix(angle,-direction*.192,swing);
            hammer=mix(tongue,direction*.54,swing);
        } else if (held) {
            body=angle;hammer=tongue;
        } else if (a.grip.decay(a,"pull")>0) {
            body=angle*a.grip.decay(a,"pull");hammer=tongue*a.grip.decay(a,"pull");
        } else {
            body=-direction*.192*Math.exp(-1.72*t)*(Math.cos(9*t)+.22*Math.sin(9*t));
            hammer=direction*.54*Math.exp(-2.30*t)*Math.cos(15.8*t);
        }
        ringX=PIN_X-HINGE*Math.sin(body)-ARM*Math.sin(body+hammer);
        ringY=PIN_Y+HINGE*Math.cos(body)+ARM*Math.cos(body+hammer);
    }

    private static final class Strand {
        static final int N=17;
        final double[] x=new double[N+1],y=new double[N+1],px=new double[N+1],py=new double[N+1];
        final double length;
        Strand(double length){this.length=length;}
        void pin(double at,double height) {x[0]=at;y[0]=height;}
        void follow(double at,double height) {
            double dx=at-x[0],dy=height-y[0];
            if (Math.abs(dx)+Math.abs(dy)<.00001) return;
            for(int i=0;i<=N;i++) {x[i]+=dx;px[i]+=dx;y[i]+=dy;py[i]+=dy;}
        }
        void reset(double at,double height,int side) {
            pin(at,height);
            for(int i=1;i<=N;i++){
                double theta=side*(.07+.52*Math.exp(-i*.19));
                x[i]=px[i]=x[i-1]+length/N*Math.sin(theta);
                y[i]=py[i]=y[i-1]+length/N*Math.cos(theta);
            }
        }
        void advance(double at,double height,int side,double gust,double tug,double mx,double my,double gripY) {
            pin(at,height);
            for (int i=1;i<=N;i++) {
                double oldX=x[i],oldY=y[i];
                double bias=side*(65+322*Math.exp(-i*.25));
                double vx=oldX-px[i],vy=oldY-py[i];
                double drag=Math.min(.959,6.7/Math.max(.01,Math.hypot(vx,vy)));
                x[i]+=vx*drag+(gust+bias)*.0001;
                y[i]+=vy*drag+.215;
                px[i]=oldX;py[i]=oldY;
            }
            int grip=Math.max(4,Math.min(N,(int)Math.round((gripY-501)*N/length)));
            double ratio=Math.min(1,grip*length/N/Math.max(1,Math.hypot(mx-at,my-height)));
            for(int j=0;j<11;j++) {
                if (tug>0) {
                    x[grip]+=tug*.39*(at+(mx-at)*ratio-x[grip]);
                    y[grip]+=tug*.39*(height+(my-height)*ratio-y[grip]);
                }
                for(int i=1;i<=N;i++) {
                    double dx=x[i]-x[i-1],dy=y[i]-y[i-1];
                    double d=Math.max(.001,Math.hypot(dx,dy)),f=(1-length/(N*d))*(i==1?1:.5);
                    if(i>1){x[i-1]+=dx*f;y[i-1]+=dy*f;}
                    x[i]-=dx*f;y[i]-=dy*f;
                }
            }
            // 折弯半径大于布带半宽，最后一次投影同时恢复每节的原长。
            double prev=side*.28;
            for(int i=1;i<=N;i++) {
                double dx=x[i]-x[i-1],dy=y[i]-y[i-1];
                double angle=Math.atan2(dx,Math.max(2,dy));
                double limit=i==1?.55:.19;
                angle=Math.max(-1.13,Math.min(1.13,prev+Math.max(-limit,Math.min(limit,angle-prev))));
                x[i]=x[i-1]+length/N*Math.sin(angle);
                y[i]=y[i-1]+length/N*Math.cos(angle);
                prev=angle;
            }
        }

        void draw(PostInk k,boolean front,double unroll) {
            if (unroll<=.01) return;
            double[] lx=new double[N+1],rx=new double[N+1],ly=new double[N+1],ry=new double[N+1];
            double u=0,v=0;
            for (int i=0;i<=N;i++) {
                double part=i/(double)N;
                int prev=Math.max(0,i-1),next=Math.min(N,i+1);
                double dx=x[next]-x[prev],dy=y[next]-y[prev];
                double width=(13.5+4.3*Math.sin(part*4.1)+part*3.6)*(.64+.36*unroll);
                double f=width/Math.max(.01,Math.hypot(dx,dy));
                u=dy*f;v=-dx*f;
                double cx=mix(x[0],x[i],unroll),cy=mix(y[0],y[i],unroll);
                lx[i]=cx-u;rx[i]=cx+u;ly[i]=cy-v;ry[i]=cy+v;
            }
            Path2D fabric=new Path2D.Double(),fold=new Path2D.Double();
            fabric.moveTo(lx[0],ly[0]);fold.moveTo(lx[0],ly[0]);
            for(int i=1;i<=N;i++) {fabric.lineTo(lx[i],ly[i]);fold.lineTo(lx[i],ly[i]);}
            for(int i=N;i>=0;i--) {
                fabric.lineTo(rx[i],ry[i]);
                double r=.17+.11*Math.sin(i*.43+.7);
                fold.lineTo(mix(lx[i],rx[i],r),mix(ly[i],ry[i],r));
            }
            fabric.closePath();fold.closePath();
            k.paint(fabric,front?TWILL:RED,BLACK,2.7);
            k.paint(fold,front?RED:HEM,null,0);
            Shape mask=k.g.getClip();k.g.clip(fabric);
            for(int i=2;i<N-2;i++){
                k.line((int)rx[i]-3,(int)ry[i],(int)rx[i]-4,(int)ry[i]+5,1.3,front?STITCH:VERMILION);
            }
            for(int i=N-2;i<N;i++){
                k.line((int)lx[i],(int)ly[i],(int)rx[i],(int)ry[i],5.8*unroll,front?BRASS:GOLD);
            }
            k.g.setClip(mask);
            for(int i=0;i<8;i++) {
                double ratio=(i+.3)/8;
                int ex=(int)mix(lx[N],rx[N],ratio),ey=(int)mix(ly[N],ry[N],ratio);
                double amplitude=.62+((71*i)%7)*.055;
                int x1=ex+(int)(-v*amplitude+1.8*Math.sin(k.t*.003+i)),y1=ey+(int)(u*amplitude*unroll);
                k.line(ex,ey,x1,y1,3.9,BLACK);k.line(ex,ey,x1,y1,1.9,front?TWILL:RED);
            }
        }
    }

    void tree(PostInk k,PostGame a,boolean past) {
        shortEnd.draw(k,false,1);
        // 右股从枝后落下，积雪和枝梢遮住它的上沿。
        if(!a.is(SCARF)) {
            Shape mask=k.g.getClip();
            k.g.clip(path(566,307,652,298,647,348,620,351,599,354,570,363));
            k.g.drawImage(k.art.plate(past?"forest79":"forest"),0,0,W,H,null);
            k.g.setClip(mask);
        }
        longEnd.draw(k,true,1);
        AffineTransform save=k.g.getTransform();
        k.g.translate(601,345);k.g.rotate(-.245);
        k.poly(HEM,-11,-8,-4,-14,13,-11,18,-4,16,19,3,22,-5,14);
        k.outline(BLACK,2,-11,-8,-4,-14,13,-11,18,-4,16,19,3,22,-5,14);
        Path2D loop=new Path2D.Double();
        loop.moveTo(-28,32);loop.curveTo(-21,14,-23,-9,-7,-13);
        loop.curveTo(3,-16,12,-12,17,-10);loop.curveTo(10,-8,11,8,4,21);
        loop.lineTo(-3,36);
        k.paint(loop,TWILL,BLACK,2.5);
        k.poly(RED,-22,13,-18,0,-13,-8,3,-12,-10,-5,-16,18,-24,25);
        k.line(-6,-8,1,-9,1.5,STITCH);
        k.line(5,-3,1,10,1.2,STITCH);
        k.line(-1,16,-3,20,1.3,STITCH);
        k.g.setTransform(save);
    }

    /** 用钟两侧的山脊线和水平面补全被原画钟身遮住的背景，留出摆动空间。 */
    private static void clearHanger(PostInk k,boolean dark) {
        Shape clip=k.g.getClip();
        k.g.clip(path(426,309,499,309,500,353,514,365,522,416,548,448,547,476,
                485,477,485,507,445,508,441,476,386,475,385,449,408,416,416,363,427,353));
        k.g.setColor(new Color(dark?0x011d30:0x8db6a6));k.g.fillRect(383,308,169,202);
        k.poly(new Color(dark?0x03344c:0x609c90),382,378,550,354,554,449,380,450);
        k.poly(new Color(dark?0x001c2e:0x22656b),382,407,550,399,552,455,381,455);
        k.g.setColor(new Color(dark?0x012b40:0x66a497));k.g.fillRect(380,dark?453:452,173,56);
        k.g.setClip(clip);
    }

    void bell(PostInk k,PostGame a,boolean past) {
        clearHanger(k,past);
        double p=a.motion==LASH?a.progress:1;
        boolean tied=a.is(TIED)||a.motion==LASH;
        boolean moving=a.motion==LASH&&p<.43;
        double unroll=part(p,.30,1);
        if (tied) shortEnd.draw(k,false,unroll);
        // 固定的穿销在屋檐下。钟和舌锤是两段独立的刚体。
        k.line(464,300,465,321,15,BLACK);k.line(470,303,471,316,2.6,COPPER);
        AffineTransform tr=k.g.getTransform();
        k.g.translate(PIN_X,PIN_Y);k.g.rotate(body);
        k.ring(0,15,20,11,BLACK);
        k.g.setColor(past?BRASS:GOLD);k.stroke(3.6);k.g.drawArc(-19,-4,40,39,282,139);
        k.oval(0,141,76,15,new Color(0x031521));
        k.rim(0,141,75,14,2.8,BLACK);
        k.g.translate(0,HINGE);k.g.rotate(hammer);
        k.line(0,0,0,ARM-6,13,BLACK);
        k.line(3,59,3,ARM-8,3,COPPER);
        k.oval(0,79,12,14,BLACK);k.oval(3,79,8,11,COPPER);
        k.ring(0,ARM,12,8.5,BLACK);k.g.setColor(GOLD);k.stroke(3);
        k.g.drawArc(-12,ARM-13,26,26,267,148);
        k.g.setTransform(tr);
        k.g.translate(PIN_X,PIN_Y);k.g.rotate(body);
        Path2D dome=new Path2D.Double();
        dome.moveTo(-76,141);dome.curveTo(-73,120,-60,124,-54,99);
        dome.curveTo(-45,67,-56,29,0,29);
        dome.curveTo(55,29,43,70,54,100);
        dome.curveTo(61,124,75,122,76,141);
        dome.quadTo(1,121,-76,141);dome.closePath();
        k.paint(dome,BLACK,BLACK,3.8);
        Path2D shade=new Path2D.Double();
        shade.moveTo(-21,36);shade.curveTo(7,33,10,54,10,78);
        shade.curveTo(10,88,28,104,-8,108);shade.lineTo(2,112);
        shade.lineTo(-39,126);shade.quadTo(17,121,72,137);
        shade.curveTo(45,109,48,96,40,60);shade.quadTo(32,24,-21,36);
        k.paint(shade,GOLD,null,0);
        k.poly(COPPER,-29,122,19,111,45,110,58,124,28,119);
        if(past) {
            Path2D sun=new Path2D.Double();
            sun.moveTo(-2,34);sun.curveTo(38,39,24,93,44,102);
            sun.lineTo(50,105);sun.curveTo(36,63,45,32,-2,34);
            k.paint(sun,PAPER,null,0);
        }
        k.g.setColor(past?BRASS:COPPER);k.stroke(2.6);k.g.drawArc(-75,129,150,24,0,174);
        k.oval(0,29,16,6,BLACK);k.oval(4,27,10,2.6,GOLD);
        k.disk(0,0,9,BLACK);k.disk(2,1,5,COPPER);k.disk(3,0,2,BRASS);
        k.g.setTransform(tr);
        if (!tied) return;
        longEnd.draw(k,true,unroll);
        double tiedUp=part(p,.22,.52);
        if (tiedUp>0) {
            k.g.translate(ringX,ringY);k.g.scale(tiedUp,tiedUp);
            k.g.rotate(body+hammer);
            k.line(-3,2,-9,22,11,BLACK);k.line(-3,2,-9,22,7,RED);
            k.line(2,2,8,20,10,BLACK);k.line(2,2,8,20,7,TWILL);
            k.poly(HEM,-20,15,15,9,22,24,13,33,-15,29);
            k.outline(BLACK,2.5,-20,15,15,9,22,24,13,33,-15,29);
            k.poly(TWILL,-21,14,-9,9,18,15,14,29,-17,24);
            k.outline(BLACK,2.3,-21,14,-9,9,18,15,14,29,-17,24);
            k.line(-13,13,-3,14,1.8,STITCH);
            k.g.setTransform(tr);
        }
        if (moving) {
            boolean dragged=a.grip.from("carrySCARF");
            double slide=part(p,0,.40);
            int sx=dragged?(int)a.grip.x:slot(a,Item.SCARF),sy=dragged?(int)a.grip.y:873;
            int x=lerp(sx,(int)ringX,slide),y=lerp(sy,(int)ringY+20,slide);
            k.g.rotate(-.15*Math.sin(slide*Math.PI),x,y);
            k.prop(PostArt.SCARF,x,y,lerp(dragged?106:64,12,part(p,.20,.43)));
            k.g.setTransform(tr);
        }
    }

    double longestLink() {
        double ratio=0;
        for (Strand rope:new Strand[]{shortEnd,longEnd}) {
            for(int i=1;i<=Strand.N;i++) {
                double d=Math.hypot(rope.x[i]-rope.x[i-1],rope.y[i]-rope.y[i-1]);
                ratio=Math.max(ratio,d*Strand.N/rope.length);
            }
        }
        return ratio;
    }
}
