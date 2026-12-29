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
import java.awt.geom.Path2D;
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
                PostExchange.draw(k,a);
                PostWeather.snow(k,0,0,W,H,55,3);
                k.print("十 二 月 二 十 四 日",83,224,PaintKit.display(24),BRASS);
                k.line(83,251,222,251,1.7,BRASS);
                k.hand("「姐姐，你找到它了？」",83,352,33,BONE);
                k.hand("「那我就不用去湖上了。」",83,422,33,BONE);
                k.hand("她伸出冰凉的小手。",83,529,31,BONE);
                if(a.motion==GIVE)break;
                k.target("offer",1131,489,308,385,"递到她手里",false);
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
            case BOX: PostDesk.mailbox(k,a);break;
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
        double t=a.motion==UNFOLD?a.progress:a.is(OPEN)?1:0;
        double hinge=PostGrip.part(t,.035,.48),out=PostGrip.part(t,.36,.96);
        int y=272+(int)(out*914);
        double flap=Math.cos(hinge*Math.PI);
        // 信封背板和翻到背面的封舌始终在信纸后面。
        if(t<1) {
            k.poly(rgba(BLACK,152),480,y+13,1219,y+15,1222,y+470,482,y+466);
            k.poly(PAPER,464,y,1205,y,1207,y+447,466,y+447);
            k.outline(BLACK,4,464,y,1205,y,1207,y+447,466,y+447);
            k.poly(new Color(0xc48246),471,y+5,1198,y+5,1184,y+411,480,y+411);
            if (flap<0) flap(k,y,flap);
        }
        if (t>0) {
            AffineTransform save=k.g.getTransform();
            double extract=PostGrip.part(t,.22,.79),stretch=PostGrip.part(t,.53,.97);
            k.g.translate(836,461+34*(1-extract)-54*Math.sin(extract*Math.PI));
            k.g.rotate(-.022*(1-stretch));
            k.g.scale(.773+.227*stretch,.643+.357*stretch);
            k.g.translate(-836,-461);
            k.paper(391,112,892,664);
            k.hand("小禾，",486,238,42,INK);
            k.hand("你又嫌家里的钟吵，把它弄停了吧。",526,324,37,INK);
            k.hand("给它上好弦，记得把红灯留在窗前。",526,397,37,INK);
            k.hand("湖上起雾，我就认你那一点红。",526,470,37,INK);
            k.hand("爸",1071,612,45,INK);
            k.hand("十二月二十四日",906,691,30,SEPIA);
            k.line(400,510,1277,507,1.4,rgba(SEPIA,57));
            k.line(400,511,1277,508,1.7,BONE);
            k.dateMark(632,636,145,1979,-.24,false);
            if (!a.is(KEY)) {
                boolean hot=t>=1&&k.target("key",555,486,334,260,"取走上弦钥匙",false);
                PostItems.key(k,724,hot?614:620,225,1.05,hot?.4:0);
            }
            k.g.setTransform(save);
        }
        if(t<1) {
            // 侧襟在纸页前，松开的火漆随封舌绕折线翻起。
            k.poly(PAPER,465,y,841,y+238,1205,y,1207,y+448,466,y+448);
            k.outline(BLACK,4.4,465,y,841,y+238,1205,y,1207,y+448,466,y+448);
            k.poly(BONE,467,y+445,826,y+182,850,y+182,1204,y+445);
            k.line(470,y+443,827,y+182,2.7,SEPIA);k.line(851,y+183,1203,y+442,2.7,SEPIA);
            k.line(480,y+438,1190,y+439,1.6,rgba(SEPIA,96));
            k.poly(RED,800,y+235,838,y+220,873,y+233,880,y+252,861,y+275,811,y+267,799,y+248);
            k.poly(VERMILION,808,y+236,836,y+228,861,y+242,831,y+250);
            if(flap>=0) flap(k,y,flap);
        }
        if(t==0) {
            k.tag("拆开火漆封口",836,813,PaintKit.handwriting(28));
            k.target("breakSeal",465,200,750,570,"拆信",false);
        }
    }

    private static void flap(PostInk k,int y,double angle) {
        int point=y+(int)(angle*235);
        if(angle>0) k.poly(rgba(BLACK,108),466,y,1205,y,851,point+19,822,point+17);
        k.poly(angle>=0?BONE:PAPER,465,y,1205,y,857,point,819,point);
        k.outline(BLACK,4.3,465,y,1205,y,857,point,819,point);
        k.line(485,y+3,1185,y+3,2.1,rgba(SEPIA,134));
        if(angle<=.01)return;
        AffineTransform tr=k.g.getTransform();k.g.translate(834,point);k.g.scale(1,angle);
        k.oval(6,9,59,53,rgba(BLACK,148));
        Path2D wax=new Path2D.Double();
        for(int i=0;i<90;i++) {
            double t=i*TAU/90,r=58+3*Math.sin(7*t)+2*Math.sin(3*t+1.2);
            if(i==0)wax.moveTo(r,0);else wax.lineTo(r*Math.cos(t),r*Math.sin(t));
        }
        wax.closePath();k.paint(wax,VERMILION,BLACK,5);
        k.disk(0,0,45,RED);k.ring(0,0,44,4,BLACK);
        k.g.setColor(new Color(0xff8e4f));k.stroke(4.7);k.g.drawArc(-50,-51,102,101,64,91);
        k.g.setColor(VERMILION);k.stroke(4.7);k.g.drawArc(-38,-38,76,76,224,94);
        for(int i=0;i<3;i++){
            k.g.rotate(Math.PI/3);k.line(0,-25,0,25,4,VERMILION);
            k.line(-7,20,0,13,3.2,VERMILION);k.line(7,20,0,13,3.2,VERMILION);
            k.line(-7,-20,0,-13,3.2,VERMILION);k.line(7,-20,0,-13,3.2,VERMILION);
        }
        k.g.setTransform(tr);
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
            PostItems.spectacles(k,534,hot?490:496,390,-.15,hot?.4:0);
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
        double lift=Math.sin(phase*Math.PI);
        double span=Math.abs(Math.cos(phase*Math.PI));
        if(lift>0) {
            int x=(int)(836+lift*83),h=(int)(455*span+23*lift);
            k.poly(rgba(BLACK,129),x-h,129,x+h,137,x+h+17,791,x-h+18,809);
        }
        k.g.translate(836,448-31*lift);
        k.g.rotate(-.032*lift);
        if (lift>.01) {
            int edge=(int)Math.round((back?-1:1)*455*span);
            k.line(edge,-345,edge,345,5.8*lift,SEPIA);
            k.line(edge-1,-344,edge-1,343,2.2*lift,PAPER);
        }
        k.g.scale(Math.max(.002,span)*(1+lift*.055),1+lift*.068);
        k.g.rotate((back?.032:-.037)*(1-lift));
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
        boolean ready=a.has(Item.KEY)||a.is(WOUND);
        double f=ready?clamp(Math.abs(a.rotation())/TAU):0;
        double m=a.is(WARM)?7:10+1./6;
        double n=a.is(WARM)?10+1./6:7;
        double h=m+(n-m)*f;
        k.latin("S N O W     V A L L E Y",cx,344,21,SEPIA);
        clockHand(k,cx,cy,h*TAU/12,178,12);
        clockHand(k,cx,cy,(h%1)*TAU,308,8);
        k.disk(cx,cy,21,BLACK);k.disk(cx,cy,12,BRASS);k.disk(cx,cy,6,BLACK);
        PostInstruments.windKey(k,a,ready);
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
        k.base(a.is(WARM)?"pier79":"pier");a.skiff.draw(k,a,a.is(WARM));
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

    private void order(PostInk k,int date) {
        k.paper(ORDER_PAPER.x,ORDER_PAPER.y,ORDER_PAPER.width,ORDER_PAPER.height);
        k.title("停   航   单",836,255,51,INK);
        k.line(522,296,1151,296,2.6,RED);k.line(522,302,1151,302,1,RED);
        k.latin("No.  1224",1071,267,21,SEPIA);
        k.hand("致　雪谷渡口　梁舟",540,378,34,INK);
        k.hand("即刻封航，今夜不得离岸。",540,453,37,INK);
        k.hand("雪谷渡运所",545,582,30,SEPIA);
        k.hand("十二月二十四日",545,639,26,SEPIA);
        if (date!=0) {
            Shape clip=k.g.getClip();
            k.g.clip(ORDER_PAPER);
            k.dateMark(PostGrip.MARK_X,PostGrip.MARK_Y,207,date,-.19,true);
            k.g.setClip(clip);
        }
        else {
            k.ring(1039,583,91,1.5,rgba(SEPIA,120));
            k.middle("日 戳",1039,593,26,rgba(SEPIA,181));
        }
    }

    private void date(PostInk k,PostGame a) {
        k.base("desk");
        boolean held=a.view==PostGame.View.ORDER;
        if (a.is(ORDER)) {
            boolean replacing=a.motion==MARK&&a.grip.previousDate!=0&&a.progress<PostGrip.IMPACT;
            if (replacing) order(k,a.grip.previousDate);
            AffineTransform sheet=k.g.getTransform();
            if (replacing) {
                double lift=1-PostGrip.part(a.progress,0,.39);
                k.g.translate(-84*lift,815*lift);
                k.g.rotate(-.089*lift,836,441);
            }
            order(k,replacing?0:a.story.date());
            k.g.setTransform(sheet);
        } else {
            k.paper(473,219,726,485);
            k.title("交 班 留 言",836,337,43,INK);
            k.middle("最后一封退信，还在水下的候船厅。",836,438,32,INK);
            k.middle("等你把它带回来，再决定寄往哪一年。",836,503,32,INK);
            k.hand("老邮差",966,616,31,SEPIA);
        }
        if (held) { k.tag(a.story.date()==0?"还没有盖戳":"寄往 "+a.story.date()+" 年",836,828,PaintKit.handwriting(29));return; }
        boolean active=a.is(ORDER);
        PostDesk.stands(k,a,active);
        if (active&&a.story.date()!=0) {
            PostViews.button(k,"leaveDesk","收好信，去投递",836,807,32,true);
        } else if (active) {
            k.middle("盖上哪一年的日戳，信就会寄到哪一年。",836,800,29,BONE);
        }
    }

}
