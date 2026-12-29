package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGame.Motion.*;
import static snowvalley.core.DeadLetter.Event.*;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

import snowvalley.core.DeadLetter.Item;

/** 凑近物件之后的交互。解法都在画内，不使用锁码或独立的答题面板。 */
final class PostDetails {
    private static final Rectangle ORDER_PAPER=new Rectangle(453,150,767,572);
    private final PostBlot blot=new PostBlot();

    static boolean onOrder(double x,double y) { return ORDER_PAPER.contains(x,y); }

    void draw(PostInk k,PostGame a) {
        switch (a.view) {
            case CHILD:
                k.base("child");
                PostWeather.snow(k,0,0,W,H,55,3);
                k.print("十 二 月 二 十 四 日",83,224,PaintKit.display(24),BRASS);
                k.line(83,251,222,251,1.7,BRASS);
                k.hand("「姐姐，你找到它了？」",83,352,33,BONE);
                k.hand("「那我就不用去湖上了。」",83,422,33,BONE);
                k.hand("她伸出冰凉的小手。",83,529,31,BONE);
                PostViews.button(k,"give","把手套还给她",217,673,34,true);
                PostViews.button(k,"back","先收起来",217,769,28,true);
                k.target("give",755,696,274,213,"把手套还给她",false);
                break;
            case LETTER: letter(k,a);break;
            case DIAL: clock(k,a);break;
            case PHONE: case FATHER: listen(k,a);break;
            case PHOTO: photo(k,a);break;
            case BOOK: book(k,a);break;
            case DRAWER: drawer(k,a);break;
            case CIRCULAR: circular(k);break;
            case DESK: case ORDER: date(k,a);break;
            case BOX: mailbox(k,a);break;
            case SCOPE: scope(k,a);break;
            default:break;
        }
    }
    void wipe(int x,int y) {blot.wipe(x-880,y-228);}

    private void listen(PostInk k,PostGame a) {
        boolean daughter=a.view==PostGame.View.PHONE;
        k.base(daughter?"call":"father");
        if (daughter) PostWeather.snow(k,716,110,332,479,21,3);
        else PostWeather.bubbles(k,735,938,26);
        String[][] dialogue=a.dialogue();
        String[] text=dialogue[a.frame];
        int x=74;
        k.print(daughter?"听  筒  里":"梁  舟",x,254,PaintKit.display(25),BRASS);
        k.line(x,280,x+94,280,1.8,BRASS);
        Composite old=k.tint(.13+.87*ease((a.now-a.entered)/340.));
        for (int i=0;i<text.length;i++) {
            String s=text[i];
            int size=Math.min(34,(daughter?418:450)/s.length());
            k.hand(s,x,386+i*72,size,BONE);
        }
        k.g.setComposite(old);
        k.hit("more",0,0,W,H);
        int y=718;
        if (a.frame<dialogue.length-1) {
            k.hand("继续",x,y,25,PAPER);
            k.chevron(x+78+(int)(3*Math.sin(k.t*.006)),y-9,1,11,PAPER);
        } else {
            k.hand(daughter?"放下听筒":"松开他的手",x,y,25,PAPER);
        }
    }

    private void letter(PostInk k,PostGame a) {
        k.base("desk");
        boolean opening=a.motion==UNFOLD;
        double t=opening?ease(a.progress):a.is(OPEN)?1:0;
        if (t<1) {
            AffineTransform save=k.g.getTransform();
            k.g.rotate(-.045*(1-t),836,451);
            int y=470+(int)(t*200),s=704-(int)(117*t);
            Composite old=k.tint(1-t);
            k.prop(PostArt.MAIL,836,y,s);
            k.g.setComposite(old);k.g.setTransform(save);
        }
        if (t==0) {
            k.tag("拆开火漆封口",836,813,PaintKit.handwriting(28));
            k.target("breakSeal",465,200,750,570,"拆信",false);
        } else {
            AffineTransform save=k.g.getTransform();
            k.g.translate(0,280*(1-t));k.g.rotate(-.015,836,458);
            Composite old=k.tint(t);
            k.paper(391,112,892,664);
            k.hand("小禾，",486,238,42,INK);
            k.hand("你又嫌家里的钟吵，把它弄停了吧。",526,324,37,INK);
            k.hand("给它上好弦，记得把红灯留在窗前。",526,397,37,INK);
            k.hand("湖上起雾，我就认你那一点红。",526,470,37,INK);
            k.hand("爸",1071,612,45,INK);
            k.hand("十二月二十四日",906,691,30,SEPIA);
            k.g.setTransform(save);
            if (!a.is(KEY)) {
                boolean hot=k.target("key",555,486,334,260,"取走上弦钥匙",false);
                k.g.rotate(1.05,724,620);
                k.prop(PostArt.KEY,724,620,hot?242:225);
                k.g.setTransform(save);
            } else {
                k.dateMark(632,636,153,1979,-.24,false);
            }
            k.g.setComposite(old);
        }
    }

