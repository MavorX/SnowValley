package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;

import snowvalley.core.PassMap;
import snowvalley.core.Patrol;
import snowvalley.core.RescueNight;
import snowvalley.core.SnowMemory;
import static snowvalley.core.PassMap.*;
import static snowvalley.core.RescueNight.*;
import static snowvalley.ui.PassTerrain.*;

/** 在同一片林地上画出玩家、过去的队伍、可用的桥索和每一位乘客。 */
final class PassScene {
    private static final int WIDTH=1422, HEIGHT=800;
    private static final int[] BUILDING_H={305,195,195,295,236,235};
    private static final Color AURA=new Color(0xacfffd),RIM=new Color(0xffe3a8);
    private final Art library;
    private final NorthArt art;
    final PassTerrain ground;
    private final BufferedImage view=new BufferedImage(WIDTH,HEIGHT,BufferedImage.TYPE_INT_RGB);
    private final SceneScale scaler=new SceneScale();
    private final ArrayList<Piece> actors=new ArrayList<>();
    private int left,top;
    private double camX,camY,now;
    private long lastTime=-10000;
    private Graphics2D g;
    private RescueNight world;
    private int echoAt=-1;
    private static final class Piece {
        final int type,index,row;
        Piece(int type,int index,int y){this.type=type;this.index=index;row=y;}
    }

    PassScene(Art library,PassMap map) {
        this.library=library;
        art=library.northArt;art.prepare(library);
        ground=art.land(map);
    }

    int sx(double x){return px(x)-left-111;}
    int sy(double y){return py(y)-top;}
    int screenX(int cell){return sx(x(cell));}
    int screenY(int cell){return sy(y(cell));}
    double wx(int x){return (x+111+left)/(double)SX-.5;}
    double wy(int y){return (y+top)/(double)SY-.5;}
    int under(int x,int y){return tile(wx(x),wy(y));}
    void resetCamera(){lastTime=-10000;}

    private void aim(PaintKit p,double x,double y,boolean rewind) {
        double dt=Math.min(.15,Math.max(0,(p.time-lastTime)*.001));
        double targetX=Math.max(0,Math.min(W-WIDTH,px(x)-WIDTH*.5));
        double targetY=Math.max(0,Math.min(H-HEIGHT,py(y)-438));
        double weight=p.time-lastTime>880||rewind?1:1-Math.exp(-dt*9.8);
        camX+=(targetX-camX)*weight;camY+=(targetY-camY)*weight;
        lastTime=p.time;left=(int)Math.round(camX);top=(int)Math.round(camY);
    }

    private boolean near(int x,int y,int pad) {
        return x>=left-pad&&x<=left+WIDTH+pad&&y>=top-pad&&y<=top+HEIGHT+pad;
    }

    void draw(PaintKit p,SnowMemory history,double time,int preview,int cableEnd) {
        world=preview>=0?history.previewAt(preview):history.world();now=preview>=0?preview*DT:time;echoAt=preview;
        Patrol me=world.player().self;
        if(preview>=0)aim(p,history.current().x(preview),history.current().y(preview),true);
        else aim(p,me.x(),me.y(),false);
        g=view.createGraphics();setup(g);g.translate(-left,-top);
        g.drawImage(ground.valley,0,0,null);
        ground.crossings(g,world.map);
        double night=Math.min(1,world.elapsed()/107);
        int depth=world.map.mission==2?89:(int)(32+night*48);
        g.setColor(new Color(11,26,63,depth));g.fillRect(left,top,WIDTH,HEIGHT);
        riverGlints();
        path(history);
        buildings();
        supplies();
        for(PassMap.Line line:world.map.lines)cable(line.a,line.b,false,true);
        if(cableEnd>=0&&world.anchor(world.player())>=0)cable(world.anchor(world.player()),cableEnd,true,world.canBuild(world.player(),cableEnd));
        twinLights();
        people();
        if(preview>=0)preview(history);
        g.dispose();
        g=view.createGraphics();setup(g);
        flakes();
        g.dispose();
        edges();
        scaler.draw(p,view);
    }

