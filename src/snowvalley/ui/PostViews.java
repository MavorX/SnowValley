package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostWeather.*;
import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;
import static snowvalley.ui.PostGame.View.*;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.geom.AffineTransform;

import snowvalley.core.DeadLetter.Item;
import snowvalley.core.DeadLetter.Place;

/** 题页、折叠地图和笔记只负责导航，不在这里推进故事。 */
final class PostViews {
    String[] entries(PostGame a) {
        String extra=a.letterOnly?"notes":"legacy";
        return a.story==null?new String[]{"begin",extra}:new String[]{"begin","fresh",extra};
    }

    void draw(PostInk k,PostGame a) {
        switch(a.view) {
            case COVER:cover(k,a);break;
            case RESET:case MENU:menu(k,a);break;
            case CHART:chart(k,a);break;
            case NOTES:notes(k,a);break;
            case END:ending(k,a);break;
            default:break;
        }
    }
    private void cover(PostInk k,PostGame a) {
        k.base("cover");
        snow(k,0,0,W,H,74,3);
        birds(k,630,152,372,4,.024);
        water(k,260,502,1160,399,70);
        rings(k,1097,818,143,((k.t+310)%4930)/4100.,BONE);
        blink(k,1496,263,7,true);
        int cx=391;
        k.title("雪  谷  寻  星",cx,172,26,INK);
        k.line(cx-206,162,cx-112,162,1.8,INK);k.line(cx+112,162,cx+206,162,1.8,INK);
        k.disk(cx-210,162,3,RED);k.disk(cx+210,162,3,RED);
        k.image(k.art.title(),cx,298,537);
        k.latin("D E A D     L E T T E R     O F F I C E",cx,424,21,INK);
        k.dateMark(654,366,119,1999,-.24,true);
        String[] options=entries(a);
        int focus=a.focus<0?0:a.focus;
        int first=563;
        for (int i=0;i<options.length;i++) {
            if (k.hit(options[i],cx-146,first+i*69-37,292,64)&&a.focus<0) focus=i;
        }
        for (int i=0;i<options.length;i++) {
            String s="legacy".equals(options[i])?"旧日故事":"notes".equals(options[i])?"操作说明":i==1?"从头开始":
                a.story==null?"开始调查":a.story.posted()?"重温结局":"继续调查";
            choice(k,s,cx,first+i*69,i==focus,false);
        }
        if (a.ended(1979)||a.ended(1999)||a.ended(0)) {
            int x=163;
            k.hand("已收录",76,873,22,INK);
            for (int year:new int[]{1979,1999}) if (a.ended(year)) {
                boolean hot=k.hit("read"+year%100,x-3,821,98,84);
                k.dateMark(x+41,864,hot?99:83,year,.11,false);
                x+=108;
            }
            if (a.ended(0)) {
                boolean hot=k.hit("readHome",x,807,86,106);
                k.prop(6,x+38,857,hot?90:77);
                if (hot) k.describe("再添一碗");
            }
        } else {
            k.line(77,857,126,857,1.6,INK);
            k.hand("湖岸邮路   ·   冬",144,865,22,INK);
        }
        if (!a.warning().isEmpty()) k.tag(a.warning(),W/2,806,PaintKit.handwriting(23));
        utility(k,a,true);
    }

    private void choice(PostInk k,String text,int cx,int y,boolean active,boolean light) {
        Color on=light?BRASS:RED,off=light?BONE:INK;
        Font font=PaintKit.display(active?36:31);
        int width=k.g.getFontMetrics(font).stringWidth(text);
        if (active) {
            int x=cx-width/2-43;
            k.poly(on,x-5,y-1,x+9,y-10,x+23,y-1,x+9,y+8);
            k.line(x+2,y+1,x+9,y+4,1.7,light?INK:PAPER);
            k.line(x+9,y+4,x+18,y-2,1.7,light?INK:PAPER);
            k.line(cx+width/2+16,y-1,cx+width/2+50,y-1,1.7,on);
        }
        k.center(text,cx,y+11,font,active?on:off);
    }

