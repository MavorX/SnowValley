package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.AlphaComposite;
import java.awt.Composite;

import snowvalley.core.GameSession;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;
import snowvalley.world.Region;

/** 读信、选择支路、拼合邮印。画面所示物件与此刻可执行的操作来自同一站点。 */
final class StoryPages {
    private StoryPages() {
    }

    static void letter(PaintKit p, GameSession game, long sinceLight) {
        PostRoute route = game.route();
        Stop stop = route.stop();
        if (stop == Stop.BEACON) {
            lighthouse(p, route, sinceLight);
            return;
        }
        if (stop==Stop.BOX) {
            firstLetter(p,game);
            return;
        }
        p.sheet(stop == Stop.RANGER ? p.art.folio.get() : p.art.note.get());
        p.link("home", "保存退出  Esc", 935, stop == Stop.RANGER ? 83 : 61, 166, false);
        if (stop==Stop.RANGER) {
            crossroads(p,game);
            return;
        }
        p.text(Region.location(stop.id), 151, 148, 19, MUTED, false);
        p.title(route.heading(), 134, 225, 48, INK);
        int y = 302;
        for (String part : route.letter().split("\n")) {
            for (String line : p.wrap(part, 595, 22, false)) {
                p.text(line, 136, y, 22, INK, false);
                y += 36;
            }
            y += 9;
        }
        illustration(p, stop);
        if (route.sealAward() >= 0) {
            int mark = route.sealAward();
            p.icon(Art.PINE + mark, 194, 535, 47);
            p.text("第" + "一二三".charAt(route.acquired()) + "枚邮印    " + PostRoute.SYMBOLS[mark],
                    239, 542, 21, RED, true);
        }
        if (!game.find().isEmpty() && !"找到了一张题目卷轴。".equals(game.find())) {
            p.fit(game.find(),226,599,705,18,MUTED,false);
        }
        if (stop==Stop.REPLY) {
            int left=36-game.map().explored();
            String note = game.trail().photos()==3 ? "三片合影都在这里，签收后可以翻看。" :
                    "合影还缺 " + (3-game.trail().photos()) + " 片，留下寻宝可拼齐。";
            p.fit(note+" 还剩 "+left+" 处积雪。",217,565,841,20,GREEN,false);
            p.button("accept","签收并结算","1",343,665,260);
            p.button("alt","留下来寻宝","2",840,665,260);
        } else {
            p.button("accept",route.forward(),"",872,677,286);
        }
    }

    private static void firstLetter(PaintKit p, GameSession game) {
        p.sheet(p.art.note.get());
        p.link("home", "保存退出", 935, 61, 166, false);
        p.icon(Art.MAIL,414,126,65);
        p.brush("小禾的圣诞来信",639,124,43,INK);
        p.center("爸爸说，灯塔闪两下，他就会回家。可今晚那盏灯一直没亮。",600,206,23,INK,false);
        p.center("能帮我把信送到灯塔吗？风把雪橇票撕成了两半，落在这两个地方。",600,246,22,INK,false);
        for (int i=0; i<2; i++) {
            int id=game.trail().ticketPlace(i==1);
            int cx=i==0?373:827;
            boolean done=SceneSites.dug(game,id);
            PictureClues.photo(p,game,id,cx,406,345,done);
            p.center(SceneSites.name(id)+(done?"  ·  已找到":""),cx,550,23,done?GREEN:INK,true);
        }
        p.sprite(p.art.finds.get(game.trail().tickets()==2?1:0),600,406,84);
        p.center("回到雪地，点图里的景物，兔子就会跑过去挖宝。",600,610,20,MUTED,false);
        p.button("accept",game.trail().tickets()==2?"带车票去钟楼":"出发找车票","",600,684,293);
    }

