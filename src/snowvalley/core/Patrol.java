package snowvalley.core;

import java.util.Arrays;
import static snowvalley.core.PassMap.*;

/** 雪地行走与吊厢共用同一只时钟。拖在身后的救援橇沿实际走过的脚印转弯。 */
public final class Patrol {
    private static final int[] FACING={3,5,0,4,2,6,1,7};
    private static final int[] EMPTY=new int[0];
    private final PassMap map;
    private final double[] trailX=new double[32],trailY=new double[32],elevation=new double[32];
    private int index;
    private double x,y,vx,vy,stride,idle=1,progress;
    private int direction=2,linkA=-1,linkB=-1,target=-1,routeVersion,next;
    private int[] path=EMPTY;
    private double beginX,beginY;

    Patrol(PassMap map,int cell) {
        this.map=map;
        reset(cell);
    }

    void reset(int cell) {
        x=PassMap.x(cell);y=PassMap.y(cell);
        Arrays.fill(trailX,x);Arrays.fill(trailY,y);Arrays.fill(elevation,0);
        linkA=linkB=-1;progress=0;
        vx=vy=0;stop();
    }

    Patrol branch() {
        Patrol fresh=new Patrol(map,cell());
        fresh.x=x;fresh.y=y;fresh.direction=direction;
        Arrays.fill(fresh.trailX,x);Arrays.fill(fresh.trailY,y);
        return fresh;
    }

    public double x(){return x;}
    public double y(){return y;}
    public double tailX(int n){return trailX[(index-n)&31];}
    public double tailY(int n){return trailY[(index-n)&31];}
    public double tailZ(int n){return elevation[(index-n)&31];}
    public int cell(){return tile(x,y);}
    public double gap(int cell){return Math.hypot(x-PassMap.x(cell),y-PassMap.y(cell));}
    public int frame(){return 4*FACING[direction]+(idle>.12?1:(int)stride);}
    public boolean mirror(){return direction>=3&&direction<=5;}
    public int direction(){return direction;}
    public double bob(){return moving()?2.6*Math.abs(Math.sin(stride*Math.PI*.5)):0;}
    public boolean moving(){return idle<.13;}
    public double altitude(){return onLine()?1.0+Math.sin(progress*Math.PI)*.34:0;}
    public boolean onLine(){return linkB>=0;}
    public double progress(){return progress;}
    public int lineFrom(){return linkA;}
    public int lineTo(){return linkB;}
    public int target(){return target;}
    public int left(){return path.length-next;}
    public int node(int i){return path[next+i];}
    public boolean free(){return !onLine()&&left()==0;}
    public boolean standing(){return free()&&!moving();}
    public double remaining() {
        int last=onLine()?linkB:cell();
        double d=onLine()?gap(last):0;
        for(int i=next;i<path.length;i++){d+=dist(last,path[i]);last=path[i];}
        return d;
    }

    void stop() {path=EMPTY;next=0;target=-1;}
    private boolean accept(int[] result,int goal) {
        stop();vx=vy=0;
        if(result.length==0)return false;
        path=result;target=goal;routeVersion=map.version();
        next=onLine()||gap(result[0])<.04?1:0;
        if(next==result.length&&!onLine())stop();
        return true;
    }

    boolean go(int c) {
        if(!map.passable(c))return false;
        return accept(map.path(onLine()?linkB:cell(),c),c);
    }

    boolean home(int shelters) {
        int[] p=map.homePath(onLine()?linkB:cell(),shelters);
        return p.length>0 && accept(p,p[p.length-1]);
    }

    void ground() {
        if(!onLine()&&!map.passable(cell())) {
            int old=target;
            int c=map.nearest(cell(),12,true);
            reset(c>=0?c:PLACES[BASE]);
            if(old>=0)go(map.nearest(old,12,true));
        }
    }

    void atHeel(Patrol guide,int delay) {
        x=guide.tailX(delay);y=guide.tailY(delay);
        if(!map.passable(cell())){x=guide.x;y=guide.y;}
    }

    void begin() {
        ground();
        beginX=x;beginY=y;
        if(path.length>0&&map.version()!=routeVersion) {
            int v=map.nearest(target,12,false);
            if(v<0||!go(v))stop();
        }
    }

    void finish(double dt) {
        double dx=x-beginX,dy=y-beginY,d=Math.hypot(dx,dy);
        if(d<.0001)idle+=dt;
        else {
            idle=0;
            direction=((int)Math.round(Math.atan2(dy,dx)*4/Math.PI)+8)%8;
            stride=(stride+d*1.87)%4.0;
        }
        if(d<.0001)return;
        index=(index+1)&31;
        trailX[index]=x;trailY[index]=y;elevation[index]=altitude();
    }

    private void travelLine(double dt) {
        double span=dist(linkA,linkB);
        progress=Math.min(1,progress+dt/(.19+span/17.0));
        double u=progress*progress*(3-2*progress);
        x=PassMap.x(linkA)+(PassMap.x(linkB)-PassMap.x(linkA))*u;
        y=PassMap.y(linkA)+(PassMap.y(linkB)-PassMap.y(linkA))*u;
        if(progress>=1) {
            linkA=linkB=-1;progress=0;
            if(next>=path.length)stop();
        }
    }

    void advance(double dt,double speed) {
        if(onLine()){travelLine(dt);return;}
        if(next>=path.length)return;
        double budget=dt*speed;
        while(budget>.00001 && next<path.length) {
            int to=path[next];
            if(next>0&&map.other(path[next-1])==to) {
                linkA=path[next-1];linkB=to;progress=0;next++;
                break;
            }
            double d=gap(to);
            if(d<=budget) {
                x=PassMap.x(to);y=PassMap.y(to);budget-=d;next++;
            } else {
                x+=(PassMap.x(to)-x)*budget/d;
                y+=(PassMap.y(to)-y)*budget/d;
                break;
            }
        }
        if(next>=path.length&&!onLine())stop();
    }

    void steer(double dt,double speed,double dx,double dy) {
        if(onLine()){travelLine(dt);return;}
        double length=Math.max(1,Math.hypot(dx,dy));
        double factor=map.isFord(cell())?.30:.64;
        vx+=(dx*speed/length-vx)*factor;
        vy+=(dy*speed/length-vy)*factor;
        if(Math.abs(vx)<.008)vx=0;
        if(Math.abs(vy)<.008)vy=0;
        double px=x+vx*dt,py=y+vy*dt;
        if(map.passable(tile(px,y)))x=px;else vx=0;
        if(map.passable(tile(x,py)))y=py;else vy=0;
    }

}
