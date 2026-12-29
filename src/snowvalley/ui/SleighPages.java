package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.util.Locale;
import snowvalley.core.SleighRun;
import snowvalley.core.SleighRecord;
import static snowvalley.core.SleighTrack.*;
import static snowvalley.ui.PaintKit.*;

/** 让视线能沿路面移动。速度、蓄能和剩余路程只占画幅四周。 */
final class SleighPages {
    private static final Color AMBER=new Color(0xffda86);
    private static final Color FOAM=new Color(0xb0fff3);
    private SleighPages() {}

    private static void controls(PaintKit p,int x,boolean sound) {
        boolean hot=p.hit("sound",x-20,23,49,46);
        p.glyph(sound?Glyph.SOUND:Glyph.SILENT,x+4,46,23,hot?GOLD:WHITE);
    }

    static void ready(PaintKit p,SleighRun game,boolean resume,double best,boolean sound,boolean record,boolean crane) {
        int l=p.left+49;
        p.exit("rideHome","回主菜单","Esc");
        controls(p,l, sound);
        p.spaced("THE   WINTER   POST",600,55,15,GOLD);
        p.brush(resume?"继续送信":"乘雪橇去灯塔",600,112,39,WHITE);
        p.center(resume?REGIONS[region(game.distance())]+"   ·   还有 "+(int)Math.ceil(END-game.distance())+" 米就到灯塔":
                "小禾的爸爸在山那头守灯。去给他送信吧，沿途还可以捎上三封家书。",600,173,19,WHITE,false);
        int x=p.left+58;
        p.text("转向",x,696,20,GOLD,true);
        p.text("左右移动鼠标   /   A   D",x,734,17,WHITE,false);
        x+=255;
        p.text("起跳",x,696,20,GOLD,true);
        p.text("左键   /   空格",x,734,17,WHITE,false);
        x+=173;
        p.text("冲刺",x,696,20,GOLD,true);
        p.text("右键   /   Shift",x,734,17,WHITE,false);
        p.button("rideStart",resume?"继续滑行":"出发","",p.right-196,708,252);
        p.center("按 Enter 或空格出发",p.right-196,766,15,MUTED,false);
        p.action("rideGuide","滑行指南",p.right-449,709,142,false);
        if(resume) {
            p.action("rideAgain","重新出发",p.right-450,760,154,false);
        }
        if(record) {
            boolean hot=p.hit("ridePace",l-14,72,294,51);
            p.text("最快   "+SleighRun.time(best),l+45,53,17,WHITE,false);
            p.g.drawImage(p.art.sled.icons[RideArt.CRANE],l-10,79,34,29,null);
            p.text(crane?"纸鹤跟随最快路线":"已隐藏纪录纸鹤",l+39,101,16,hot?GOLD:WHITE,false);
            p.keycap("Tab",l+204,95,hot?GOLD:WHITE);
        }
    }