    private static void crossroads(PaintKit p, GameSession game) {
        p.brush("今夜只能修一座桥",600,80,39,INK);
        p.center("巡林人说，守灯人昨晚救了两个落水的孩子。第二枚星片还在对岸。",600,133,19,MUTED,false);
        int wood = game.player().wood(), boards = game.trail().boards();
        String fire = game.trail().hasResin() ? "已有松脂，去火盆答题点火。" :
                game.player().gems()>0 ? "用 1 颗宝石引火，或寻找松脂。" : "在西岸找松脂，答题融开桥冰。";
        String timber = wood+boards>=2 ? "可用 "+boards+" 块桥板、"+(2-boards)+" 份木材。" :
                "还缺 "+(2-boards-wood)+" 块板，西岸有备用桥板。";
        p.hit("accept",100,210,463,398);
        p.hit("alt",635,210,463,398);
        p.sprite(p.art.vignettes.get(2),332,332,208);
        p.sprite(p.art.vignettes.get(3),861,332,208);
        p.brush("北线  ·  石桥",332,471,30,RED);
        p.brush("南线  ·  木桥",861,471,30,GREEN);
        p.center(fire,332,522,21,INK,true);
        p.center(timber,861,522,21,INK,true);
        p.center("取聚光镜，解开三盏联动的引灯。",332,565,19,MUTED,false);
        p.center("穿上冰爪，解读绳结，依次找旗。",861,565,19,MUTED,false);
        p.button("accept","走北线","1",332,670,245);
        p.button("alt","走南线","2",861,670,245);
        p.center("本次投递选定后不能改线。",600,736,17,MUTED,false);
    }

    private static void illustration(PaintKit p, Stop stop) {
        int scene = -1;
        switch (stop) {
            case BOX: case REPLY: scene = 0; break;
            case ARCH: case MIRROR:
                p.sprite(p.art.vignettes.get(stop==Stop.ARCH ? 2 : 3),917,378,305);
                return;
            case FLAG_ONE: case FLAG_TWO: case FLAG_THREE: case PIER: scene = 2; break;
            default: break;
        }
        if (scene >= 0) { p.sprite(p.art.stamps.get(scene), 919, 381, 352); }
        else { p.icon(WorldView.object(stop), 921, 372, 216); }
    }

    /** 小禾约定“亮两下就是要回家”。只交叉淡入两张同机位插画，不闪动整个屏幕。 */
    private static void lighthouse(PaintKit p, PostRoute route, long t) {
        p.hits.clear();
        float light = Math.min(1f, Math.max(0f, t / 500f));
        if (t > 1100) { light = Math.max(0f, 1 - (t - 1100) / 500f); }
        if (t > 2050) { light = Math.min(1f, (t - 2050) / 600f); }
        Composite old = p.g.getComposite();
        if (light < 1) { p.g.drawImage(p.art.beacon(false), 0, 0, 1200, 800, null); }
        p.g.setComposite(AlphaComposite.SrcOver.derive(light));
        p.g.drawImage(p.art.beacon(true), 0, 0, 1200, 800, null);
        p.g.setComposite(old);
        p.link("home", "存档  Esc", 35, 27, 122, true);
        p.snow(12);
        float words = Math.max(0, Math.min(1, (t - 950) / 800f));
        p.g.setComposite(AlphaComposite.SrcOver.derive(words));
        int drop=Math.round((1-words)*24);
        p.g.drawImage(p.art.reply.get(),58,475+drop,1084,300,null);
        p.title(route.heading(),231,562+drop,34,INK);
        p.text("「小禾，我平安。等最后一个人过桥，我就回家。",230,610+drop,22,INK,false);
        p.text("   帮我在树下留一颗栗子。」",230,649+drop,22,INK,false);
        p.text("灯光闪了两下。守灯人把回信放进你的邮包。",232,697+drop,18,MUTED,false);
        p.g.setComposite(old);
        if (words>.66f) { p.button("accept",route.forward(),"",918,665,255); }
    }

