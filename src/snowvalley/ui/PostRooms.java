package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostWeather.*;
import static snowvalley.ui.PostGame.Motion.*;
import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

import snowvalley.core.DeadLetter.Item;

/** 环湖的六个现场。物体直接在原画中变化，所有出口仍然可用。 */
final class PostRooms {
    private static final Color FIRE=new Color(0xf8962d), DAWN=new Color(0xffce63);
    private boolean past;
    private static final Color CLOTH=new Color(0xe53015), THREAD=new Color(0xfd7140);

    void draw(PostInk k,PostGame a) {
        past=a.is(WARM);
        boolean rewinding=a.story.here()==HOUSE&&a.now-a.warming<1430&&!a.changing();
        k.base(a.story.background(rewinding?a.warmBefore():past));
        scene(k,a);
        if (!a.changing()) return;
        int boundary=(int)(W*a.split);
        int size=k.p.hits.size();
        Shape clip=k.g.getClip();
        k.g.clipRect(0,0,boundary,H);
        past=!past;
        k.g.drawImage(k.art.plate(a.story.background(past)),0,0,W,H,null);
        scene(k,a);
        k.g.setClip(clip);
        k.p.hits.subList(size,k.p.hits.size()).clear();
        k.hover="";
        k.line(boundary,0,boundary,H,5.5,rgba(INK,112));
        k.line(boundary,0,boundary,H,2.1,BONE);
        k.line(boundary-4,0,boundary-4,H,.9,BRASS);
        for (int i=0;i<80;i++) {
            int y=(int)((k.t*.047+i*97)%H);
            k.line(boundary-6-i%9,y,boundary-5,y,1.1,rgba(BONE,168));
        }
        if (boundary>115&&boundary<W-115) {
            k.tag(past?"1979":"1999",boundary-71,873,roman(25));
            k.tag(past?"1999":"1979",boundary+71,873,roman(25));
        }
    }

