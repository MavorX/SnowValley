package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.util.List;
import java.util.Locale;

import snowvalley.core.GameSession;
import snowvalley.core.GameSession.Mode;
import snowvalley.core.Journal;
import snowvalley.core.PostRoute;
import snowvalley.core.Question;
import snowvalley.core.QuestionBank;
import snowvalley.core.Score;
import snowvalley.world.Region;

/** 封面用整幅题字原画。其余页面的字以画中信纸的版心为基准排印。 */
final class Pages {
    private Pages() {
    }

    static void title(PaintKit p, Journal journal, QuestionBank bank, String sound, boolean loading) {
        p.g.drawImage(p.art.cover, 0, 0, null);
        p.snow(10);
        GameSession run = journal.resume();
        p.title("替小禾送一封信，点亮雪山那头的灯塔。",118,350,22,INK);
        p.text("认出信里的景物，挖出宝藏，答题过关。",120,389,18,MUTED,false);
        p.hit(run==null?"new":"resume",849,303,154,249);
        p.button(run==null ? "new" : "resume",loading ? "正在铺开地图…" : run==null ? "开始冒险" : "继续冒险","",254,461,292);
        if (run!=null) {
            p.link("new","重新开始",404,439,119,false);
            p.fit(Region.ALL[run.area()].name+"    "+PictureClues.task(run),118,514,419,17,GREEN,false);
        }
        study(p,"practice","谜题挑战",119,568,Art.SCROLL);
        study(p,"book","解谜手记",311,568,Art.BOOK);
        p.link("sound", sound, 99, 662, 109, false);
        p.link("help", "指南  F1", 205, 662, 108, false);
        if (journal.hasAlbum()) {
            p.sprite(p.art.finds.get(2),342,681,29);
            p.link("savedAlbum", "珍藏合影", 331, 662, 137, false);
        }
        String note = journal.notice();
        if (!bank.warnings().isEmpty()) { note = bank.warnings().get(0); }
        if (note.isEmpty()) { note = "雪谷邮路    三站    ·    "+bank.questions().size()+" 题"; }
        p.fit(note, 120, 735, 415, 16, MUTED, false);
    }

    private static void study(PaintKit p,String id,String label,int x,int y,int icon) {
        boolean hot = p.hit(id,x-8,y-28,182,56);
        p.icon(icon,x+18,y,hot?38:34);
        p.title(label,x+48,y+8,22,hot?RED:INK);
    }

