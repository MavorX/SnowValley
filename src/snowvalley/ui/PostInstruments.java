package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGrip.*;
import static snowvalley.ui.PostGame.Motion.*;
import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.ui.PostWeather.*;
import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import snowvalley.core.DeadLetter.Item;

/** 轴的位置也是手势计算的原点，固定件和转动件分层绘制。 */
final class PostInstruments {
    private static final Color OCHRE=new Color(0xb56317), COPPER=new Color(0xe38d24);
    private static final Color HOT=new Color(0xff6821), RED_GLASS=new Color(0xcd2917);
    private static final Color LIGHT=new Color(0xffd578), SHADE=new Color(0x55271b);
    private static final Color GLASS=new Color(0x346c70);
    private static final int X=836,Y=349;
    private PostInstruments() {}

    static void windKey(PostInk k,PostGame a,boolean ready) {
        AffineTransform tr=k.g.getTransform();
        k.g.translate(CLOCK_X,CLOCK_Y);
        k.oval(3,5,28,26,rgba(SEPIA,86));
        k.disk(0,0,27,BLACK);k.disk(0,0,24,COPPER);k.ring(0,0,21,1.6,LIGHT);
        k.disk(0,0,18,SEPIA);
        k.poly(BLACK,-11,-11,11,-11,11,11,-11,11);
        k.line(-10,11,10,11,2.6,BRASS);k.line(11,9,11,-8,1.6,LIGHT);
        if (!ready) { k.g.setTransform(tr);return; }
        double lift=a.motion==WIND||a.down("wind")?0:1-part(a.now-a.entered,25,340);
        double angle=a.rotation();
        k.g.rotate(angle);
        k.poly(BRASS,-9,-9,9,-9,9,9,-9,9);
        k.g.rotate(-angle);
        k.line(0,0,0,10,20,BLACK);k.line(-2,0,-2,10,13,OCHRE);
        k.g.translate(0,9-24*lift);
        k.g.scale(1+lift*.14,.94+lift*.16);
        AffineTransform base=k.g.getTransform();
        for(int pass=0;pass<3;pass++) {
            k.g.setTransform(base);
            k.g.translate(pass==0?10+lift*23:0,pass==0?12+lift*34:pass==1?5:0);
            k.g.rotate(angle);
            Color color=pass==0?rgba(SEPIA,72):pass==1?BLACK:BRASS;
            double width=pass==1?21:pass==0?19:13;
            k.line(-31,0,31,0,width*1.43,color);
            for(int d:new int[]{-1,1}) {
                k.rim(d*53,0,32,31,width,color);
                if(pass==2) {
                    k.g.setColor(OCHRE);k.stroke(5);
                    k.g.drawArc(d*53-32,-31,64,62,(int)Math.toDegrees(angle)+200,123);
                    k.g.setColor(LIGHT);k.stroke(3.3);
                    k.g.drawArc(d*53-35,-34,70,68,57+(int)Math.toDegrees(angle),82);
                }
            }
            k.disk(0,0,pass==1?24:20,color);
            k.line(0,-13,0,-32,pass==1?15:9,color);
            k.disk(0,-34,pass==1?12:8,color);
            k.disk(-11,-25,pass==1?10:6,color);k.disk(11,-25,pass==1?10:6,color);
        }
        k.ring(0,0,15,2.8,SEPIA);k.disk(0,0,9,BLACK);k.disk(0,0,6,COPPER);
        k.line(-3,0,3,0,2,BLACK);
        k.g.setTransform(tr);
    }

    static void lantern(PostInk k,PostGame a) {
        // 灯片离开后还能透过提灯看见背板和灯芯，外框和固定扣留在原处。
        AffineTransform t=k.g.getTransform();
        k.g.translate(1264,309);
        k.disk(0,0,26,BLACK);k.disk(0,0,23,SEPIA);
        if (!a.is(FILTER)) {
            k.disk(0,0,22,RED_GLASS);k.disk(1,-1,20,VERMILION);
            k.poly(HOT,-8,18,12,-14,17,-9,19,3,14,11,8,16);
            k.g.setColor(LIGHT);k.stroke(2.4);k.g.drawArc(-17,-17,34,34,100,49);
            k.line(-15,-4,-16,-1,1.4,PAPER);
        } else {
            k.disk(0,0,21,new Color(0x794225));
            k.line(1,15,1,-3,2.1,BLACK);
            k.oval(0,16,9,6,OCHRE);k.line(-7,12,7,12,3,BLACK);
            k.ring(0,0,20,2.25,COPPER);
            k.poly(rgba(LIGHT,111),-18,3,-15,-9,-5,-16,-2,-16,-15,8);
        }
        k.line(-21,-24,21,-24,3.3,BLACK);k.line(-19,24,19,24,3.4,BLACK);
        for(int d:new int[]{-1,1}) {
            k.line(23*d,-4,23*d,4,5.4,BLACK);
            k.line(23*d,-3,23*d,3,2.4,BRASS);
        }
        k.g.setTransform(t);
    }

