package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

/** 旅行指南按玩家此刻想做的事情分成三页，每页只保留三个问题。 */
final class TravelGuide {
    private static final String[] TABS={"徒步","挖宝","答题","雪橇"};
    private static final String[][] TOPICS={
        {"怎么开始？","怎么移动和挖宝？","看不出能点哪里？"},
        {"雪下藏着什么？","怎么避开薄冰？","受伤或体力不足？"},
        {"怎样才算过关？","答错了怎么办？","怎样完成投递？"}
    };
    private static final String[][] TEXT={
        {"点红邮筒取信。记住信里的两张小图，再点雪地里相同的景物，挖出两半车票。",
         "点景物会走过去并操作。点空地只走路。也能用方向键或 WASD 斜走，Shift 加速，E 挖宝。",
         "点「查看地点」展开地名，点小照片放大线索。点狐狸或按 Q 让它闻一闻附近的雪。"},
        {"挖一次耗 1 体力。物资占 40%，题目卷轴占 35%，薄冰占 15%，稀有礼盒占 10%。",
         "右击景物或走近按 F。花 12 金币侦查，发现薄冰后用 2 体力安全拆除。",
         "按 B 查看补给。H 用 2 份木材或 1 颗宝石补最多 2 生命。R 免费回到本区营地补满体力。"},
        {"关卡题要全部答对。全对得 10 金币，有未查明的地点时还会得到一条线索。",
         "部分得分不扣生命。零分扣 1 生命，有护身铃时会自动抵挡。重答关卡不再耗体力。",
         "在行囊里看三站邮印，依次点亮塔灯。把回信交给小禾，可结算或继续寻宝。"}
    };
    private static final String[] NOTES={
        "滚轮缩放，V 显示地名，M 查看地图，Esc 暂停。",
        "三地各有一片遗失的合影。每片送一枚护身铃，全找齐可看隐藏结局。",
        "按 T 查看积分，在主菜单的“解谜手记”里可以重试。"
    };

    private TravelGuide() {
    }

    static void tabs(PaintKit p,int page) {
        for(int i=0;i<4;i++) {
            int id=(i+3)%4;
            p.tab("guide"+id,TABS[id],355+149*i,124,page==id);
        }
    }

    static void draw(PaintKit p,int page) {
        if(page==3){SleighPages.manual(p,true);return;}
        p.page(page,"FIELD  GUIDE","旅行指南");
        tabs(p,page);
        p.exit("back","返回","Esc");
        p.plate(p.art.panel(page==0?1:page==1?3:0),72,206,358,406,false);
        for(int i=0;i<3;i++) {
            int y=234+i*144;
            p.number("0"+(i+1),485,y,18,GOLD);
            p.title(TOPICS[page][i],529,y,24,INK);
            p.paragraph(TEXT[page][i],530,y+42,583,18,30,MUTED,false);
            if(i<2) { p.line(530,y+97,1121,y+97,LINE); }
        }
        p.rule(69,656,1068);
        p.text(NOTES[page],71,710,18,GOLD,false);
    }
}