    static void results(PaintKit p, GameSession game, Journal journal) {
        p.sheet(p.art.note.get());
        boolean adventure = game.mode() == Mode.ADVENTURE;
        boolean won = game.won();
        Score score = game.score();
        boolean complete=won && game.map().explored()==36;
        String heading = !adventure ? (game.mode()==Mode.REVIEW ? "重试完成" : "本轮挑战完成")
                : complete ? "踏遍了雪谷" : won ? "回信已送达" : "雪夜暂歇";
        p.sprite(p.art.stamps.get(!adventure ? 1 : won ? 3 : 0), 231, 351, 366);
        if (won && game.trail().photos()==3) { p.action("album","再看合影",225,558,199,false); }
        p.text(!adventure ? "平安夜邮局    /    解谜记录" : won ? "平安夜邮局    /    签收回执" : "平安夜邮局    /    生命耗尽",
                454, 144, 20, RED, true);
        p.title(heading, 451, 216, 53, INK);
        String story = !adventure ? "每道谜题都能累积分数，全部答对才算解开。"
                : !won ? "狐狸把你领回了驿站。下次受伤时，按 B 打开行囊，用木材或宝石煮热可可。"
                : game.route().way() == PostRoute.Way.LENS ? "爸爸循着灯光回到树下。小禾把栗子分成了两半。"
                : "爸爸沿着冰索回到树下。小禾把栗子分成了两半。";
        p.paragraph(story,454,260,580,22,32,MUTED,false);
        p.text(adventure ? "探险积分" : "解谜得分",455,352,23,MUTED,false);
        p.text("答对 / 已答",663,352,23,MUTED,false);
        p.text("正确率",888,352,23,MUTED,false);
        p.title(adventure ? String.valueOf(game.total()) : score.points()+" / "+ score.possible(),454,407,39,RED);
        p.title(score.correct()+" / "+score.answered(),665,407,39,INK);
        p.title(String.format(Locale.ROOT,"%.1f%%",score.accuracy()),883,407,39,INK);
        if (adventure) {
            p.text("已探 "+game.map().explored()+" / 36      星片 "+game.map().stars()+" / 3      金币 "
                    +game.player().coins()+"      礼盒 "+game.player().gifts(),455,479,21,INK,false);
            p.text("解谜 "+score.points()+" / "+score.possible()+"      最高积分 "+journal.best()
                     + "      合影 " + game.trail().photos() + " / 3",455,523,20,MUTED,false);
        } else {
            p.text("累计作答 "+journal.answered()+" 题      累计答对 "+journal.correct()+" 题",455,477,21,INK,false);
        }
        int missed = score.mistakes().size();
        String tip = score.answered()==0 ? "本局尚未作答。" : missed==0 ? "本轮全部答对。" : "本轮有 "+missed+" 道题可以再试一次。";
        p.text(tip,455,577,21,RED,false);
        p.button("again",adventure?"再来一局":"再试一次","",349,666,234);
        p.action(missed==0?"book":"retry",missed==0?"解谜手记":"重试谜题",617,666,242,false);
        p.action("home","回主菜单",886,666,222,false);
    }

    static void book(PaintKit p, Journal journal, QuestionBank bank) {
        p.sheet(p.art.note.get());
        p.icon(Art.BOOK,155,151,80);
        p.title("解谜手记",221,168,45,INK);
        p.right("已解开  "+journal.mastered(bank.questions())+" / "+bank.questions().size(),1037,166,25,RED,true);
        p.text("按最近一次作答统计。整题全对后，题目就会从待解列表移出。",125,228,22,MUTED,false);
        String[] labels = {"钟楼驿站", "白桦旧林", "极光冰湖"};
        int[] icons = {Art.MAIL, Art.KEY, Art.LENS};
        for (int i=0;i<3;i++) {
            int y=316+94*i;
            List<Question> group = journal.chapter(i+1);
            p.icon(icons[i],157,y,55);
            p.title("第"+"一二三".charAt(i)+"站",222,y+11,30,RED);
            p.text(labels[i],371,y+8,23,INK,false);
            p.right(journal.mastered(group)+" / "+group.size(),779,y+9,24,GREEN,true);
            if (!group.isEmpty()) { p.action("chapter"+(i+1),"挑战本站",944,y,194,false); }
        }

        int mistakes=journal.mistakes().size();
        p.text(mistakes==0 ? "可任选一站，挑战沿途的谜题。" : "有 "+mistakes+" 道题尚未解开，含部分得分题。",
                126,586,21,mistakes>0?RED:GREEN,false);
        p.action(mistakes>0?"mistakes":"practice", mistakes>0?"重试谜题   "+mistakes+" 题":"谜题挑战",420,665,308,true);
        p.action("back","返回",819,665,239,false);
        if (!journal.notice().isEmpty()) { p.center(journal.notice(),640,726,17,RED,false); }
    }

    static void confirm(PaintKit p, boolean replace) {
        p.sheet();
        p.icon(Art.MAIL,595,200,124);
        p.brush(replace?"要重新出发吗？":"要结束挑战吗？",600,332,48,INK);
        p.center(replace?"当前投递记录会被替换，解谜手记将保留。":"已提交的答案会留在手记里，本轮进度不再保留。",
                600,409,23,MUTED,false);
        p.action("back","取消",416,549,240,false);
        p.button("confirm",replace?"重新启程":"返回菜单","",781,549,250);
    }
}
