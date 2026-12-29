package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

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
        if (game.searching()) { return "循着照片寻找雪地里的景物"; }
        if (route.stop()==Stop.BOX) { return "到红邮筒取出小禾的信"; }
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
        int motif=route.stop().id==34?Glyph.PINE:route.stop().id==30?Glyph.SNOW:Glyph.STAR;
        p.glyph(motif,x,y,size-5,GOLD);
    }

    static void photo(PaintKit p, GameSession game, int id, int cx, int cy, int width, boolean checked) {
        int height=(int)Math.round(width*.615);
        int dx=cx-width/2,dy=cy-height/2;
        Rectangle r=SceneSites.photo(id);
        double ratio=(double)width/height;
        int w=(int)Math.max(r.width,r.height*ratio),h=(int)Math.round(w/ratio);
        int x=Math.max(0,Math.min(1536-w,(int)r.getCenterX()-w/2));
        int y=Math.max(0,Math.min(1024-h,(int)r.getCenterY()-h/2));
        p.rect(dx-5,dy-4,width+10,height+10,alpha(DEEP,178));
        p.g.drawImage(p.art.landscape(id/12,game.route()),dx,dy,dx+width,dy+height,x,y,x+w,y+h,null);
        p.frame(dx-2,dy-2,width+4,height+4,checked?GREEN:alpha(GOLD,204));
        if(checked) {
            p.rect(dx,dy,width,height,alpha(DEEP,88));
            int size=Math.min(24,width/6);
            p.gem(cx,cy,size,GREEN,true);
            p.glyph(Glyph.CHECK,cx,cy,(int)(size*1.16),NIGHT);
        }
    }

    static void hangingNote(PaintKit p, GameSession game) {
        if(!game.searching() || game.area()!=game.route().objectiveArea()) { return; }
        PostRoute route=game.route();
        int[] clues=places(game);
        boolean pair=clues.length==2,flag=route.onIce();
        int width=flag?311:pair?230:133;
        boolean hot=p.hit("atlas",600-width/2,71,width,80);
        int y=hot?105:108;
        if(flag) {
            p.stroke(600,y,width,70,alpha(NIGHT,213),alpha(GOLD,hot?230:104));
            flagSeal(p,route,484,y,43);
            p.center("冰索   "+route.knots()+" / 3",629,y-14,16,GOLD,true);
            p.center(route.stop().hint,629,y+11,15,INK,false);
        } else {
            for(int i=0;i<clues.length;i++) {
                int x=pair?547+i*106:600;
                photo(p,game,clues[i],x,y,94,SceneSites.dug(game,clues[i]));
            }
            if(hot) {
                p.stroke(600,y+51,105,29,alpha(NIGHT,220),alpha(GOLD,115));
                p.center("放大线索",600,y+50,14,GOLD,false);
            }
        }
    }
}
