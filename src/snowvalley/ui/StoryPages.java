package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;

import snowvalley.core.GameSession;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;
import snowvalley.world.Region;

/** 信件、路口和灯塔使用不同的取景，照片线索与实景共用原画。 */
final class StoryPages {
    private StoryPages() {}

    static void letter(PaintKit p,GameSession game,long sinceLight) {
        PostRoute route=game.route();
        Stop stop=route.stop();
        switch(stop) {
            case BEACON: lighthouse(p,route,sinceLight);return;
            case BOX: firstLetter(p,game);return;
            case RANGER: crossroads(p,game);return;
            default: break;
        }
        p.hits.clear();
        p.rect(p.left,0,p.width,800,NIGHT);
        if(stop==Stop.REPLY) {
            p.cover(p.art.reply.get(),p.left,0,710-p.left,800,.46,.5);
        } else {
            p.cover(p.art.panel(panelFor(stop)),p.left,0,710-p.left,800,.53,.5);
        }
        p.fade(338,0,373,800,alpha(NIGHT,0),NIGHT,true);
        p.fade(p.left,0,p.width,123,alpha(DEEP,127),alpha(DEEP,0),false);
        p.fade(p.left,606,p.width,194,alpha(DEEP,0),alpha(DEEP,165),false);
        p.exit("home","保存退出","Esc");
        int x=629,width=517+p.wing/3;
        p.text(Region.location(stop.id),x,138,17,GOLD,false);
        p.title(route.heading(),x-3,213,42,WHITE);
        p.rule(x,249,width-10);
        int y=301;
        for(String line:route.letter().split("\n")) {
            for(String part:p.wrap(line,width-8,23,false)) {
                p.script(part,x,y,23,INK);y+=35;
            }
            y+=12;
        }
        if(route.sealAward()>=0) {
            int mark=route.sealAward();
            p.glyph(sealIcon(mark),x+19,554,34,GOLD);
            p.text("第"+"一二三".charAt(route.acquired())+"枚邮印    "+PostRoute.SYMBOLS[mark],x+52,560,19,GOLD,false);
        }
        if(!game.find().isEmpty() && !"找到了一张题目卷轴。".equals(game.find())) {
            p.fit(game.find(),x,612,width,17,MUTED,false);
        }
        if(stop==Stop.REPLY) {
            int left=36-game.map().explored();
            String note=game.trail().photos()==3?"合影已拼齐，签收后可以翻看。":
                    "合影还缺 "+(3-game.trail().photos())+" 片，可以留下寻宝。";
            p.fit(note+" 还剩 "+left+" 处积雪。",x,563,width,18,GREEN,false);
            p.button("accept","签收并结算","1",x+116,695,229);
            p.button("alt","留下来寻宝","2",x+width-116,695,229);
        } else {
            p.button("accept",route.forward(),"",x+136,697,264);
        }
    }

    private static int panelFor(Stop stop) {
        switch(stop) {
            case CLOCK:return 0;
            case SLEIGH:return 1;
            case ARCH:return 2;
            case MIRROR:return 3;
            case FIRE:return 4;
            case TIMBER:return 5;
            case BOATHOUSE:case PIER:return 6;
            case FLAG_ONE:case FLAG_TWO:case FLAG_THREE:return 7;
            default:throw new IllegalStateException(stop.name());
        }
    }

    private static void firstLetter(PaintKit p,GameSession game) {
        p.plain(p.art.letter.get());
        p.exit("home","保存退出","Esc");
        int x=632;
        p.glyph(Glyph.LETTER,x+12,113,25,GOLD);
        p.caps("CHRISTMAS  EVE",x+40,118,14,GOLD);
        p.title("小禾的圣诞来信",x-3,189,43,WHITE);
        p.rule(x,222,510);
        p.script("爸爸说，灯塔闪两下，他就会回家。",x,268,23,INK);
        p.script("我数到一百，又数了一遍，山那边还是黑的。",x,304,23,INK);
        p.script("能帮我送这封信吗？风把雪橇票撕成了两半，",x,354,23,INK);
        p.script("就落在这两个地方。",x,390,23,INK);
        for(int i=0;i<2;i++) {
            int id=game.trail().ticketPlace(i==1),cx=x+115+i*275;
            boolean done=SceneSites.dug(game,id);
            PictureClues.photo(p,game,id,cx,503,226,done);
            p.center(SceneSites.name(id)+(done?"  ·  已找到":""),cx,600,18,done?GREEN:INK,false);
        }
        p.button("accept",game.trail().tickets()==2?"带车票去钟楼":"出发找车票","",x+136,697,266);
    }

