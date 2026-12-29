package snowvalley.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import snowvalley.core.PassMap;
import snowvalley.core.Patrol;
import snowvalley.core.RescueNight;
import static snowvalley.core.PassMap.*;
import static snowvalley.core.RescueNight.*;
import static snowvalley.ui.PaintKit.*;
import static snowvalley.ui.WatchHud.*;

final class WatchMap {
    private static final int X=50,Y=160,W=803,H=492;
    private WatchMap(){}
    private static int u(double x){return X+(int)Math.round(W*(x+.5)/COLS);}
    private static int v(double y){return Y+(int)Math.round(H*(y+.5)/ROWS);}
    private static int xOf(int i){return u(x(i));}
    private static int yOf(int i){return v(y(i));}
    static int tileUnder(int x,int y){return tile((x-X)*COLS/(double)W-.5,(y-Y)*ROWS/(double)H-.5);}

    private static void span(PaintKit p,int row,PassMap map,boolean safe) {
        int x=u(river(row)),y=v(row);
        int length=(int)Math.round((map.width(row)+1.4)*W/COLS);
        p.g.drawImage(p.art.northArt.spans[row==FORD?2:safe?0:1],x-length-5,y-13,2*length+10,23,null);
        if(!safe)p.glyph(Glyph.CROSS,x,y,19,CORAL);
    }

    static void draw(PaintKit p,NightWatch controller) {
        RescueNight w=controller.world();PassMap map=w.map;
        NorthArt art=p.art.northArt;
        p.background(art.opening());
        p.caps("NIGHT   WATCH    /    0"+(map.mission+1),49,45,14,SUN);
        p.title("全谷调度",47,102,38,WHITE);
        p.text("时间已停",254,100,17,CYAN,false);
        p.line(49,128,1147,128,LINE);
        p.right("救回  "+w.saved()+" / 6     ·     剩余  "+clock(w.remaining()),846,99,18,INK,false);
        p.exit("back","返回现场","Esc");
        p.g.drawImage(controller.scene.ground.atlas,X,Y,W,H,null);
        p.rect(X,Y,W,H,alpha(DEEP,64));p.frame(X-2,Y-2,W+4,H+4,alpha(GOLD,157));
        p.hit("mapLand",X,Y,W,H);
        span(p,NORTH,map,true);span(p,SOUTH,map,map.bridge());
        if(map.ford())span(p,FORD,map,true);
        if(w.storm()) {
            Graphics2D g=(Graphics2D)p.g.create();
            g.clipRect(X,Y,W,H);
            int mid=u(w.frontX());
            g.setColor(new Color(215,239,255,53));
            g.fillRoundRect(mid-97,Y-8,194,H+16,71,140);
            g.setColor(new Color(229,247,255,148));g.setStroke(new BasicStroke(2));
            for(int k=0;k<19;k++)g.drawLine(mid-39,Y+27*k+6,mid+33,Y+27*k);
            g.dispose();
        }
        for(PassMap.Line link:map.lines) {
            int a=xOf(link.a),b=xOf(link.b),c=yOf(link.a),d=yOf(link.b);
            p.g.setColor(CYAN);p.g.setStroke(new BasicStroke(3.4f));p.g.drawLine(a,c,b,d);
            p.gem(a,c,5,WHITE,true);p.gem(b,d,5,WHITE,true);
        }
        for(int i=0;i<STORES.length;i++)if(w.stocked(i)){
            int x=xOf(STORES[i]),y=yOf(STORES[i]);
            p.sprite(art.tools[ropeBox(i)?2:3],x,y,25);
            p.hit("supply"+i,x-14,y-13,29,28);
        }
        for(Fire f:w.fires)p.sprite(art.tools[4],xOf(f.cell),yOf(f.cell),29);
        int hover=-1;
        for(int i=0;i<6;i++) {
            int x=u(w.people[i].x()),y=v(w.people[i].y());
            if(p.over(877,158+82*i,279,75)||(!w.people[i].saved()&&p.over(x-21,y-22,43,43)))hover=i;
        }
        int selected=hover<0?controller.selection:hover;
        Neighbour subject=w.people[selected];
        if(subject.waiting()) {
            Patrol hero=w.player().self;
            int from=hero.onLine()?hero.lineTo():hero.cell();
            int[] path=map.path(from,subject.cell());
            Path2D trace=new Path2D.Double();
            trace.moveTo(xOf(from),yOf(from));
            for(int cell:path)trace.lineTo(xOf(cell),yOf(cell));
            p.g.setStroke(new BasicStroke(5));p.g.setColor(alpha(DEEP,177));p.g.draw(trace);
            p.g.setStroke(new BasicStroke(2.6f));p.g.setColor(SUN);p.g.draw(trace);
        }
        for(int j=0;j<PLACES.length;j++) {
            int x=xOf(PLACES[j]),y=yOf(PLACES[j]);
            int which=j==BASE?0:j==BELL?1:j==MILL?2:j==BEACON?5:w.lit(j)?4:3;
            if(w.lit(j))WinterLight.glow(p.g,x,y,97,85,true);
            p.sprite(art.buildings[which],x,y-11,j==BASE?62:51);
            if(j<4) {
                p.glyph(w.lit(j)?Glyph.FIRE:Glyph.PIN,x,y+11,18,w.lit(j)?GOLD:WHITE);
                p.hit("shelter"+j,x-23,y-33,47,58);
            }
        }
        for(int k=0;k<=w.index();k++)if(w.visible(k)) {
            Team team=w.team(k);int x=u(team.self.x()),y=v(team.self.y());
            Color c=k==w.index()?SUN:CYAN;
            p.g.setColor(DEEP);p.g.fillOval(x-12,y-12,24,24);
            p.spark(x,y,12,c);
            if(team.task()!=NONE)p.glyph(Glyph.PAW,u(team.fox.x()),v(team.fox.y()),20,CYAN);
        }
        for(Neighbour q:w.people) {
            boolean hot=q.id==selected;
            Color color=q.saved()?CYAN:q.cold()?CORAL:hot?SUN:WHITE;
            int x=u(q.x()),y=v(q.y()),row=195+q.id*82;
            if(!q.saved()) {
                face(p,q.id,x,y,hot?39:29,hot?SUN:q.waiting()?CORAL:CYAN,false);
                p.hit("person"+q.id,x-21,y-21,43,43);
            }
            if(hot) {
                p.fade(876,row-37,278,74,alpha(SUN,44),alpha(SUN,3),true);
                p.rect(876,row-36,2,72,SUN);
            }
            face(p,q.id,909,row,45,color,q.saved());
            p.text(PEOPLE[q.id],948,row-5,19,color,true);
            String state=w.assigned(q.id)&&q.waiting()?"狐狸在路上":q.state();
            p.text(state,948,row+21,15,q.cold()?CORAL:MUTED,false);
            p.right((q.id+1)+"",1137,row+5,15,alpha(WHITE,140),false);
            p.hit("person"+q.id,876,row-37,279,75);
            if(q.id!=5)p.line(880,row+41,1145,row+41,LINE);
        }
        p.text("接回"+PEOPLE[selected]+"  ·  "+PERKS[selected],49,707,20,GOLD,true);
        p.text("左键前往，右键派狐狸。按 1–6 选人，Enter 出发，Q 派遣。",49,751,17,INK,false);
        p.right(map.bridge()?"南桥已修好":map.ford()?"中段仍可过河":"中段断冰，北桥可通行",1145,707,17,CYAN,false);
        p.right("点亮木屋后，可以就近安置居民。",1145,751,16,MUTED,false);
    }
}
