package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

import java.awt.Color;
import java.awt.Rectangle;
import snowvalley.core.GameSession;
import snowvalley.core.GameSession.Mode;
import snowvalley.core.GameSession.Phase;
import snowvalley.core.Question;
import snowvalley.core.Question.Type;
import snowvalley.core.Quiz;

/** 解谜时保留现场气氛，题目、选项和解析共用左栏。文字输入仍由原生输入框完成。 */
final class QuizView {
    private static final int X=60, W=728;
    private QuizView() {}

    static Rectangle fieldBounds(int index) {
        return new Rectangle(X+133,293+98*index,W-154,52);
    }

    static void draw(PaintKit p,GameSession game,boolean[] selected) {
        p.plain(p.art.study.get());
        p.fade(501,0,506,800,alpha(DEEP,176),alpha(DEEP,0),true);
        p.rect(p.left,0,501-p.left,800,alpha(DEEP,176));
        p.fade(p.left,0,p.width,126,alpha(DEEP,165),alpha(DEEP,0),false);
        Question q=game.question();
        boolean feedback=game.phase()==Phase.FEEDBACK,travel=game.mode()==Mode.ADVENTURE;
        int current=game.score().answered()+(feedback?0:1);
        String progress=travel?(game.needsPass()?game.route().stop().action:"雪中卷轴"):
                game.mode()==Mode.REVIEW?"重试谜题":"雪谷谜题";
        p.glyph(Glyph.QUILL,X+14,66,28,GOLD);
        p.title(progress,X+43,78,30,INK);
        p.right(q.chapter+"    /    "+q.sourceNumber()+"    /    "+q.maxPoints()+" 分",X+W,76,17,MUTED,false);
        p.exit("home",travel?"存档退出":"结束挑战","Esc");
        p.rect(X,106,W,1,LINE);
        if(!travel) {
            int width=Math.max(4,W*current/Math.max(1,game.questionCount()));
            p.rect(X,105,width,3,GOLD); p.gem(X+width,106,4,GOLD,true);
        }
        String info=travel?(game.needsPass()?"关卡题   /   全对过关":"探索发现"):
                String.format(java.util.Locale.ROOT,"%02d   /   %02d",current,game.questionCount());
        if(travel) { p.text(info,X,148,16,GOLD,false); }
        else { p.caps(info,X,148,16,GOLD); }
        int size=25;
        while(size>17&&p.wrap(q.text,W-10,size,true).size()>2) { size--; }
        p.paragraph(q.text,X,195,W-10,size,36,WHITE,true);
        if(q.type==Type.FILL) { blanks(p,q,feedback,game.lastAnswer()); }
        else { options(p,q,feedback,selected,game.lastAnswer()); }
        if(feedback) { feedback(p,game);return; }
        String hint=q.type==Type.MULTIPLE?"可选多项。选全得 3 分，少选且无错选得 1 分。":
                q.type==Type.SINGLE?"选择一项后提交。也可按 A 至 D 选择，按 Enter 提交。":
                "每空 2 分。用 Tab 切换，跳过单个空可输入问号 ?。";
        boolean warning=!game.message().isEmpty();
        p.fit(warning?game.message():hint,X,557,W,17,warning?RED:MUTED,warning);
        if(travel) {
            String miss=game.player().bells()>0?"零分消耗 1 枚护身铃。":"零分扣 1 生命。";
            String prompt=(game.needsPass()?"全对得 10 金币。可原地补答。":"全对得 10 金币和一条线索。")+miss;
            p.glyph(Glyph.COIN,X+11,599,21,GOLD);
            p.fit(prompt,X+33,605,W-152,17,INK,false);
            p.glyph(Glyph.HEART,X+W-75,599,20,RED);
            p.right(game.player().life()+" / 8",X+W-2,605,17,INK,false);
            if(!game.find().isEmpty() && !"找到了一张题目卷轴。".equals(game.find())) {
                p.fit(game.find(),X,641,W,16,MUTED,false);
            }
        } else {
            p.text("答对 "+game.score().correct()+" 题      已得 "+game.score().points()+" 分",X,606,18,GREEN,false);
        }
        String label=!travel?"跳过本题":game.player().bells()>0?"跳过，消耗护身铃":"跳过，扣 1 生命";
        p.action("skip",label,X+118,705,235,false);
        p.button("submit","提交答案","",X+W-126,705,244);
    }

