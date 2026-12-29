package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGrip.*;
import static snowvalley.ui.PostGame.Motion.GIVE;
import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** 手套先由大人的拇指压住，落到掌心后改由孩子的指尖托住，两只手分别运动。 */
final class PostExchange {
    private static final Color SKIN=new Color(0xffdfaf),HALF=new Color(0xe7b985);
    private static final Color MITTEN=new Color(0xce3515),SLEEVE=new Color(0xce3215);
    private static final Color WOOL=new Color(0xa22814), ICE=new Color(0xffdfab);
    private PostExchange() {}

    static double reach(PostGame a) {
        if (a.motion==GIVE) return mix(a.pull,1,part(a.progress,0,.45));
        return a.down("offer")?a.pull:a.grip.pull*a.grip.decay(a,"offer");
    }

    private static Path2D pen(double x,double y) {
        Path2D p=new Path2D.Double();p.moveTo(x,y);return p;
    }

    private static void field(PostInk k) {
        // 伸手时逐渐显露出衣襟、远处的雪和脚印。所有坐标相对原画下半部。
        Shape mask=k.g.getClip();
        k.g.clip(path(598,439,620,316,634,186,679,161,710,164,734,126,798,92,878,111,
                906,160,904,240,973,277,1035,373,1099,382,1143,415,1143,554,695,554,705,475));
        k.g.setColor(new Color(0x397d80));k.g.fillRect(577,76,578,482);
        k.poly(new Color(0x8cb9b0),747,475,930,441,1145,455,1144,487,861,500,761,528);
        k.oval(883,164,6,3,BLACK);k.oval(899,178,7,3,BLACK);
        Path2D coat=pen(586,133);
        coat.curveTo(713,155,718,366,770,559);
        coat.lineTo(570,559);coat.closePath();
        k.paint(coat,new Color(0x011e2d),null,0);
        k.poly(INK,637,240,681,299,723,538,700,491);
        k.g.setClip(mask);
    }

    private static void sleeve(PostInk k) {
        Path2D hand=pen(830,246);
        hand.curveTo(854,231,935,270,953,287);
        hand.curveTo(972,302,1000,370,1032,416);
        hand.lineTo(896,544);
        hand.curveTo(854,522,836,498,819,464);
        hand.curveTo(785,444,730,428,732,399);
        hand.quadTo(731,386,746,381);
        hand.curveTo(718,358,736,338,750,337);
        hand.curveTo(719,317,740,290,766,296);
        hand.lineTo(838,315);hand.lineTo(861,300);
        hand.curveTo(830,286,801,264,830,246);hand.closePath();
        k.paint(hand,SKIN,BLACK,5);
        k.poly(HALF,830,281,866,295,900,319,871,329,861,308,839,319,804,309);
        k.line(750,338,805,357,3.6,BLACK);
        k.line(746,381,795,404,3.5,BLACK);
        k.line(874,329,901,300,3.2,BLACK);
        Path2D cloth=pen(864,560);
        cloth.curveTo(884,502,964,388,1040,394);
        cloth.curveTo(1127,403,1467,531,1787,659);
        cloth.lineTo(1540,1080);cloth.lineTo(819,1030);cloth.closePath();
        k.paint(cloth,SLEEVE,null,0);
        Path2D shadow=pen(888,514);
        shadow.curveTo(928,448,969,405,1037,400);
        shadow.curveTo(975,424,934,480,914,538);shadow.closePath();
        k.paint(shadow,WOOL,null,0);
    }

    private static void thumb(PostInk k,double lift) {
        AffineTransform tr=k.g.getTransform();
        k.g.rotate(lift*.24,920,387);
        Path2D thumb=pen(919,354);
        thumb.curveTo(875,351,827,323,778,295);
        thumb.curveTo(731,269,711,317,758,345);
        thumb.curveTo(785,364,807,371,820,394);
        thumb.curveTo(846,435,855,463,892,484);
        thumb.lineTo(931,409);
        k.paint(thumb,SKIN,null,0);
        Path2D edge=pen(919,354);
        edge.curveTo(875,351,827,323,778,295);
        edge.curveTo(731,269,711,317,758,345);
        edge.curveTo(785,364,807,371,820,394);
        edge.curveTo(846,435,855,463,892,484);
        k.paint(edge,null,BLACK,4);
        Path2D nail=pen(737,303);
        nail.quadTo(753,293,773,308);nail.lineTo(758,326);
        nail.quadTo(742,323,737,303);
        k.paint(nail,null,INK,2.4);
        k.g.setTransform(tr);
    }

