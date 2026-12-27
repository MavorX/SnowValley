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

/** 在同一张信纸上完成作答和核对。选中项用手写勾标示，不只依赖颜色。 */
final class QuizView {
    private QuizView() {
    }

    static Rectangle fieldBounds(int index) {
        return new Rectangle(312, 279 + 94*index, 657, 52);
    }

    static void draw(PaintKit p, GameSession game, boolean[] selected) {
        p.sheet(p.art.note.get());
        Question q = game.question();
        boolean feedback = game.phase() == Phase.FEEDBACK;
        int current = game.score().answered() + (feedback ? 0 : 1);
        String progress = game.mode() == Mode.ADVENTURE ? (game.needsPass() ? game.route().stop().action+" · 关卡题" : "雪中卷轴") :
                (game.mode() == Mode.REVIEW ? "重试谜题" : "雪谷谜题") + "   " + current + " / " + game.questionCount();
        p.icon(Art.QUILL, 169, 135, 50);
        p.title(progress,208,153,game.needsPass()?32:36,INK);
        p.right(q.chapter+"    "+q.sourceNumber()+"    "+q.maxPoints()+" 分", 924, 145, 21, MUTED, false);
        p.link("home",game.mode()==Mode.ADVENTURE ? "存档退出" : "结束挑战",945,117,139,false);
        int size=26;
        while (size>16 && p.wrap(q.text,910,size,true).size()>2) { size--; }
        p.paragraph(q.text,125,214,910,size,37,INK,true);
        if (q.type == Type.FILL) { blanks(p,q,feedback,game.lastAnswer()); }
        else { options(p,q,feedback,selected,game.lastAnswer()); }
        if (feedback) {
            feedback(p,game);
            return;
        }
        String hint = q.type==Type.MULTIPLE ? "多选题。选全得 3 分，少选且无错选得 1 分。"
                : q.type==Type.SINGLE ? "单选题。点击一项，再提交答案。"
                : "每空 2 分。用 Tab 切换，跳过单个空可输入问号 ?。";
        p.fit(game.message().isEmpty()?hint:game.message(),151,540,879,19,
                game.message().isEmpty()?MUTED:RED,!game.message().isEmpty());
        if (game.mode() == Mode.ADVENTURE) {
            p.icon(Art.COIN,169,590,31);
            String miss=game.player().bells()>0 ? "零分消耗 1 枚护身铃。" : "零分扣 1 生命。";
            String prompt=(game.needsPass() ? "全对过关并得 10 金币。可原地补答。" : "全对得 10 金币和一条线索。")+miss;
            p.text(prompt,199,597,19,GREEN,false);
            if (!game.find().isEmpty() && !"找到了一张题目卷轴。".equals(game.find())) {
                p.fit(game.find(),199,627,750,17,MUTED,false);
            }
            p.right("生命 "+game.player().life()+" / 8",1021,597,20,RED,true);
        } else {
            p.text("答对 "+game.score().correct()+" 题      已得 "+game.score().points()+" 分",151,597,19,GREEN,false);
        }
        String skip=game.mode()!=Mode.ADVENTURE ? "跳过本题" :
                game.player().bells()>0 ? "跳过，消耗护身铃" : "跳过，扣 1 生命";
        p.action("skip",skip,351,674,267,false);
        p.button("submit","提交答案","",840,674,273);
    }

    private static void options(PaintKit p, Question q, boolean feedback, boolean[] selected,
            Quiz.Result result) {
        for (int i=0;i<4;i++) {
            int cy=300+i*57;
            String letter=String.valueOf((char) ('A'+i));
            boolean hover=!feedback && p.hit("opt"+i,123,cy-27,912,54);
            boolean chosen=feedback?result.input.contains(letter):selected[i];
            boolean correct=feedback && q.answer.contains(letter);
            Color mark=correct ? GREEN : chosen || hover ? RED : INK;
            if (chosen) { p.icon(Art.CHECK,139,cy,28); }
            if (hover && !chosen) { p.icon(Art.QUILL,139,cy,26); }
            p.number(letter,181,cy+9,29,mark);
            p.fit(q.options.get(i),235,cy+8,684,22,mark,chosen);
            if (feedback && (chosen || correct)) {
                p.right(chosen ? (correct?"选对":"错选") : "漏选",1024,cy+7,18,mark,true);
            }
        }
    }

    private static void blanks(PaintKit p, Question q, boolean feedback, Quiz.Result result) {
        if (feedback) {
            p.title("你的答案",160,332,26,MUTED);
            p.fit(result.input,327,332,695,23,INK,false);
            p.title("标准答案",160,418,26,GREEN);
            p.fit(q.displayAnswer(),327,418,695,23,GREEN,true);
            return;
        }
        for (int i=0;i<(q.blanks()>2?1:q.blanks());i++) {
            Rectangle r=fieldBounds(i);
            p.title(q.blanks()>2 ? "共 "+q.blanks()+" 空" : "第 "+(i+1)+" 空",161,r.y+38,25,MUTED);
            p.g.drawImage(p.art.details[1], r.x-7, r.y+r.height+3, r.width+18, 5, null);
            p.icon(Art.QUILL,r.x+r.width+31,r.y+25,36);
        }
        if (q.blanks()>2) { p.text("各空用分号分隔。",160,435,20,MUTED,false); }
    }

    private static void feedback(PaintKit p, GameSession game) {
        Quiz.Result result = game.lastAnswer();
        Question q = result.question;
        Color mark = result.correct() ? GREEN : RED;
        p.title(result.verdict()+"   "+result.points+" / "+q.maxPoints()+" 分",133,544,28,mark);
        if (q.type != Type.FILL) {
            p.right("你的答案  "+result.input+"      标准答案  "+q.answer,1021,541,20,INK,false);
        }
        String explanation = q.explanation.isEmpty() ? "本题尚未提供解析。" : q.explanation;
        p.paragraph(explanation,135,586,893,20,28,MUTED,false);
        String summary = game.mode()==Mode.ADVENTURE ? Expedition.named(game.message())
                : "已答 "+game.score().answered()+" 题，累计得分 "+game.score().points()+" 分。";
        if (game.needsPass() && !result.correct() && game.player().life()>0) {
            p.fit(summary,207,631,820,19,mark,true);
            p.action("next","先回雪地",365,692,265,false);
            p.button("retryGate","原地再答","R",891,697,258);
            return;
        }
        p.paragraph(summary,238,660,469,18,24,mark,true);
        boolean end = game.mode()==Mode.ADVENTURE ? game.player().life()==0 || game.map().explored()==36
                : game.score().answered()==game.questionCount();
        p.button("next",end?"查看结算":game.mode()==Mode.ADVENTURE?"继续旅途":"下一题","",863,673,249);
    }
}