    private static void options(PaintKit p,Question q,boolean feedback,boolean[] selected,Quiz.Result result) {
        for(int i=0;i<4;i++) {
            int cy=288+i*64;
            String letter=String.valueOf((char)('A'+i));
            boolean hover=!feedback && p.hit("opt"+i,X,cy-28,W,56);
            boolean chosen=feedback?result.input.contains(letter):selected[i];
            boolean right=feedback&&q.answer.contains(letter);
            Color c=right?GREEN:chosen?(feedback?RED:GOLD):hover?GOLD:MUTED;
            boolean high=chosen||right||hover;
            p.fade(X,cy-27,W,54,alpha(c,high?44:15),alpha(c,high?12:4),true);
            if(high) { p.frame(X,cy-27,W,54,alpha(c,153)); }
            else { p.line(X,cy+27,X+W,cy+27,alpha(MUTED,58)); }
            p.gem(X+32,cy,18,c,chosen);
            p.digits(letter,X+32,cy-1,18,chosen?DEEP:c);
            p.fit(q.options.get(i),X+72,cy+7,W-(feedback?161:121),20,high?c:INK,false);
            if(feedback&&(chosen||right)) {
                p.right(chosen?(right?"选对":"错选"):"漏选",X+W-17,cy+6,16,c,true);
            } else if(chosen) { p.glyph(Glyph.CHECK,X+W-27,cy,20,GOLD); }
        }
    }

    private static void blanks(PaintKit p,Question q,boolean feedback,Quiz.Result result) {
        if(feedback) {
            for(int i=0;i<2;i++) {
                int y=324+i*101;
                Color color=i==0?INK:GREEN;
                p.text(i==0?"你的答案":"标准答案",X+13,y,19,color,false);
                p.fit(i==0?result.input:q.displayAnswer(),X+142,y,W-165,22,color,true);
                p.line(X,y+23,X+W,y+23,alpha(color,101));
            }
            return;
        }
        for(int i=0;i<(q.blanks()>2?1:q.blanks());i++) {
            Rectangle r=fieldBounds(i);
            p.title(q.blanks()>2?"共 "+q.blanks()+" 空":"第 "+(i+1)+" 空",X+16,r.y+34,21,MUTED);
            p.rect(r.x-2,r.y-3,r.width+6,r.height+5,alpha(WHITE,15));
            p.line(r.x-2,r.y+r.height+2,r.x+r.width+4,r.y+r.height+2,GOLD);
        }
        if(q.blanks()>2) { p.text("各空用分号分隔。",X,455,18,MUTED,false); }
    }

    private static void feedback(PaintKit p,GameSession game) {
        Quiz.Result result=game.lastAnswer();
        Question q=result.question;
        Color c=result.correct()?GREEN:result.points>0?GOLD:RED;
        p.title(result.verdict()+"   "+result.points+" / "+q.maxPoints()+" 分",X,553,23,c);
        if(q.type!=Type.FILL) {
            p.right("你的答案  "+result.input+"      标准答案  "+q.answer,X+W,551,17,INK,false);
        }
        String why=q.explanation.isEmpty()?"本题尚未提供解析。":q.explanation;
        p.paragraph(why,X,593,W-8,18,28,MUTED,false);
        String summary=game.mode()==Mode.ADVENTURE?Expedition.named(game.message()):
                "已答 "+game.score().answered()+" 题，累计得分 "+game.score().points()+" 分。";
        if(game.needsPass()&&!result.correct()&&game.player().life()>0) {
            p.fit(summary,X,657,W,17,c,false);
            p.action("next","先回雪地",X+110,719,212,false);
            p.button("retryGate","原地再答","R",X+W-126,719,244);
            return;
        }
        p.paragraph(summary,X,690,421,17,25,c,false);
        boolean end=game.mode()==Mode.ADVENTURE?game.player().life()==0||game.map().explored()==36:
                game.score().answered()==game.questionCount();
        p.button("next",end?"查看结算":game.mode()==Mode.ADVENTURE?"继续旅途":"下一题","",X+W-126,700,244);
    }
}
