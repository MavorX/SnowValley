package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.image.BufferedImage;

import snowvalley.core.GameMap;
import snowvalley.core.PostRoute.Stop;
import snowvalley.core.GameSession;
import snowvalley.core.PostRoute;
import snowvalley.core.RandomEvent;
import snowvalley.world.Region;

/** 邮图只允许在已开通的驿站间换乘，选中本区雪堆仍然要沿可通行的路线步行。 */
final class TravelPages {
    private TravelPages() {
    }

    static void atlas(PaintKit p, GameSession game, int page, boolean tracks, boolean findingFuel) {
        PostRoute route = game.route();
        Region region=Region.ALL[page];
        p.page(page,"POST  ROUTE","雪谷地图");
        p.exit("back","收起地图","M");
        for(int i=0;i<Region.ALL.length;i++) {
            int cx=417+191*i;
            p.tab("area"+i,Region.ALL[i].name,cx,177,i==page);
            if(!route.visited(i)) { p.glyph(Glyph.LOCK,cx-65,105,16,MUTED); }
            else if(i==game.area()) { p.glyph(Glyph.PIN,cx-65,105,17,GREEN); }
        }
        if(!route.visited(page)) {
            p.glyph(Glyph.LOCK,600,296,76,GOLD);
            p.brush("这段邮路还没开通",600,413,35,INK);
            p.center(route.barrier(page),600,481,20,MUTED,false);
            p.button("area"+route.objectiveArea(),"查看当前任务","",600,632,260);
            return;
        }
        BufferedImage map=p.art.landscape(page,route);
        int mx=69,my=232,mw=546,mh=364;
        p.plate(map,mx,my,mw,mh,false);
        int total=region.explored(game.map());
        p.title(region.name,66,204,23,INK);
        p.right("已挖   "+total+" / 12 处",619,203,17,GOLD,false);
        p.line(649,200,649,603,LINE);
        boolean here=page==game.area();
        if(tracks&&here) {
            footprints(p,game,region,findingFuel);
            p.action("footprints","看线索   Tab",927,681,293,true);
            return;
        }
        int hover=-1;
        if(here) {
            for(int n=0;n<Region.SITES;n++) {
                int i=SceneSites.layer(page,n);
                java.awt.Rectangle r=SceneSites.bounds(region.id(i));
                int x=mx+(int)Math.round(r.x*(mw/1536.0)),y=my+(int)Math.round(r.y*(mh/1024.0));
                int w=(int)Math.round(r.width*(mw/1536.0)),h=(int)Math.round(r.height*(mh/1024.0));
                if(p.hit("mapSpot"+i,x,y,w,h)) {
                    hover=region.id(i);
                    p.frame(x,y,w,h,GOLD);
                    p.rect(x,y,w,h,alpha(GOLD,33));
                } else if(SceneSites.finished(game,region.id(i))) {
                    p.gem(x+w/2,y+h/2,10,alpha(NIGHT,203),true);
                    p.glyph(Glyph.CHECK,x+w/2,y+h/2,13,GREEN);
                }
            }
        }
        p.line(680,422,1125,422,LINE);
        boolean active=page==route.objectiveArea();
        if (active) {
            p.glyph(Glyph.LETTER,700,221,29,GOLD);
            p.title(PictureClues.task(game),732,229,25,GOLD);
            int[] clues=PictureClues.places(game);
            if (route.onIce()) {
                PictureClues.flagSeal(p,route,740,313,76);
                p.brush("找旗面上的图案",923,298,22,INK);
                p.center("系错可以再试，不扣体力",918,336,17,GREEN,true);
            } else {
                for (int i=0;i<clues.length;i++) {
                    int id=clues[i], x=clues.length==2 ? 786+i*222 : 781;
                    boolean found=SceneSites.finished(game,id);
                    PictureClues.photo(p,game,id,x,311,179,found);
                    if (clues.length==1) {
                        p.brush(SceneSites.name(id),991,298,26,INK);
                        p.center(route.stop()==Stop.CLOCK?"答题换钥匙":"在地图中找一找",989,338,17,GREEN,false);
                    } else {
                        p.center(found ? "已找到" : SceneSites.name(id),x,393,18,found?GREEN:INK,true);
                    }
                }
            }
            if (clues.length<2) {
                p.fit(route.onIce()?route.stop().hint:PictureClues.nudgeForMap(game),682,398,449,17,MUTED,false);
            }
        } else {
            p.glyph(route.delivered()?Glyph.COMPASS:Glyph.MAP,701,258,34,GOLD);
            p.title(route.delivered()?"自由探索":"返回送信路线",734,268,26,RED);
            if (route.delivered()) {
                p.paragraph("信已送到。挖完全部 36 处宝藏会自动结算，也可以随时在行囊里结算。",673,325,396,20,32,MUTED,false);
            } else {
                int area=route.objectiveArea();
                p.text("下一步要去"+Region.ALL[area].name+"。",673,322,21,INK,false);
                p.button("area"+area,"查看那一站","",859,381,237);
            }
        }
        p.glyph(Glyph.PHOTO,700,470,28,GREEN);
        p.title("合影碎片  "+game.trail().photos()+" / 3",730,479,24,GREEN);
        p.right("支线",1115,477,18,GOLD,true);
        p.fit(game.trail().photoHint(page),684,528,445,18,INK,false);
        p.text(game.trail().photos()==3 ? "拼齐了，结算后可以珍藏合影。" : "每站一片，集齐可以看到隐藏结局。",684,569,18,MUTED,false);
        if (!here) {
            p.button("travel", "乘雪橇前往", "", 932, 679, 244);
            p.text("回到该站营地，不花金币或体力。", 107, 712, 17, MUTED, false);
        } else {
            p.text(hover<0?"点左图里的景物，回到现场探索。":SceneSites.verb(game,hover),68,684,18,hover<0?MUTED:GOLD,false);
            p.button("footprints","已发现的地点","",914,682,272);
        }
    }

