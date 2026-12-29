package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import java.awt.Color;

import snowvalley.core.GameSession;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;
import snowvalley.world.Explorer;
import snowvalley.world.Region;

/** 将交互放在景物上。相机缩放、角色行走、近侧桥栏和鼠标命中使用同一坐标变换。 */
final class WorldView {
    private final Explorer explorer;
    private final SceneCache background = new SceneCache();
    private final Backdrop fullView = new Backdrop();
    private final SnowTracks tracks = new SnowTracks();
    private int side;
    private double zoom = 1200.0 / 1536;
    private double cameraX, cameraY;
    private long digTime = -3000, toastUntil, repairedAt = -5000;
    private String toast = "", headline = "";
    boolean soundOn;
    private boolean places;
    private int target = -1, hover = -1, feedbackSite = -1, feedbackIcon = -1;
    private long feedbackEnd;
    private String feedback = "";

    void aim(int local) {
        target = local;
        if (local >= 0) { places=false; feedbackEnd=0; toastUntil=0; }
    }

    boolean showPlaces() { return places; }
    void togglePlaces() { places = !places; hover = -1; feedbackEnd = 0; toastUntil=0; }

    void reply(int site, String label, int icon, long now) {
        places = false;
        feedbackSite = site;
        feedback = label;
        feedbackIcon = icon;
        feedbackEnd = now + 2300;
    }

    WorldView(Explorer explorer) {
        this.explorer = explorer;
        updateCamera(1);
    }

    void zoom(int rotation) {
        zoom = Math.max(1200.0 / 1536, Math.min(1.48, zoom - rotation * .08));
        updateCamera(1);
    }

    void updateCamera(double weight) {
        double tx = Math.min(1536 - 1200 / zoom, Math.max(0, explorer.x() - 600 / zoom));
        double ty = Math.min(1024 - 800 / zoom, Math.max(0, explorer.y() - 493 / zoom));
        cameraX += (tx - cameraX) * weight;
        cameraY += (ty - cameraY) * weight;
    }

    void repair(long now) { repairedAt = now; }
    void dug(long now) { digTime = now; }

    void message(String value, long now) {
        message("",value,now);
    }

    void message(String title, String value, long now) {
        headline=title;
        toast = value;
        toastUntil = now + 3300;
    }

    Point world(int x, int y) {
        return new Point((int) Math.round(cameraX + x / zoom), (int) Math.round(cameraY + y / zoom));
    }

    Point screen(Point world) {
        return new Point((int) Math.round((world.x - cameraX) * zoom),
                (int) Math.round((world.y - cameraY) * zoom));
    }

    static int object(Stop step) {
        switch (step) {
            case BOX: return Art.MAIL;
            case CLOCK: return Art.KEY;
            case SLEIGH: return Art.SLED;
            case RANGER: return Art.HOUSE;
            case FIRE: return Art.FIRE;
            case TIMBER: return Art.WOOD;
            case ARCH: case BOATHOUSE: return Art.LENS;
            case MIRROR: return Art.SPIKES;
            case FLAG_ONE: case FLAG_TWO: case FLAG_THREE: return Art.FLAG;
            case PIER: return Art.LANTERN;
            case BEACON: return Art.LANTERN;
            case REPLY: return Art.SCROLL;
            default: return Art.STAR;
        }
    }

    void draw(PaintKit p, GameSession game) {
        Graphics2D g = p.g;
        Region region = explorer.region();
        BufferedImage scene = p.art.landscape(region.index, game.route());
        boolean fixed=zoom==1200.0/1536 && cameraX==0 && cameraY==0 && p.time-repairedAt>=1250;
        if(fixed) {
            fullView.draw(p,scene,0,b->{
                AffineTransform saved=b.g.getTransform();
                b.g.scale(zoom,zoom);
                b.art.borders[region.index].draw(b.g,scene);
                b.g.setTransform(saved);
                branches(b);
                JourneyHud.shade(b);
            });
        }
        AffineTransform transform = g.getTransform();
        g.scale(zoom, zoom);
        g.translate(-cameraX, -cameraY);
        side=p.wing;
        if(!fixed) { landscape(p,scene,region.index); }
        WinterLight.scene(p,region.index,game.route());
        tracks.draw(p,explorer);
        if(explorer.goal()!=null && target<0) {
            Point dest=explorer.goal();
            g.setColor(alpha(GOLD,205));
            g.drawOval(dest.x-16,dest.y-6,32,12);
            p.spark(dest.x,dest.y-4,8,GOLD);
        }
        residents(p, game);
        actors(p);
        if (region.index == 1 && game.route().woodOpen()) { nearRail(g, scene); }
        g.setTransform(transform);
        if(!fixed) { branches(p); JourneyHud.shade(p); }
        p.snow(region.index==1?45:58);
        String focus = terrain(p,game);
        if (!places && zoom <= .80) { PictureClues.hangingNote(p,game); }
        String event = p.time < toastUntil ? toast : "";
        JourneyHud.draw(p,game,explorer,soundOn,places,event.isEmpty() ? "" : headline,event.isEmpty() ? focus : event);
    }

