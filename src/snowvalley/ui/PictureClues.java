package snowvalley.ui;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import snowvalley.core.GameSession;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;
import snowvalley.core.TreasureTrail;

/** 一封信、场景下沿和邮图共用同一组照片。找过的地方盖章，不重复引导。 */
final class PictureClues {
    private PictureClues() { }

    static int[] places(GameSession game) {
        PostRoute route = game.route();
        TreasureTrail trail = game.trail();
        Stop stop=route.stop();
        if (stop == Stop.ROAM) {
            return trail.photo(game.area()) ? new int[0] : new int[]{trail.photoPlace(game.area())};
        }
        if (game.searching()) {
            if (stop==Stop.CLOCK) { return new int[]{trail.ticketPlace(false), trail.ticketPlace(true)}; }
            if (stop==Stop.TIMBER) { return new int[]{trail.boardPlace(0),trail.boardPlace(1)}; }
            if (stop==Stop.FIRE) { return new int[]{trail.resinPlace()}; }
            if (route.onIce()) { return new int[0]; }
        }
        return new int[]{stop.id};
    }

    static String task(GameSession game) {
        PostRoute route = game.route();
        if (route.onIce()) { return "系好冰索  "+route.knots()+" / 3"; }
        if (route.delivered()) { return game.trail().photos()<3 ? "拼合旧照  "+game.trail().photos()+" / 3" : "自由寻宝"; }
        if (game.searching()) {
            if (route.stop()==Stop.FIRE) { return "找到引火的松脂"; }
            if (route.stop()==Stop.TIMBER) {
                return "凑齐桥板  "+(game.trail().boards()+game.player().wood())+" / 2";
            }
            return "拼车票  "+game.trail().tickets()+" / 2";
        }
        switch (route.stop()) {
            case BOX: return "帮小禾送信";
            case CLOCK: return "去钟楼挖钥匙";
            case SLEIGH: return "坐雪橇去旧林";
            case RANGER: return "找巡林人问路";
            case ARCH: return "过石桥取镜片";
            case MIRROR: return "过木桥找冰爪";
            case FIRE: return "点火融开石桥";
            case TIMBER: return "去木屋旁修桥";
            case BOATHOUSE: return "点亮船库的灯";
            case PIER: return "沿光去木栈桥";
            case BEACON: return "把信送到灯塔";
            case REPLY: return "给小禾回信";
            default: return route.stop().action;
        }
    }

    static String nudgeForMap(GameSession game) {
        if (game.route().stop()==Stop.FIRE && !game.trail().hasResin() && game.player().gems()>0) {
            return "想省下宝石？" + game.trail().resinHint();
        }
        if (game.route().stop()==Stop.TIMBER && game.trail().woodCost()>0 && !game.searching()) {
            return "想省下木材？" + game.trail().boardHint();
        }
        return game.objective();
    }

    static String nudge(GameSession game) {
        PostRoute route=game.route();
        if (route.delivered()) { return "点地图换站，行囊里可结算"; }
        if (game.area()!=route.objectiveArea()) { return "点地图，回到故事所在的站"; }
        if (route.onIce()) { return route.stop().hint; }
        if (game.searching()) { return "在雪地里点击图中的景物"; }
        if (route.stop()==Stop.BOX) { return "点击红邮筒，兔子会自己过去"; }
        if (route.stop().buried && SceneSites.dug(game,route.stop().id)) { return "再答一次，不花体力"; }
        switch (route.stop()) {
            case CLOCK: return "车票已拼好，答题拿钥匙";
            case SLEIGH: return "点树旁的红雪橇";
            case RANGER: return "点河边亮着灯的木屋";
            case FIRE: return game.trail().hasResin() ? "将松脂放入桥边的火盆" : "用 1 颗宝石，或另找松脂";
            case TIMBER: return "点击木料堆，装上两块板";
            case ARCH: return "点对岸的金色铜铃";
            case MIRROR: return "点冻在水中的邮包";
            case BOATHOUSE: return "点击红门，装上聚光镜";
            case PIER: return "点对岸的缆绳，答题接通灯路";
            case BEACON: return "按经过的站点顺序点灯";
            case REPLY: return "她在圣诞树下等你";
            default: return "";
        }
    }

    /** 不显示旗子颜色，保留观察绳结谜语和辨认旗面的环节。 */
    static void flagSeal(PaintKit p, PostRoute route, int x, int y, int size) {
        int motif = route.stop().id == 34 ? Art.PINE : route.stop().id == 30 ? Art.FLAKE : Art.STAR;
        p.icon(motif,x,y,size);
    }

    static void photo(PaintKit p, GameSession game, int id, int cx, int cy, int width, boolean checked) {
        int height = width*2/3;
        int innerW = (int) Math.round(width*.852), innerH = (int) Math.round(height*.764);
        BufferedImage frame = p.art.detailLevel(p.art.postcard.get(),width*p.g.getTransform().getScaleX());
        p.g.drawImage(frame, cx-width/2,cy-height/2,width,height,null);
        Rectangle r = SceneSites.photo(id);
        double ratio = (double)innerW/innerH;
        int w = (int)Math.max(r.width, r.height*ratio);
        int h = (int)Math.round(w/ratio);
        int x = Math.max(0, Math.min(1536-w,(int)r.getCenterX()-w/2));
        int y = Math.max(0, Math.min(1024-h,(int)r.getCenterY()-h/2));
        int dx=cx-innerW/2, dy=cy-innerH/2;
        BufferedImage scene = p.art.landscape(id/12,game.route());
        p.g.drawImage(scene,dx,dy,dx+innerW,dy+innerH,x,y,x+w,y+h,null);
        if (checked) { p.icon(Art.CHECK,cx+width/3,cy+height/4,Math.min(54,width/3)); }
    }

    /** 找物时把本轮信物挂在地名之下。普通交接只指向场景实物，天空留白。 */
    static void hangingNote(PaintKit p,GameSession game) {
        if (!game.searching() || game.area()!=game.route().objectiveArea()) { return; }
        PostRoute route=game.route();
        int[] clues=places(game);
        boolean pair=clues.length==2;
        boolean flag=route.onIce();
        int width=pair||flag?338:278;
        int top=71;
        boolean hot=p.hit("atlas",606-width/2,top+10,width-12,90);
        int y=top+(hot?1:0);
        p.g.drawImage(p.art.detailLevel(p.art.pocket.get(),width),600-width/2,y,width,110,null);
        if (flag) {
            flagSeal(p,route,497,y+58,55);
            p.center("下一面旗     "+route.knots()+" / 3",642,y+43,20,PaintKit.RED,true);
            p.center(route.stop().hint,642,y+73,17,PaintKit.INK,true);
        } else {
            for (int i=0;i<clues.length;i++) {
                int x=pair ? 507+i*101 : 535;
                photo(p,game,clues[i],x,y+59,102,SceneSites.dug(game,clues[i]));
            }
            int x=pair?707:658;
            boolean ticket=route.stop()==Stop.CLOCK;
            int art=ticket?0:pair?4:3;
            String text=ticket?"找车票":pair?"找桥板":"找松脂";
            p.sprite(p.art.finds.get(art),x,y+44,42);
            p.center(hot ? "放大看" : text,x,y+82,18,PaintKit.INK,true);
        }
    }
}