    static double aperture(PostGame a) {
        if(a.is(BEAM)) return 1;
        return a.is(FITTED)?part(Math.abs(a.rotation())/TAU,.035,.95):0;
    }

    private static void beam(PostInk k,double light,boolean night) {
        if (light<.01) return;
        int extent=(int)(161*light);
        // 光束从透镜背后穿向左窗。留出铜架、窗棂和望远镜的遮挡。
        Shape clip=k.g.getClip();
        Path2D gaps=new Path2D.Double();
        int[] panes={0,48,57,132,151,255,270,366,394,496,507,608,650,716,747,832};
        for (int i=0;i<panes.length;i+=2) {
            int x1=panes[i],x2=panes[i+1];
            gaps.append(path(x1,158,x2,158,x2,534,x1,534),false);
        }
        k.g.clip(gaps);
        k.poly(rgba(VERMILION,(int)((night?105:75)*light)),X,Y-18,0,Y-extent-16,0,Y+extent+9,X,Y+19);
        k.poly(rgba(LIGHT,(int)(81*light)),X,Y-10,0,Y-extent/2,0,Y+extent/2,X,Y+9);
        k.line(0,Y-extent-15,X,Y-18,1.4,rgba(HOT,(int)(139*light)));
        k.line(0,Y+extent+7,X,Y+19,1.5,rgba(HOT,(int)(119*light)));
        k.g.setClip(clip);
        // 望远镜和黄铜压条在光路前面。
        k.g.clip(path(174,479,202,464,337,421,364,419,366,459,309,474,298,500,280,512,
                279,536,305,538,308,565,218,566,234,532,254,528,249,511,223,489,188,502));
        k.g.drawImage(k.art.plate(night?"tower79":"tower"),0,0,W,H,null);
        k.g.setClip(clip);
    }

    static void mechanism(PostInk k,PostGame a,boolean night) {
        double drive=a.rotation();
        double light=aperture(a);
        beam(k,light,night);
        // 光束从灯芯向外散射，菲涅尔环在铜条后面吃到反光。
        Shape clip=k.g.getClip();
        Path2D panes=new Path2D.Double();
        for (int x:new int[]{651,745,953}) {
            int right=x==651?721:x==745?930:1026;
            panes.append(path(x,252,right,252,right,429,x,429),false);
        }
        k.g.clip(panes);
        if(light>0) {
            for(int i=0;i<7;i++){
                int r=48+i*20;
                k.ring(X,Y,r,11.8,rgba(HOT,(int)((115-i*9)*light)));
                k.ring(X,Y,r+5,2,rgba(LIGHT,(int)(139*light)));
                k.g.setColor(rgba(BONE,(int)(157*light)));k.stroke(2);
                k.g.drawArc(X-r,Y-r,2*r,2*r,34+i*5,44);
            }
        }
        k.g.setClip(clip);
        k.oval(X+4,Y+7,63,63,rgba(BLACK,128));
        k.disk(X,Y,64,BLACK);k.ring(X,Y,59,5,OCHRE);
        k.ring(X,Y,52,6,COPPER);k.disk(X,Y,49,DARK);
        k.g.setColor(BRASS);k.stroke(2.4);k.g.drawArc(X-59,Y-59,118,118,48,113);
        k.ring(X,Y,40,2.5,GLASS);
        for (int i=0;i<8;i++) {
            double theta=TAU*(i+.5)/8;
            int x=X+(int)Math.round(57*Math.cos(theta)),y=Y+(int)Math.round(57*Math.sin(theta));
            k.disk(x,y,4,BLACK);k.disk(x,y,2,BRASS);
        }
        double seat=a.motion==INSERT?a.progress:a.is(FITTED)?1:0;
        boolean inHand=a.grip.from("carryGLASS");
        if(seat>0) {
            int sx=inHand?(int)a.grip.x:slot(a,Item.GLASS),sy=inHand?(int)a.grip.y:873;
            double u=part(seat,0,.65);
            int x=lerp(sx,X,u),y=lerp(sy,Y,u)-(int)((inHand?12:68)*Math.sin(u*Math.PI));
            double radius=mix(inHand?53:32,49,u)+8*Math.sin(Math.PI*u);
            if(u<1) k.oval(x+9,y+14,radius,radius,rgba(BLACK,88));
            glass(k,x,y,radius,light,drive);
        }
        AffineTransform tr=k.g.getTransform();
        for(int i=0;i<4;i++) {
            k.g.rotate(i*TAU/4,X,Y);
            int edge=Y-65+(int)(part(seat,.60,.94)*15);
            k.line(X,Y-68,X,edge+7,16,BLACK);k.line(X,Y-67,X,edge+6,11,COPPER);
            k.line(X-3,Y-64,X-3,edge+5,2.3,LIGHT);
            k.disk(X,Y-64,4,SEPIA);k.disk(X-1,Y-65,2,PAPER);
            k.g.setTransform(tr);
        }
        if (light>.85) blink(k,X,Y,13,false);
        gear(k,drive);
        crank(k,drive);
    }

