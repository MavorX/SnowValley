package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.Color;
import java.util.Locale;
import snowvalley.core.GameSession;
import snowvalley.core.Player;
import snowvalley.core.Score;
import snowvalley.world.Explorer;
import snowvalley.world.Region;

/** 雪地中央始终留给角色。渐隐区只在可见按钮上接收鼠标。 */
final class JourneyHud {
    private static final Color SHADOW=new Color(3,11,24);
    private JourneyHud() {}

    static void draw(PaintKit p,GameSession game,Explorer player,boolean sound,boolean places,String headline,String event) {
        Region place=player.region();
        int l=p.left+36,r=p.right-34;
        String help=navigation(p,game,place,sound,l,r);
        Score s=game.score();
        boolean stats=p.hit("score",510,717,195,65);
        for(int i=0;i<3;i++) {
            int x=574+i*26;
            boolean have=i<game.route().acquired();
            if(have) { WinterLight.glow(p.g,x,731,35,35,true); }
            p.gem(x,731,7,have?GOLD:alpha(INK,150),false);
            if(have) { p.spark(x,731,7,GOLD); }
        }
        p.center("积分   "+game.total(),600,759,16,stats?GOLD:INK,false);

        boolean clues=p.hit("atlas",l-12,702,459,86);
        String task=PictureClues.task(game),hint=PictureClues.nudge(game);
        if(player.moving()) { hint=player.leading()?"跟随狐狸回访，点雪地可改道":"点其他位置可以改道"; }
        if(stats) {
            help="已答 "+s.answered()+" 题，答对 "+s.correct()+" 题，正确率 "+String.format(Locale.ROOT,"%.1f%%",s.accuracy());
        }
        if(clues) { help="打开地图，放大线索"; }
        if(!help.isEmpty()) { hint=help; }
        else if(!event.isEmpty()) {
            hint=event;
            if(!headline.isEmpty()) { task=headline; }
        }
        int cx=l+29;
        p.gem(cx,743,31,alpha(GOLD,136),false);
        p.gem(cx,743,26,alpha(NIGHT,215),true);
        p.glyph(game.route().delivered()?Glyph.COMPASS:Glyph.LETTER,cx,743,28,GOLD);
        p.spark(cx,712,5,GOLD);
        p.title(task,l+78,737,24,clues?GOLD:WHITE);
        p.fit(hint,l+78,767,388+p.wing,17,new Color(0xdde9f4),false);
        int near=player.closestSite(game,81);
        int cost=near<0?0:game.energyCost(place.id(near));
        boolean free=game.route().objectiveArea()==game.area()&&!game.searching()
                &&game.energyCost(game.route().stop().id)==0;
        if(places) { primary(p,"places","V","收起地名",r); }
        else if(player.moving()) { primary(p,"sniff","Q","停下脚步",r); }
        else if(!free && game.player().energy()<Math.max(1,cost)) { primary(p,"rest","R","免费休息",r); }
        else { primary(p,"places","V","查看地点",r); }
    }

    static void shade(PaintKit p) {
        p.fade(p.left,0,p.width,118,alpha(SHADOW,214),alpha(SHADOW,0),false);
        p.fade(p.left,632,p.width,168,alpha(SHADOW,0),alpha(SHADOW,246),false);
        p.fade(p.left,689,p.width,111,alpha(SHADOW,0),alpha(SHADOW,150),false);
    }

    private static String navigation(PaintKit p,GameSession game,Region place,boolean sound,int l,int r) {
        Player a=game.player();
        String help="";
        if(resource(p,l+12,Glyph.HEART,new Color(0xff8c81),a.life(),Player.MAX_LIFE)) {
            help="受伤后可喝热可可恢复生命";
        }
        if(resource(p,l+121,Glyph.LEAF,GREEN,a.energy(),Player.MAX_ENERGY)) {
            help="挖宝消耗体力，可免费回营补满";
        }
        if(resource(p,l+242,Glyph.COIN,GOLD,a.coins(),0)) {
            help="右击景物可花 12 金币侦查";
        }
        boolean area=p.hit("atlas",483,9,234,63);
        p.brush(place.name,600,42,25,area?GOLD:WHITE);
        p.fade(468,43,53,1,alpha(GOLD,0),alpha(GOLD,190),true);
        p.fade(679,43,53,1,alpha(GOLD,190),alpha(GOLD,0),true);
        p.spark(525,43,5,GOLD);p.spark(675,43,5,GOLD);
        if(area) { help="已探索 "+game.map().explored()+" / 36 处，收集星片 "+game.map().stars()+" / 3"; }
        int x=r-324;
        boolean audio=p.hit("sound",x-22,19,45,50);
        p.glyph(sound?Glyph.SOUND:Glyph.SILENT,x,43,23,audio?GOLD:INK);
        if(audio) { help=sound?"关闭雪谷的音乐和音效":"开启雪谷的音乐和音效"; }
        p.line(x+34,32,x+34,54,alpha(WHITE,85));
        if(item(p,"atlas",Glyph.MAP,"地图",r-254)) { help="地图  M    放大线索，查看其他站点"; }
        if(item(p,"bag",Glyph.BAG,"行囊",r-153)) { help="行囊  B    恢复生命或体力，查看物资"; }
        if(item(p,"pause",Glyph.MENU,"菜单",r-54)) { help="菜单  Esc    暂停、查阅指南或保存旅程"; }
        return help;
    }

    private static boolean resource(PaintKit p,int x,int icon,Color c,int value,int max) {
        boolean over=p.hit(max==0?"atlas":"bag",x-21,16,max==0?86:105,54);
        p.glyph(icon,x,43,23,over?WHITE:c);
        p.number(""+value,x+19,50,21,over?GOLD:WHITE);
        if(max>0) {
            p.number("/ "+max,x+25+(value>9?24:13),49,16,alpha(WHITE,211));
        }
        return over;
    }

    private static boolean item(PaintKit p,String id,int icon,String label,int x) {
        boolean hover=p.hit(id,x-20,16,88,54);
        Color ink=hover?GOLD:WHITE;
        p.glyph(icon,x,43,23,ink);
        p.text(label,x+20,49,17,ink,false);
        if(hover) { p.line(x-8,65,x+56,65,GOLD); }
        return hover;
    }

    private static void primary(PaintKit p,String id,String key,String label,int r) {
        boolean over=p.hit(id,r-179,717,181,56);
        p.stroke(r-90,745,174,47,alpha(NIGHT,over?235:139),alpha(GOLD,over?238:124));
        p.keycap(key,r-142,745,over?GOLD:WHITE);
        p.center(label,r-73,744,18,over?GOLD:WHITE,false);
    }
}
