package snowvalley.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** 路程和横向偏移都以米计。主路中心、弯道和坡顶由镜头与物理模拟共同读取。 */
public final class SleighTrack {
    public static final int WOODS=720, LAKE=1560, END=2460;
    public static final double HALF=6.5;
    public static final int FIRST=603, SECOND=1415;
    public static final String[] REGIONS={"钟楼长坡","白桦峡谷","极光冰湖"};
    public enum Kind { STAR, LETTER, LOG, STONE, CRYSTAL, RAMP, GATE, FORK }

    public static final class Item {
        public final Kind kind;
        public final double s, x, height, radius;
        public final int value;
        private final int side;
        Item(Kind kind,double s,double x,double height,double radius,int value,int side) {
            this.kind=kind;this.s=s;this.x=x;this.height=height;
            this.radius=radius;this.value=value;this.side=side;
        }
        public boolean obstacle() {return kind==Kind.LOG||kind==Kind.STONE||kind==Kind.CRYSTAL;}
        public boolean visible(int branches) {
            if(side==0) {return true;}
            int picked=(branches>>((Math.abs(side)-1)*2))&3;
            return picked==0 || picked==(side<0?1:2);
        }
    }

    private static final class Builder {
        final List<Item> list=new ArrayList<>();
        private int branch;
        void add(Kind k,int s,double x,double h,double r,int value) {
            list.add(new Item(k,s,x,h,r,value,branch));
        }
        void stars(int start,int count,double from,double to) {
            for(int i=0;i<count;i++) {
                double u=count==1?0:(double)i/(count-1);
                add(Kind.STAR,start+7*i,from+(to-from)*ease(u),.96,1.38,0);
            }
        }
        void block(int s,double x,Kind k) {
            add(k,s,x,k==Kind.LOG?.75:k==Kind.CRYSTAL?1.42:1.08,k==Kind.LOG?1.91:1.61,0);
        }
        void gate(int s,double x) {add(Kind.GATE,s,x,0,2.1,0);}
        void letter(int s,double x,int index) {add(Kind.LETTER,s,x,1.15,1.95,index);}
        void ramp(int s,double x) {
            add(Kind.RAMP,s,x,0,1.95,0);
            for(int i=1;i<5;i++) {
                add(Kind.STAR,s+6*i,x,.97+2.12*Math.sin(i*Math.PI/5),1.62,1);
            }
        }

        /** 靠左走灯道。靠右可借跳台飞越弯道，落在另一条雪道上。 */
        void fork(int s,int number) {
            add(Kind.FORK,s,0,0,0,number);
            branch=-(number+1);
            stars(s+6,6,-3.45,-3.35);gate(s+52,-3.38);
            stars(s+63,5,-3.4,-2.9);
            branch=number+1;
            add(Kind.RAMP,s+7,3.25,0,3.18,1);
            for(int j=0;j<6;j++) {
                add(Kind.STAR,s+15+j*5,3.25,1.55+2.4*Math.sin((j+1)*Math.PI/7),2.4,1);
            }
            stars(s+59,5,3.35,2.4);
            branch=0;
        }
    }

    public final List<Item> items;

