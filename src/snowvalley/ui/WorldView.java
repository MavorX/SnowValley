package snowvalley.ui;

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
        // 在上方为塔尖留出天空。接近南坡时随脚步收起留白，避开下栏。
        boolean tower = explorer.region().index != 1;
        double anchor = tower ? Math.max(505, 650 - 265 * (zoom - 1200.0/1536)) : 505;
        double ty = Math.min(1024 - 800 / zoom, Math.max(tower ? -34 : 0, explorer.y() - anchor / zoom));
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
            case BEACON: return Art.TOWER;
            case REPLY: return Art.SCROLL;
            default: return Art.STAR;
        }
    }

    void draw(PaintKit p, GameSession game) {
        Graphics2D g = p.g;
        Region region = explorer.region();
        AffineTransform transform = g.getTransform();
        g.scale(zoom, zoom);
        g.translate(-cameraX, -cameraY);
        BufferedImage scene = p.art.landscape(region.index, game.route());
        landscape(p, scene, region.index);
        residents(p, game);
        actors(p);
        if (region.index == 1 && game.route().woodOpen()) { nearRail(g, scene); }
        g.setTransform(transform);
        p.snow(15);
        String focus = terrain(p,game);
        if (!places && zoom <= .80) { PictureClues.hangingNote(p,game); }
        String event = p.time < toastUntil ? toast : "";
        JourneyHud.draw(p,game,explorer,soundOn,places,event.isEmpty() ? "" : headline,event.isEmpty() ? focus : event);
    }

    private void landscape(PaintKit p, BufferedImage scene, int area) {
        Graphics2D g = p.g;
        background.draw(g,scene);
        float t = Math.max(0, (p.time-repairedAt)/1250f);
        if (t < 1) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, 1 - t*t*(3-2*t))));
            g.drawImage(p.art.beforeRepair(area), 0, 0, null);
            g.setComposite(old);
        }
    }

    /** 桥面与远侧栏杆在角色身后。近侧横杆与两根立柱从同幅原画取景，遮住穿行的脚步。 */
    private void nearRail(Graphics2D g, BufferedImage scene) {
        if (!onBridge(explorer.x(), explorer.y()) && !onBridge(explorer.foxX(), explorer.foxY())) { return; }
        g.drawImage(scene, 532,822,741,842, 532,822,741,842, null);
        g.drawImage(scene, 515,820,536,887, 515,820,536,887, null);
        g.drawImage(scene, 740,821,759,888, 740,821,759,888, null);
    }

    private boolean onBridge(double x, double y) { return x > 468 && x < 820 && y >= 816 && y < 888; }

    private void residents(PaintKit p, GameSession game) {
        PostRoute route = game.route();
        if (game.area() == 0 && route.stop() == Stop.REPLY) {
            p.sprite(p.art.details[0], 1119, 576, 75);
            p.icon(Art.POSTMASTER, 1119, 529, 98);
        }
        if (game.area() == 2 && route.towerOpen() && !route.lit()) {
            p.sprite(p.art.details[0], 1382, 397, 65);
            p.icon(Art.KEEPER, 1382, 353, 97);
        }
    }

    /** 任何距离都能点实物。木料堆、雪橇等小实物在遮挡它的大景物之后注册。 */
    private String terrain(PaintKit p,GameSession game) {
        p.hit("terrain",0,0,1200,800);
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
        boolean byFox = !supplies && over<0 && p.hit("sniff",fox.x-25,fox.y-40,50,44);
        if (places) {
            int highlighted=-1;
            for (int i=0;i<Region.SITES;i++) {
                if (nameplate(p,game,i,i==over)) { highlighted=i; }
            }
            if (rest.intersects(0,74,1200,625)) {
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
        if (!r.intersects(0,74,1200,625)) { return false; }
        boolean below = r.y<132;
        int y = below ? Math.min(640,r.y+r.height+1) : r.y;
        int x = (int) r.getCenterX();
        if (places) {
            if (id==5) { x+=10; }
            if (id==2) { x-=12; }
            if (id==3) { x-=12; }
            if (id==13) { x-=9; }
            if (id==20) { x+=27; y+=9; }
            if (id==16) { x-=9; }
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
            int top=(int)Math.round(feet.y-(75+explorer.y()/13)*zoom);
            if (Math.abs(feet.x-x)<125 && feet.y>y-56 && top<y) { y=top-6; }
        }
        return bubble(p,"site"+local,x,y,label,tint,icon,places,below);
    }

    /** 气泡本身也可点。塔尖接近上栏时把尖角翻到上方，让文字落在塔脚。 */
    private boolean bubble(PaintKit p,String action,int x,int tip,String label,int style,int icon,
            boolean small,boolean below) {
        int font=small?16:19;
        int width=Math.max(small?82:133, label.length()*font + (icon==-1 ? 35 : 62));
        int h=small?34:46;
        x=Math.max(width/2+6,Math.min(1194-width/2,x));
        int y=below?tip:tip-h;
        y=Math.max(81,Math.min(697-h,y));
        boolean hot=p.hit(action,x-width/2,y,width,h);
        if (hot && style!=2) { style=1; }
        BufferedImage paper=p.art.detailLevel(p.art.tags[style],width*p.g.getTransform().getScaleX());
        p.g.drawImage(paper,x-width/2,below?y+h:y,width,below?-h:h,null);
        int middle=y+(int)Math.round(h*(below?.59:.41));
        int ix=x-width/2+(small?18:24);
        if (icon>=0) { p.icon(icon,ix,middle,small?18:26); }
        if (icon==-2) { p.sprite(p.art.pointers[Pointers.LOCKED],ix,middle,19); }
        Color ink=style==2 ? PaintKit.INK : PaintKit.WHITE;
        p.center(label,x+(icon==-1?0:small?11:14),middle,font,ink,true);
        return hot;
    }

    private void actors(PaintKit p) {
        double x = explorer.x(), y = explorer.y();
        double fx = explorer.foxX(), fy = explorer.foxY();
        double height = 71 + y/13;
        double dip = Math.sin(Math.PI*Math.min(1, Math.max(0,(p.time-digTime)/390.0)));
        p.sprite(p.art.details[0], (int)Math.round(x), (int)Math.round(y), (int)(height*.57));
        if (fy <= y) { fox(p,fx,fy); }
        putFeet(p, p.art.scout[explorer.frame()], x, y-explorer.lift(), height-10*dip, false);
        if (fy > y) { fox(p,fx,fy); }
    }

    private void fox(PaintKit p, double x, double y) {
        int facing=explorer.foxFacing(), frame=explorer.foxFrame();
        double height=27+y/39;
        double shadow = facing < 2 ? .73 : facing < 4 ? 1.24 : .99;
        p.sprite(p.art.details[0], (int)Math.round(x), (int)Math.round(y), (int)(height*shadow));
        // 原正背向图集两次伸出的都是同一只脚。左右交替着地。
        boolean mirror = facing<2 && frame%4>=2;
        if (mirror) { frame-=2; }
        putFeet(p,p.art.fox[frame],x,y,height,mirror);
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
