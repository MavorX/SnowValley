package snowvalley.ui;

import static snowvalley.ui.PaintKit.*;

/** 旅行指南按玩家此刻想做的事情分成三页，每页只保留三个问题。 */
final class TravelGuide {
    private static final String[] TABS={"启程","挖宝","答题"};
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

    static void draw(PaintKit p,int page) {
        p.sheet(p.art.folio.get());
        p.icon(Art.LANTERN,123,107,68);
        p.title("旅行指南",177,123,40,INK);
        for (int i=0;i<3;i++) {
            int x=468+148*i;
            boolean hot=i!=page && p.hit("guide"+i,x-60,77,119,60);
            if (i==page) { p.icon(Art.GLINT,x-50,107,21); }
            p.brush(TABS[i],x,107,i==page?28:24,i==page?RED:hot?GREEN:MUTED);
        }
        p.link("back","返回   Esc",949,87,137,false);
        if (page==0) { p.sprite(p.art.stamps.get(0),276,393,356); }
        if (page==1) { p.sprite(p.art.vignettes.get(0),276,389,302); }
        if (page==2) { p.sprite(p.art.stamps.get(2),276,393,356); }
        for (int i=0;i<3;i++) {
            int y=239+i*142;
            p.title(TOPICS[page][i],516,y,25,INK);
            p.paragraph(TEXT[page][i],516,y+42,573,20,31,MUTED,false);
        }
        p.center(NOTES[page],601,697,20,GREEN,false);
    }
}
