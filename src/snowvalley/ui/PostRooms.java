package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostWeather.*;
import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import snowvalley.core.DeadLetter.Item;

/** 环湖的六个现场。物体直接在原画中变化，所有出口仍然可用。 */
final class PostRooms {
    private static final Color FIRE=new Color(0xf8962d), DAWN=new Color(0xffce63);
    private static final Color LIGHT_WOOD=new Color(0xffdb77);
    private boolean past;

    private static Path2D panes(int[] x,int[] y) {
        Path2D panes=new Path2D.Double();
        for(int i=0;i<x.length;i+=2)for(int j=0;j<y.length;j+=2) {
            panes.append(new java.awt.Rectangle(x[i],y[j],x[i+1]-x[i],y[j+1]-y[j]),false);
        }
        return panes;
    }
    private static final Path2D OFFICE_GLASS=panes(new int[]{599,705,713,818,845,941,951,1048},
            new int[]{174,258,267,348,363,525});
    private static final Path2D HOUSE_GLASS=panes(new int[]{645,799,811,965},new int[]{135,303,318,496});
    private static final Path2D TOWER_GLASS=panes(new int[]{58,128,153,255,272,365,398,494,511,604,
            1106,1159,1172,1274,1304,1401,1417,1504,1534,1615},new int[]{149,253,271,431,445,558});
    private static final Path2D STATION_GLASS=panes(new int[]{701,767,777,863,877,960,970,1041},
            new int[]{227,300,315,526});

    private void light(PostInk k,PostGame a) {
        Shape save=k.g.getClip();
        double t=ease((a.now-a.flash)/330.);
        double power=a.is(LAMP)?t:1-t;
        if(power>0) {
            // 灯罩内沿和桌面反光分开，光不会涂在金属灯座和窗框上。
            k.oval(1061,516,41,5,rgba(BRASS,(int)(195*power)));
            k.oval(1059,517,32,3,rgba(BONE,(int)(255*power)));
            k.g.clip(path(931,593,1066,593,1057,614,1102,623,1166,622,1187,624,1202,635,901,635,901,625,947,624));
            k.oval(1010,607,146,22,rgba(LIGHT_WOOD,(int)(105*power)));
            k.oval(1026,604,104,15,rgba(BONE,(int)(101*power)));
            k.oval(1036,602,57,8,rgba(BONE,(int)(60*power)));
            k.g.setClip(save);
            k.line(1070,600,1090,601,2.8,rgba(BONE,(int)(179*power)));
            k.line(946,635,1097,635,2,rgba(DAWN,(int)(166*power)));
            for (int i=0;i<14;i++) {
                double drift=(k.t*.00031+i*.437)%1;
                int x=(int)(1027+i%5*14-23*drift+5*Math.sin(i+drift*4.5));
                k.disk(x,(int)(585-drift*59),1+i%2,rgba(BONE,(int)(157*Math.sin(Math.PI*drift)*power)));
            }
        }
        if (past) return;
        if (power>0) {
            Composite old=k.tint(power);
            // 鱼影退去后，露出同一面墙的底色与门玻璃后的人影。
            k.g.clip(path(1126,282,1315,282,1315,360,1170,360,1169,331,1126,317));
            k.g.drawImage(k.art.plate("office"),1126,280,1316,365,1126,389,1316,474,null);
            k.g.setClip(save);k.g.clipRect(1313,234,247,212);
            k.g.drawImage(k.art.plate("office79"),0,0,W,H,null);
            k.g.setComposite(old);k.g.setClip(save);
        }
        if (!a.is(LAMP)) {
            k.disk(1435,316,4,BRASS);
            k.disk(1435+(int)(Math.sin(k.t/1290.)*2),316,2,INK);
            for (int i=0;i<3;i++) {
                double lift=(k.t/42.+i*23)%74;
                k.ring(1122+(int)(10*Math.sin(.06*lift+i)),288-(int)lift,3+i,
                    1.35,rgba(INK,(int)(142*Math.sin(Math.PI*lift/74))));
            }
        }
    }