    private static void yarn(PostInk k) {
        Path2D body=pen(659,318);
        body.curveTo(650,284,637,221,668,184);
        body.curveTo(700,151,717,188,705,235);
        body.curveTo(732,114,791,105,823,114);
        body.curveTo(910,130,917,222,860,294);
        body.lineTo(794,402);body.closePath();
        k.paint(body,MITTEN,null,0);
        k.poly(WOOL,663,318,673,290,710,301,784,338,802,379,789,404);
        Path2D cuff=pen(637,330);
        cuff.curveTo(647,295,712,323,766,353);
        cuff.quadTo(807,376,798,392);cuff.lineTo(774,455);
        cuff.quadTo(770,472,716,448);cuff.lineTo(625,419);
        cuff.quadTo(608,410,615,394);cuff.closePath();
        k.paint(cuff,MITTEN,null,0);
        for(int i=0;i<8;i++) {
            int x=652+i*19, y=328+3*i+i*i/2;
            k.line(x,y,x-20,y+65,5.7,BLACK);
        }
        AffineTransform tr=k.g.getTransform();
        k.g.translate(695,426);k.g.rotate(.32);k.oval(0,0,73,8,BLACK);
        k.g.setTransform(tr);
        k.g.translate(797,216);k.g.rotate(.29);
        for(int i=0;i<3;i++){
            k.line(0,-53,0,53,7.5,ICE);
            k.line(-14,-39,0,-26,6.5,ICE);k.line(14,-39,0,-26,6.5,ICE);
            k.line(-14,39,0,26,6.5,ICE);k.line(14,39,0,26,6.5,ICE);
            k.g.rotate(TAU/6);
        }
        k.g.setTransform(tr);
    }

    private static void rest(PostInk k,double x,double y,double reach) {
        k.g.translate(x,y);k.g.rotate(.075*reach);
        double scale=1-.32*reach;k.g.scale(scale,scale);
        k.g.translate(-784,-338);
    }

    static void draw(PostInk k,PostGame a) {
        double approach=reach(a),p=a.motion==GIVE?a.progress:0;
        double release=part(p,.415,.595);
        double retreat=part(p,.54,.885);
        double x=784-381*approach,y=338+49*approach-71*Math.sin(Math.PI*approach);
        double handX=x+706*retreat,handY=y+278*retreat;
        AffineTransform original=k.g.getTransform();
        k.g.translate(530,391);
        AffineTransform scene=k.g.getTransform();
        field(k);
        if(approach>.6) k.oval(395,447,67,13,rgba(BLACK,(int)(part(approach,.6,1)*116)));
        rest(k,handX,handY,approach);
        sleeve(k);
        k.g.setTransform(scene);
        rest(k,x,y+5*release,approach);
        yarn(k);
        k.g.setTransform(scene);
        if(approach>.87) {
            // 指尖绕至袖口前方。先接住手套，另一只手才离开。
            double curl=part(approach,.87,1);
            for(int i=0;i<3;i++){
                int u=454-33*i,v=461+11*i;
                Path2D finger=pen(u-25,v+8);
                finger.curveTo(u-3,v+7,u+25,v+3,u+24,v-8);
                finger.curveTo(u+23,v-18-13*curl,u+9,v-21-13*curl,u-14,v-18-15*curl);
                finger.lineTo(u-33,v-8);finger.closePath();
                k.paint(finger,SKIN,null,0);
                Path2D tip=pen(u-14,v-18-15*curl);
                tip.curveTo(u+9,v-21-13*curl,u+23,v-18-13*curl,u+24,v-8);
                tip.curveTo(u+25,v+3,u-3,v+7,u-25,v+8);
                k.paint(tip,null,BLACK,3.5);
            }
        }
        rest(k,handX,handY,approach);
        thumb(k,release);
        k.g.setTransform(original);
    }
}
