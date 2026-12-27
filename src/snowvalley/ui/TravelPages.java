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
        p.sheet(route.visited(page) ? p.art.mapFolio.get() : p.art.folio.get());
        Region region = Region.ALL[page];
        p.sprite(p.art.tools[4], 113, 101, 54);
        p.title("雪谷地图", 156, 119, 39, INK);
        p.link("back", "收起   M", 966, 80, 124, false);
        for (int i = 0; i < Region.ALL.length; i++) {
            int x = 437 + 190 * i;
            boolean over = p.hit("area" + i, x - 85, 60, 171, 83);
            p.sprite(p.art.names[i], x, 97, over ? 124 : 115);
            if (i == page) { p.icon(Art.GLINT, x - 71, 97, 17); }
            if (!route.visited(i)) { p.center("未开通", x, 133, 15, MUTED, false); }
            else if (i == game.area()) { p.center("所在地", x, 133, 15, GREEN, true); }
        }
        if (!route.visited(page)) {
            p.icon(page == 1 ? Art.SLED : Art.TOWER, 600, 335, 163);
            p.brush("这段邮路还没开通", 600, 480, 34, INK);
            p.center(route.barrier(page), 600, 540, 21, MUTED, false);
            p.button("area" + route.objectiveArea(), "查看当前任务", "", 600, 685, 246);
            return;
        }
        BufferedImage map = p.art.landscape(page, route);
        int sky = page == 1 ? 78 : 24;
        p.g.drawImage(map, 139, 268, 614, 523, 0, sky, 1536, sky+851, null);
        int total = region.explored(game.map());
        p.text(region.name + "   已挖 " + total + " / 12 处", 107, 677, 21, INK, false);
        boolean here = page == game.area();
        if (tracks && here) {
            footprints(p, game, region, findingFuel);
            p.action("footprints", "看线索   Tab", 927, 681, 293, true);
            return;
        }
        // 缩略地图和现场共用地点边界。在缩图上选中实物，同样需实际走到那里。
        int hover=-1;
        if (here) {
            for (int n=0;n<Region.SITES;n++) {
                int i = SceneSites.layer(page,n);
                java.awt.Rectangle r=SceneSites.bounds(region.id(i));
                int x=139+(int)Math.round(r.x*(475.0/1536));
                int y=268+(int)Math.round((r.y-sky)*(255.0/851));
                int w=(int)Math.round(r.width*(475.0/1536));
                int h=(int)Math.round(r.height*(255.0/851));
                if (p.hit("mapSpot"+i,x,y,w,h)) { hover=region.id(i); }
            }
        }
        boolean active=page==route.objectiveArea();
        if (active) {
            p.icon(Art.MAIL,685,250,41);
            p.title(PictureClues.task(game),721,258,25,RED);
            int[] clues=PictureClues.places(game);
            if (route.onIce()) {
                PictureClues.flagSeal(p,route,740,339,76);
                p.brush("找旗面上的图案",923,329,22,INK);
                p.center("系错可以再试，不扣体力",918,361,17,GREEN,true);
            } else {
                for (int i=0;i<clues.length;i++) {
                    int id=clues[i], x=clues.length==2 ? 766+i*199 : 758;
                    boolean found=SceneSites.finished(game,id);
                    PictureClues.photo(p,game,id,x,335,159,found);
                    if (clues.length==1) {
                        p.brush(SceneSites.name(id),958,325,26,INK);
                        p.center(route.stop()==Stop.CLOCK?"答题换钥匙":"在地图中找一找",953,358,17,GREEN,false);
                    } else {
                        p.center(found ? "已找到" : SceneSites.name(id),x,405,18,found?GREEN:INK,true);
                    }
                }
            }
            if (clues.length<2) {
                p.fit(route.onIce()?route.stop().hint:PictureClues.nudgeForMap(game),674,413,402,18,MUTED,false);
            }
        } else {
            p.icon(route.delivered()?Art.CHEST:Art.SLED,689,258,52);
            p.title(route.delivered()?"自由探索":"返回送信路线",734,268,26,RED);
            if (route.delivered()) {
                p.paragraph("信已送到。挖完全部 36 处宝藏会自动结算，也可以随时在行囊里结算。",673,325,396,20,32,MUTED,false);
            } else {
                int area=route.objectiveArea();
                p.text("下一步要去"+Region.ALL[area].name+"。",673,322,21,INK,false);
                p.button("area"+area,"查看那一站","",859,381,237);
            }
        }
        p.sprite(p.art.finds.get(2),690,470,49);
        p.title("合影碎片  "+game.trail().photos()+" / 3",725,479,24,GREEN);
        p.right("支线",1063,477,18,GOLD,true);
        p.fit(game.trail().photoHint(page),670,528,414,19,INK,false);
        p.text(game.trail().photos()==3 ? "拼齐了，结算后可以珍藏合影。" : "每站一片，集齐可以看到隐藏结局。",670,569,18,MUTED,false);
        if (!here) {
            p.button("travel", "乘雪橇前往", "", 932, 679, 244);
            p.text("回到该站营地，不花金币或体力。", 107, 712, 17, MUTED, false);
        } else {
            p.text(hover<0?"点左图里的景物，回到现场探索。":SceneSites.verb(game,hover),107,712,18,hover<0?MUTED:RED,false);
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
        p.title(findingFuel ? "找木材或宝石" : "沿着足迹回访", 664, 262, 26, INK);
        String tip = findingFuel ? supplyTip(game, region) : "点地名让狐狸带路，到达后点实物。";
        int count = 0;
        for (int i = 0; i < Region.SITES; i++) {
            int id = region.id(i);
            if (!game.route().accessible(id) || !state.known(id)) { continue; }
            int x = 665 + (count / 6) * 203, y = 304 + (count % 6) * 41;
            count++;
            boolean over = p.hit("pin" + i, x - 7, y - 21, 184, 40);
            boolean dug = state.isDug(id % 6, id / 6);
            RandomEvent clue = state.visibleEvent(id % 6, id / 6);
            p.title(region.names[i], x, y + 7, 19, over ? RED : dug ? MUTED : INK);
            if (dug) { p.icon(Art.CHECK, x + 129, y, 22); }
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
            p.sprite(p.art.fox[13], 866, 385, 146);
            p.center("先去雪地走走，记下附近的地名。", 861, 493, 19, MUTED, false);
        }
        p.fit(tip, 664, 573, 413, 18, GREEN, false);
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

    static void pause(PaintKit p, String sound) {
        p.sheet(p.art.note.get());
        p.sprite(p.art.scout[13], 550, 174, 142);
        p.icon(34, 655, 204, 79);
        p.brush("旅途暂停", 600, 306, 41, INK);
        p.button("back","继续旅途","",600,390,280);
        p.action("help", "旅行指南", 600, 457, 280, false);
        p.action("sound", sound, 600, 524, 280, false);
        p.action("home", "保存并返回主菜单", 600, 591, 311, false);
        p.center("按 Esc 继续旅途。暂停期间不会消耗体力。", 600, 682, 18, MUTED, false);
    }
}