    static void relay(PaintKit p, GameSession game) {
        p.sheet(p.art.folio.get());
        p.sprite(p.art.vignettes.get(2), 129, 103, 90);
        p.title("船库的引灯", 197, 121, 41, INK);
        p.link("home", "存档退出  Esc", 914, 83, 181, false);
        p.brush("把光送到对岸", 600, 247, 32, INK);
        p.center("点一盏灯，它和紧挨着的灯会一起亮灭。把三盏灯全点亮。",
                600, 300, 20, MUTED, false);
        int hoverLamp = -1;
        for (int i=0; i<3; i++) {
            if (p.over(228+270*i,322,204,235)) { hoverLamp=i; }
        }
        for (int i = 0; i < 3; i++) {
            int x = 330 + 270*i;
            boolean lit = game.lamps().lit(i);
            boolean over = p.hit("switch" + i, x-102, 322, 204, 235);
            p.sprite(p.art.lamps.get(lit ? 1 : 0), x, over ? 409 : 415, over ? 171 : 163);
            p.brush((i+1) + (lit ? "   亮" : "   灭"), x, 545, 24, over ? RED : lit ? GOLD : INK);
            if (hoverLamp>=0 && Math.abs(i-hoverLamp)<=1) {
                p.sprite(p.art.lamps.get(lit?0:1),x-49,584,42);
                p.center(lit?"会熄灭":"会亮起",x+15,584,18,lit?MUTED:GREEN,true);
            }
        }
        p.text("按数字 1、2、3 或点灯。再拨一次可以撤回。", 100, 679, 20, MUTED, false);
        p.text("已拨 " + game.lamps().moves() + " 次", 100, 714, 17, GREEN, false);
        if (game.lamps().moves()>0) { p.action("resetLamps","重新调灯   R",897,683,250,false); }
        else { p.center("试着先拨一盏边灯。",913,682,19,GREEN,false); }
    }

    static void photo(PaintKit p) {
        p.sheet(p.art.photo.get());
        p.g.drawImage(p.art.ribbons[1],24,703,1152,82,null);
        p.title("遗失的合影", 160, 738, 24, RED);
        p.fit("「去年的栗子，一人一半。今年也要一起过圣诞。」   小禾",160,765,680,18,INK,false);
        p.button("keepPhoto", "收好合影", "", 998, 745, 224);
    }

    static void lock(PaintKit p, GameSession game, String input, boolean hint) {
        p.sheet(p.art.note.get());
        p.link("home", "存档  Esc", 962, 69, 138, false);
        p.icon(Art.TOWER, 599, 132, 118);
        p.brush("灯芯上的三枚邮印", 600, 239, 43, INK);
        p.center("按驿站、旧林、冰湖的顺序点选邮印。顺序不对可以重排，不扣生命。",
                600, 300, 20, MUTED, false);
        for (int i = 0; i < 3; i++) {
            int x = 325 + 275*i;
            int rank = input.indexOf((char) ('0' + i));
            boolean over = rank<0 && p.hit("seal"+i, x-100, 338, 200, 195);
            p.icon(Art.PINE+i, x, over ? 399 : 404, over ? 110 : 103);
            p.brush((i+1) + "   " + PostRoute.SYMBOLS[i], x, 499, 25, INK);
            if (rank >= 0) {
                p.icon(Art.CHECK, x-41, 549, 21);
                p.center("第 " + (rank+1) + " 枚", x+12, 549, 18, GREEN, true);
            }
        }
        StringBuilder list = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) { list.append("       ·       "); }
            list.append(Region.ALL[i].name);
            if (hint) { list.append("   ").append(game.route().markName(i)); }
        }
        if (hint) {
            for (int i=0; i<3; i++) {
                int x=325+275*i;
                p.icon(Art.PINE+game.route().mark(i),x-63,600,40);
                p.brush(Region.ALL[i].name,x+20,600,22,GREEN);
            }
        } else {
            p.center(list.toString(), 600, 605, 20, INK, false);
        }
        if (input.isEmpty() && !game.message().isEmpty()) {
            p.center(game.message(), 600, 649, 18, RED, true);
        }
        p.button("hint", hint ? "收起邮印" : "查看三站邮印", "B", 396, 685, 276);
        if (!input.isEmpty()) { p.action("erase","撤回   Backspace",826,685,291,false); }
        else { p.center("点图案或按 1、2、3 选取。",824,685,18,MUTED,false); }
    }
}
