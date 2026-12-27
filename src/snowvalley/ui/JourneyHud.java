package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.Color;
import java.util.Locale;

import snowvalley.core.GameMap;
import snowvalley.core.GameSession;
import snowvalley.core.Player;
import snowvalley.core.Score;
import snowvalley.world.Explorer;
import snowvalley.world.Region;

/** 两张手绘邮笺负责状态和当前行动，画面上的热区与各图案采用同一锚点。 */
final class JourneyHud {
    private static final int MAP = 4, BAG = 5, MENU = 6, SOUND = 7, SILENT = 8;
    private static final Color SEAL = new Color(0x973d30);
    private static final int TOP = 42, BOTTOM = 744;

    private JourneyHud() {
    }

    static void draw(PaintKit p, GameSession game, Explorer player, boolean sound, boolean places, String headline, String event) {
        Region place = player.region();
        String help = navigation(p, game, place, sound);
        p.hit("", 24, 701, 1152, 84);
        p.g.drawImage(p.art.ribbons[1], 24, 703, 1152, 82, null);
        Score score = game.score();
        boolean stats = p.hit("score", 568, 708, 322, 71);
        p.sprite(p.art.tools[13],593,BOTTOM,stats ? 37 : 33);
        p.title("本局记录",627,BOTTOM-4,20,stats ? SEAL : INK);
        p.right(game.total()+" 分",865,BOTTOM-4,19,stats ? SEAL : INK,true);
        String rate=String.format(Locale.ROOT,"%.1f%%",score.accuracy());
        p.fit("已答 "+score.answered()+"    答对 "+score.correct()+"    正确率 "+rate,628,BOTTOM+21,252,16,MUTED,false);

        boolean clues = p.hit("atlas",61,706,504,76);
        String task=PictureClues.task(game);
        String hint=PictureClues.nudge(game);
        if (player.moving()) {
            hint = player.leading() ? "跟着狐狸回访，点雪地可改道" : "点另一处可以随时改道";
        }
        if (stats) { help="查看本局答题情况和积分来源"; }
        if (clues) { help="点这里放大线索，查看地图"; }
        if (!help.isEmpty()) { hint=help; }
        else if (!event.isEmpty()) {
            hint=event;
            if (!headline.isEmpty()) { task=headline; }
        }
        p.fit(task,181,BOTTOM-4,339,22,clues?SEAL:INK,true);
        p.fit(hint,181,BOTTOM+20,366,17,MUTED,false);
        int near=player.closestSite(game,81);
        int cost=near<0 ? 0 : game.energyCost(place.id(near));
        boolean freeGoal=game.route().objectiveArea()==game.area() && !game.searching()
                && game.energyCost(game.route().stop().id)==0;
        if (places) { primary(p,"places","V","收起地名"); }
        else if (player.moving()) { primary(p,"sniff","Q","停下脚步"); }
        else if (!freeGoal && game.player().energy()<Math.max(1,cost)) { primary(p,"rest","R","免费休息"); }
        else { primary(p,"places","V","查看地点"); }
    }

    private static String navigation(PaintKit p, GameSession game, Region place, boolean sound) {
        p.hit("", 24, 13, 1152, 72);
        p.g.drawImage(p.art.ribbons[0], 24, 13, 1152, 73, null);
        Player a = game.player();
        String description = "";
        if (resource(p, 104, 0, a.life() + " / " + Player.MAX_LIFE)) {
            description = "生命耗尽就结束，点此补血";
        }
        if (resource(p, 222, 1, a.energy() + " / " + Player.MAX_ENERGY)) {
            description = "挖宝耗体力，点此回营补满";
        }
        if (resource(p, 350, 2, Integer.toString(a.coins()))) {
            description = "右击景物可花 12 金币侦查";
        }
        boolean area = p.hit("atlas",440,17,318,55);
        p.sprite(p.art.names[place.index], 600, TOP-1, 122);
        if (area) { description = progress(game); }
        if (p.hit("sound", 782, 19, 53, 48)) {
            description = sound ? "关闭雪谷的音乐和音效。" : "开启雪谷的音乐和音效。";
        }
        p.sprite(p.art.tools[sound ? SOUND : SILENT], 810, TOP, 29);
        if (item(p, "atlas", MAP, "地图", 866)) {
            description = "放大线索，查看其他站点";
        }
        if (item(p, "bag", BAG, "行囊", 960)) {
            description = "恢复生命或体力，查看物资";
        }
        if (item(p, "pause", MENU, "菜单", 1054)) {
            description = "暂停、查阅指南或保存旅程";
        }
        return description;
    }

    private static boolean resource(PaintKit p, int x, int icon, String value) {
        boolean over = p.hit(icon==2 ? "atlas" : "bag",x-26, TOP-24, 108, 48);
        p.sprite(p.art.tools[icon], x, TOP, 27);
        p.number(value, x+22, TOP+7, 20, over ? SEAL : INK);
        return over;
    }

    private static boolean item(PaintKit p, String id, int icon, String title, int x) {
        boolean over = p.hit(id, x-23, TOP-25, 88, 50);
        p.sprite(p.art.tools[icon], x, TOP-(over ? 2 : 0), icon == MENU ? 22 : 25);
        p.title(title, x+19, TOP+7, 18, over ? SEAL : INK);
        return over;
    }

    private static String progress(GameSession game) {
        GameMap map = game.map();
        return "已探索 " + map.explored() + " / 36 处，收集星片 " + map.stars() + " / 3。";
    }

    private static void primary(PaintKit p, String action, String key, String label) {
        boolean over = p.hit(action, 901, 714, 227, 60);
        int y = BOTTOM - (over ? 2 : 0);
        p.g.drawImage(p.art.buttons[over ? 1 : 0], 901, y-25, 227, 51, null);
        p.sprite(p.art.buttons[over ? 3 : 2], 949, y, 26);
        p.digits(key, 949, y, 16, INK);
        p.brush(label, 1036, y-1, 20, WHITE);
    }
}