    private void utility(PostInk k,PostGame a,boolean title) {
        int x=1608,y=title?870:58;
        if (title) {
            disc(k,x-75,y,"audio",a.audio.enabled()?"关闭声音":"开启声音",a.audio.enabled()?3:4);
            disc(k,x,y,"fullscreen",a.full?"退出全屏  F11":"全屏  F11",a.full?6:5);
        } else {
            disc(k,x-73,y,"notes","随身笔记  H",1);
            disc(k,x,y,"pause","停一停  Esc",2);
        }
    }
    private void disc(PostInk k,int x,int y,String id,String label,int kind) {
        boolean hot=k.hit(id,x-31,y-31,62,62);
        if (hot) k.describe(label);
        Color ink=hot?BONE:PAPER;
        k.disk(x+1,y+2,26,rgba(BLACK,93));
        k.disk(x,y,26,hot?RED:rgba(DARK,221));
        k.ring(x,y,24,1.25,rgba(PAPER,183));
        switch(kind) {
            case 1:
                k.outline(ink,2,x-11,y-10,x+4,y-12,x+11,y-7,x+11,y+11,x-11,y+12);
                k.line(x-6,y-10,x-6,y+10,1.7,ink);
                for (int i=0;i<3;i++) k.line(x-2,y-5+i*5,x+6,y-5+i*5,1.4,ink);
                break;
            case 2:
                for (int j=-1;j<2;j++) k.line(x-10,y+j*7,x+10,y+j*7,2.5,ink);
                break;
            case 3:case 4:
                k.poly(ink,x-14,y-5,x-8,y-5,x,y-12,x,y+12,x-8,y+5,x-14,y+5);
                if (kind==4) {
                    k.line(x+5,y-5,x+14,y+5,2.3,ink);k.line(x+5,y+5,x+14,y-5,2.3,ink);
                } else {
                    k.g.setColor(ink);k.stroke(2.2);
                    k.g.drawArc(x-7,y-10,20,20,-57,114);k.g.drawArc(x-4,y-6,12,12,-57,114);
                }
                break;
            case 5:case 6:
                for (int sx:new int[]{-1,1}) for (int sy:new int[]{-1,1}) {
                    int l=kind==5?10:4,r=kind==5?4:12;
                    k.line(x+sx*l,y+sy*l,x+sx*r,y+sy*l,2.4,ink);
                    k.line(x+sx*l,y+sy*l,x+sx*l,y+sy*r,2.4,ink);
                }
                break;
            case 7:
                k.line(x-10,y+2,x,y-8,2.6,ink);k.line(x+10,y+2,x,y-8,2.6,ink);
                k.line(x,y-8,x,y+11,2.6,ink);break;
            default:
                k.line(x-11,y-5,x,y+7,3,ink);k.line(x+11,y-5,x,y+7,3,ink);
        }
    }
    private void chart(PostInk k,PostGame a) {
        k.base("chart");
        Place[] places={OFFICE,PIER,TOWER,HOUSE,WOODS,BELOW};
        int[][] spots={{819,632,286,263,873},{1353,478,360,288,749},{1322,101,375,279,357},
                {333,130,363,253,358},{260,423,289,381,777},{841,353,400,215,548}};
        for (int i=0;i<places.length;i++) {
            Place p=places[i];
            int[] r=spots[i];
            boolean open=p!=BELOW||a.is(BOAT);
            boolean hot=k.hit("visit"+p.name(),r[0]-r[2]/2,r[1],r[2],r[3]);
            boolean here=p==a.story.here();
            if (hot) k.describe(here?"回到现场":open?"前往"+p.title:"湖面下的建筑");
            String label=!open?"湖心":p==BELOW&&a.is(WARM)?"候船厅":p.title;
            int cx=r[0],cy=r[4]-9;
            int w=label.length()*28+39;
            k.poly(hot?RED:here?INK:rgba(PAPER,242),cx-w/2-2,cy-21,cx+w/2,cy-22,
                cx+w/2+2,cy+21,cx-w/2,cy+20);
            k.outline(INK,1.6,cx-w/2-2,cy-21,cx+w/2,cy-22,cx+w/2+2,cy+21,cx-w/2,cy+20);
            k.title(label,cx,cy+9,26,hot||here?BONE:INK);
            if (here) {
                int y=r[1]-10+(int)(4*Math.sin(k.t*.004));
                k.line(cx-10,y-5,cx,y+7,4.8,RED);k.line(cx+10,y-5,cx,y+7,4.8,RED);
            }
        }
        if (a.is(BEAM)) { k.disk(1299,150,6,VERMILION);blink(k,1299,150,8,true); }
        if (a.is(BOAT)) k.image(k.art.skiff(),1015,415+(int)(2*Math.sin(k.t*.003)),105);
        k.middle("湖 岸 邮 路",837,242,34,INK);
        k.line(740,260,930,260,1.65,INK);
        k.latin(a.is(WARM)?"1 9 7 9":"1 9 9 9",836,294,21,INK);
        disc(k,1583,846,"back","收起湖岸图  M",0);
    }

