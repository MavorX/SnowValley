package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.Color;
import java.awt.image.BufferedImage;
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

/** 封面、邮路手记与结算。封面在其余图片加载完成前也能响应操作。 */
final class Pages {
    private Pages() {}

    static String entry(Journal journal,int slot) {
        return new String[]{"ride","cards",journal.resume()==null?"new":"resume","book"}[slot];
    }

    static void title(PaintKit p,Journal journal,QuestionBank bank,String sound,boolean loading,int focus) {
        p.hits.clear();
        p.art.pages.draw(p,p.art.cover,2,Pages::coverArt);
        p.snow(64);
        int sx=(int)(600+(1457-836)*800./941-(111-p.wing)*.30),sy=118;
        int shine=(int)(13+10*Math.sin(p.time*.00165));
        WinterLight.glow(p.g,sx,sy,55+shine,52+shine,true);
        p.spark(sx,sy,shine,alpha(WHITE,178));
        GameSession run=journal.resume();
        int start=p.left+79-(111-p.wing)/5;
        p.hit("ride",762,290,405,420);
        int y=387, step=63;
        String[] labels={journal.hasRide()?"继续滑行":"雪橇送信","雪谷回信",run==null?"经典冒险":"续玩经典","驿站手记"};
        int selected=focus<0?0:focus;
        for(int i=0;i<labels.length;i++) {
            if(p.hit(entry(journal,i),start+20,y+step*i-28,307,56)&&focus<0) { selected=i; }
        }
        for(int i=0;i<labels.length;i++) {
            menuLine(p,start+31,y+step*i,i==0 && loading?"正在启程…":labels[i],i==selected);
        }
        if(run!=null) {
            boolean restart=p.hit("new",start+255,y+step*2-22,128,44);
            p.text("重新开始",start+260,y+step*2+6,16,restart?GOLD:INK,false);
        }
        if(journal.cardCount()>0)p.text(journal.cardCount()+" / 3",start+268,y+step+6,16,GOLD,false);
        boolean classic=selected==2;
        String info=classic?(run==null?"徒步寻宝，答题解谜":Region.ALL[run.area()].name+"   /   "+PictureClues.task(run)):
                selected==1?"送达沿途的家书，收集三张明信片":
                selected==3?"分站练习、谜题挑战与错题回顾":
                journal.rideBest()>0?"最快  "+snowvalley.core.SleighRun.time(journal.rideTime())+
                "    /    最高  "+journal.rideBest():"左右转向，越过雪坡，沿星光送信";
        p.fit(info,start+50,646,387,16,MUTED,false);
        int x=start+17;
        utility(p,"sound",x,725,sound,sound.startsWith("关闭")?Glyph.SOUND:Glyph.SILENT);
        utility(p,"help",x+162,725,"旅行指南",Glyph.COMPASS);
        if(journal.hasAlbum()||journal.rideAlbum()) { utility(p,"savedAlbum",x+322,725,"珍藏合影",Glyph.PHOTO); }
        String note=bank.warnings().isEmpty()?journal.notice():bank.warnings().get(0);
        if(!note.isEmpty()) { p.fit(note,start,774,695,16,GOLD,false); }
    }

    private static void coverArt(PaintKit p) {
        p.cover(p.art.cover,p.left,0,p.width,800,.65,.5);
        p.fade(p.left,0,620,800,new Color(3,13,22,94+111-p.wing),alpha(NIGHT,0),true);
        p.fade(p.left,644,p.width,156,alpha(NIGHT,0),new Color(1,9,17,155),false);
        int center=p.left+274-(111-p.wing)/5;
        p.spaced("SNOW  VALLEY",center,110,16,GOLD);
        p.line(center-161,110,center-105,110,alpha(GOLD,124));
        p.line(center+105,110,center+161,110,alpha(GOLD,124));
        p.gem(center-162,110,3,GOLD,true);
        p.gem(center+162,110,3,GOLD,true);
        p.sprite(p.art.wordmark,center,217,431-(111-p.wing)/3);
        p.brush("平安夜的最后一封信",center,320,23,WHITE);
    }

    private static void menuLine(PaintKit p,int x,int cy,String text,boolean current) {
        if(current) {
            p.fade(x-11,cy-24,270,49,new Color(229,183,109,48),alpha(GOLD,0),true);
            for(int y:new int[]{cy-25,cy+25}) {
                p.fade(x-11,y,280,1,alpha(GOLD,158),alpha(GOLD,0),true);
            }
            WinterLight.glow(p.g,x+13,cy,63,61,true);
            p.gem(x+13,cy,15,alpha(GOLD,203),false);
            p.spark(x+13,cy,10,GOLD);
            p.glyph(Glyph.ARROW,x+209,cy,20,GOLD);
        } else {
            p.gem(x+13,cy,4,alpha(MUTED,175),false);
        }
        p.title(text,x+50,cy+9,current?27:24,current?GOLD:INK);
    }

    private static void utility(PaintKit p,String id,int x,int y,String text,int icon) {
        boolean hot=p.hit(id,x-17,y-24,132,48);
        Color c=hot?GOLD:INK;
        p.glyph(icon,x,y,22,c);
        p.text(text,x+21,y+6,17,c,false);
    }