    private void scene(PostInk k,PostGame a) {
        switch(a.story.here()) {
            case OFFICE:office(k,a);break;
            case PIER:pier(k,a);break;
            case TOWER:tower(k,a);break;
            case HOUSE:cottage(k,a);break;
            case WOODS:woods(k,a);break;
            case BELOW:below(k,a);break;
            default:break;
        }
    }
    private void office(PostInk k,PostGame a) {
        Shape clip=k.g.getClip();
        k.g.clip(path(643,180,1029,180,1050,341,1029,515,637,515,656,345));
        snow(k,638,179,404,334,43,2);
        if (a.is(BEAM)) {
            k.poly(rgba(VERMILION,95),1003,404,922,467,852,464);
            k.disk(1003,404,5,VERMILION);
            blink(k,1003,404,4,true);
        }
        if (a.is(BOAT)) k.image(k.art.skiff(),909,480+(int)(2*Math.sin(k.t*.003)),63);
        k.g.setClip(clip);
        if (!a.is(CALL)) {
            double blink=Math.sin(k.t*.006);
            if (blink>-.3) {
                int y=(int)(3.5*Math.sin(k.t*.049));
                for (int i=0;i<2;i++) {
                    k.g.setColor(rgba(RED,(int)(120+72*blink)));
                    k.stroke(2.4);
                    k.g.drawArc(478-i*9,486-i*9+y,189+i*18,123+i*18,141,42);
                    k.g.drawArc(495-i*7,475-i*7-y,167+i*18,148+i*18,6,40);
                }
            }
        }
        if (a.is(OPEN)) {
            k.poly(PAPER,775,582,848,552,921,579,884,607,810,607);
            k.outline(INK,2.3,775,582,848,552,921,579,884,607,810,607);
            k.poly(BONE,797,569,896,566,896,597,810,598);
            k.outline(BLACK,1.6,797,569,896,566,896,597,810,598);
            for (int i=0;i<3;i++) k.line(813,576+i*7,866+(i%2)*13,574+i*7,1.7,SEPIA);
            k.poly(PAPER,775,586,835,602,926,583,939,619,795,622);
            k.outline(BLACK,2,775,586,835,602,926,583,939,619,795,622);
            k.disk(843,605,6,VERMILION);
        }
        if (a.is(LAMP)) {
            k.poly(rgba(DAWN,86),1022,513,1109,518,1187,614,944,614);
            k.line(1023,513,1109,518,4,BONE);
        }
        if (!past) {
            if (a.is(LAMP)) {
                Composite old=k.tint(.89*ease((a.now-a.flash)/850.));
                k.g.clipRect(1375,247,170,186);
                k.g.drawImage(k.art.plate("office79"),0,0,W,H,null);
                k.g.setComposite(old);k.g.setClip(clip);
            } else {
                double beat=Math.sin(k.t/1290.);
                k.disk(1435,316,4,BRASS);
                k.disk(1435+(int)(beat*2),316,2,INK);
                for (int i=0;i<3;i++) {
                    double lift=(k.t/42.+i*23)%74;
                    k.ring(1122+(int)(10*Math.sin(.06*lift+i)),288-(int)lift,3+i,
                        1.35,rgba(INK,(int)(142*Math.sin(Math.PI*lift/74))));
                }
            }
        }
        double pull=a.motion==DRAW?ease(a.progress):a.motion==HIDE?1-ease(a.progress):a.drawer?1:0;
        if (pull>0) {
            int h=(int)(pull*88);
            k.poly(BLACK,609,658,1063,658,1079,714+h,591,714+h);
            k.poly(new Color(0x784225),615,663,1057,663,1072,699+h,599,699+h);
            k.line(610,662,595,699+h,5,BRASS);k.line(1061,662,1074,699+h,5,BRASS);
            k.g.clipRect(611,664,452,h);
            for (int x:new int[]{718,904}) {
                k.prop(PostArt.SEAL,x,705,72);
                k.latin(x==718?"1979":"1999",x+59,714,19,PAPER);
            }
            k.g.setClip(clip);
            k.g.drawImage(k.art.plate(a.story.background(past)),606-h/5,658+h,1065+h/5,715+h,
                606,658,1065,715,null);
        }
        k.target("window",622,174,420,304,"看向湖面",a.highlight);
        if (!past) k.target("shadow",1148,272,166,99,"鱼影",a.highlight);
        k.target("sort",85,209,328,354,"分信格里的红信",a.highlight);
        k.target("glasses",78,575,343,141,a.is(GLASSES)?"失物抽屉":"拉开分信柜",a.highlight);
        k.target("phone",501,495,166,124,a.is(CALL)?"拿起听筒":"接电话",a.highlight);
        k.target("letter",756,549,215,80,a.is(OPEN)?"再读一遍":"给小禾的信",a.highlight);
        k.target("lamp",1006,464,158,157,a.is(LAMP)?"关灯":"拉亮台灯",a.highlight);
        k.target("drawer",605,645,463,a.drawer?97:81,a.drawer?"查看日戳":"拉开书桌抽屉",a.highlight);
        if (a.drawer) k.target("shut",583,742,508,64,"推回抽屉",a.highlight);
        k.target("visitPIER",1315,201,258,562,"推门去旧渡口",a.highlight);
        k.target("officeTime",1386,58,112,104,"挂钟",a.highlight);
        if (a.is(ORDER)&&!a.drawer&&a.story.date()==0) blink(k,835,683,7,false);
    }

    private void woods(PostInk k,PostGame a) {
        if (!a.is(SCARF)) {
            scarf(k,608,344,1.08,0);
            k.target("tree",556,310,170,357,"解下红围巾",a.highlight);
        }
        if (past) steam(k,1454,96,30);
        snow(k,0,0,W,H,155,4);
        if (a.story.date()!=0) blink(k,451,574,10,false);
        k.target("mailbox",315,402,220,508,a.story.date()!=0?"投信给 "+a.story.date()+" 年":"红邮筒",a.highlight);
        k.target("visitHOUSE",1029,201,587,359,"进老宅",a.highlight);
        if (past) k.target("child",891,475,164,354,a.has(Item.MITTEN)?"小禾的手套":"树下的女孩",a.highlight);
        else k.target("prints",878,571,387,336,"地上的脚印",a.highlight);
    }