    private void drawer(PostInk k,PostGame a) {
        k.base("desk");
        k.paper(284,179,1104,559);
        k.title("遗  失  物  存  根",836,267,38,INK);
        k.line(351,302,1320,302,2,SEPIA);k.line(351,310,1320,310,1.1,SEPIA);
        k.line(786,333,786,674,1.5,SEPIA);
        k.hand("物件　　圆框眼镜一副",844,409,32,INK);
        k.hand("失主　　梁舟",844,478,32,INK);
        k.hand("拾得处　旧渡口",844,547,32,INK);
        k.hand("一九七九年十二月二十五日",844,647,26,SEPIA);
        if (a.is(GLASSES)) {
            k.title("已  领",541,536,49,RED);
        } else {
            boolean hot=k.target("specs",324,346,447,314,"拿起眼镜",false);
            AffineTransform save=k.g.getTransform();
            k.g.rotate(-.15,534,496);
            k.prop(PostArt.SPECS,534,496,hot?416:390);
            k.g.setTransform(save);
        }
    }

    private void circular(PostInk k) {
        k.base("desk");
        k.paper(418,131,837,655);
        k.title("渡  口  告  示",836,243,47,BLACK);
        k.line(525,284,1151,284,3,RED);k.line(525,293,1151,293,1.3,RED);
        k.middle("遇雾时，请先点亮灯塔上的红灯。",836,388,36,INK);
        k.middle("待见船影，拉动岸边的雾钟。",836,464,36,INK);
        k.middle("切勿在冰上等船。",836,545,36,RED);
        k.hand("雪谷渡运所",896,690,33,SEPIA);
        k.dateMark(1053,648,169,1979,.36,false);
    }

    private void photo(PostInk k,PostGame a) {
        k.base("desk");
        double phase=a.motion==FLIP?ease(a.progress):0;
        boolean back=a.portraitBack^(phase>.5);
        AffineTransform save=k.g.getTransform();
        k.g.translate(836,448);
        k.g.scale(Math.max(.002,Math.abs(Math.cos(phase*Math.PI))),1);
        k.g.rotate(back?.032:-.037);
        k.paper(-455,-346,910,691);
        if (back) {
            k.hand("一九七九年，第一场雪。",-358,-191,37,SEPIA);
            k.hand("小禾八岁。今天教她打了个结。",-358,-48,38,INK);
            k.hand("要是在雾里找不着家，",-358,33,38,INK);
            k.hand("就把围巾拴在渡口的钟上。",-358,114,38,INK);
            k.hand("梁舟",218,253,38,SEPIA);
        } else {
            k.g.drawImage(k.art.plate("family"),-435,-326,870,652,null);
        }
        k.g.setTransform(save);
        k.hit("flip",363,83,955,786);
        k.tag(back?"翻回正面":"翻到背面",836,844,PaintKit.handwriting(26));
    }

    private void clock(PostInk k,PostGame a) {
        k.base("dial");
        int cx=821,cy=457;
        AffineTransform saved=k.g.getTransform();
        String[] numerals={"XII","I","II","III","IV","V","VI","VII","VIII","IX","X","XI"};
        for (int i=0;i<60;i++) {
            k.g.rotate(i*TAU/60,cx,cy);
            int r=i%5==0?23:11;
            k.line(cx,cy-379,cx,cy-379+r,i%5==0?5:1.9,INK);
            if (i%5==0) k.latin(numerals[i/5],cx,cy-293,51,BLACK);
            k.g.setTransform(saved);
        }
        k.ring(cx,cy,346,2.3,SEPIA);
        k.ring(cx,cy,263,1.65,SEPIA);
        k.ring(cx,cy,254,.95,SEPIA);
        boolean rotating=a.motion==WIND;
        double f=rotating?ease(a.progress):0;
        double m=a.is(WARM)?7:10+1./6;
        double n=a.is(WARM)?10+1./6:7;
        double h=m+(n-m)*f;
        k.latin("S N O W     V A L L E Y",cx,344,21,SEPIA);
        clockHand(k,cx,cy,h*TAU/12,178,12);
        clockHand(k,cx,cy,(h%1)*TAU,308,8);
        k.disk(cx,cy,21,BLACK);k.disk(cx,cy,12,BRASS);k.disk(cx,cy,6,BLACK);
        k.ring(cx,cy+154,18,6,SEPIA);
        k.disk(cx,cy+154,15,BLACK);
        k.poly(BRASS,cx-6,cy+148,cx+6,cy+148,cx+6,cy+160,cx-6,cy+160);
        boolean ready=a.has(Item.KEY)||a.is(WOUND);
        if (ready) {
            double angle=a.rotation();
            k.g.rotate(angle,cx,cy+154);
            k.prop(PostArt.KEY,cx,cy+102,131);
            k.g.setTransform(saved);
        }
        k.target("wind",484,127,692,673,ready?"转动钥匙":"看一看方孔",false);
        k.tag(!ready?"钟停了。方形的发条孔是空的。":a.is(WOUND)?
                (a.is(WARM)?"转回一九九九年":"转回一九七九年"):"拖动或点击钥匙上弦",836,885,PaintKit.handwriting(28));
    }