    private static void crossroads(PaintKit p,GameSession game) {
        p.background(p.art.station(1));
        p.exit("home","保存退出","Esc");
        p.brush("今夜只能修一座桥",600,88,41,WHITE);
        p.center("巡林人说，守灯人昨晚救了两个落水的孩子。第二枚星片还在对岸。",600,148,19,INK,false);
        int wood=game.player().wood(),boards=game.trail().boards();
        String fire=game.trail().hasResin()?"已有松脂，去火盆答题点火。":
                game.player().gems()>0?"用 1 颗宝石引火，或寻找松脂。":"在西岸找松脂，答题融开桥冰。";
        String timber=wood+boards>=2?"可用 "+boards+" 块桥板、"+(2-boards)+" 份木材。":
                "还缺 "+(2-boards-wood)+" 块板，西岸有备用桥板。";
        for(int i=0;i<2;i++) {
            int cx=325+i*550;
            boolean north=i==0;
            String action=north?"accept":"alt";
            boolean over=p.hit(action,cx-247,201,494,410);
            p.plate(p.art.panel(4+i),cx-245,204,490,263,over);
            p.fade(cx-245,336,490,131,alpha(DEEP,0),alpha(DEEP,234),false);
            p.brush(north?"北线  ·  石桥":"南线  ·  木桥",cx,424,29,over?GOLD:WHITE);
            p.center(north?fire:timber,cx,524,20,INK,false);
            p.center(north?"取聚光镜，解开三盏联动的引灯。":"穿上冰爪，解读绳结，依次找旗。",cx,565,18,MUTED,false);
            p.button(action,north?"走北线":"走南线",north?"1":"2",cx,656,229);
        }
        p.center("本次投递选定后不能改线。",600,743,16,MUTED,false);
    }

    /** 与小禾的约定对应，灯罩内只闪两下。背景和人物在两次照明间保持原位。 */
    private static void lighthouse(PaintKit p,PostRoute route,long t) {
        p.plain(p.art.beacon.get());
        float light=Math.min(1f,Math.max(0f,t/480f));
        if(t>1080) { light=Math.max(0f,1-(t-1080)/500f); }
        if(t>2050) { light=Math.min(1f,(t-2050)/600f); }
        Composite old=p.g.getComposite();
        p.g.setComposite(AlphaComposite.SrcOver.derive(light));
        p.art.illuminated.draw(p,p.art.lit,0,b->b.cover(p.art.lit.get(),b.left,0,b.width,800,.5,.5));
        p.g.setComposite(old);
        p.snow(53);
        p.fade(p.left,305,p.width,495,alpha(DEEP,0),alpha(DEEP,191),false);
        p.fade(p.left,0,770,800,alpha(DEEP,111),alpha(DEEP,0),true);
        p.fade(p.left,0,p.width,105,alpha(NIGHT,149),alpha(NIGHT,0),false);
        boolean quit=p.hit("home",p.left+55,33,166,48);
        p.keycap("Esc",p.left+88,57,quit?GOLD:WHITE);
        p.text("保存退出",p.left+128,64,17,quit?GOLD:WHITE,false);
        float words=Math.max(0,Math.min(1,(t-1020)/800f));
        p.g.setComposite(AlphaComposite.SrcOver.derive(words));
        int x=p.left+83,drop=Math.round((1-words)*16);
        p.title(route.heading(),x,461+drop,40,GOLD);
        p.script("「小禾，我平安。等最后一个人过桥，我就回家。",x-8,518+drop,23,WHITE);
        p.script("   帮我在树下留一颗栗子。」",x,557+drop,23,WHITE);
        p.text("灯光闪了两下。守灯人把回信放进你的邮包。",x,618+drop,18,INK,false);
        p.g.setComposite(old);
        if(words>.66f) { p.button("accept",route.forward(),"",x+130,701,250); }
    }