    /** 两股织带沿不同的曲线摆动。末端的旧黄条和线头在拖拽时随张力收紧。 */
    private void scarf(PostInk k,int cx,int cy,double scale,double stretch) {
        AffineTransform saved=k.g.getTransform();
        k.g.translate(cx,cy);k.g.scale(scale,scale);
        double sway=Math.sin(k.t*.0027)*8+Math.sin(k.t*.0041)*3;
        for (int side=0;side<2;side++) {
            int len=(side==0?187:251)+(int)(stretch*42);
            int[] l=new int[len+1],r=new int[len+1];
            Path2D body=new Path2D.Double();
            for (int y=0;y<=len;y++) {
                double f=(double)y/len;
                double drift=sway*f*f+Math.sin(f*6.5+k.t*.0019)*11*f*(1-stretch);
                double bend=(side==0?45:-24)*Math.pow(f,.7)*(1-.48*stretch);
                int x=(int)(bend+drift);
                int w=(int)(12+6*f+3*Math.sin(f*5.6));
                l[y]=x-w;r[y]=x+w;
                if (y==0) body.moveTo(l[y],y);else body.lineTo(l[y],y);
            }
            for (int y=len;y>=0;y--) body.lineTo(r[y],y);
            body.closePath();k.g.setColor(side==1?CLOTH:RED);k.g.fill(body);
            k.stroke(2.3);k.g.setColor(BLACK);k.g.draw(body);
            Path2D fold=new Path2D.Double();
            fold.moveTo(l[0],0);
            for (int y=0;y<=len;y+=2) fold.lineTo(l[y]+3+7*Math.sin(y*.013),y);
            for (int y=len;y>=0;y-=2) fold.lineTo(l[y],y);
            k.g.setColor(rgba(RED,148));k.g.fill(fold);
            for (int y=9;y<len-40;y+=15) k.line(r[y]-3,y,r[y+6]-3,y+6,1.2,rgba(THREAD,170));
            for (int y:new int[]{len-28,len-16})
                k.line(l[y]+1,y,r[y]-1,y-3,6,BRASS);
            for (int x=l[len]+2;x<r[len];x+=4) {
                int tail=x+(int)(4*Math.cos(x+k.t*.003));
                k.line(x,len,tail,len+10+(x&7),3,BLACK);
                k.line(x,len,tail,len+9+(x&7),1.8,CLOTH);
            }
        }
        k.poly(RED,-19,-3,-14,-12,7,-15,20,-2,13,14,-5,17,-21,14);
        k.outline(BLACK,2.2,-19,-3,-14,-12,7,-15,20,-2,13,14,-5,17,-21,14);
        k.poly(CLOTH,-18,11,-11,-8,8,-11,15,-3,1,8);
        k.g.setTransform(saved);
    }

    private void pier(PostInk k,PostGame a) {
        lake(k,a);
        if (!past) birds(k,514,129,636,5,.03);
        if (a.is(TIED)) {
            long elapsed=a.now-a.resonating;
            double swing=elapsed>2400?0:Math.sin(elapsed*.015)*.28*Math.exp(-elapsed/840.);
            AffineTransform saved=k.g.getTransform();
            k.g.rotate(swing,466,488);
            scarf(k,466,495,.92,a.pull);
            k.g.setTransform(saved);
            if (elapsed<3230) {
                rings(k,836,582,591,elapsed/2200.,BONE);
                rings(k,1343,565,252,(elapsed-520)/2160.,BONE);
            }
        }
        snow(k,0,0,W,H,97,3);
        k.target(a.is(TIED)?"pull":"tie",360,302,210,a.is(TIED)?441:216,
            a.is(TIED)?"拉响雾钟":a.has(Item.SCARF)?"系上围巾":"检查雾钟",a.highlight);
        k.target("visitTOWER",1237,174,267,268,"上灯塔",a.highlight);
        k.target("jetty",651,532,370,303,"走到栈桥尽头",a.highlight);
        if (past) {
            k.target("lantern",555,590,196,225,"红靴子",a.highlight);
            blink(k,610,725,9,false);
        }
        if (a.is(BEAM)) k.target(a.is(BOAT)?"boat":"hidden",1085,487,469,201,
            a.is(BOAT)?"登上小船":"水底的船",a.highlight);
    }

    static void lake(PostInk k,PostGame a) {
        water(k,1076,475,509,221,47);water(k,222,458,354,153,29);
        if (!a.is(BEAM)) return;
        int shift=(int)(Math.sin(k.t*.0011)*13);
        k.poly(rgba(VERMILION,52),1372,236,1496+shift,551,1100+shift,571);
        k.poly(rgba(DAWN,72),1372,236,1431+shift,553,1212+shift,566);
        k.line(1371,237,1100+shift,571,1.2,rgba(VERMILION,91));
        k.line(1371,237,1496+shift,551,1.2,rgba(VERMILION,91));
        k.disk(1371,235,9,VERMILION);blink(k,1371,235,10,true);
        double up=a.is(BOAT)?ease((a.now-a.rising-240)/1290.):0;
        int cx=1317+(int)(up*Math.sin(k.t*.0012)*5);
        int y=(int)(615-up*64+4*Math.sin(k.t*.0022));
        BufferedImage boat=k.art.skiff();
        AffineTransform save=k.g.getTransform();
        Composite old=k.tint(.63+.37*up);
        k.g.translate(cx,y);k.g.rotate(.024*Math.cos(k.t*.003));
        k.g.scale(1,-1+2*up);
        k.image(boat,0,0,388);
        k.g.setTransform(save);k.g.setComposite(old);
        if (up>.66) {
            old=k.tint(.23*up);
            k.g.translate(cx,y+91);k.g.scale(1,-.84);
            k.image(boat,0,0,385);
            k.g.setTransform(save);k.g.setComposite(old);
        }
        water(k,1130,y+(up>.5?42:-32),368,79,34);
        rings(k,cx,y+48,206,((k.t+247)%3800)/3090.,BONE);
    }