    static void results(PaintKit p,GameSession game,Journal journal) {
        boolean adventure=game.mode()==Mode.ADVENTURE, won=game.won();
        Score score=game.score();
        boolean complete=won&&game.map().explored()==36;
        String heading=!adventure?(game.mode()==Mode.REVIEW?"重试完成":"本轮挑战完成"):
                complete?"踏遍了雪谷":won?"回信已送达":"雪夜暂歇";
        BufferedImage art=adventure&&!won?p.art.refuge.get():won?p.art.lit.get():p.art.cover;
        p.plain(art);
        p.fade(p.left,0,1100,800,alpha(DEEP,252),alpha(DEEP,30),true);
        p.fade(p.left,0,874,800,alpha(NIGHT,230),alpha(NIGHT,0),true);
        p.fade(p.left,565,p.width,235,alpha(DEEP,0),alpha(DEEP,224),false);
        int x=65;
        p.caps(won?"SIGNED & DELIVERED":adventure?"SNOW  VALLEY":"FIELD  NOTES",x,100,15,GOLD);
        p.title(heading,x-3,185,53,WHITE);
        String story=!adventure?"每道谜题都能累积分数，全部答对才算解开。":
                !won?"狐狸把你领回了驿站。下次受伤时，按 B 打开行囊，用木材或宝石煮热可可。":
                game.route().way()==PostRoute.Way.LENS?"爸爸循着灯光回到树下。小禾把栗子分成了两半。":
                "爸爸沿着冰索回到树下。小禾把栗子分成了两半。";
        p.paragraph(story,x,239,586,20,32,INK,false);
        p.rule(x,306,618);
        String[] fields={adventure?"探险积分":"解谜得分","答对 / 已答","正确率"};
        String[] values={adventure?String.valueOf(game.total()):score.points()+" / "+score.possible(),
                score.correct()+" / "+score.answered(),String.format(Locale.ROOT,"%.1f%%",score.accuracy())};
        for(int i=0;i<3;i++) {
            p.text(fields[i],x+201*i,355,18,MUTED,false);
            p.number(values[i],x+201*i,411,38,i==0?GOLD:INK);
        }
        if(adventure) {
            p.text("已探 "+game.map().explored()+" / 36      星片 "+game.map().stars()+" / 3      金币 "+
                    game.player().coins()+"      礼盒 "+game.player().gifts(),x,479,19,INK,false);
            p.text("解谜 "+score.points()+" / "+score.possible()+"      最高积分 "+journal.best()+
                    "      合影 "+game.trail().photos()+" / 3",x,519,19,MUTED,false);
        } else {
            p.text("累计作答 "+journal.answered()+" 题      累计答对 "+journal.correct()+" 题",x,490,19,INK,false);
        }
        int missed=score.mistakes().size();
        String tip=score.answered()==0?"本局尚未作答。":missed==0?"本轮全部答对。":"本轮有 "+missed+" 道题可以再试一次。";
        p.text(tip,x,587,19,missed>0?GOLD:GREEN,false);
        if(won&&game.trail().photos()==3) { p.action("album","再看合影",966,689,204,false); }
        p.button("again",adventure?"再来一局":"再试一次","",179,687,224);
        p.action(missed==0?"book":"retry",missed==0?"解谜手记":"重试谜题",426,687,207,false);
        p.action("home","回主菜单",635,687,194,false);
    }

    static void book(PaintKit p,Journal journal,QuestionBank bank) {
        p.page(0,"FIELD  NOTES","解谜手记");
        p.exit("back","返回","Esc");
        p.text("按最近一次作答统计。整题全对后，题目就会从待解列表移出。",63,197,18,MUTED,false);
        p.right("已解开   "+journal.mastered(bank.questions())+" / "+bank.questions().size(),1138,197,19,GOLD,true);
        String[] labels={"钟楼驿站","白桦旧林","极光冰湖"};
        for(int i=0;i<3;i++) {
            int x=66+i*366, w=335;
            List<Question> group=journal.chapter(i+1);
            boolean hot=!group.isEmpty() && p.hit("chapter"+(i+1),x,239,w,337);
            int y=hot?234:239;
            p.plate(p.art.station(i),x,y,w,329,hot);
            p.fade(x,y+58,w,271,alpha(DEEP,0),alpha(DEEP,253),false);
            p.fade(x,y+187,w,142,alpha(DEEP,40),alpha(DEEP,143),false);
            p.caps("0"+(i+1),x+24,y+222,15,GOLD);
            p.title(labels[i],x+24,y+262,28,WHITE);
            p.text(journal.mastered(group)+" / "+group.size(),x+26,y+303,17,GOLD,false);
            if(!group.isEmpty()) {
                p.right("挑战本站",x+w-55,y+302,17,hot?GOLD:INK,false);
                p.glyph(Glyph.ARROW,x+w-29,y+296,19,hot?GOLD:INK);
            }
        }
        int mistakes=journal.mistakes().size();
        p.text(mistakes==0?"可任选一站，挑战沿途的谜题。":"有 "+mistakes+" 道题尚未解开，含部分得分题。",
                65,670,19,mistakes>0?GOLD:MUTED,false);
        if(mistakes>0)p.action("practice","谜题挑战",662,663,210,false);
        p.button(mistakes>0?"mistakes":"practice",mistakes>0?"重试谜题   "+mistakes+" 题":"谜题挑战","",990,663,282);
        if(!journal.notice().isEmpty()) { p.toast(journal.notice()); }
    }

    static void confirm(PaintKit p,boolean replace) {
        p.background(replace?p.art.cover:p.art.refuge.get());
        p.glyph(replace?Glyph.COMPASS:Glyph.BOOK,600,193,66,GOLD);
        p.brush(replace?"要重新出发吗？":"要结束挑战吗？",600,314,46,INK);
        p.center(replace?"当前投递记录会被替换，解谜手记将保留。":"已提交的答案会留在手记里，本轮进度不再保留。",
                600,403,21,MUTED,false);
        p.action("back","取消",420,540,220,false);
        p.button("confirm",replace?"重新启程":"返回菜单","",760,540,250);
    }
}
