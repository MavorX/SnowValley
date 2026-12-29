package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGrip.*;
import static snowvalley.ui.PostWeather.*;
import static snowvalley.core.DeadLetter.Event.*;

import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;

/** 船体按龙骨、舷板与横肋构造。先在船的局部坐标里横滚，再由水面切开实体和倒影。 */
final class PostSkiff {
    static final int LANDING_MS=1700;
    private static final int WIDTH=512,HEIGHT=256,SCALE=2,PX=WIDTH*SCALE,PY=HEIGHT*SCALE;
    private static final int NAVY=0xff031e2a, TEAL=0xff0a3740, SHADOW=0xff011622,
            GOLD=0xffeca336, DECK=0xffa95d20, LIME=0xffffd995, IVORY=0xffffe8bb, STRIPE=0xffeb401d;
    private static final Color FLARE=new Color(0xff8032);
    private static final Area WATER=waterMask();
    private final float[] depth=new float[PX*PY];
    private final BufferedImage hull=new BufferedImage(PX,PY,BufferedImage.TYPE_INT_ARGB_PRE);
    private final BufferedImage lake=new BufferedImage(PX,PY,BufferedImage.TYPE_INT_ARGB_PRE);
    private final int[] pixels=((DataBufferInt)hull.getRaster().getDataBuffer()).getData();
    private final int[] wet=((DataBufferInt)lake.getRaster().getDataBuffer()).getData();
    private final int[] crest=new int[PX];
    private double sn,cs,slope,level,cx,cy,emerge,roll,oar;
    private int edgeLeft,edgeRight,edgeTop,edgeBottom;
    private long computed=Long.MIN_VALUE;
    private long riseTime,meshAt=-10000;

    private static Area waterMask() {
        // 栈桥、右侧两根桩和芦苇处在水面之前。
        Area lake=new Area(path(1017,460,1672,460,1672,649,1517,645,1462,781,
                1401,824,1203,796,1061,674,1025,639,1005,585));
        Path2D post=new Path2D.Double();
        post.moveTo(1092,746);post.lineTo(1092,643);
        post.curveTo(1080,620,1123,606,1143,620);
        post.quadTo(1159,632,1150,643);
        post.lineTo(1151,779);post.closePath();
        lake.subtract(new Area(post));
        lake.subtract(new Area(path(1289,730,1300,715,1327,704,1356,701,1389,712,1404,733,1404,870,1289,870)));
        lake.subtract(new Area(path(1000,594,1014,572,1035,561,1058,569,1063,581,1060,666,1000,665)));
        return lake;
    }

    private static final class Point {
        final double x,y,z;
        Point(double x,double y,double z){this.x=x;this.y=y;this.z=z;}
    }

    private Point project(double x,double y,double z) {
        double up=cs*y+sn*z;
        double near=cs*z-sn*y;
        double perspective=1+near*.00028;
        return new Point((WIDTH*.5+x*perspective-slope*up)*SCALE,
                (HEIGHT*.5+up*perspective+slope*x)*SCALE,near);
    }

    /** 用带深度的三角面处理船翻身时船底、桨和内外舷的可见顺序。 */
    private void triangle(Point a,Point b,Point c,int color) {
        double ux=b.x-a.x,uy=b.y-a.y,vx=c.x-a.x,vy=c.y-a.y;
        double area=ux*vy-uy*vx;
        if(Math.abs(area)<.01) return;
        int x0=Math.max(0,(int)Math.min(a.x,Math.min(b.x,c.x)));
        int x1=Math.min(PX-1,(int)Math.max(a.x,Math.max(b.x,c.x)));
        int y0=Math.max(0,(int)Math.min(a.y,Math.min(b.y,c.y)));
        int y1=Math.min(PY-1,(int)Math.max(a.y,Math.max(b.y,c.y)));
        double dx1=vy/area,dy1=-vx/area,dx2=-uy/area,dy2=ux/area;
        for(int y=y0;y<=y1;y++) {
            double u=(x0+.5-a.x)*dx1+(y+.5-a.y)*dy1;
            double v=(x0+.5-a.x)*dx2+(y+.5-a.y)*dy2;
            int index=y*PX+x0;
            for(int x=x0;x<=x1;x++,index++,u+=dx1,v+=dx2) {
                if (u<-.000001||v<-.000001||u+v>1.000001) continue;
                float z=(float)(a.z+(b.z-a.z)*u+(c.z-a.z)*v);
                if(z<depth[index]) continue;
                depth[index]=z;pixels[index]=color;
            }
        }
        edgeLeft=Math.min(edgeLeft,x0);edgeRight=Math.max(edgeRight,x1);
        edgeTop=Math.min(edgeTop,y0);edgeBottom=Math.max(edgeBottom,y1);
    }
    private void quad(Point a,Point b,Point c,Point d,int ink) {
        triangle(a,b,c,ink);triangle(a,c,d,ink);
    }