    private void cottage(PostInk k,PostGame a) {
        double t=(a.now-a.warming)/1430.;
        boolean warm=past;
        if (a.changing()) t=1;
        if (t<1) {
            Shape clip=k.g.getClip();
            waterline(k,ease(t),null,false);
            k.g.drawImage(k.art.plate(warm?"memory":"cottage"),0,0,W,H,null);
            int y=(int)(H-(H+40)*ease(t)+20);
            water(k,24,y-14,W-48,15,157);
            k.g.setClip(clip);
        }
        k.g.drawImage(k.art.portrait(),1347,106,158,187,null);
        if (warm&&t>.6) {
            pendulum(k);
            steam(k,705,537,17);steam(k,817,535,14);
            int density=(int)(17+10*Math.cos(k.t*.012)+6*Math.sin(k.t*.034));
            k.g.setColor(rgba(FIRE,density));
            k.g.fillOval(1304,518,190,190);
            for (int i=0;i<23;i++) {
                double age=(k.t/17.+i*359.73)%148;
                int y=(int)(709-age);
                int x=(int)(1303+(i*109%162)+8*Math.sin(k.t/490.+i*.8));
                k.line(x,y,x-1,y-3,1.8,rgba(DAWN,(int)((1-age/148)*209)));
            }
            if (a.is(FILTER)) {
                Shape clip=k.g.getClip();
                k.g.clip(new Ellipse2D.Double(1236,281,57,56));
                k.g.drawImage(k.art.plate("cottage"),0,0,W,H,null);
                k.g.setClip(clip);
            }
        }
        snow(k,642,140,312,316,23,2);
        k.target("dial",144,129,217,596,a.is(WOUND)?"拨动时间":"落地钟",a.highlight);
        k.target("picture",1328,85,208,231,"合影",a.highlight);
        k.target("glass",1196,197,126,177,warm&&!a.is(FILTER)?"取下红色灯片":"旧提灯",a.highlight);
        k.target("cups",560,527,427,146,warm?"两杯茶":"空茶杯",a.highlight);
        k.target("fish",594,136,420,330,warm?"月亮":"窗外的鱼",a.highlight);
        k.target("hearth",1195,410,324,362,"壁炉",a.highlight);
        k.target("boots",1503,676,115,150,"小红靴",a.highlight);
        if (t<1) bubbles(k,1210,392,15);
    }

    private void pendulum(PostInk k) {
        Shape old=k.g.getClip();
        k.g.clipRect(186,339,111,263);
        k.g.setColor(new Color(k.art.plate("memory").getRGB(208,461)));
        k.g.fillRect(209,338,66,231);
        int x=243+(int)(20*Math.sin(k.t*Math.PI/950.));
        int y=530-(x-243)*(x-243)/382;
        k.line(243,339,x,y,5,new Color(0xe69635));
        k.line(244,339,x+1,y,1.6,BRASS);
        k.disk(x,y,29,new Color(0xe69635));
        k.g.setColor(BRASS);k.g.fillArc(x-29,y-29,58,58,65,132);
        k.g.setClip(old);
    }

