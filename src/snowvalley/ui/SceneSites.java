package snowvalley.ui;

import java.awt.Rectangle;

import snowvalley.core.GameSession;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;
import snowvalley.core.RandomEvent;
import snowvalley.world.Region;

/** 实物的位置用于鼠标和照片取景；Region.sites 是邮差可以站稳的地方，两者并不总重合。 */
final class SceneSites {
    private static final Rectangle[] PLACES = {
        // 钟楼驿站
        at(685,540,155,213), at(146,39,300,366), at(600,634,86,122), at(175,674,323,126),
        at(72,692,102,117), at(181,799,103,81), at(634,755,115,82), at(496,429,103,129),
        at(917,343,96,162), at(1040,200,306,369), at(1220,493,168,105), at(1281,661,179,185),
        // 白桦旧林
        at(33,473,155,171), at(136,646,121,122), at(194,457,118,81), at(253,299,316,226),
        at(562,373,90,82), at(649,307,300,157), at(1004,374,150,102), at(1132,102,214,196),
        at(334,595,129,91), at(292,729,153,116), at(504,757,269,144), at(927,598,480,175),
        // 极光冰湖
        at(49,450,100,80), at(274,388,133,67), at(83,657,174,121), at(97,334,184,121),
        at(699,262,145,129), at(846,322,73,75), at(600,416,155,132), at(959,362,229,103),
        at(1165,32,283,374), at(1290,456,125,98), at(407,575,162,129), at(845,694,178,105)
    };

    private SceneSites() { }

    private static Rectangle at(int x, int y, int width, int height) {
        return new Rectangle(x,y,width,height);
    }

    static int layer(int area,int n) {
        // 木料堆紧靠屋檐，重叠的像素算在前景的小物件上。
        if (area==1 && (n==2 || n==3)) { return 5-n; }
        return n;
    }

    static Rectangle bounds(int id) { return new Rectangle(PLACES[id]); }

    /** 风灯、挂在木屋的圣诞袜、冰钓凳旁的保温壶都通向同一份补给。 */
    static Rectangle provisions(int area) {
        switch (area) {
            case 0: return at(153,411,107,101);
            case 1: return at(293,438,41,60);
            default: return at(44,687,61,98);
        }
    }
    static String name(int id) { return Region.ALL[id/12].names[id%12]; }
    static boolean dug(GameSession game,int id) { return game.map().isDug(id%6,id/6); }
    static boolean finished(GameSession game,int id) { return !game.route().at(id) && dug(game,id); }

    static boolean closed(GameSession game,int id) {
        if (game.route().onIce() && PostRoute.flagSite(id)) { return false; }
        return !game.route().accessible(id) || !game.obstruction(id).isEmpty();
    }

    static boolean mainAction(GameSession game,int id) {
        return game.route().at(id) && !game.searching();
    }

    /** 不用指针、颜色或可点击性泄露下一面旗的位置。三面旗都可以试，系错不扣体力。 */
    static String verb(GameSession game,int id) {
        PostRoute route = game.route();
        if (finished(game,id)) { return name(id)+" · 已挖过"; }
        if (closed(game,id)) { return reason(game,id); }
        if (route.onIce() && PostRoute.flagSite(id)) { return "系绳 · "+name(id); }
        int cost = game.energyCost(id);
        if (cost > game.player().energy()) { return "体力不足 · 看补给"; }
        if (route.at(id)) {
            if (route.stop().buried && cost == 0) { return "再答一题"; }
            switch (route.stop()) {
                case BOX: return "点这里取信";
                case CLOCK: return "挖出钥匙";
                case RANGER: return "敲门问路";
                case ARCH: return "敲铃取镜";
                case MIRROR: return "凿冰取冰爪";
                case BOATHOUSE: return "修好三盏灯";
                case PIER: return "接通灯路";
                case REPLY: return "交给小禾";
                default: return route.stop().action;
            }
        }
        if (cost == 2) { return "拆薄冰 · 2 体力"; }
        RandomEvent known = game.map().visibleEvent(id%6,id/6);
        return known == null ? "挖宝 · "+name(id) : "挖出"+known.label;
    }

    static String reason(GameSession game,int id) {
        PostRoute route=game.route();
        if (finished(game,id)) { return "这里挖过了"; }
        if (route.stop()==Stop.BOX) { return "先去红邮筒取信"; }
        if (id==1) { return "还差 "+(2-game.trail().tickets())+" 片车票"; }
        if (route.onIce() && PostRoute.flagSite(id)) { return "换一面旗试试"; }
        if (id/12==1) {
            if (route.stop()==Stop.RANGER) { return "先去木屋问路"; }
            if (route.stop()==Stop.FIRE && id==16) { return "还缺松脂或宝石"; }
            if (route.stop()==Stop.TIMBER && id==14) {
                return "还缺 "+(game.trail().woodCost()-game.player().wood())+" 块板";
            }
            if (route.woodOpen() || route.stoneOpen()) { return "到冰湖后再回来"; }
            return route.way()==PostRoute.Way.LENS ? "先点燃火盆" : "先去木料堆修桥";
        }
        if (route.onIce()) { return "先系好三面旗"; }
        if (route.stop()==Stop.BOATHOUSE) { return "先点亮船库的灯"; }
        if (route.stop()==Stop.PIER) { return "先到东岸栈桥"; }
        return "暂时无法到达";
    }

    /** 放大地标的辨认特征，保留周边少量真实环境，图片本身没有藏物坐标。 */
    static Rectangle photo(int id) {
        switch (id) {
            case 0: return at(613,528,287,229);
            case 1: return at(220,62,218,224);
            case 2: return at(558,632,155,125);
            case 3: return at(146,616,374,241);
            case 9: return at(1008,183,376,343);
            case 11: return at(1280,698,177,157);
            case 12: return at(20,484,197,172);
            case 15: return at(316,320,271,212);
            case 19: return at(1100,90,280,224);
            case 23: return at(1138,594,247,170);
            case 31: return at(918,317,242,174);
            case 32: return at(1085,23,313,255);
            default:
                Rectangle r = bounds(id);
                r.grow(10,10);
                return r;
        }
    }
}