    static void hud(PaintKit p,SleighRun game,SleighRecord best,boolean sound,int jumps) {
        int l=p.left+42,r=p.right-42;
        double s=game.distance();
        int part=region(s);
        p.g.drawImage(p.art.sled.icons[RideArt.STAR],l,29,29,37,null);
        p.number(String.valueOf(game.points()),l+41,62,32,WHITE);
        for(int i=0;i<3;i++) {
            int x=l+12+38*i;
            if(!game.letter(i))p.glyph(Glyph.LETTER,x,91,22,alpha(WHITE,170));
            if(game.letter(i))p.g.drawImage(p.art.sled.icons[RideArt.LETTER],x-14,79,30,24,null);
        }
        p.brush(REGIONS[part],600,39,24,WHITE);
        int bar=322;
        p.rect(600-bar/2,72,bar,2,alpha(WHITE,101));
        int pos=(int)Math.round(s/END*bar);
        p.rect(600-bar/2,72,pos,2,AMBER);
        for(int stop:new int[]{0,WOODS,LAKE,END}) {
            int x=600-bar/2+(int)Math.round((double)stop/END*bar);
            p.gem(x,73,5,stop<=s?AMBER:WHITE,stop<=s);
        }
        p.spark(600-bar/2+pos,73,8,WHITE);
        p.center("距灯塔  "+(int)Math.ceil(END-s)+" 米",600,99,15,WHITE,false);
        boolean hover=p.hit("ridePause",r-43,19,57,52);
        Color tint=hover?GOLD:WHITE;
        p.rect(r-20,35,4,22,tint);p.rect(r-9,35,4,22,tint);
        controls(p,r-82,sound);
        p.line(r-48,34,r-48,58,LINE);
        p.right(SleighRun.time(game.clock()),r-116,55,20,WHITE,true);
        double gap=best==null?Double.NaN:best.gap(game);
        if(!Double.isNaN(gap)&&s>36) {
            p.right((gap<=0?"快于纪录  ":"落后纪录  ")+String.format(Locale.ROOT,"%.1f 秒",Math.abs(gap)),
                    r-114,87,16,gap<=0?GREEN:GOLD,false);
        }
        int speed=(int)Math.round(game.speed()*3.6);
        p.number(""+speed,r-138,746,50,WHITE);
        p.caps("KM/H",r-49,744,12,WHITE);
        p.line(r-141,764,r,764,alpha(WHITE,117));
        p.rect(r-141,763,Math.min(141,speed*141/112),3,game.boost()>0?AMBER:FOAM);
        if(game.combo()>=3) {
            int px=r-9;
            p.right(game.combo()+" 连击    ×"+game.multiplier(),px,689,18,GOLD,true);
            p.rect(px-137,701,(int)(137*game.comboLife()/3.4),2,alpha(AMBER,182));
        }
        boolean available=game.energy()>=SleighRun.CHARGE;
        Color energy=game.boost()>0?FOAM:available?GOLD:WHITE;
        boolean activate=p.hit("rideDash",l-9,684,301,97);
        p.glyph(Glyph.DIAMOND,l+17,730,35,energy);
        p.text(game.boost()>0?"冲刺中":available?"星光冲刺":"拾星蓄能",l+49,726,18,energy,true);
        p.keycap("Shift",l+175,720,activate?GOLD:WHITE);
        p.text("右键",l+211,726,15,MUTED,false);
        for(int i=0;i<2;i++) {
            int x=l+51+107*i;
            p.rect(x,746,101,6,alpha(WHITE,60));
            p.rect(x,746,(int)clamp((game.energy()-i*50)*2.02,0,101),6,energy);
        }
        int fork=forkAhead(s);
        if(game.waiting()) {
            banner(p,"左右转向，继续滑行",WHITE);
        } else if(fork>0 && fork-s<=90) {
            p.stroke(600,167,424,49,alpha(NIGHT,202),alpha(GOLD,152));
            p.glyph(Glyph.BACK,425,167,20,WHITE);
            p.center("灯道",494,166,19,WHITE,false);
            p.center((int)Math.ceil(fork-s)+" 米",600,166,17,MUTED,false);
            p.center("跳台近道",697,166,19,GOLD,false);
            p.glyph(Glyph.ARROW,777,167,20,GOLD);
        } else if(game.banked()) {
            banner(p,game.x()>0?"向左转，离开深雪":"向右转，离开深雪",WHITE);
        } else if(game.popupAge()<1.12) {
            int age=(int)clamp(game.popupAge()*19,0,16);
            String value=game.popup()+(game.bonus()>0?"    +"+game.bonus():"");
            p.stroke(600,171-age,Math.max(165,p.measure(value,17,false)+53),38,alpha(NIGHT,192),alpha(GOLD,90));
            p.center(value,600,170-age,17,game.impact()>0?RED:GOLD,false);
        }
        if(game.waiting())return;
        if(s<66) {
            prompt(p,"跟着星光转向    鼠标左右移动  /  A、D");
        } else if(s>72&&s<112&&available&&game.boost()<=0) {
            prompt(p,"能量已满一格    右键或 Shift 冲刺");
        } else if(s>156&&s<212&&jumps==0) {
            prompt(p,213-s<game.speed()*.77?"现在跳！    左键或空格":"前方倒木    靠近后起跳");
        } else if(s>221&&s<262&&!game.letter(0)) {
            prompt(p,"贴近发光的信封，顺路捎上家书");
        } else if(s>296&&s<338) {
            prompt(p,"对准箭头，借跳台自动飞跃");
        } else if(s>LAKE-27&&s<LAKE+34) {
            prompt(p,"冰面更滑，入弯后提前松开方向键");
        } else if(s>END-90) {
            prompt(p,"灯塔到了，最后一段冲刺！");
        }
    }