    private void notes(PostInk k,PostGame a) {
        k.base("book");
        k.title("值班手记",518,201,44,INK);
        k.latin("24   -   XII   -   1999",518,250,23,SEPIA);
        k.line(309,279,732,279,1.5,SEPIA);
        String[] text=a.clue();
        k.hand(text[0],309,362,31,INK);
        k.hand(text[1],309,432,31,INK);
        if (a.direct) {
            String s=text[2];
            int limit=15;
            if (s.length()>limit) {
                int b=s.indexOf('，');
                limit=b>=7&&b<=limit?b+1:limit;
            }
            k.hand(s.substring(0,Math.min(limit,s.length())),309,530,28,RED);
            if (s.length()>limit) k.hand(s.substring(limit),309,574,28,RED);
        }
        boolean hot=k.hit("help",325,625,385,78);
        k.title(a.direct?"收起提示":"我接下来能做什么？",518,677,28,hot?VERMILION:RED);
        k.title("湖边的规矩",1130,200,39,INK);
        String[] rows={"点东西，凑近看。","物件可以直接拖过去用。","点两侧箭头换地方。","点地名，展开湖岸图。",a.is(WOUND)?"拖动年份，或按 T 换时间。":"按住空格，看看哪里能动。","右键或 Esc，退后一步。"};
        for (int i=0;i<rows.length;i++) {
            int y=293+i*69;
            k.disk(939,y-11,3,RED);k.hand(rows[i],957,y,28,INK);
        }
        k.hand("梁禾",1232,717,36,SEPIA);
        back(k,a);
    }

    private void menu(PostInk k,PostGame a) {
        k.base("desk");
        k.paper(449,130,774,661);
        k.title(a.view==RESET?"从头开始？":"退  信  所",836,250,55,INK);
        k.line(570,293,1102,293,1.6,INK);
        if (a.view==RESET) {
            k.middle("会换掉当前的调查进度。",836,389,31,INK);
            k.middle("已读过的结局仍会留在封面。",836,439,31,INK);
            button(k,"back","继续原来的调查",836,565,35,false);
            button(k,"resetNow","从头开始",836,657,30,false);
        } else {
            String trailer=a.warning().isEmpty()?"已记下进度    ·    "+a.story.here().title:a.warning();
            k.middle(trailer,836,344,25,SEPIA);
            button(k,"back","继续调查",836,417,36,false);
            button(k,"audio",a.audio.label(),836,492,29,false);
            button(k,"fullscreen",a.full?"退出全屏":"全屏显示",836,561,29,false);
            button(k,"notes","随身笔记",836,630,29,false);
            button(k,"cover","回到封面",836,699,29,false);
        }
    }
    static void button(PostInk k,String id,String label,int cx,int cy,int size,boolean light) {
        int w=Math.max(186,label.length()*(size+2)+52);
        boolean hot=k.hit(id,cx-w/2,cy-30,w,60);
        Color color=light?(hot?BRASS:BONE):(hot?RED:INK);
        k.title(label,cx,cy+size/3,size,color);
        if (hot) k.line(cx-w/2+21,cy+size/2+11,cx+w/2-21,cy+size/2+10,1.8,color);
    }