    private void clockHand(PostInk k,int cx,int cy,double angle,int length,int width) {
        AffineTransform save=k.g.getTransform();
        k.g.translate(cx,cy);k.g.rotate(angle);
        k.poly(INK,-width/2,52,-width,-length+55,0,-length,width,-length+55,width/2,52);
        k.disk(0,-length+49,width+5,INK);k.disk(0,-length+49,width-2,PAPER);
        k.ring(0,50,width+5,5,BLACK);k.disk(0,50,width,BRASS);
        k.g.setTransform(save);
    }

    private void scope(PostInk k,PostGame a) {
        k.base(a.is(WARM)?"pier79":"pier");PostRooms.lake(k,a);
        k.g.setColor(new Color(0x101c19));
        java.awt.geom.Area mask=new java.awt.geom.Area(new java.awt.Rectangle(W,H));
        mask.subtract(new java.awt.geom.Area(new Ellipse2D.Double(858,48,812,812)));
        k.g.fill(mask);
        for (int i=0;i<4;i++) k.ring(1264,454,405+i*8,2.6,i%2==1?SEPIA:BRASS);
        k.g.setColor(INK);
        for (int i=-3;i<=3;i++) {
            k.line(1264+i*34,444,1264+i*34,464,1.25,INK);
            k.line(1254,454+i*34,1274,454+i*34,1.25,INK);
        }
        k.line(1004,454,1524,454,1.32,INK);k.line(1264,209,1264,700,1.32,INK);
        k.print("望远镜",144,297,PaintKit.display(43),PAPER);
        k.line(144,343,284,343,2.2,BRASS);
        String[] lines=a.is(BEAM)?a.is(BOAT)?new String[]{"船靠在渡口。","桨自己在动。"}:
                new String[]{"红光下面有东西。","一条船，倒着浮在水里。"}:new String[]{"雾在散。","渡口一条船也没有。"};
        k.hand(lines[0],144,425,36,BONE);k.hand(lines[1],144,496,36,BONE);
        PostViews.button(k,"visitPIER","去旧渡口",244,666,28,true);
    }

    private void book(PostInk k,PostGame a) {
        k.base("book");
        k.title("雪谷渡口值班簿",520,204,41,BLACK);
        k.latin("24   -   XII   -   1979",520,252,23,SEPIA);
        k.line(294,287,740,287,2,SEPIA);
        String[] times={"19:00","21:35","21:48","22:10"};
        String[] lines={"浓雾。取消末班渡船。","有人掉进冰窟。","梁舟划小船离岸。","岸上接到一名女孩。"};
        for (int i=0;i<4;i++) {
            int y=361+i*82;
            k.print(times[i],304,y,roman(24),SEPIA);
            k.hand(lines[i],399,y,29,BLACK);
            k.line(297,y+19,736,y+19,1,rgba(SEPIA,115));
        }
        k.hand("此后再没有船靠岸。",338,707,30,SEPIA);
        k.title("救援记录",1137,204,39,BLACK);
        k.line(921,240,1353,240,1.7,SEPIA);
        k.hand("获救",949,316,30,SEPIA);k.hand("梁禾　　八岁",1090,316,34,INK);
        k.hand("失踪",949,391,30,SEPIA);k.hand("梁舟　　三十八岁",1090,391,32,RED);
        k.line(925,439,1355,439,1.5,SEPIA);
        if (a.is(READ)) k.middle("夹页里，是当晚没送出的停航单。",1139,494,27,BLACK);
        if (a.is(ORDER)) k.title("已取走",1130,630,39,SEPIA);
        else if (a.is(READ)) {
            boolean hot=k.target("collect",927,516,412,227,"带走停航单",false);
            double t=ease((a.now-a.reading)/430.);
            Composite old=k.tint(t);
            k.g.translate(0,(int)((1-t)*72));
            k.paper(958,551,348,149);
            k.title("停 航 单",1132,626,36,RED);
            k.latin("No.  1224",1132,668,22,SEPIA);
            k.g.translate(0,-(int)((1-t)*72));k.g.setComposite(old);
            k.tag(hot?"收进衣袋":"取出夹页里的停航单",836,876,PaintKit.handwriting(27));
        } else {
            blot.paint(k,a);
            k.target("smudge",872,218,532,489,"擦去水渍",false);
            k.tag("擦去右页的墨迹，或点一下鱼影",836,876,PaintKit.handwriting(27));
        }
        if (!a.is(WARM)) {
            PostWeather.bubbles(k,20,127,10);PostWeather.bubbles(k,1512,160,8);
        }
    }