    /** 队伍走出主视野后，实时显示它所在的另一块雪地。没有模拟或缓存第二个世界。 */
    void inset(PaintKit p,Patrol anchor,int x,int y,int width,int height) {
        Graphics2D main=g;
        int oldLeft=left,oldTop=top;
        double scale=.45;
        left=(int)Math.max(0,Math.min(W-width/scale,px(anchor.x())-width/scale*.5));
        top=(int)Math.max(0,Math.min(H-height/scale,py(anchor.y())-height/scale*.61));
        g=(Graphics2D)p.g.create();
        g.clipRect(x,y,width,height);
        g.translate(x,y);g.scale(scale,scale);g.translate(-left,-top);
        setup(g);
        g.drawImage(ground.valley,0,0,null);
        ground.crossings(g,world.map);
        g.setColor(new Color(5,27,57,80));
        g.fillRect(left,top,WIDTH,HEIGHT);
        buildings();supplies();
        for(PassMap.Line line:world.map.lines)cable(line.a,line.b,false,true);
        people();
        g.dispose();g=main;left=oldLeft;top=oldTop;
    }

    private void edges() {
        int[] out=((java.awt.image.DataBufferInt)view.getRaster().getDataBuffer()).getData();
        for(int y=0;y<163;y++) {
            double u=(163-y)/163.;
            int alpha=(int)(217*u*u),beta=(int)(241*u*(1.48-u*.48));
            int a=WIDTH*y,b=WIDTH*(HEIGHT-1-y);
            for(int i=0;i<WIDTH;i++) {
                out[a+i]=Slope.blend(out[a+i],0x061322,alpha);
                out[b+i]=Slope.blend(out[b+i],0x081525,beta);
            }
        }
    }

    private void riverGlints() {
        for(int i=0;i<150;i++) {
            double y=(i*.8712+now*(.38+.07*(i%4)))%ROWS;
            double x=river(y)+Math.cos(19.3124*i)*world.map.width(y)*.83;
            int v=px(x),w=py(y);
            if(!near(v,w,16)||world.map.passable(tile(x,y)))continue;
            int opacity=(int)(55+39*Math.sin(now*2+i));
            g.setColor(new Color(122,230,255,opacity));
            g.setStroke(new BasicStroke(1));
            g.drawLine(v,w,v+2,w+6+i%9);
        }
    }

    private void path(SnowMemory memory) {
        for(int k=0;k<=world.index();k++) {
            boolean prior=k!=world.index();
            SnowMemory.Track trail=memory.track(k);
            int start=Math.max(trail.start,world.ticks()-(prior?FPS*13:FPS*26));
            int end=Math.min(world.ticks(),trail.end());
            if(start>=end)continue;
            double lastX=trail.x(start),lastY=trail.y(start);
            int step=0;
            for(int i=start+1;i<=end;i++) {
                double x=trail.x(i),y=trail.y(i);
                if(Math.hypot(x-lastX,y-lastY)<.53)continue;
                double a=Math.atan2(y-lastY,x-lastX),side=(step++%2==0?-4:4);
                lastX=x;lastY=y;
                if(!trail.grounded(i)||!world.map.passable(tile(x,y)))continue;
                int fx=px(x)+(int)(side*Math.sin(a)),fy=py(y)-(int)(side*Math.cos(a));
                if(!near(fx,fy,16))continue;
                if(prior) {
                    glow(g,COOL,fx,fy,24,21);
                    g.setColor(AURA);g.fillOval(fx-2,fy-2,5,4);
                } else {
                    g.setColor(new Color(23,51,95,102));g.fillOval(fx-3,fy-2,8,5);
                    g.setColor(new Color(243,250,255,103));g.fillOval(fx-2,fy+1,7,2);
                }
            }
        }
        Team t=world.player();
        for(int j=0;j<2;j++) {
            Patrol a=j==0?t.self:t.fox;
            if(j==1&&t.task()==NONE)continue;
            int x=px(a.x()),y=py(a.y());
            for(int i=0;i<a.left();i++) {
                int target=a.node(i),tx=cx(target),ty=cy(target);
                if(near(tx,ty,38)) {
                    g.setStroke(new BasicStroke(j==0?2.2f:1.8f));
                    g.setColor(j==0?new Color(255,234,157,170):new Color(135,250,242,181));
                    g.drawLine(x,y,tx,ty);
                    if((i+1)%3==0)g.fillOval(tx-3,ty-3,6,6);
                }
                x=tx;y=ty;
            }
            if(a.left()>0) {
                int r=(int)(21+Math.sin(now*5)*5);
                g.setColor(j==0?RIM:AURA);g.setStroke(new BasicStroke(2));
                g.drawOval(x-r,y-r/2,r*2,r);
            }
        }
    }