    private static double breadth(double t) { return 73*Math.pow(Math.max(.0001,1-t*t),.8); }
    private static double rail(double t) { return -29-29*Math.pow(Math.abs(t),3.3)+5*t; }
    private static final double[] J={0,.045,.098,.175,.232,.408,.45,.68,.733,.91,1};
    private static final int[] PAINT={NAVY,LIME,STRIPE,NAVY,TEAL,LIME,TEAL,NAVY,TEAL,SHADOW};

    private Point[] section(double t,int side) {
        int end=J.length;
        Point[] p=new Point[end+5];
        double width=breadth(t),deck=rail(t),base=47-32*t*t;
        for (int j=0;j<end;j++){
            double k=J[j],inset=.06*k+.72*k*k*k;
            p[j]=project(t*(223-49*k*k),mix(deck,base,k),side*width*(1-inset));
        }
        p[end]=project(171*t,base+1,0);
        p[end+1]=project(t*221,deck-2,side*Math.max(0,width-9));
        p[end+2]=project(t*209,deck+12,side*width*.78);
        p[end+3]=project(t*177,base-18,side*width*.48);
        p[end+4]=project(t*177,base-18,0);
        return p;
    }

    private void planks() {
        int n=J.length;
        for(int side=-1;side<=1;side+=2) {
            Point[] a=section(-1,side);
            for(int i=1;i<=32;i++) {
                Point[] b=section(i/16.-1,side);
                for(int j=0;j<n-1;j++) {
                    int ink=PAINT[j];
                    if(j==5&&(i<3||i>30)) ink=TEAL;
                    quad(a[j],b[j],b[j+1],a[j+1],ink);
                }
                quad(a[n-1],b[n-1],b[n],a[n],NAVY);
                quad(a[0],b[0],b[n+1],a[n+1],side>0?IVORY:GOLD);
                quad(a[n+1],b[n+1],b[n+2],a[n+2],NAVY);
                quad(a[n+2],b[n+2],b[n+3],a[n+3],i%4==0?NAVY:i%2==0?DECK:GOLD);
                quad(a[n+3],b[n+3],b[n+4],a[n+4],i%4==0?DECK:TEAL);
                a=b;
            }
        }
        for(int x=-99;x<=99;x+=99) {
            double width=breadth(x/222.)*.79;
            plank(x-18,x+18,-19,-width,width,BRASS.getRGB());
            plank(x-18,x+18,-21,-width,width,LIME);
            quad(project(x-18,-20,width),project(x+18,-20,width),project(x+18,-16,width),
                    project(x-18,-16,width),NAVY);
        }
        // 水下翻转时也能看到连续的整根龙骨。
        for(int i=-10;i<10;i++) {
            double a=i/10.,b=(i+1)/10.;
            quad(project(171*a,48-32*a*a,-4),project(171*b,48-32*b*b,-4),
                    project(171*b,48-32*b*b,4),project(171*a,48-32*a*a,4),DECK);
            quad(project(171*a,51-32*a*a,-2),project(171*b,51-32*b*b,-2),
                    project(171*b,51-32*b*b,2),project(171*a,51-32*a*a,2),GOLD);
        }
    }
    private void plank(double lx,double rx,double y,double z1,double z2,int ink) {
        quad(project(lx,y,z1),project(rx,y,z1),project(rx,y,z2),project(lx,y,z2),ink);
    }

