package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.util.Locale;

import snowvalley.core.GameSession;
import snowvalley.core.GameMap;
import snowvalley.core.Player;
import snowvalley.core.PostRoute;
import snowvalley.core.Score;
import snowvalley.world.Region;

/** 行囊只保留一个入口。补给页只为当前能执行的动作注册点击范围。 */
final class Backpack {
    private static final String[] TABS = {"补给", "物资", "邮印"};
    private Backpack() {
    }

    static void draw(PaintKit p, GameSession game, int page, String result) {
        p.sheet(page==0 ? p.art.tickets.get() : p.art.folio.get());
        p.sprite(p.art.tools[5], 119, 102, 60);
        p.title("行囊", 166, 120, 45, INK);
        for (int i=0; i<TABS.length; i++) {
            int x=409+154*i;
            boolean current=page==i;
            boolean hot=!current && p.hit("bagTab"+i,x-42,73,136,61);
            if (current) { p.icon(Art.GLINT,x-29,102,21); }
            p.brush(TABS[i],x+21,102,current?28:24,current?RED:hot?GREEN:MUTED);
        }
        p.link("back","收起行囊   B",948,82,160,false);
        if (page==0) { provisions(p,game); }
        if (page==1) { inventory(p,game); }
        if (page==2) { stamps(p,game.route()); }
        if (!result.isEmpty()) {
            p.center(result,600,636,20,GREEN,true);
        }
        if (game.route().delivered()) {
            p.text("还剩 "+(GameMap.TOTAL-game.map().explored())+" 处积雪，全部挖完将自动结算。",108,692,20,MUTED,false);
            p.button("finish","结算本局","",918,684,238);
        } else if (page==0 && game.player().lifeGain()>0 && !game.player().canBrew()) {
            p.icon(Art.SPADE,127,683,36);
            p.text("点击雪地里的景物，有机会挖到木材和宝石。",161,690,19,MUTED,false);
            p.button("atlas","去地图找材料","",924,685,266);
        } else if (page==1) {
            p.center("雪橇票 " + game.trail().tickets() + "/2    寻回桥板 " + game.trail().boards()
                    + "/2    松脂 " + (game.trail().hasResin() ? "已找到" : "未找到") + "    合影 " + game.trail().photos() + "/3",600,687,19,MUTED,false);
        } else if (page==0 && result.isEmpty()) {
            String rule = game.route().stop()==PostRoute.Stop.TIMBER ? "木材也可修桥。想留着煮可可，可以先去西岸找桥板。" :
                    game.route().stop()==PostRoute.Stop.FIRE ? "想留下宝石煮可可，可以先在西岸挖出松脂引火。" : "";
            if (!rule.isEmpty()) { p.center(rule,600,685,19,MUTED,false); }
        } else if (page==2 && game.route().acquired()==3 && !game.route().lit()) {
            p.center("邮印已集齐，按从左到右的顺序点亮塔灯。",600,687,19,GREEN,false);
        }
    }

    private static void provisions(PaintKit p, GameSession game) {
        Player a=game.player();
        int hp=a.lifeGain(), energy=a.energyGain();

        p.title("热可可",325,253,33,RED);
        p.sprite(p.art.tools[0],519,241,24);
        p.text("生命  "+a.life()+" / "+Player.MAX_LIFE,545,248,21,RED,true);
        if (hp>0) {
            p.text("喝下后恢复 "+hp+" 点生命，补到 "+(hp+a.life())+" 点。",326,299,22,INK,false);
            if (a.canBrew()) {
                p.text("消耗 "+a.cocoaCost()+"，原地饮用。",326,339,19,MUTED,false);
                p.button("heal","喝热可可","H",961,283,234);
            } else {
                p.text("现有木材 "+a.wood()+" 份，宝石 "+a.gems()+" 颗。",326,339,19,MUTED,false);
                p.center("材料不足",961,265,22,GOLD,true);
                p.center(a.missingFuel(),961,307,18,MUTED,false);
            }
        } else {
            p.text("受伤后，热可可最多恢复 2 点生命。",326,299,21,INK,false);
            p.text("每杯消耗 2 份木材或 1 颗宝石。",326,339,19,MUTED,false);
            p.center("生命已满",961,282,22,GREEN,false);
        }

        p.title("回营休息",325,475,33,GREEN);
        p.sprite(p.art.tools[1],519,464,25);
        p.text("体力  "+a.energy()+" / "+Player.MAX_ENERGY,545,471,21,GREEN,true);
        if (energy>0) {
            p.text("回到"+Region.ALL[game.area()].name+"营地，补回 "+energy+" 点体力。",326,522,21,INK,false);
            p.text("免费，保留已挖到的宝物和当前任务。",326,562,19,MUTED,false);
            p.button("rest","回营补满","R",961,503,234);
        } else {
            p.text("走路不耗体力，挖宝时才消耗。",326,522,21,INK,false);
            p.text("体力不足时可免费回到本区营地补满。",326,562,19,MUTED,false);
            p.center("体力已满",961,503,22,GREEN,false);
        }
    }