    static int heightOf(int site) {
        return BUILDING_H[site];
    }

    private void buildings() {
        for(int i=0;i<PLACES.length;i++) {
            int place=PLACES[i],x=cx(place),y=cy(place);
            if(!near(x,y,370))continue;
            int img=i==BASE?0:i==BELL?1:i==MILL?2:i==BEACON?5:world.lit(i)?4:3;
            int h=heightOf(i);
            boolean lit=world.lit(i);
            if(lit) {
                glow(g,GOLD,x,y-12,491,293);
                glow(g,GOLD,x+18,y-5,263,129);
            }
            Composite old=g.getComposite();
            if(world.player().self.y()<PassMap.y(place)-3&&world.player().self.gap(place)<h/(double)SY+1.3) {
                g.setComposite(AlphaComposite.SrcOver.derive(.45f));
            }
            feet(g,art.buildings[img],x,y-5,h,false);
            g.setComposite(old);
            if(lit) {
                glow(g,GOLD,x+(i==BASE?43:6),y-(i==BEACON?225:76),94,82);
                if(i==BASE||i==HUT_EAST||i==HUT_WEST) {
                    int chimney=x-(i==BASE?62:44);
                    for(int j=0;j<22;j++) {
                        double age=(now*.32+j*.6813)%1.0;
                        int u=(int)(chimney-age*(50+world.wind(PassMap.x(place),PassMap.y(place))*77)+6*Math.sin(now*.78+j));
                        int v=(int)(y-h-age*81),r=(int)(3+age*14);
                        g.setColor(new Color(214,222,243,(int)(44*(1-age))));
                        g.fillOval(u-r,v-r,2*r,2*r);
                    }
                }
            }
        }
        for(int cell:LAMPS) {
            int x=cx(cell),y=cy(cell);
            if(!near(x,y,98))continue;
            glow(g,SHADE,x,y+4,123,52);
            feet(g,art.relics[world.lights()?1:0],x,y+6,98,false);
            if(world.lights()) {
                glow(g,GOLD,x+18,y-49,93,87);
                glow(g,GOLD,x,y,129,63);
            }
        }
    }

    private void supplies() {
        for(int i=0;i<STORES.length;i++) {
            int x=cx(STORES[i]),y=cy(STORES[i]);
            if(!world.stocked(i)||!near(x,y,110))continue;
            glow(g,SHADE,x,y,126,58);
            feet(g,art.tools[ropeBox(i)?2:3],x,y,61,false);
            Glyph.spark(g,x+16,y-52,5+(int)(2*Math.cos(now*3+i)),RIM);
        }
        for(Fire f:world.fires) {
            int x=cx(f.cell),y=cy(f.cell);
            if(!near(x,y,253))continue;
            int pulse=(int)(3*Math.cos(now*9)+4*Math.sin(now*5.65));
            glow(g,GOLD,x,y,446+pulse,308);
            glow(g,GOLD,x,y-35,209,181+pulse);
            feet(g,art.tools[4],x,y,90+pulse/2,false);
            for(int i=0;i<13;i++) {
                double k=(i*.067+now*(.63+i%4*.1))%1;
                int u=(int)(x+Math.sin(i*.79+now)*k*36-17*k);
                g.setColor(new Color(255,223,143,(int)(251*(1-k))));
                g.fillOval(u,(int)(y-53-k*99),3,4);
            }
        }
    }