    private static void floatingMail(PostInk k) {
        // 每封信都在自己的水层中侧倾、上浮，露出背面时只有封口可见。
        for(int i=0;i<3;i++) {
            double t=k.t*.001;
            double flow=t*(.46+.07*i)+i*2.8;
            double x=492+350*i+62*Math.sin(flow*.72+i);
            double y=222+47*i+28*Math.sin(flow)+6*Math.cos(t*1.49);
            double tilt=1.36*Math.sin(flow*.9)+.41;
            double p=Math.cos(tilt),height=15*p;
            AffineTransform tr=k.g.getTransform();
            k.g.translate(x,y);
            k.g.rotate(.16+.27*Math.sin(t*.67+i));
            k.g.scale(.81+.17*i,.81+.17*i);
            Color edge=rgba(INK,177),ivory=rgba(PAPER,135+i*21);
            int l=(int)Math.round(height),r=(int)Math.round(14*Math.cos(tilt+.2));
            k.poly(edge,-26,-l+2,26,-r+3,26,r+3,-26,l+2);
            k.poly(ivory,-26,-l,26,-r,26,r,-26,l);
            if(p>.1) {
                k.line(-25,-l,1,l/4,1.35,edge);k.line(1,l/4,24,-r,1.35,edge);
                k.oval(1,l*.24,4,Math.max(.8,4*p),rgba(RED,181));
            } else if(p<-.1) {
                k.line(-10,1,9,1,1.2,edge);
            }
            k.g.setTransform(tr);
            double age=(t*.41+i*.75)%1;
            k.ring((int)(x+17+age*15),(int)(y-9-age*60),2+i,1.05,rgba(BONE,(int)(144*(1-age))));
        }
    }


    void draw(PostInk k,PostGame a) {
        past=a.is(WARM);
        boolean rewinding=a.story.here()==HOUSE&&a.now-a.warming<PostGame.WARMING_MS&&!a.changing();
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
        k.g.clip(OFFICE_GLASS);
        snow(k,638,179,404,334,43,2);
        if (a.is(BEAM)) {
            k.poly(rgba(VERMILION,95),1003,404,922,467,852,464);
            k.disk(1003,404,5,VERMILION);
            blink(k,1003,404,4,true);
        }
        if (a.is(BOAT)) a.skiff.distant(k,a);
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
        light(k,a);
        PostDesk.drawer(k,a,past);
        k.target("window",622,174,420,304,"看向湖面",a.highlight);
        k.target("sort",85,209,328,354,"分信格里的红信",a.highlight);
        k.target("glasses",78,575,343,141,a.is(GLASSES)?"失物抽屉":"拉开分信柜",a.highlight);
        k.target("phone",501,495,166,124,a.is(CALL)?"拿起听筒":"接电话",a.highlight);
        k.target("letter",756,549,215,80,a.is(OPEN)?"再读一遍":"给小禾的信",a.highlight);
        k.target("lamp",1006,464,158,157,a.is(LAMP)?"关灯":"拉亮台灯",a.highlight);
        k.target("drawer",605,645,463,a.drawer?97:81,a.drawer?"查看日戳":"拉开书桌抽屉",a.highlight);
        if (a.drawer) k.target("shut",583,743,508,78,"推回抽屉",a.highlight);
        k.target("visitPIER",1315,201,258,562,"推门去旧渡口",a.highlight);
        if (!past) {
            if(a.is(LAMP))k.target("shadow",1377,247,169,187,"门后的身影",a.highlight);
            else k.target("shadow",1148,272,166,99,"鱼影",a.highlight);
        }
        k.target("officeTime",1386,58,112,104,"挂钟",a.highlight);
        if (a.is(ORDER)&&!a.drawer&&a.story.date()==0) blink(k,835,683,7,false);
    }

    private void woods(PostInk k,PostGame a) {
        if (!a.is(SCARF)) {
            a.rig.tree(k,a,past);
            k.target("tree",556,310,170,357,"解下红围巾",a.highlight);
        }
        if (a.picked==Item.SCARF&&a.now-a.pickupAt<138) {
            AffineTransform tr=k.g.getTransform();
            double u=PostGrip.part(a.now-a.pickupAt,0,138);
            k.g.translate(604,347+80*u);k.g.rotate(-u*.38);k.g.scale(1-.4*u,1-.82*u);k.g.translate(-604,-347);
            a.rig.tree(k,a,past);
            k.g.setTransform(tr);
        }
        if (past) steam(k,1454,96,30);
        snow(k,0,0,W,H,155,4);
        if (a.story.date()!=0) blink(k,451,574,10,false);
        k.target("mailbox",315,402,220,508,a.story.date()!=0?"投信给 "+a.story.date()+" 年":"红邮筒",a.highlight);
        k.target("visitHOUSE",1029,201,587,359,"进老宅",a.highlight);
        if (past) k.target("child",891,475,164,354,a.has(Item.MITTEN)?"小禾的手套":"树下的女孩",a.highlight);
        else k.target("prints",878,571,387,336,"地上的脚印",a.highlight);
    }

    private void pier(PostInk k,PostGame a) {
        a.skiff.draw(k,a,past);
        if (!past) birds(k,514,129,636,5,.03);
        a.rig.bell(k,a,past);
        snow(k,0,0,W,H,97,3);
        k.target(a.is(TIED)?"pull":"tie",350,302,232,a.is(TIED)?477:216,
            a.is(TIED)?"拉响雾钟":a.has(Item.SCARF)?"系上围巾":"检查雾钟",a.highlight);
        k.target("visitTOWER",1237,174,267,268,"上灯塔",a.highlight);
        k.target("jetty",651,532,370,303,"走到栈桥尽头",a.highlight);
        if (past) {
            k.target("lantern",555,590,196,225,"红靴子",a.highlight);
            blink(k,610,725,9,false);
        }
        if (a.is(BEAM)) k.target(a.is(BOAT)?"boat":"hidden",1075,485,492,208,
            a.is(BOAT)?"登上小船":"水底的船",a.highlight);
    }