    private static void inventory(PaintKit p, GameSession game) {
        Player a=game.player();
        int[] icons={Art.COIN,Art.WOOD,Art.GEM,Art.BELL,Art.GIFT};
        int[] count={a.coins(),a.wood(),a.gems(),a.bells(),a.gifts()};
        String[] title={"金币","木材","宝石","护身铃","稀有礼盒"};
        String[] effect={
            "花 12 枚侦查一处积雪，剩余金币计入积分。",
            "2 份可修木桥，也能煮一杯热可可。",
            "1 颗可在北桥引火，也可在缺木时换可可。",
            "受伤时自动抵挡一次，挡下后消耗一枚。",
            "开出金币和护身铃，每个另加 30 分。"
        };
        for (int i=0;i<icons.length;i++) {
            int y=246+78*i;
            p.icon(icons[i],161,y,50);
            p.title(title[i],220,y+9,25,INK);
            p.digits(String.valueOf(count[i]),404,y,26,count[i]>0?GREEN:MUTED);
            p.text(effect[i],487,y+7,20,MUTED,false);
        }
    }

    private static void stamps(PaintKit p, PostRoute route) {
        p.brush("星片背面的邮印",600,249,30,INK);
        p.center(route.lit()?"三枚邮印已装回塔灯，回信就在行囊里。":"每到一站收集一枚星片，点灯时要记住三站的顺序。",600,296,20,MUTED,false);
        boolean south=route.way()==PostRoute.Way.SPIKES;
        boolean chosen=route.way()!=PostRoute.Way.UNDECIDED;
        String[] tasks={"拼好票再去钟楼挖钥匙",chosen?(south?"过木桥，在冰池找冰爪":"过石桥，从铜铃取镜片"):"渡河取得过湖工具",
                chosen?(south?"读绳结谜语，依次找三面旗":"调亮船库的三盏引灯"):"接通栈桥或系好冰索"};
        for (int i=0;i<3;i++) {
            int x=260+340*i;
            boolean known=route.mark(i)>=0;
            p.sprite(p.art.names[i],x,359,135);
            if (known) {
                p.icon(Art.PINE+route.mark(i),x,455,94);
                p.brush(route.markName(i),x,554,28,GREEN);
            } else {
                p.number("0"+(i+1),x-29,465,46,MUTED);
                p.center(tasks[i],x,550,19,MUTED,false);
            }
        }
    }

    static void score(PaintKit p, GameSession game) {
        p.sheet(p.art.folio.get());
        p.link("back","返回雪谷   Esc",934,75,182,false);
        p.sprite(p.art.tools[13],132,102,65);
        p.title("本局记录",195,119,43,INK);
        Score s=game.score();
        Player a=game.player();
        GameMap m=game.map();
        p.title("探险积分",118,252,27,MUTED);
        p.number(""+game.total(),116,321,74,RED);
        p.text("探索 "+m.explored()+" / 36 处",119,392,23,INK,false);
        p.text("答对 "+s.correct()+" / "+s.answered()+" 题",119,443,23,INK,false);
        p.text("正确率 "+String.format(Locale.ROOT,"%.1f%%",s.accuracy()),119,494,23,INK,false);
        p.text("解谜 "+s.points()+" / "+s.possible()+" 分",119,545,23,INK,false);
        String[] names={"剩余金币","已挖地点","收集星片","稀有礼盒","解谜得分"};
        int[] items={a.coins(),m.explored(),m.stars(),a.gifts(),s.points()};
        int[] factors={1,2,25,30,5};
        int[] icons={Art.COIN,Art.SPADE,Art.STAR,Art.GIFT,Art.SCROLL};
        for (int i=0;i<5;i++) {
            int y=253+76*i;
            p.icon(icons[i],515,y,42);
            p.title(names[i],562,y+8,23,INK);
            p.text(items[i]+"  ×  "+factors[i],741,y+8,21,MUTED,false);
            p.right((items[i]*factors[i])+" 分",1052,y+8,22,GREEN,true);
        }
        p.center("部分得分计入积分。计算正确率时，只有整题全对才算答对。",600,676,20,MUTED,false);
    }
}