    private Point oarPoint(double along,double drop,double thickness) {
        double x=along*Math.cos(oar)-drop*Math.sin(oar);
        double y=along*Math.sin(oar)+drop*Math.cos(oar);
        return project(-39+x,-39+y,69+along*.13+thickness);
    }
    /** 系在前肋上的一圈缆绳，绳头绕过舷板，再沿外壳下垂。 */
    private void rope() {
        for(int layer=0;layer<2;layer++){
            Point a=null,b=null;
            for(int i=0;i<=26;i++) {
                double t=TAU*i/26,c=Math.cos(t),s=Math.sin(t);
                double y=-18+23*s;
                double z=68-5*s+layer*.65;
                double r=layer==0?4.5:2.9;
                Point left=project(-105+(10-r)*c,y-r*s,z);
                Point right=project(-105+(10+r)*c,y+r*s,z);
                if(i>0) quad(a,b,right,left,layer==0?SHADOW:i%3==0?GOLD:IVORY);
                a=left;b=right;
            }
            for(int i=0;i<3;i++){
                double x=-117+i*7,w=layer==0?4:2.4,z=74+layer;
                quad(project(x-w,-37,z),project(x+w,-38,z),
                        project(x+w-3,-25,z),project(x-w-3,-24,z),layer==0?NAVY:IVORY);
            }
        }
    }

    private void paddle() {
        double[] axis={-99,-91,-88,119,135,181,189},radius={4,7,4,4,12,11,6};
        for(int j=0;j<axis.length-1;j++){
            for(int i=0;i<8;i++){
                double a=i*TAU/8,b=(i+1)*TAU/8;
                double r=radius[j],s=radius[j+1];
                int ink=i>4?IVORY:i==3||i==4?GOLD:DECK;
                quad(oarPoint(axis[j],r*Math.sin(a),r*Math.cos(a)),oarPoint(axis[j+1],s*Math.sin(a),s*Math.cos(a)),
                        oarPoint(axis[j+1],s*Math.sin(b),s*Math.cos(b)),oarPoint(axis[j],r*Math.sin(b),r*Math.cos(b)),ink);
            }
        }
        for(int i=0;i<3;i++){
            double z=74+i*.8,d=7-i*2;
            quad(project(-39-d,-49+i*2,z),project(-39+d,-49+i*2,z),
                    project(-39+d,-21,z),project(-39-d,-21,z),i==0?NAVY:i==1?GOLD:LIME);
        }
    }

    /** 只在当前确实能看见船时建模。同一帧的两个年代、望远镜和岸上共用它。 */
    void prepare(long clock,long rising) {
        if (computed==clock&&riseTime==rising) return;
        computed=clock;
        boolean switchState=riseTime!=rising;
        riseTime=rising;
        double time=clock*.001;
        double age=rising==Long.MIN_VALUE?-1:(clock-rising)*.001;
        double phase=part(age,.12,1.54);
        double settle=Math.max(0,age-1.34);
        double rock=Math.exp(-1.84*settle)*Math.sin(settle*8.5);
        emerge=part(age,.62,LANDING_MS*.001);
        roll=-Math.PI*(1-phase)+.315+rock*.32+Math.sin(time*1.77)*.034;
        sn=Math.sin(roll);cs=Math.cos(roll);
        slope=.015*Math.cos(time*1.8)+.058*rock;
        oar=.08+.123*Math.sin(time*2.02+.5)+.11*rock;
        level=540+emerge*78;
        cx=1335-32*emerge+Math.sin(time*1.14)*5;
        cy=635-42*part(age,.35,1.56)+Math.sin(time*2.01)*2.7-18*rock;
        if (!switchState&&clock>=meshAt&&clock-meshAt<40&&(age<0||age>3.6)) return;
        meshAt=clock;
        Arrays.fill(depth,-100000f);Arrays.fill(pixels,0);
        edgeLeft=PX;edgeRight=0;edgeTop=PY;edgeBottom=0;
        planks();rope();paddle();
        // 轮廓墨边只沿实体边沿走，不会把内侧横板描到外壳上。
        for(int y=Math.max(4,edgeTop);y<Math.min(PY-4,edgeBottom+1);y++) {
            int j=y*PX+Math.max(4,edgeLeft);
            for(int x=Math.max(4,edgeLeft);x<Math.min(PX-4,edgeRight+1);x++,j++){
                if (pixels[j]!=0&&(depth[j-4]<-1000||depth[j+4]<-1000||
                        depth[j-PX*4]<-1000||depth[j+PX*4]<-1000)) pixels[j]=SHADOW;
            }
        }
    }
    double height(){return (edgeBottom-edgeTop)/(double)SCALE;}
    double waterline(){return level;}
    double freeboard(){return level-(cy-HEIGHT*.5+edgeTop/(double)SCALE);}