    private void cable(int from,int to,boolean preview,boolean valid) {
        int ax=cx(from),ay=cy(from)-105,bx=cx(to),by=cy(to)-105;
        if(preview) {
            g.setColor(valid?new Color(170,255,235,218):new Color(255,117,99,218));
            int r=(int)(world.ropeLimit()*SX),v=(int)(world.ropeLimit()*SY);
            g.setStroke(new BasicStroke(2));
            g.drawOval(ax-r,ay+105-v,r*2,v*2);
            g.drawOval(bx-34,by+90,68,32);
        } else {
            for(int point:new int[]{from,to}) {
                glow(g,SHADE,cx(point),cy(point)+7,144,62);
                feet(g,art.tools[0],cx(point),cy(point)+8,118,false);
            }
        }
        Path2D cord=new Path2D.Double();
        cord.moveTo(ax,ay);cord.quadTo((ax+bx)/2.,(ay+by)/2.+37,bx,by);
        g.setStroke(new BasicStroke(6));g.setColor(new Color(0x2d3542));g.draw(cord);
        g.setStroke(new BasicStroke(2));g.setColor(preview?(valid?AURA:new Color(0xff7468)):new Color(0xd9c68d));g.draw(cord);
        int count=(int)(Math.hypot(ax-bx,ay-by)/36);
        for(int i=1;i<count;i++) {
            double p=i/(double)count;
            int x=(int)(ax+(bx-ax)*p),y=(int)(ay+(by-ay)*p+74*p*(1-p));
            glow(g,preview?COOL:GOLD,x,y,28,28);
            g.setColor(preview?AURA:RIM);g.fillOval(x-2,y-2,5,5);
        }
    }

    private void twinLights() {
        for(int i=0;i<world.index();i++)for(int j=i+1;j<=world.index();j++)if(world.linked(i,j)) {
            Patrol a=world.team(i).self,b=world.team(j).self;
            int ax=px(a.x()),ay=py(a.y())-36,bx=px(b.x()),by=py(b.y())-36;
            int count=9+(int)(Math.hypot(ax-bx,ay-by)/7);
            for(int m=0;m<=count;m++) {
                double f=m/(double)count;
                int x=(int)Math.round(ax+(bx-ax)*f);
                int y=(int)Math.round(ay+(by-ay)*f);
                int k=(int)(Math.sin(f*Math.PI)*Math.sin(f*14-now*3)*7);
                if(m%3==0)glow(g,f>.59?GOLD:COOL,x,y+k,68,43);
                if(m%2==0)g.setColor(AURA);else g.setColor(RIM);
                g.fillOval(x-2,y+k-2,4,4);
                if(m%7==0)Glyph.spark(g,x,y-k,5,AURA);
            }
            g.setColor(new Color(238,255,241,192));g.setStroke(new BasicStroke(1.7f));
            g.drawLine(ax,ay,bx,by);
        }
    }

    private void people() {
        actors.clear();
        for(Neighbour n:world.people)if(!n.saved()) {
            int x=px(n.x()),y=py(n.y());
            if(!near(x,y,173))continue;
            if(n.waiting())signal(n,x,y);
            if(n.status()==LEAD||n.status()==FOX) {
                Team t=world.team(n.owner());
                Patrol pilot=n.status()==LEAD?t.self:t.fox;
                int a=px(pilot.x()),b=py(pilot.y());
                if(n.lift()<.1&&!pilot.onLine()&&Math.hypot(a-x,b-y)<160) {
                    g.setColor(new Color(64,44,49));g.setStroke(new BasicStroke(3));
                    g.drawLine(a,b-22,x,y-12);
                    g.setColor(RIM);g.setStroke(new BasicStroke(1));
                    g.drawLine(a,b-23,x,y-13);
                }
            }
            actors.add(new Piece(0,n.id,y+(n.waiting()?0:-2)));
        }
        for(int k=0;k<=world.index();k++)if(world.visible(k)) {
            Team team=world.team(k);
            Patrol a=team.self;
            if((echoAt<0||k!=world.index())&&(!team.departing()||world.following(k)>0))actors.add(new Piece(1,k,py(a.y())));
            if(k==world.index()||team.task()!=NONE)actors.add(new Piece(2,k,py(team.fox.y())));
        }
        actors.sort(Comparator.comparingInt(o->o.row));
        for(Piece piece:actors) {
            if(piece.type==0)passenger(world.people[piece.index]);
            else character(world.team(piece.index),piece.type==2);
        }
    }