    private void cottage(PostInk k,PostGame a) {
        double t=(a.now-a.warming)/(double)PostGame.WARMING_MS;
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
        k.poly(rgba(BONE,42),1348,107,1399,107,1348,182);
        k.poly(rgba(BONE,31),1350,201,1415,107,1424,107,1350,213);
        k.outline(BLACK,2.1,1346,105,1506,105,1506,294,1346,294);
        k.line(1349,108,1504,108,3,rgba(BLACK,134));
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
            PostInstruments.lantern(k,a);
        }
        Shape window=k.g.getClip();k.g.clip(HOUSE_GLASS);
        snow(k,642,140,312,316,23,2);k.g.setClip(window);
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
        k.g.clip(path(192,345,218,336,250,334,273,337,290,344,290,600,192,600));
        k.g.setColor(new Color(0x021525));k.g.fillRect(190,334,103,275);
        double theta=.085*Math.sin(k.t*Math.PI/950.);
        int x=243+(int)Math.round(192*Math.sin(theta)),y=338+(int)Math.round(192*Math.cos(theta));
        k.line(243,337,x,y,8,BLACK);k.line(243,337,x,y,5,new Color(0xe69635));
        k.line(242,337,x-1,y,1.6,BRASS);
        k.disk(x,y,29,new Color(0xe69635));k.ring(x,y,28,2.4,BRASS);
        k.g.setColor(BRASS);k.g.fillArc(x-28,y-28,56,56,65,132);
        k.ring(x,y,21,1.3,new Color(0xb5691a));
        k.line(x-4,y+31,x+4,y+31,2.5,BRASS);
        k.g.setClip(old);
    }

    private void tower(PostInk k,PostGame a) {
        PostInstruments.mechanism(k,a,past);
        if (a.is(RADIO)) blink(k,1440,515,6,true);
        Shape window=k.g.getClip();k.g.clip(TOWER_GLASS);
        snow(k,47,169,499,251,34,2);snow(k,1114,196,519,277,40,2);k.g.setClip(window);
        k.target("fit",609,182,450,338,a.is(FITTED)?"菲涅尔透镜":a.has(Item.GLASS)?"放入红色灯片":"空的灯镜",a.highlight);
        k.target("crank",951,628,201,205,a.is(BEAM)?"查看光束尽头":"转动摇柄",a.highlight);
        k.target("scope",171,389,215,393,"望远镜",a.highlight);
        k.target("radio",1314,463,183,106,"听收音机",a.highlight);
        k.target("visitPIER",1266,680,387,217,"下楼去渡口",a.highlight);
    }

    private void below(PostInk k,PostGame a) {
        if (past) {
            // 沉没前从天花板吊下，沉没后挂在原画中的白桦枝上。
            for (int x:new int[]{248,341}) {
                int bottom=x==248?64:38;
                for (int y=bottom-12;y>-12;y-=24) {
                    k.rim(x,y,3.5,10.5,2.6,BRASS);
                    k.line(x,y-6,x,y-20,2,BRASS);
                }
            }
            Shape window=k.g.getClip();k.g.clip(STATION_GLASS);
            water(k,799,488,221,38,18);
            steam(k,944,324,22);k.g.setClip(window);
            if (!a.is(MITTEN)) {
                PostItems.glove(k,256,679,102,0);
                k.target("mitten",184,611,171,111,"红手套",a.highlight);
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
            floatingMail(k);
            bubbles(k,20,1580,52);water(k,32,9,1552,46,68);
        }
        long elapsed=a.now-a.serviceAt;
        if(elapsed<860) {
            int push=(int)Math.round(9*Math.sin(Math.PI*PostInk.clamp(elapsed/183.)));
            String plate=past?"dry":"sunken";
            k.g.drawImage(k.art.plate(plate),984,564,1005,586,961,564,982,586,null);
            k.line(995,584,995,575+push,6,BRASS);
            k.oval(995,574+push,8,6,BLACK);k.oval(995,574+push,7,5,BRASS);
            k.oval(993,572+push,3,1.6,BONE);
            double pulse=(1-elapsed/860.)*Math.sin(elapsed*.043);
            for(int d:new int[]{-1,1}) {
                int x=995+d*45;
                k.line(x,598,x+d*(int)(pulse*10),593,2.1,rgba(BRASS,(int)(190*Math.abs(pulse))));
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