    public SleighTrack() {
        Builder b=new Builder();
        b.stars(20,6,0,0); b.stars(71,6,0,-3.1);
        b.gate(118,-3.1);
        b.block(132,1.1,Kind.STONE);
        b.stars(151,6,-3,2.85);
        b.block(213,2.85,Kind.LOG);
        b.stars(227,4,2.85,2.55); b.letter(264,2.55,0);
        b.stars(285,6,2.55,-2.8);b.block(328,1.7,Kind.STONE);
        b.ramp(346,-2.8); b.block(360,-2.8,Kind.LOG);
        b.stars(393,6,-2.6,2.75);b.gate(447,2.75);
        b.block(460,-1.1,Kind.LOG);b.stars(477,7,2.7,-1.25);
        b.stars(535,4,-1.25,0);b.fork(FIRST,0);
        b.stars(719,5,0,2.8);b.block(763,-1.4,Kind.LOG);
        b.gate(784,2.85);b.stars(799,6,2.9,-2.4);
        b.block(845,2.4,Kind.STONE);b.ramp(865,-2.7);
        b.block(880,-2.7,Kind.STONE);b.gate(921,-2.75);
        b.stars(937,7,-2.8,2.35);b.block(992,-1.6,Kind.LOG);
        b.stars(1001,5,2.45,2.75);b.letter(1041,2.75,1);
        b.stars(1056,6,2.75,-3.6);b.block(1103,.6,Kind.STONE);
        b.gate(1122,-3.4);b.stars(1132,4,-3.35,-2.3);
        b.block(1175,-2.2,Kind.LOG);b.block(1175,3.5,Kind.STONE);
        b.stars(1197,7,-2.2,3.1);b.ramp(1250,3.1);b.block(1266,3.1,Kind.LOG);
        b.stars(1296,6,3.1,-2.5);b.gate(1342,-2.5);
        b.stars(1350,4,-2.5,0);b.fork(SECOND,1);
        b.stars(1535,7,0,-3.1);b.gate(1595,-3.15);
        b.block(1610,1.1,Kind.CRYSTAL);
        b.stars(1620,8,-3.1,3.15);b.gate(1683,3.15);
        b.block(1695,-1.3,Kind.CRYSTAL);b.stars(1710,5,3.2,1.6);
        b.block(1755,1.65,Kind.LOG);b.block(1755,-3.7,Kind.CRYSTAL);
        b.stars(1771,7,1.7,-3.1);b.ramp(1829,-3.16);b.block(1846,-3.15,Kind.CRYSTAL);
        b.gate(1880,-3.1);b.stars(1894,8,-3.1,3.55);b.block(1959,-.65,Kind.CRYSTAL);
        b.stars(1971,5,3.5,3.15);b.gate(2015,3.2);
        b.stars(2026,7,3.15,-2.75);b.block(2080,1.3,Kind.CRYSTAL);
        b.letter(2099,-2.85,2);b.stars(2112,6,-2.9,1.6);b.ramp(2165,1.7);
        b.block(2182,1.7,Kind.LOG);b.gate(2219,1.8);
        b.stars(2229,6,1.85,-3.2);b.block(2278,1.3,Kind.STONE);
        b.stars(2301,6,-3.15,2.6);b.gate(2355,2.6);
        b.stars(2368,8,2.55,0);b.stars(2430,4,0,0);
        b.list.sort(Comparator.comparingDouble(i->i.s));
        items=Collections.unmodifiableList(b.list);
    }

    public static int region(double s) {return s<WOODS?0:s<LAKE?1:2;}
    public static double clamp(double x,double lo,double hi) {return Math.max(lo,Math.min(hi,x));}
    public static double ease(double x) {double t=clamp(x,0,1);return t*t*(3-2*t);}
    public static double ice(double s) {return ease((s-LAKE+40)/80);}
    public static double center(double s) {
        double u=Math.max(0,s-60);
        return ease(u/95)*(12*Math.sin(u*.019)+7.25*Math.sin(u*.032)+16*Math.sin(u*.0091))
                *(1-ease((s-END+196)/140));
    }
    public static double gradient(double s) {return (center(s+1)-center(s-1))*.5;}
    public static double bend(double s) {return (center(s+4)-2*center(s)+center(s-4))/16;}
    public static double altitude(double s) {
        return (1-ice(s))*(1.26*Math.sin(s*.023)+.48*Math.sin(s*.061)+.63*Math.sin(s*.041));
    }
    public static double division(double s) {
        double d=s-(s>1100?SECOND:FIRST);
        return ease((d+17)/28)*(1-ease((d-68)/30));
    }
    public static int forkAhead(double s) {
        if(s>=FIRST-111&&s<FIRST)return FIRST;
        if(s>=SECOND-111&&s<SECOND)return SECOND;
        return -1;
    }
}
