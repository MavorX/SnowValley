package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGame.Motion.*;
import snowvalley.core.DeadLetter.Item;

/** 松手时只采样一次。自动完成的第一帧和拖动的最后一帧共用同一姿态。 */
final class PostGrip {
    static final double IMPACT=.46, RELEASE=.56;
    static final int MARK_X=1039,MARK_Y=582;
    static final int CLOCK_X=821,CLOCK_Y=611,AXLE_X=1020,AXLE_Y=725;
    static final double CRANK_ASPECT=.68;
    static final int DRAWER_TRAVEL=94;
    String source="";
    long at=-10000;
    double x,y,dx,dy,dist,turn,pull;
    int previousDate;
    Item returning;
    boolean dragging;
    void clear() { source="";at=-10000;returning=null;dragging=false; }
    void drop(PostGame a,String id) {
        source=id;at=a.now;x=a.mx;y=a.my;dx=a.dx;dy=a.dy;dist=a.dragDist;
        turn=a.turn;pull=a.pull;dragging=a.drag;returning=null;
        if (dragging&&id.startsWith("carry")) returning=Item.valueOf(id.substring(5));
    }
    boolean from(String id) { return dragging&&source.equals(id); }
    double decay(PostGame a,String id) {
        if (!from(id)) return 0;
        double s=clamp((a.now-at)/285.);
        return (1-s)*(1-s)*(1+2*s);
    }
    static double mix(double a,double b,double amount) {return a+(b-a)*amount;}
    static double part(double t,double start,double end) {return ease((t-start)/(end-start));}
    static double drawerPosition(boolean open,double delta) {
        return clamp((open?1:0)+delta/DRAWER_TRAVEL);
    }
    double drawer(PostGame a) {
        if (a.motion==DRAW||a.motion==HIDE) {
            double start=(from("drawer")||from("shut"))?drawerPosition(a.drawer,dy):a.drawer?1:0;
            return mix(start,a.motion==DRAW?1:0,ease(a.progress));
        }
        if ((a.down("drawer")||a.down("shut"))&&a.drag) return drawerPosition(a.drawer,a.dy);
        double spring=decay(a,"drawer")+decay(a,"shut");
        return mix(a.drawer?1:0,drawerPosition(a.drawer,dy),spring);
    }
    double angle(PostGame a) {
        if (a.motion==WIND||a.motion==TURN) {
            double goal=a.turn<-.04?-TAU:TAU;
            return mix(a.turn,goal,ease(a.progress));
        }
        if (a.down("wind")||a.down("crank")) return a.turn;
        return turn*(decay(a,"wind")+decay(a,"crank"));
    }
    static double polar(boolean key,double x,double y) {
        return key?Math.atan2(y-CLOCK_Y,x-CLOCK_X):Math.atan2(y-AXLE_Y,(x-AXLE_X)/CRANK_ASPECT);
    }
    static int slot(PostGame a,Item item) {
        int x=80;
        for (Item other:Item.values()) {
            if (other==item) break;
            if (a.has(other)) x+=98;
        }
        return x;
    }

    /** 平面落点、离纸高度和手柄倾角。只有橡胶真正压住纸时才会留下印迹。 */
    static final class Seal {
        double x,y,z,lean,pressure;
        Seal(double x,double y) { this.x=x;this.y=y; }
        void held(double mx,double my,double distance) {
            double u=ease(distance/73.);
            lean=Math.max(-.105,Math.min(.105,(mx-x)*.00028))*u;
            x=mix(x,mx,u);y=mix(y,my,u);z=43*u;
        }
    }
    Seal seal(PostGame a,int date) {
        String id=date==1979?"date79":"date99";
        double dock=date==1979?280:1392,base=591;
        Seal s=new Seal(dock,base);
        if (a.down(id)&&a.drag) {s.held(a.mx,a.my,a.dragDist);return s;}
        if (from(id)) s.held(x,y,dist);
        if (a.motion==MARK&&a.year==date) {
            double p=a.progress,reach=part(p,0,IMPACT-.065),back=part(p,RELEASE+.035,1);
            s.x=mix(mix(s.x,MARK_X,reach),dock,back);
            s.y=mix(mix(s.y,MARK_Y,reach),base,back);
            double airborne=p<IMPACT?Math.sin(Math.PI*p/IMPACT):
                    p>RELEASE?Math.sin(Math.PI*(p-RELEASE)/(1-RELEASE)):0;
            s.z=s.z*(1-part(p,0,IMPACT))+airborne*(from(id)&&p<IMPACT?55:120);
            s.lean=s.lean*(1-reach)+(date==1979?1:-1)*airborne*.105;
            s.pressure=part(p,IMPACT-.015,IMPACT+.022)*(1-part(p,RELEASE-.035,RELEASE+.009));
        } else if (from(id)) {
            double r=decay(a,id);
            s.x=mix(dock,s.x,r);s.y=mix(base,s.y,r);s.z*=r;s.lean*=r;
        }
        return s;
    }

    /** 投信口的导板把横向移动限制在两侧挡块内。 */
    double feed(PostGame a) {
        if (a.motion==POST) return mix(a.pull,1.14,part(a.progress,0,.60));
        if (a.down("send")) return a.pull;
        return pull*decay(a,"send");
    }
    double lateral(PostGame a) {
        double shift=a.down("send")?a.dx:dx;
        double atten=a.down("send")?1:a.motion==POST&&from("send")?1-part(a.progress,0,.35):decay(a,"send");
        return Math.min(34,Math.max(-34,shift*.48))*atten;
    }
}