    private void ending(PostInk k,PostGame a) {
        boolean home=a.year==0,past=a.year!=1999;
        k.base(home?"home":past?"past":"today");
        if (home) {
            snow(k,923,64,363,281,31,2);
            steam(k,1024,555,30);steam(k,1224,635,16);
        } else if (past) {
            snow(k,700,100,260,282,42,3);
            steam(k,880,585,30);
        } else {
            rings(k,815,620,181,(k.t%4600)/4100.,BONE);
            water(k,195,515,1102,394,67);birds(k,670,147,331,4,.027);
        }
        Color ink=past?BONE:INK, sub=past?BRASS:RED;
        int x=108;
        double time=(k.t-a.mailed)/1000.;
        Composite old=k.tint(ease((time-.2)*1.3));
        k.print(home?"1999  /  12  /  24":past?"1979  /  12  /  24":"1999  /  12  /  24",x,180,roman(25),sub);
        k.print(home?"再添一碗":past?"等汤凉了":"到家就好",x-3,281,PaintKit.display(64),ink);
        k.line(x,322,x+147,322,2,sub);
        k.g.setComposite(old);
        String[] lines=home?new String[]{"那晚，她没去冰上找手套。","停航单在我口袋里，","一放就是二十年。","","「小禾，还喝汤吗？」"}:past?
            new String[]{"父亲收到了停航单。","那一晚，他没有出船。","","第二天的寻人启事上，","换成了我的名字。"}:
            new String[]{"退回的信，终于送到我手上。","那年冬天，父亲还是出了船。","","我终于想起，他把我推上岸时，","说的那句「到家就好」。"};
        for (int i=0;i<lines.length;i++) {
            old=k.tint(ease((time-1-i*.55)/.72));
            k.hand(lines[i],x,403+i*56,31,ink);
            k.g.setComposite(old);
        }
        if (time>3.9) {
            old=k.tint(ease(time-3.9));
            if (a.story!=null&&a.story.posted()) button(k,"again","重选邮戳",x+81,792,30,past);
            button(k,"cover","回到封面",x+309,792,27,past);
            k.g.setComposite(old);
        }
    }

    void hud(PostInk k,PostGame a) {
        boolean hot=k.hit("chart",24,24,a.story.here()==BELOW?232:194,66);
        if (hot) k.describe("展开湖岸图  M");
        int wide=a.story.here()==BELOW?236:196;
        k.poly(hot?rgba(RED,248):rgba(DARK,225),25,26,wide+24,24,wide+23,83,27,85);
        k.outline(rgba(PAPER,179),1.35,31,31,wide+18,30,wide+17,77,32,79);
        k.outline(BONE,2.1,46,43,56,39,68,44,78,40,78,65,68,69,56,64,46,68);
        k.line(56,39,56,64,1.65,BONE);k.line(68,44,68,69,1.65,BONE);
        k.title(a.story.here()==BELOW&&a.is(WARM)?"候船厅":a.story.here().title,(90+wide+14)/2,64,26,BONE);
        if (a.is(WOUND)) {
            int x=wide+34;
            boolean active=k.hit("year",x,22,139,66);
            Color ink=active?RED:INK;
            k.poly(active?BONE:PAPER,x,26,x+113,25,x+134,54,x+113,82,x,83);
            k.outline(ink,2,x,26,x+113,25,x+134,54,x+113,82,x,83);
            k.ring(x+26,54,13,1.6,ink);
            k.line(x+26,54,x+26,44,1.7,ink);k.line(x+26,54,x+33,58,1.7,ink);
            k.latin(a.is(WARM)?"1979":"1999",x+76,63,26,ink);
            k.chevron(x+115,54,1,8,ink);
            if (active&&!a.drag) k.describe("向右拖动或点击，回到 "+(a.is(WARM)?"1999":"1979")+" 年");
        }
        utility(k,a,false);
        if (a.story.here()!=BELOW) {
            edge(k,a,-1);edge(k,a,1);
        } else {
            disc(k,1598,864,"visitPIER","回到旧渡口",7);
            k.tag("上岸",1502,864,PaintKit.handwriting(24));
            k.hit("visitPIER",1450,837,118,58);
        }
        int slot=0;
        for (Item item:Item.values()) {
            if (!a.has(item)) continue;
            int x=80+slot++*98,y=873;
            boolean selected=a.selected==item;
            boolean hover=k.hit("carry"+item.name(),x-44,y-47,89,94);
            if (hover) k.describe(item==Item.ORDER&&a.story.date()!=0?item.caption+"  ·  "+a.story.date():item.caption);
            if (selected||hover) y-=9;
            AffineTransform save=k.g.getTransform();
            k.g.rotate((slot%2==1?-.025:.035),x,y);
            k.poly(rgba(BLACK,144),x-40,y-39,x+45,y-41,x+47,y+46,x-39,y+45);
            k.poly(PAPER,x-43,y-42,x+42,y-43,x+43,y+41,x-43,y+42);
            k.outline(INK,2.3,x-43,y-42,x+42,y-43,x+43,y+41,x-43,y+42);
            k.outline((selected||hover)?RED:SEPIA,selected?3.2:1.2,x-37,y-36,x+36,y-37,x+37,y+35,x-37,y+36);
            if (!a.drag||!a.down("carry"+item.name())) {
                long age=a.now-a.pickupAt;
                if (item!=a.picked||age>=680) k.prop(item.picture,x,y,64);
            }
            k.g.setTransform(save);
        }
        if (a.changing()) k.hover="";
        if (a.highlight) k.tag("白点标出能碰的东西",836,66,PaintKit.handwriting(25));
        if (a.story.here()==OFFICE&&!a.is(OPEN)&&!a.is(CALL)&&a.now-a.arrived>5600&&a.speech().isEmpty()
                &&!a.highlight) k.tag("点击物件调查   ·   按住空格查看线索",W/2,873,PaintKit.handwriting(23));
    }