    private static int alpha(int c,int a) {
        int redBlue=(((c&0xff00ff)*a)>>>8)&0xff00ff;
        int green=(((c&0xff00)*a)>>>8)&0xff00;
        return (a<<24)|redBlue|green;
    }

    /** 一次合成水上、水下和倒影。波浪只折射水下的像素，水面以上始终使用原投影。 */
    private void refraction(int line,double time,boolean night) {
        Arrays.fill(wet,0);
        int water=line*SCALE;
        for(int i=0;i<PX;i+=2) {
            int ripple=(int)Math.round(3.9*Math.sin(i*.0225+time)+2.3*Math.sin(i*.055-time*.5));
            crest[i]=crest[i+1]=water+ripple;
        }
        int last=Math.min(PY,Math.max(edgeBottom+1,water+154));
        for(int y=Math.max(0,edgeTop);y<last;y++){
            int row=y*PX;
            if (y<water-7) {
                System.arraycopy(pixels,row,wet,row,PX);
                continue;
            }
            double below=Math.max(0,y-water)*.5;
            int opacity=(int)((night?158:125)*(1-.63*clamp(below/167.)));
            int chop=(int)(below/4)*4;
            int d=(int)Math.round((4+below*.058)*Math.sin(chop*.17+time*.73));
            int reflection=(int)(101*emerge*(1-below/84.));
            int reflected=water-2*(y-water);
            int skew=(int)(Math.sin(chop*.23-time)*12+Math.sin(chop*1.86+time*.6)*(8+.21*chop));
            boolean mirror=reflection>0&&reflected>=0&&reflected<PY&&y>water&&(y-water)%8<6;
            for(int x=0;x<PX;x++) {
                if (y<crest[x]) { wet[row+x]=pixels[row+x];continue; }
                int u=x-d;
                if(u>=0&&u<PX&&pixels[row+u]!=0) {
                    wet[row+x]=alpha(pixels[row+u],opacity);
                } else if(mirror&&x-skew>=0&&x-skew<PX) {
                    int rgb=pixels[reflected*PX+x-skew];
                    if(rgb!=0) wet[row+x]=alpha(rgb,reflection);
                }
            }
        }
    }

    private void surface(PostInk k,PostGame a,boolean night) {
        int left=(int)Math.round(cx-WIDTH*.5),top=(int)Math.round(cy-HEIGHT*.5),sea=(int)Math.round(level);
        double time=k.t*.004;
        double age=(a.now-a.rising)*.001;
        boolean up=a.is(BOAT);
        if (up&&age<3) {
            rings(k,(int)cx,sea,249,age/2.36,BONE);
            rings(k,(int)cx+22,sea,146,(age-.46)/1.95,FLARE);
        }
        if (emerge>.18) k.oval(cx,sea+3,188*emerge,10*emerge,rgba(BLACK,120));
        refraction(sea-top,time,night);
        k.g.drawImage(lake,left,top,WIDTH,HEIGHT,null);
        if (!up||age<1.78) {
            double remnant=1-part(age,.91,1.78);
            for(int i=0;i<18;i++){
                double life=(k.t*.00046+i*.284)%1;
                int x=(int)(cx-157+(i*197)%308+5*Math.sin(i+life*12));
                int y=(int)(cy-38-57*life);
                k.ring(x,y,1+i%4,1.25,rgba(BONE,(int)(169*remnant*Math.sin(life*Math.PI))));
            }
        }
        if(up) {
            for (int i=0;i<44;i++) {
                double flight=age-.71-(i*71%37)*.018;
                if(flight<=0||flight>.85) continue;
                double speed=121+i*99%202,down=flight*flight*418-speed*flight;
                if(down>4) continue;
                int dir=(i%2==0?1:-1);
                int x=(int)(cx+dir*(64+(i*67%137)+flight*70));
                int y=(int)(sea+down);
                k.line(x,y,x+dir,y+(int)(flight*19-7),1.1+i%3,rgba(BONE,195));
            }
            if(emerge>.03) {
                int radius=(int)(174*emerge);
                k.line((int)cx-radius,sea,(int)cx-radius/2,sea,2.3,rgba(BONE,187));
                k.line((int)cx-radius/5,sea+3,(int)cx+radius,sea+2,2,rgba(BONE,141));
                rings(k,(int)cx+132,sea,74,((k.t+223)%2370)/2310.,BONE);
            }
        }
        water(k,(int)cx-194,sea+1,396,75,34);
    }