    private void tower(PostInk k,PostGame a) {
        boolean spinning=a.motion==TURN;
        if (a.is(FITTED)) {
            int extent=spinning?(int)(a.progress*105):a.is(BEAM)?105:0;
            if (extent>0) {
                k.poly(rgba(VERMILION,86),836,349,0,349+extent*2,0,349-extent*2);
                k.poly(rgba(DAWN,100),836,349,0,349+extent,0,349-extent);
            }
            int size=148;
            if (a.now-a.flash<380) size+=(int)(109*(1-ease((a.now-a.flash)/380.)));
            AffineTransform transform=k.g.getTransform();
            double rotation=a.rotation();
            k.g.rotate(rotation,836,349);
            k.prop(PostArt.GLASS,836,349,size);
            k.g.setTransform(transform);
            if (extent>0) {
                double pulse=.82+.18*Math.sin(k.t*.004);
                for (int r=1;r<6;r++) k.ring(836,349,56+20*r,3.3,rgba(VERMILION,(int)(104*pulse)));
                k.disk(836,349,61,rgba(DAWN,(int)(97*pulse)));
                blink(k,836,349,14,false);
            }
        }
        crank(k,a.rotation());
        if (a.is(RADIO)) blink(k,1440,515,6,true);
        snow(k,47,169,499,349,34,2);snow(k,1114,196,519,277,40,2);
        k.target("fit",609,182,450,338,a.is(FITTED)?"菲涅尔透镜":a.has(Item.GLASS)?"放入红色灯片":"空的灯镜",a.highlight);
        k.target("crank",958,667,168,174,a.is(BEAM)?"查看光束尽头":"转动摇柄",a.highlight);
        k.target("scope",171,389,215,393,"望远镜",a.highlight);
        k.target("radio",1314,463,183,106,"听收音机",a.highlight);
        k.target("visitPIER",1266,680,387,217,"下楼去渡口",a.highlight);
    }

    /** 手柄单独画在主轴外端，拖动和自动补完旋转用同一个角度。 */
    private void crank(PostInk k,double angle) {
        int cx=1021,cy=725;
        int x=cx-(int)(71*Math.sin(angle)),y=cy+(int)(71*Math.cos(angle));
        k.line(cx,cy,x,y,21,BLACK);
        k.line(cx,cy,x,y,14,RED);
        k.line(cx-3,cy,x-3,y,6,VERMILION);
        k.disk(cx,cy,14,BLACK);k.disk(cx,cy,11,VERMILION);k.disk(cx,cy,5,BRASS);
        k.line(x,y,x+61,y+6,27,BLACK);
        k.line(x,y,x+61,y+6,21,RED);
        k.line(x,y-4,x+61,y+2,12,VERMILION);
        k.line(x+10,y-6,x+39,y-3,2.7,BRASS);
        k.disk(x+61,y+6,11,BLACK);k.disk(x+61,y+6,7,RED);k.disk(x+61,y+5,3,BRASS);
    }

    private void below(PostInk k,PostGame a) {
        // 表链在换年代时也沿着同一根挂钩悬下。
        for (int x:new int[]{248,341}) {
            k.line(x,0,x,x==248?64:42,2.2,BRASS);
            k.line(x,x==248?132:159,x,x==248?182:191,2.2,BRASS);
        }
        if (past) {
            water(k,799,475,221,40,18);
            steam(k,944,330,22);
            if (!a.is(MITTEN)) {
                AffineTransform hand=k.g.getTransform();
                k.g.rotate(1.25,269,653);
                k.prop(6,269,653,98);
                k.g.setTransform(hand);
                k.target("mitten",194,598,157,116,"红手套",a.highlight);
            }
            k.target("hat",1077,490,151,84,"父亲的帽子",a.highlight);
        } else {
        if (a.is(FACE)) {
            k.line(1153,441,1159,445,2,BRASS);
            k.line(1193,445,1199,441,2,BRASS);
            k.line(1172,446,1180,446,2,BRASS);
            k.ring(1165,446,8,2,BRASS);k.ring(1187,446,8,2,BRASS);
            k.line(1186,447,1190,443,2,VERMILION);
        }
        bubbles(k,20,1580,52);water(k,32,9,1552,46,68);
        for (int i=0;i<3;i++) {
            int x=(int)(325+(k.t*.018+i*271)%793);
            int y=(int)(201+i*48+15*Math.sin(i+k.t*.0018));
            AffineTransform tr=k.g.getTransform();
            k.g.rotate(.32*Math.sin(k.t*.001+i),x,y);
            Composite old=k.tint(.53);
            k.prop(PostArt.MAIL,x,y,42+i*12);
            k.g.setComposite(old);k.g.setTransform(tr);
        }
        }
        k.target("waterTime",184,143,181,184,past?"回到水下":"拨回候船厅沉没前",a.highlight);
        k.target("underbox",496,449,152,351,"另一个邮筒",a.highlight);
        if (!past) k.target("man",1051,391,250,178,a.has(Item.SPECS)?"把眼镜还给他":a.is(FACE)?"父亲":"收信人",a.highlight);
        k.target("ledger",1033,569,322,94,"翻开值班簿",a.highlight);
        k.target("service",920,550,113,104,"按响桌铃",a.highlight);
        k.target("stack",1411,542,180,113,"退回的信件",a.highlight);
        if (!past) k.target("floor",200,785,181,93,"沾了水的信",a.highlight);
        if (!a.is(READ)) blink(k,1178,622,11,false);
    }
}