    private void edge(PostInk k,PostGame a,int d) {
        int x=d<0?41:W-41;
        boolean hot=k.hit(d<0?"left":"right",x-41,369,82,208);
        Color c=hot?RED:rgba(DARK,176);
        k.poly(c,x-d*18,429,x+d*20,429,x+d*21,513,x-d*17,513);
        k.chevron(x,471,d,19,BONE);
        if (hot) {
            String dest=a.story.here().next(d).title;
            k.tag(dest,x-d*54,558,PaintKit.handwriting(25));
        }
    }

    void back(PostInk k,PostGame a) {
        disc(k,1604,875,"back","退后  ·  右键",0);
    }

    void foreground(PostInk k,PostGame a) {
        if (a.view==ROOM) {
            int slot=0;
            for (Item i:Item.values()) {
                if (!a.has(i)) continue;
                if (a.down("carry"+i.name())&&a.drag) {
                    k.prop(i.picture,(int)a.mx,(int)a.my,106);
                } else if (a.picked==i&&a.now-a.pickupAt<680) {
                    double t=(a.now-a.pickupAt)/680.,f=ease(t);
                    int x=lerp(a.pickupX,80+slot*98,f);
                    int y=lerp(a.pickupY,873,f)-(int)(Math.sin(Math.PI*t)*153);
                    k.prop(i.picture,x,y,lerp(139,64,f));
                }
                slot++;
            }
        }
        if (!a.speech().isEmpty()&&!a.drag) {
            int y=(a.view==ROOM&&k.my>685&&k.mx>327&&k.mx<1350)?140:853;
            if (a.view==DESK) y=91;
            String s=a.speech();
            int size=Math.min(30,Math.max(23,1060/s.length()));
            Font font=PaintKit.handwriting(size);
            int w=k.g.getFontMetrics(font).stringWidth(s);
            if (y>500&&a.view==ROOM&&w>865) y=752;
            Composite old=k.tint(Math.min(1,a.speechLeft()/380.));
            k.tag(s,836,y,font);
            k.g.setComposite(old);
        }
        if (a.view==ROOM) dive(k,a);
        if (a.motion==PostGame.Motion.GIVE) {
            k.g.setColor(rgba(INK,(int)(ease(a.progress)*251)));k.g.fillRect(0,0,W,H);
        }
    }
}