    private void landscape(PaintKit p, BufferedImage scene, int area) {
        Graphics2D g = p.g;
        background.draw(g,scene,p.art.borders[area]);
        float t = Math.max(0, (p.time-repairedAt)/1250f);
        if (t < 1) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, 1 - t*t*(3-2*t))));
            g.drawImage(p.art.station(area), 0, 0, null);
            g.setComposite(old);
        }
    }

    /** 桥面与远侧栏杆在角色身后。近侧横杆与两根立柱从同幅原画取景，遮住穿行的脚步。 */
    private void nearRail(Graphics2D g, BufferedImage scene) {
        if (!onBridge(explorer.x(), explorer.y()) && !onBridge(explorer.foxX(), explorer.foxY())) { return; }
        g.drawImage(scene,501,832,766,849,501,832,766,849,null);
        g.drawImage(scene,478,812,509,879,478,812,509,879,null);
        g.drawImage(scene,744,813,780,887,744,813,780,887,null);
    }

    private boolean onBridge(double x, double y) { return x > 468 && x < 820 && y >= 816 && y < 888; }

    private void residents(PaintKit p, GameSession game) {
        PostRoute route = game.route();
        if (game.area() == 0 && route.stop() == Stop.REPLY) {
            shadow(p,1107,607,65);
            putFeet(p,p.art.cast[1],1116,608,103,false);
        }
        if (game.area() == 2 && route.towerOpen() && !route.lit()) {
            shadow(p,1375,407,70);
            putFeet(p,p.art.cast[0],1375,407,107,false);
        }
    }

    /** 任何距离都能点实物。木料堆、雪橇等小实物在遮挡它的大景物之后注册。 */
    private String terrain(PaintKit p,GameSession game) {
        int minX=Math.max(-side,screen(new Point(0,0)).x);
        int maxX=Math.min(1200+side,screen(new Point(1536,0)).x);
        p.hit("terrain",minX,0,maxX-minX,800);
        Region region = explorer.region();
        int over = -1;
        for (int i=0; i<Region.SITES; i++) {
            int local = SceneSites.layer(region.index,i);
            Rectangle r = box(region.id(local));
            if (p.hit("site"+local,r.x,r.y,r.width,r.height)) { over=local; }
        }
        Rectangle rest=project(SceneSites.provisions(region.index));
        boolean supplies=p.hit("bag",rest.x,rest.y,rest.width,rest.height);
        Point fox = screen(new Point((int) explorer.foxX(),(int) explorer.foxY()));
        // 狐狸贴着物件时优先让玩家挖宝，避免误把一次挖掘变成新的嗅探。
        boolean byFox = !supplies && over<0 && p.hit("sniff",fox.x-30,fox.y-47,60,54);
        if (places) {
            int highlighted=-1;
            for (int i=0;i<Region.SITES;i++) {
                if (nameplate(p,game,i,i==over)) { highlighted=i; }
            }
            if (rest.intersects(0,74,1200,644)) {
                int y=region.index==1?rest.y-27:rest.y;
                int x=(int)rest.getCenterX()+(region.index==1?42:0);
                supplies |= bubble(p,"bag",x,y,"补给",2,Art.COCOA,true,false);
            }
            if (supplies) { return "休息或喝热可可"; }
            if (highlighted>=0) { over=highlighted; }
            return over<0 ? "点地名或场景里的实物" : SceneSites.verb(game,region.id(over));
        }
        if (supplies) {
            bubble(p,"bag",(int)rest.getCenterX(),rest.y,"查看补给",0,Art.COCOA,false,false);
            return "可以喝热可可或回营休息";
        }
        if (byFox && !explorer.moving()) {
            bubble(p,"sniff",fox.x,fox.y-46,"闻一闻附近",0,Art.FOX,false,false);
            return "狐狸会在你附近找一处宝藏";
        }
        if (over<0 && hover>=0) {
            Rectangle r=box(region.id(hover));
            if (p.over((int)r.getCenterX()-91,r.y-56,182,60)) { over=hover; }
        }
        hover=over;
        if (feedbackEnd>p.time && (over<0 || over==feedbackSite)) {
            tag(p,game,feedbackSite,feedback,2,feedbackIcon,false);
        } else if (over>=0 && over!=target) {
            int id=region.id(over);
            boolean closed=SceneSites.closed(game,id), done=SceneSites.finished(game,id);
            boolean flag=game.route().onIce() && PostRoute.flagSite(id);
            int icon = done ? Art.CHECK : closed ? -1 : flag ? Art.FLAG :
                    game.energyCost(id)>game.player().energy() ? Art.ENERGY :
                    game.route().at(id) ? object(game.route().stop()) : Art.SPADE;
            tag(p,game,over,SceneSites.verb(game,id),closed || done ? 2 : 0,icon,false);
            if (done) { return "这处宝藏已取走"; }
            if (closed) { return SceneSites.reason(game,id); }
            if (flag) { return game.route().stop().hint; }
            int cost=game.energyCost(id);
            if (cost>game.player().energy()) { return "点此处查看补给和休息地点"; }
            if (cost>0) { return "挖宝耗 "+cost+" 体力，右击可侦查"; }
        } else if (target>=0) {
            tag(p,game,target,"前往"+region.names[target],0,-1,false);
        } else if (game.route().objectiveArea()==game.area() && !game.searching()) {
            int id=game.route().stop().id;
            tag(p,game,id%12,SceneSites.verb(game,id),1,object(game.route().stop()),true);
        }
        return "";
    }

    private Rectangle box(int id) { return project(SceneSites.bounds(id)); }

    private Rectangle project(Rectangle r) {
        Point a=screen(r.getLocation());
        return new Rectangle(a.x,a.y,(int)Math.round(r.width*zoom),(int)Math.round(r.height*zoom));
    }

    static Rectangle landmarkBounds(Stop stop, Point at) {
        return stop.id>=0 ? SceneSites.bounds(stop.id) : new Rectangle(at.x-45,at.y-65,90,90);
    }

    private boolean nameplate(PaintKit p,GameSession game,int local,boolean active) {
        int id=explorer.region().id(local);
        boolean done=SceneSites.finished(game,id), locked=SceneSites.closed(game,id);
        boolean main=SceneSites.mainAction(game,id);
        return tag(p,game,local,SceneSites.name(id),active || main ? 1 : done || locked ? 2 : 0,
                done ? Art.CHECK : locked ? -2 : -1,true);
    }

    private boolean tag(PaintKit p,GameSession game,int local,String label,int tint,int icon,boolean guide) {
        int id=game.area()*12+local;
        Rectangle r=box(id);
        if (!r.intersects(-side,70,1200+2*side,638)) { return false; }
        boolean below = r.y<114;
        int y = below ? Math.min(634,r.y+r.height+4) : r.y-3;
        int x = (int) r.getCenterX();
        if (places) {
            if (id==5) { x+=13; y+=17; }
            if (id==2) { x-=12; }
            if (id==3) { x-=12; }
            if (id==12) { x-=24; }
            if (id==13) { x-=9; }
            if (id==20) { x+=90; y+=67; }
            if (id==21) { y+=18; }
            if (id==16) { x-=9; }
            if (id==26) { x+=26; }
            if (id==29) { x+=24; }
            if (id==32) { x-=66; }
            if (id==33) { x+=20; }
            if (id==34) { x+=29; }
            if (id==28) { x-=10; }
        } else if (guide && hover<0) {
            y+=(int)Math.round(2.5*Math.sin(p.time/380.0));
        }
        // 邮差蹲下挖掘时，回执在耳尖上方出现。不会用“已找到”挡住角色。
        if (!below && !places) {
            Point feet=screen(explorer.position());
            int top=(int)Math.round(feet.y-(88+explorer.y()/13)*zoom);
            if (Math.abs(feet.x-x)<125 && feet.y>y-56 && top<y) { y=top-6; }
        }
        return bubble(p,"site"+local,x,y,label,tint,icon,places,below);
    }

    /** 原画中的两侧枝干位于相机前，跟随镜头轻微错动，不改变地图坐标。 */
    private void branches(PaintKit p) {
        if(p.wing==0) { return; }
        BufferedImage image=p.art.wings.get();
        int parallax=(int)Math.round((cameraX-(1536-1200/zoom)*.5)*.035);
        int top=(int)(-cameraY*.042);
        int band=198+p.wing, inset=198-p.wing/2;
        int left=p.left-inset-parallax, right=p.right+inset-parallax;
        p.fade(p.left,0,p.wing+33,800,alpha(DEEP,129),alpha(DEEP,0),true);
        p.fade(1167,0,p.wing+33,800,alpha(DEEP,0),alpha(DEEP,146),true);
        p.g.drawImage(image,left,top,left+band,830+top,0,0,370,image.getHeight(),null);
        p.g.drawImage(image,right-band,top,right,830+top,image.getWidth()-370,0,image.getWidth(),image.getHeight(),null);
    }

    private boolean bubble(PaintKit p,String action,int x,int tip,String label,int style,int icon,
            boolean small,boolean below) {
        int font=small?16:17;
        int w=Math.max(small?76:94,p.measure(label,font,false)+(icon==-1?34:57));
        int h=small?31:37;
        x=Math.max(w/2+9-side,Math.min(1191+side-w/2,x));
        int y=below?tip+11:tip-h-11;
        y=Math.max(76,Math.min(702-h,y));
        boolean hot=p.hit(action,x-w/2,y-2,w,h+5);
        boolean primary=hot||style==1;
        Color color=primary?GOLD:style==2?MUTED:INK;
        int mid=y+h/2;
        if(primary) {
            WinterLight.glow(p.g,x,mid,w+63,h+33,true);
            p.stroke(x,mid,w,h,new Color(10,24,35,244),GOLD);
        } else {
            p.stroke(x,mid,w,h,alpha(NIGHT,222),alpha(color,152));
        }
        if(!small) {
            int ty=below?y-6:y+h+6;
            p.gem(x,ty,5,color,true);
        }
        int ix=x-w/2+20;
        if(icon==Art.CHECK) { p.glyph(Glyph.CHECK,ix,mid,18,GREEN); }
        else if(icon==-2) { p.glyph(Glyph.LOCK,ix,mid,16,MUTED); }
        else if(icon==Art.MAIL) { p.glyph(Glyph.LETTER,ix,mid,19,color); }
        else if(icon==Art.FOX) { p.glyph(Glyph.PAW,ix,mid,19,color); }
        else if(icon==Art.FLAG) { p.glyph(Glyph.FLAG,ix,mid,19,color); }
        else if(icon==Art.ENERGY) { p.glyph(Glyph.LEAF,ix,mid,19,GREEN); }
        else if(icon==Art.FIRE) { p.glyph(Glyph.FIRE,ix,mid,19,GOLD); }
        else if(icon>=0) { p.icon(icon,ix,mid,small?17:21); }
        p.center(label,x+(icon==-1?0:12),mid-1,font,color,false);
        return hot;
    }

    private void actors(PaintKit p) {
        double x=explorer.x(),y=explorer.y(),fx=explorer.foxX(),fy=explorer.foxY();
        double height=84+y/13;
        double dip=Math.sin(Math.PI*Math.min(1,Math.max(0,(p.time-digTime)/390.0)));
        int frame=explorer.frame(), direction=frame/4;
        boolean mirror=direction==2||direction==4||direction==6;
        BufferedImage hare=p.art.scout[frame];
        double center=x-(mirror?-1:1)*height*(direction<2?.097:.117);
        if(explorer.region().index==2 && y>453 && x>260 && x<1220) {
            reflection(p,hare,center,y,height,mirror);
        }
        shadow(p,x,y,height*.59);
        if(fy<=y) { fox(p,fx,fy); }
        putFeet(p,hare,center,y-explorer.lift(),height-10*dip,mirror);
        if(fy>y) { fox(p,fx,fy); }
    }

    private static void shadow(PaintKit p,double x,double y,double width) {
        for(int i=0;i<6;i++) {
            int w=(int)(width*(1.07-.11*i)),h=(int)(w*.29);
            p.g.setColor(new Color(5,14,36,31));
            p.g.fillOval((int)x-w/2,(int)y-h/2,w,h);
        }
    }

    private void fox(PaintKit p,double x,double y) {
        int facing=explorer.foxFacing(),frame=explorer.foxFrame();
        double height=(35+y/33)*(facing<2?1.1:1);
        boolean mirror=facing==2||facing==4||facing==6;
        BufferedImage fox=p.art.fox[frame];
        double dx=facing==0?-.18:facing==1?0:(mirror?1:-1)*(facing<4?.22:.18);
        double cx=x+height*dx;
        if(explorer.region().index==2 && y>453 && x>260 && x<1220) { reflection(p,fox,cx,y,height,mirror); }
        shadow(p,x,y,height*(facing<2?.76:1.32));
        putFeet(p,fox,cx,y,height,mirror);
    }

    private void reflection(PaintKit p,BufferedImage frame,double x,double y,double h,boolean mirror) {
        Graphics2D g=p.g;
        AffineTransform before=g.getTransform();
        Composite old=g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(.19f));
        g.translate(0,y*2);
        g.scale(1,-1);
        putFeet(p,frame,x,y-3,h,mirror);
        g.setTransform(before);
        g.setComposite(old);
    }

    /** 以脚底为缩放锚点，保留小数位置，图集轮廓的高低变化不会带着角色上下跳。 */
    private void putFeet(PaintKit p, BufferedImage frame, double x, double y, double h, boolean mirror) {
        double w = h*frame.getWidth()/frame.getHeight();
        BufferedImage source = p.art.detailLevel(frame, Math.max(h,w)*p.g.getTransform().getScaleX());
        AffineTransform placement = AffineTransform.getTranslateInstance(x+(mirror?w:-w)/2,y-h);
        placement.scale((mirror?-w:w)/source.getWidth(),h/source.getHeight());
        p.g.drawImage(source,placement,null);
    }
}