    private static void banner(PaintKit p,String s,Color color) {
        p.stroke(600,163,Math.max(244,p.measure(s,17,false)+50),42,alpha(NIGHT,221),alpha(GOLD,146));
        p.center(s,600,162,17,color,false);
    }

    private static void prompt(PaintKit p,String s) {
        p.stroke(600,738,p.measure(s,17,false)+58,42,alpha(NIGHT,181),alpha(WHITE,83));
        p.center(s,600,737,17,INK,false);
    }

    static void paused(PaintKit p,SleighRun run,String sound,boolean fullscreen) {
        p.plain(p.art.refuge.get());
        p.fade(p.left,0,712,800,alpha(NIGHT,172),alpha(NIGHT,0),true);
        int x=262-p.wing/3;
        p.spaced("SNOW  VALLEY",x,101,15,GOLD);
        p.brush("途中小憩",x,163,43,WHITE);
        p.center(REGIONS[region(run.distance())]+"    /    "+(int)run.distance()+" 米    /    "+run.points()+" 分",x,220,17,MUTED,false);
        p.button("rideResume","继续滑行","",x,310,280);
        p.action("rideAgain","重新出发",x,395,255,false);
        p.action("rideGuide","滑行指南",x,462,255,false);
        p.action("sound",sound,x,529,255,false);
        p.action("rideHome","保存并返回主菜单",x,596,280,false);
        p.center("按 Esc 继续。暂停时计时也会停止。",x,694,16,MUTED,false);
        p.displaySwitch(fullscreen);
    }

    static void manual(PaintKit p,boolean fromMenu) {
        p.page(2,"SLEIGH   GUIDE","滑行指南");
        if(fromMenu)TravelGuide.tabs(p,3);
        p.exit(fromMenu?"back":"rideBack","返回","Esc");
        p.plate(p.art.panel(1),72,207,389,390,false);
        String[] names={"沿着星光转弯","飞跃、压弯与冲刺","把家书送到灯塔"};
        String[] tips={
            "左右移动鼠标，或按 A、D 和左右方向键。雪橇自动前进。贴路边会减速，在冰上记得提前回正。",
            "左键或空格跳过障碍。捡星、贴近障碍掠过或顺着弯道转向都能蓄能。攒满一格后按右键或 Shift，冲刺会吸星并穿过障碍。",
            "每段路有一封发光的家书。分岔靠左走灯道，靠右走跳台近道。送达、集齐三封家书、两分钟内到达，各得一颗星。"
        };
        for(int i=0;i<3;i++) {
            int y=213+154*i;
            p.number("0"+(i+1),510,y,18,GOLD);p.title(names[i],553,y,24,WHITE);
            p.paragraph(tips[i],554,y+39,578,18,29,INK,false);
        }
        p.rule(71,658,1070);
        p.text("Esc  暂停或继续        M  声音        F11  全屏        F1  指南        Tab  显示或隐藏最快纪录纸鹤",74,721,17,GOLD,false);
    }

    static void confirm(PaintKit p) {
        p.background(p.art.refuge.get());
        p.glyph(Glyph.COMPASS,600,205,61,GOLD);
        p.brush("从钟楼重新出发？",600,321,45,INK);
        p.center("本次滑行会从头开始，最快纪录和经典冒险的进度都会保留。",600,404,20,MUTED,false);
        p.action("rideBack","取消",422,544,218,false);
        p.button("rideRestart","重新出发","",763,544,237);
    }