    private void date(PostInk k,PostGame a) {
        k.base("desk");
        boolean held=a.view==PostGame.View.ORDER;
        if (a.is(ORDER)) {
            k.paper(ORDER_PAPER.x,ORDER_PAPER.y,ORDER_PAPER.width,ORDER_PAPER.height);
            k.title("停   航   单",836,255,51,INK);
            k.line(522,296,1151,296,2.6,RED);k.line(522,302,1151,302,1,RED);
            k.latin("No.  1224",1071,267,21,SEPIA);
            k.hand("致　雪谷渡口　梁舟",540,378,34,INK);
            k.hand("即刻封航，今夜不得离岸。",540,453,37,INK);
            k.hand("雪谷渡运所",545,582,30,SEPIA);
            k.hand("十二月二十四日",545,639,26,SEPIA);
            if (a.story.date()!=0) {
                Shape clip=k.g.getClip();
                k.g.clip(ORDER_PAPER);
                k.dateMark(1039,582,207,a.story.date(),-.19,true);
                k.g.setClip(clip);
            }
            else {
                k.ring(1039,583,91,1.5,rgba(SEPIA,120));
                k.middle("日 戳",1039,593,26,rgba(SEPIA,181));
            }
        } else {
            k.paper(473,219,726,485);
            k.title("交 班 留 言",836,337,43,INK);
            k.middle("最后一封退信，还在水下的候船厅。",836,438,32,INK);
            k.middle("等你把它带回来，再决定寄往哪一年。",836,503,32,INK);
            k.hand("老邮差",966,616,31,SEPIA);
        }
        if (held) { k.tag(a.story.date()==0?"还没有盖戳":"寄往 "+a.story.date()+" 年",836,828,PaintKit.handwriting(29));return; }
        boolean active=a.is(ORDER);
        for (int year:new int[]{1979,1999}) {
            int x=year==1979?280:1392;
            String id=year==1979?"date79":"date99";
            boolean hot=k.hit(id,x-129,208,257,531);
            if (hot) k.describe(active?"盖上 "+year+" 年的邮戳":"查看日戳");
            boolean press=a.down(id)&&a.drag;
            int y=467-(hot?9:0);
            double phase=a.motion==MARK&&year==a.year?Math.sin(Math.PI*a.progress):0;
            k.latin(""+year,x,705,43,hot?BRASS:BONE);
            if (a.story.date()==year) k.line(x-53,721,x+52,721,2.7,BRASS);
            if (press) k.prop(PostArt.SEAL,(int)a.mx,(int)a.my-100,305);
            else {
                int px=lerp(x,1039,ease(phase)),py=lerp(y,481,ease(phase))-(int)(Math.sin(phase*Math.PI)*174);
                k.prop(PostArt.SEAL,px,py,lerp(318,256,phase));
            }
        }
        if (active&&a.story.date()!=0) {
            PostViews.button(k,"leaveDesk","收好信，去投递",836,807,32,true);
        } else if (active) {
            k.middle("盖上哪一年的日戳，信就会寄到哪一年。",836,800,29,BONE);
        }
    }

    private void mailbox(PostInk k,PostGame a) {
        k.base("box");
        int year=a.story.date();
        double phase=a.motion==POST?ease(a.progress):0;
        double lift=a.motion==POST?a.pull+(1-a.pull)*phase:a.pull;
        Shape clip=k.g.getClip();
        k.g.clipRect(491,431,693,508);
        int y=(int)(536-172*lift-326*phase);
        k.paper(540,y,592,291);
        k.hand("雪谷渡口",585,y+81,29,SEPIA);
        k.title("梁  舟   收",798,y+176,42,BLACK);
        k.line(618,y+217,1064,y+217,1.7,SEPIA);
        k.dateMark(1015,y+94,149,year,-.21,false);
        k.g.setClip(clip);
        if (phase>0) {
            k.g.setColor(rgba(BLACK,(int)(phase*88)));k.g.fillRect(505,431,667,35);
        }
        if (a.motion!=POST) {
            k.hit("send",481,360,697,483);
            k.tag("把信推入投信口，寄往 "+year+" 年",836,881,PaintKit.handwriting(26));
        } else if (phase>.63) {
            k.g.setColor(rgba(BLACK,(int)(255*ease((phase-.63)/.37))));
            k.g.fillRect(0,0,W,H);
        }
    }
}