    private static void beam(PostInk k,boolean night) {
        int shift=(int)(Math.sin(k.t*.0011)*13);
        Shape keep=k.g.getClip();
        // 光束由空气里的微粒显形，灯塔本身、山石与波面保留各自的轮廓。
        Path2D air=new Path2D.Double();
        air.append(path(1371,229,1336,229,1121+shift,436,1182,430,1232,418,1261,410,1261,371,1281,365,1305,367,1333,394,1344,255,1360,247),false);
        air.append(path(1370,229,1398,230,1540+shift,381,1499,361,1470,342,1435,355,1396,370,1394,245),false);
        k.g.clip(air);
        k.poly(rgba(VERMILION,night?63:42),1368,226,1376,227,1503+shift,461,1160+shift,461);
        k.poly(rgba(BRASS,night?49:36),1369,228,1374,228,1449+shift,461,1209+shift,461);
        k.g.setClip(keep);
        k.poly(rgba(VERMILION,190),1356,221,1385,221,1385,236,1356,236);
        k.line(1361,227,1380,227,5.5,PAPER);
        k.line(1362,221,1362,237,2,RED);k.line(1378,221,1378,237,2,RED);
        k.disk(1370,228,6,BONE);blink(k,1371,228,10,true);
    }

    void distant(PostInk k,PostGame a) {
        prepare(a.now,a.rising);
        int y=479+(int)(2*Math.sin(k.t*.002));
        Shape clip=k.g.getClip();
        k.g.clipRect(864,451,85,36);
        k.g.drawImage(hull,871,y-19,76,38,null);
        k.g.setClip(clip);
        k.line(884,y+4,937,y+4,1.9,rgba(INK,150));
        k.line(878,y+6,908,y+6,1.2,rgba(BONE,180));
    }

    void draw(PostInk k,PostGame a,boolean night) {
        Shape clip=k.g.getClip();
        if (a.is(BEAM)) beam(k,night);
        k.g.clip(WATER);
        water(k,1076,475,509,221,47);
        if(a.now-a.resonating<2860) rings(k,1343,565,252,(a.now-a.resonating-450)/2160.,BONE);
        if (a.is(BEAM)) {
            for (int i=0;i<28;i++) {
                double p=i/28.,swell=k.t*.0018+i*2.62;
                int center=(int)(1365-57*p+34*Math.cos(swell));
                int spread=(int)(34+48*(1+Math.sin(i*4.51+swell*.67)));
                int y=(int)(465+144*p+3*Math.sin(swell));
                k.line(center-spread,y,center+spread,y,1.4+(i%4)*1.83,rgba(FLARE,(int)(81*(1-p))));
            }
            for(int i=0;i<12;i++){
                int x=1369+(int)(14*Math.sin(k.t*.0015+i*.8));
                int r=5+(int)(17*(1+Math.sin(k.t*.0023+i*.86)));
                k.line(x-r,471+9*i,x+r,471+9*i,2+i%3,rgba(FLARE,154-i*6));
            }
            prepare(a.now,a.is(BOAT)?a.rising:Long.MIN_VALUE);
            surface(k,a,night);
        }
        k.g.setClip(clip);
        k.g.clip(path(350,456,605,456,591,601,508,620,487,771,395,839,407,722,339,677));
        water(k,352,458,225,153,25);
        if(a.now-a.resonating<3100) rings(k,488,546,238,(a.now-a.resonating)/2200.,BONE);
        k.g.setClip(clip);
    }
}