    private static String supplyTip(GameSession game, Region region) {
        for (int local = 0; local < Region.SITES; local++) {
            int id = region.id(local);
            if (!game.canVisit(id) || game.energyCost(id) <= 0) { continue; }
            RandomEvent clue = game.map().visibleEvent(id % 6, id / 6);
            if (clue == RandomEvent.GEM || clue == RandomEvent.WOOD) {
                return region.names[local] + "有" + clue.label + "，点地名请狐狸带路。";
            }
        }
        if (region.explored(game.map()) == Region.SITES) { return "本区已挖完，换一站找材料。"; }
        return "暂无材料线索。试试右击地名侦查。";
    }

    private static void footprints(PaintKit p, GameSession game, Region region, boolean findingFuel) {
        GameMap state = game.map();
        p.title(findingFuel ? "找木材或宝石" : "沿着足迹回访", 681, 240, 26, INK);
        String tip = findingFuel ? supplyTip(game, region) : "点地名让狐狸带路，到达后点实物。";
        int count = 0;
        for (int i = 0; i < Region.SITES; i++) {
            int id = region.id(i);
            if (!game.route().accessible(id) || !state.known(id)) { continue; }
            int x = 685 + (count / 6) * 219, y = 304 + (count % 6) * 41;
            count++;
            boolean over = p.hit("pin" + i, x - 7, y - 21, 184, 40);
            boolean dug = state.isDug(id % 6, id / 6);
            RandomEvent clue = state.visibleEvent(id % 6, id / 6);
            p.title(region.names[i], x, y + 7, 19, over ? RED : dug ? MUTED : INK);
            if (dug) { p.glyph(Glyph.CHECK,x+129,y,19,GREEN); }
            else if (clue != null) { p.icon(clueIcon(clue), x + 129, y, 25); }
            if (over) {
                String condition = game.obstruction(id);
                if (!condition.isEmpty()) { tip = condition; }
                else if (dug && !game.route().at(id)) { tip = region.names[i] + "已挖过，仍可回访。"; }
                else if (game.energyCost(id) == 0) { tip = "到达后可交互，不消耗体力。"; }
                else { tip = clue == null ? "右击侦查此处，花 12 枚金币。"
                        : "此处有" + clue.label + "，挖掘耗 " + game.energyCost(id) + " 体力。"; }
            }
        }
        if (count == 0) {
            p.sprite(p.art.cast[2], 866, 385, 146);
            p.center("先去雪地走走，记下附近的地名。", 861, 493, 19, MUTED, false);
        }
        p.fit(tip, 681, 573, 448, 18, GREEN, false);
        p.text("金币 " + game.player().coins() + " 枚。打勾的地点已挖过。", 107, 712, 17, MUTED, false);
    }

    private static int clueIcon(RandomEvent event) {
        switch (event) {
            case GIFT: return Art.GIFT;
            case COINS: return Art.COIN;
            case GEM: return Art.GEM;
            case WOOD: return Art.WOOD;
            case SCROLL: return Art.SCROLL;
            default: return Art.ICE;
        }
    }

    static void pause(PaintKit p,String sound) {
        p.plain(p.art.refuge.get());
        p.fade(p.left,0,595,800,alpha(DEEP,114),alpha(DEEP,0),true);
        int x=277-p.wing/3;
        p.spaced("BY  THE  FIRE",x,150,15,GOLD);
        p.brush("旅途暂停",x,222,46,WHITE);
        p.line(x-118,277,x-14,277,alpha(GOLD,134));
        p.line(x+14,277,x+118,277,alpha(GOLD,134));
        p.spark(x,277,9,GOLD);
        p.button("back","继续旅途","",x,358,274);
        p.action("help","旅行指南",x,440,274,false);
        p.action("sound",sound,x,510,274,false);
        p.action("home","保存并返回主菜单",x,580,316,false);
        p.center("按 Esc 继续旅途。暂停期间不会消耗体力。",x,695,16,MUTED,false);
    }
}