    static void glass(PostInk k,int x,int y,double radius,double light,double rotation) {
        AffineTransform save=k.g.getTransform();k.g.translate(x,y);k.g.scale(radius/50,radius/50);
        k.disk(0,0,50,BLACK);k.disk(0,0,47,BRASS);k.disk(0,0,43,SHADE);
        k.disk(0,0,41,RED_GLASS);k.disk(1,2,36,VERMILION);
        k.poly(rgba(HOT,127),-26,24,23,-30,34,-17,36,5,18,31,-7,37);
        k.disk(0,1,35,rgba(HOT,(int)(light*205)));
        k.disk(0,1,24,rgba(LIGHT,(int)(light*183)));
        k.ring(0,1,22,2,rgba(PAPER,(int)(light*114)));
        for(int i=0;i<8;i++) {
            double d=rotation*.5+i*TAU/8;
            int u=(int)(38*Math.cos(d)),v=(int)(38*Math.sin(d));
            k.line(u,v,u*8/10,v*8/10,1.8,rgba(SHADE,124));
        }
        // 镜面反光固定在光源一侧，随内侧光闸转动的只有刻线。
        k.g.setColor(PAPER);k.stroke(2.7);k.g.drawArc(-35,-35,70,70,109,48);
        k.line(-25,-11,-10,-26,3.6,rgba(PAPER,212));k.line(21,22,25,17,1.7,LIGHT);
        k.g.setTransform(save);
    }

    private static void gear(PostInk k,double angle) {
        k.poly(BLACK,738,598,932,598,932,632,738,632);
        k.oval(835,614,95,12,OCHRE);
        k.oval(835,607,95,11,BRASS);k.oval(835,605,75,7,BLACK);
        k.oval(835,600,37,5,COPPER);
        k.line(821,597,850,597,3,LIGHT);
        for(int i=0;i<48;i++) {
            double t=i*TAU/48+angle/6;
            if (Math.sin(t)<0) continue;
            int x=835+(int)Math.round(Math.cos(t)*91);
            int y=606+(int)Math.round(Math.sin(t)*11);
            int w=1+(int)(Math.sin(t)*6);
            k.line(x,y,x,y+7,w+2,BLACK);k.line(x,y,x,y+6,w,BRASS);
        }
        int notch=835+(int)(32*Math.sin(angle));
        k.line(notch,584,notch,594,3,OCHRE);
    }

    static double crankX(double angle){return AXLE_X-71*CRANK_ASPECT*Math.sin(angle);}
    static double crankY(double angle){return AXLE_Y+71*Math.cos(angle);}
    private static void crank(PostInk k,double angle) {
        int x=(int)Math.round(crankX(angle)),y=(int)Math.round(crankY(angle));
        k.line(AXLE_X-9,AXLE_Y+7,x-10,y+9,25,rgba(BLACK,108));
        k.line(AXLE_X,AXLE_Y,x,y,23,BLACK);
        k.line(AXLE_X,AXLE_Y,x,y,16,RED);
        k.line(AXLE_X-3,AXLE_Y-2,x-3,y-2,7,VERMILION);
        k.oval(AXLE_X,AXLE_Y,12,17,BLACK);
        k.oval(AXLE_X,AXLE_Y,9,13,COPPER);k.oval(AXLE_X+1,AXLE_Y-1,5,8,BRASS);
        k.line(AXLE_X-2,AXLE_Y+3,AXLE_X+3,AXLE_Y-3,2,BLACK);
        k.line(x,y,x+55,y+5,27,BLACK);k.line(x,y,x+55,y+5,21,RED);
        k.line(x+2,y-3,x+52,y+1,13,VERMILION);
        k.line(x+7,y-7,x+38,y-4,2.4,LIGHT);
        k.oval(x+54,y+5,10,13,BLACK);k.oval(x+54,y+5,7,10,RED);k.oval(x+54,y+4,3,5,COPPER);
    }
}