    private void signal(Neighbour n,int x,int y) {
        int r=(int)(44+((now*.59+n.id*.27)%1)*47);
        int value=(int)(165*(1-(r-44)/47.));
        g.setColor(new Color(255,192,114,Math.max(0,value)));
        g.setStroke(new BasicStroke(2));
        g.drawOval(x-r,y-r/2,2*r,r);
        glow(g,n.cold()?COOL:ROSE,x,y,116,64);
        if(n.cold())return;
        int fx=x-36,fy=y-42;
        g.setColor(new Color(0x5b342c));g.fillRect(fx-1,fy,4,43);
        for(int j=0;j<9;j++) {
            double f=(now*.57+j*.137)%1;
            int u=(int)(fx-f*f*42+Math.sin(f*6+now*2)*4),v=(int)(fy-f*74);
            int k=(int)(5+f*13);
            g.setColor(new Color(235,87,53,(int)(66*(1-f))));
            g.fillOval(u-k,v-k,k*2,k*2);
        }
        glow(g,ROSE,fx,fy-9,74,74);
        Glyph.spark(g,fx,fy-8,9,RIM);
    }

    private void passenger(Neighbour n) {
        int x=px(n.x()),y=py(n.y());
        int role=art.cast[n.id];
        boolean echo=n.owner()>=0&&n.owner()!=world.index()&&n.status()!=RETURN;
        if(n.lift()>.01)return;
        if(n.waiting()) {
            int h=art.cutHeights[n.id]+(int)Math.round(Math.sin(now*2+n.id)*1.2);
            glow(g,SHADE,x,y,94,31);
            feet(g,art.people[role],x,y,h+10,false);
            if(n.cold()) {
                g.setColor(new Color(223,249,255,141));
                for(int k=0;k<8;k++)g.fillOval(x-21+k*6,y-4-(k*9%6),12,10);
            }
        } else {
            boolean mirror;
            if(n.status()==RETURN)mirror=n.body.mirror();
            else {
                Team t=world.team(n.owner());
                Patrol pilot=n.status()==FOX?t.fox:t.self;
                mirror=pilot.mirror();
                if(Math.hypot(px(pilot.x())-x,py(pilot.y())-y)<42)x+=mirror?38:-38;
            }
            glow(g,SHADE,x,y,126,41);
            feet(g,echo?art.ghostSled[role]:art.passengers[role],x,y,role==5?69:81,mirror);
        }
    }