    static void arrival(PaintKit p,SleighRun run,double elapsed) {
        p.plain(p.art.beacon.get());
        float light=(float)(ease(elapsed/.64)-ease((elapsed-1.20)/.54)+ease((elapsed-2.2)/.58));
        Composite old=p.g.getComposite();
        p.g.setComposite(AlphaComposite.SrcOver.derive(light));
        p.art.illuminated.draw(p,p.art.lit,0,b->b.cover(p.art.lit.get(),b.left,0,b.width,800,.5,.5));
        p.g.setComposite(old);
        p.snow(46);
        p.fade(p.left,334,p.width,466,alpha(DEEP,0),alpha(DEEP,219),false);
        int x=p.left+85;
        if(elapsed>1.25) {
            p.g.setComposite(AlphaComposite.SrcOver.derive((float)ease((elapsed-1.25)/.55)));
            p.title("信，送到了。",x,515,40,GOLD);
            p.script("「小禾，留一颗栗子给我吧。我这就回家。」",x-8,576,24,WHITE);
            p.text(run.letters()==3?"还有三封家书，也赶上了回家的雪橇。":"灯塔闪了两下。等信的人知道，爸爸平安。",x,637,18,INK,false);
            p.g.setComposite(old);
        }
        if(elapsed>2.5) {p.button("rideResult","查看旅程","",x+117,714,225);}
        else {p.hit("rideResult",p.left,0,p.width,800);}
    }

    static void results(PaintKit p,SleighRun game,double time,int score) {
        p.plain(p.art.lit.get());
        p.fade(p.left,0,1100,800,alpha(DEEP,255),alpha(DEEP,14),true);
        p.fade(p.left,0,890,800,alpha(NIGHT,218),alpha(NIGHT,0),true);
        p.fade(p.left,562,p.width,238,alpha(DEEP,0),alpha(DEEP,181),false);
        int x=62;
        p.caps("DELIVERED  ·  2.46 KM",x,84,14,GOLD);
        p.title(game.rating()==3?"星夜信使":"雪谷来信已送达",x,154,42,WHITE);
        if(game.rating()==3)p.g.drawImage(p.art.sled.icons[RideArt.MEDAL],x+210,94,61,80,null);
        for(int i=0;i<3;i++) {
            boolean lit=i==0||i==1&&game.letters()==3||i==2&&game.clock()<=120;
            int u=x+i*203;
            if(lit) {WinterLight.glow(p.g,u+17,232,70,70,true);}
            p.glyph(lit?Glyph.STAR:Glyph.DIAMOND,u+17,232,33,lit?GOLD:MUTED);
            p.text(new String[]{"完成投递","捎齐三封信","两分钟内"}[i],u+43,238,18,lit?WHITE:MUTED,false);
        }
        p.rule(x,294,590);
        p.text("旅程用时",x,340,18,MUTED,false);
        p.text("本次得分",x+315,340,18,MUTED,false);
        p.number(SleighRun.time(game.clock()),x,404,45,GOLD);
        p.number(""+game.total(),x+315,404,45,WHITE);
        p.text(time==0?"首次送达":game.clock()<time?"刷新最快纪录":"最快  "+SleighRun.time(time),x,451,17,GREEN,false);
        p.text(game.total()>score&&score>0?"刷新最高得分":"最高  "+Math.max(score,game.total()),x+315,451,17,GREEN,false);
        p.text("收集星光  "+game.stars()+"      最长连击  "+game.peak()+"      家书  "+game.letters()+" / 3",x,526,19,INK,false);
        p.text("穿过灯门  "+game.passes()+"      近道  "+game.shortcuts()+" / 2      用时奖励  +"+game.timeBonus(),x,573,18,MUTED,false);
        p.text("再滑一次，可以和沿最快路线飞行的纸鹤比赛。",x,620,16,GOLD,false);
        p.button("rideRetry","再滑一次","",x+111,694,218);
        p.action("rideCards","查看回信",x+343,694,184,false);
        p.action("rideHome","回主菜单",x+550,694,184,false);
    }
}