    static void relay(PaintKit p,GameSession game) {
        p.background(p.art.station(2));
        p.exit("home","存档退出","Esc");
        p.spaced("SIGNAL  LAMPS",600,88,16,GOLD);
        p.brush("船库的引灯",600,156,43,INK);
        p.center("点一盏灯，它和紧挨着的灯会一起亮灭。把三盏灯全点亮。",600,224,20,MUTED,false);
        int hover=-1;
        for(int i=0;i<3;i++) { if(p.over(213+270*i,271,234,329)) { hover=i; } }
        p.line(208,411,992,411,alpha(GOLD,91));
        for(int i=0;i<3;i++) {
            int x=330+270*i;
            boolean lit=game.lamps().lit(i);
            boolean over=p.hit("switch"+i,x-117,271,234,329);
            p.gem(x,410,125,alpha(DEEP,236),true);
            p.gem(x,410,125,alpha(GOLD,over?222:83),false);
            if(lit) { WinterLight.glow(p.g,x,406,317,324,true); }
            p.sprite(p.art.lamps.get(lit?1:0),x,over?398:406,over?177:165);
            p.keycap(""+(i+1),x-18,566,over?GOLD:MUTED);
            p.center(lit?"亮":"灭",x+22,566,20,lit?GOLD:INK,false);
            if(hover>=0&&Math.abs(i-hover)<=1) { p.center(lit?"会熄灭":"会亮起",x,613,17,lit?MUTED:GREEN,false); }
        }
        p.line(87,646,1113,646,LINE);
        p.text("按数字 1、2、3 或点灯。再拨一次可以撤回。",93,696,18,INK,false);
        p.text("已拨 "+game.lamps().moves()+" 次",94,735,17,GOLD,false);
        if(game.lamps().moves()>0) { p.action("resetLamps","重新调灯   R",969,703,240,false); }
        else { p.center("试着先拨一盏边灯。",969,703,17,GREEN,false); }
    }

    static void photo(PaintKit p) {
        p.hits.clear();
        p.cover(p.art.album.get(),p.left-40,-18,p.width+142,866,.54,.5);
        p.fade(p.left,520,p.width,280,alpha(DEEP,0),alpha(DEEP,234),false);
        p.title("遗失的合影",68,679,36,GOLD);
        p.script("「去年的栗子，一人一半。今年也要一起过圣诞。」   小禾",61,735,22,WHITE);
        p.button("keepPhoto","收好合影","",1003,711,228);
    }

    static int sealIcon(int mark) {
        return mark==0?Glyph.PINE:mark==1?Glyph.BELL:Glyph.SNOW;
    }

    static void lock(PaintKit p,GameSession game,String input,boolean hint) {
        p.background(p.art.beacon.get());
        p.exit("home","保存退出","Esc");
        p.spaced("LIGHTHOUSE",600,85,16,GOLD);
        p.brush("灯芯上的三枚邮印",600,151,43,INK);
        p.center("按驿站、旧林、冰湖的顺序点选邮印。顺序不对可以重排，不扣生命。",600,215,19,MUTED,false);
        for(int i=0;i<3;i++) {
            int x=316+284*i;
            int rank=input.indexOf((char)('0'+i));
            boolean over=rank<0&&p.hit("seal"+i,x-105,259,210,257);
            Color c=rank>=0?GREEN:over?WHITE:GOLD;
            if(over || rank>=0) { WinterLight.glow(p.g,x,360,273,273,over); }
            p.gem(x,363,94,alpha(NIGHT,200),true);
            p.gem(x,363,98,alpha(c,150),false);
            p.gem(x,363,88,c,false);
            p.glyph(sealIcon(i),x,363,62,c);
            p.keycap(""+(i+1),x-36,492,c);
            p.brush(PostRoute.SYMBOLS[i],x+20,492,22,INK);
            if(rank>=0) { p.center("第 "+(rank+1)+" 枚",x,538,18,GREEN,true); }
            String label=Region.ALL[i].name;
            if(hint) { label+="  ·  "+game.route().markName(i); }
            p.center(label,x,590,18,hint?GOLD:MUTED,false);
        }
        if(input.isEmpty()&&!game.message().isEmpty()) { p.center(game.message(),600,633,17,RED,false); }
        p.button("hint",hint?"收起邮印":"查看三站邮印","B",392,710,270);
        if(!input.isEmpty()) { p.action("erase","撤回   Backspace",837,710,277,false); }
        else { p.center("点图案或按 1、2、3 选取。",806,710,17,MUTED,false); }
    }
}