    private void character(Team team,boolean fox) {
        Patrol a=fox?team.fox:team.self;
        boolean ghost=team!=world.player();
        int x=px(a.x()),y=py(a.y());
        if(!near(x,y,190))return;
        if(fox&&a.gap(team.self.cell())<1.05&&team.task()==NONE) {
            x+=team.self.mirror()?49:-47;y+=12;
        }
        if(a.onLine()) {
            double u=a.progress()*a.progress()*(3-2*a.progress());
            int h=(int)(102-74*u*(1-u));
            glow(g,SHADE,x,y,139,55);
            feet(g,ghost?art.echoCart:art.tools[1],x,y-h+94,101,false);
            return;
        }
        int h=fox?53:108;
        int frame=a.frame();
        boolean flip=a.mirror();
        BufferedImage sprite=fox?(ghost?art.vixens:library.fox)[frame]:(ghost?art.ghosts:library.scout)[frame];
        int shift=fox?(a.direction()==2?-8:flip?10:-10):(flip?10:-10);
        if(!fox) {
            glow(g,ghost?COOL:GOLD,x,y-11,187,97);
            if(ghost)glow(g,COOL,x,y-52,131,157);
        }
        glow(g,SHADE,x,y,fox?111:88,fox?25:37);
        if(a.moving()) {
            int q=team.boost()>0?16:7;
            for(int j=0;j<q;j++) {
                double u=(now*2.3+j*.67)%1;
                int tx=(int)(x+(a.tailX(4)-a.x())*SX*u+(j%2==0?1:-1)*u*(10+j));
                int ty=(int)(y+(a.tailY(4)-a.y())*SY*u-Math.sin(u*Math.PI)*(5+j));
                int alpha=(int)(230*(1-u));
                g.setColor(new Color(218,239,255,alpha));
                g.fillOval(tx,ty,4,4);
            }
        }
        int dy=(int)Math.round(a.bob()+Math.sin(now*2.61)*.81);
        feet(g,sprite,x+shift,y-dy,h,flip);
        if(!fox) {
            int lampX=x+(flip?-1:1)*26,lampY=y-35-dy;
            glow(g,ghost?COOL:GOLD,lampX,lampY,65,58);
            if(!ghost)feet(g,art.lantern,lampX,lampY+9,20,false);
            else Glyph.spark(g,lampX,lampY,9,AURA);
        }
    }

    private void preview(SnowMemory memory) {
        g.setColor(new Color(3,21,49,127));g.fillRect(left,top,WIDTH,HEIGHT);
        SnowMemory.Track route=memory.current();
        int x=px(route.x(echoAt)),y=py(route.y(echoAt));
        for(int k=memory.earliest()+1;k<=memory.world().ticks();k++) {
            double u=route.x(k),v=route.y(k);
            int cx=px(u),cy=py(v);
            if(!near(cx,cy,50))continue;
            Color col=k<echoAt?new Color(255,223,157,211):AURA;
            g.setStroke(new BasicStroke(3));g.setColor(col);
            g.drawLine(px(route.x(k-1)),py(route.y(k-1)),cx,cy);
            if(k%12==0)Glyph.spark(g,cx,cy,5,col);
        }
        glow(g,COOL,x,y-35,227,187);
        Patrol at=world.player().self;
        feet(g,art.ghosts[at.frame()],x+(at.mirror()?10:-10),y,108,at.mirror());
        g.setColor(AURA);g.drawOval(x-49,y-18,98,36);
    }

    private void flakes() {
        double strength=world.wind(world.player().self.x(),world.player().self.y());
        if(world.storm()) {
            int cx=px(world.frontX())-left;
            for(int i=0;i<10;i++) {
                int x=cx+(int)(Math.sin(i*35+now*.68)*413);
                int y=(int)(Math.sin(i*49+now*.41)*514+380);
                g.setColor(new Color(174,212,247,13));
                g.fillOval(x-580,y-231,1160,462);
            }
        }
        int count=world.storm()?313:111;
        g.setStroke(new BasicStroke(1.3f));
        for(int i=0;i<count;i++) {
            double z=(i*.763)%1,fall=(15+46*z),t=now+14*i;
            int x=(int)((1619+((i*271-left*(.13+.40*z)-t*(28+31*z))%1619))%1619)-55;
            int y=(int)((870+(i*181-top*(.08+.3*z)+t*fall)%870)%870)-29;
            int r=(int)(1.15+2.4*z);
            int opacity=(int)(71+z*126);
            g.setColor(new Color(224,242,255,opacity));
            if(i>=111) {
                double intensity=world.wind((x+left)/(double)SX,(y+top)/(double)SY);
                if(intensity<.13)continue;
                int drift=(int)((4444-(now*391)%1440)%1440);
                x=(x+drift)%1440;
                g.drawLine(x,y,x-(int)(intensity*44),y+5);
            } else g.fillOval(x,y,r,r);
        }
        if(strength>.2) {
            g.setColor(new Color(189,213,244,(int)(39*strength)));
            g.fillRect(0,0,WIDTH,HEIGHT);
        }
    }
}
