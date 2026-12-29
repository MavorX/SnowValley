package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGrip.*;
import static snowvalley.ui.PostGame.Motion.*;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** 木匣、两枚手戳和投递口。所有接触点均以抽屉底、纸面或槽口为基准。 */
final class PostDesk {
    private static final Color WOOD=new Color(0x894925), FELT=new Color(0x143536);
    private static final Color METAL=new Color(0xd08022), RIM=new Color(0xffcc66);
    private static final Color SEAM=new Color(0x602417), RUBBER=new Color(0x4f2624);
    private PostDesk() {}

    static void drawer(PostInk k,PostGame a,boolean past) {
        double fraction=a.grip.drawer(a);
        if (fraction<=0) return;
        int slide=(int)Math.round(DRAWER_TRAVEL*fraction);
        int lip=657+slide,left=607-slide/5,right=1063+slide/5;
        Shape mask=k.g.getClip();
        // 只有露出柜口的部分可见。木槽、印台和把手在同一副滑轨上。
        k.g.clipRect(548,655,580,206);
        k.poly(rgba(BLACK,125),left-14,lip+9,right+8,lip+7,right+32,lip+76,left-12,lip+70);
        k.poly(BLACK,604,655,1066,655,right+3,lip+7,left-4,lip+7);
        k.poly(WOOD,611,654,1059,654,right,lip,left,lip);
        k.poly(FELT,627,657,1043,657,right-20,lip+2,left+20,lip+2);
        k.line(612,656,left+5,lip,5,METAL);k.line(1058,656,right-5,lip,5,METAL);
        k.line(626,656,left+18,lip,3,BLACK);k.line(1044,656,right-18,lip,3,BLACK);
        int depth=lip-15;
        k.line(835,656,835,lip,8,WOOD);k.line(834,656,834,lip,2,BRASS);
        for (int side=-1;side<=1;side+=2) {
            int x=835+side*(107+slide/12);
            k.oval(x+11,depth+2,51,9,rgba(BLACK,165));
            k.oval(x,depth,34,9,BLACK);k.rim(x,depth,33,8,1.5,METAL);
            handle(k,x,depth-2,.225,0,0);
            k.latin(side<0?"1979":"1999",x+58,depth-16,17,PAPER);
        }
        for (int j=0;j<5;j++) k.line(621,657+j*3,1048,657+j*3,4,rgba(BLACK,171-j*32));
        k.poly(BLACK,left-5,lip-1,right+5,lip-1,right+4,lip+62,left-5,lip+62);
        k.g.drawImage(k.art.plate(past?"office79":"office"),left,lip,right,lip+58,607,657,1063,715,null);
        k.line(left+1,lip,right-1,lip,3.6,RIM);
        k.line(left+2,lip+4,right-1,lip+4,2.2,SEPIA);
        k.g.setClip(mask);
    }

    static void stands(PostInk k,PostGame a,boolean active) {
        // 空出的座圈留在桌上，抬起的那枚手戳最后画。
        int front=(a.down("date79")||a.motion==MARK&&a.year==1979||
                a.grip.decay(a,"date79")>0)?1979:1999;
        for(int date:new int[]{1979,1999}) {
            int x=date==1979?280:1392;
            String id=date==1979?"date79":"date99";
            boolean hot=k.hit(id,x-129,208,257,531);
            if (hot) k.describe(active?"盖上 "+date+" 年的邮戳":"查看日戳");
            k.oval(x+11,607,123,40,rgba(BLACK,134));
            k.oval(x,602,115,38,BLACK);
            k.oval(x,594,113,37,SEPIA);k.rim(x,594,112,36,3,METAL);
            k.oval(x,591,104,30,BLACK);k.oval(x,590,97,25,RUBBER);
            k.rim(x,589,92,22,2,RED);
            k.latin(Integer.toString(date),x,705,43,hot?BRASS:BONE);
            if (a.story.date()==date) k.line(x-53,721,x+52,721,2.7,BRASS);
        }
        for (int date:new int[]{front==1979?1999:1979,front}) {
            Seal s=a.grip.seal(a,date);
            double h=s.z/120;
            k.oval(s.x+8+55*h,s.y+7+18*h,102+22*h,31+13*h,rgba(BLACK,(int)(153-92*h)));
            k.oval(s.x+3+20*h,s.y+3+4*h,97+12*h,24+9*h,rgba(BLACK,(int)(193*(1-h))));
            handle(k,s.x,s.y-s.z,1+h*.043,s.lean,s.pressure);
        }
    }

    /** 木柄、铜套、印床和受压的橡胶层分开画。原点始终在印面中心。 */
    private static void handle(PostInk k,double x,double y,double size,double lean,double press) {
        AffineTransform saved=k.g.getTransform();
        k.g.translate(x,y);k.g.scale(size,size);k.g.rotate(lean);
        k.oval(0,-1,98+press*3,26,BLACK);
        k.oval(0,-4,96+press*3,23,RUBBER);
        k.g.translate(0,4*press);
        k.poly(BLACK,-99,-45,99,-45,99,-10,91,-2,-91,-2,-99,-10);
        k.oval(0,-10,99,26,BLACK);
        k.poly(METAL,-95,-43,94,-43,94,-11,-95,-11);
        k.oval(0,-11,95,23,METAL);
        k.poly(SEPIA,52,-39,95,-42,95,-10,85,-1,63,6,52,9);
        k.oval(0,-44,99,28,BLACK);k.oval(0,-44,95,24,BRASS);
        k.oval(1,-48,54,14,SEPIA);
        k.line(-88,-27,-88,-12,3.7,RIM);
        k.line(65,-18,65,-9,3,WOOD);
        k.g.setColor(PAPER);k.stroke(3.5);k.g.drawArc(-90,-65,180,44,123,51);
        k.poly(BLACK,-38,-100,38,-100,34,-62,43,-55,43,-45,-43,-45,-42,-54,-34,-62);
        k.oval(0,-46,43,11,BLACK);k.oval(0,-51,39,9,METAL);
        k.poly(METAL,-29,-99,30,-99,30,-53,-30,-53);
        k.oval(0,-55,31,8,METAL);
        k.line(-19,-85,-19,-59,6,RIM);k.line(23,-85,23,-56,6,WOOD);
        k.disk(1,-72,7,BLACK);k.disk(1,-72,4,RIM);
        k.oval(0,-93,40,12,BLACK);k.oval(0,-96,37,9,BRASS);
        Path2D knob=new Path2D.Double();
        knob.moveTo(-36,-102);knob.curveTo(-45,-115,-24,-121,-27,-154);
        knob.curveTo(-27,-188,-64,-220,-63,-258);
        knob.curveTo(-62,-336,61,-341,63,-255);
        knob.curveTo(64,-217,24,-185,24,-149);
        knob.curveTo(24,-127,44,-114,36,-102);knob.curveTo(23,-92,-24,-92,-36,-102);
        k.paint(knob,VERMILION,BLACK,5);
        Path2D shade=new Path2D.Double();
        shade.moveTo(28,-305);shade.curveTo(67,-277,31,-208,16,-181);
        shade.curveTo(7,-161,5,-124,26,-101);
        shade.lineTo(35,-105);shade.curveTo(39,-116,7,-137,34,-193);
        shade.curveTo(57,-233,81,-277,28,-305);
        k.paint(shade,RED,null,0);
        k.poly(BONE,-49,-260,-45,-281,-33,-296,-13,-304,-20,-296,-38,-278);
        k.oval(-45,-252,3,5,PAPER);
        k.line(-22,-111,-11,-107,3.2,PAPER);
        k.g.setTransform(saved);
    }

    static void mailbox(PostInk k,PostGame a) {
        k.base("box");
        double feed=a.grip.feed(a),offset=a.grip.lateral(a);
        double passed=a.motion==POST?part(a.progress,.43,.67):0;
        double flap=part(feed,0,.35)*(1-passed);
        int hinge=446-(int)(28*flap);
        int top=(int)Math.round(hinge-3-feed*298);
        int year=a.story.date();
        Shape clip=k.g.getClip();
        AffineTransform tr=k.g.getTransform();
        // 只有伸出槽口的部分仍在箱体前方。左右各有一道止挡。
        k.g.clipRect(482,hinge,704,493);
        k.g.translate(834+offset,top);
        k.g.rotate(offset*.0017,0,147);
        k.poly(rgba(BLACK,93),-290,0,303,0,334,307,307,338,-286,336);
        k.poly(rgba(BLACK,119),-291,0,294,0,321,314,-300,313);
        k.poly(SEPIA,-290,3,294,3,309,298,-307,297);
        k.poly(PAPER,-291,1,291,1,308,294,-307,294);
        k.poly(BONE,-290,2,289,2,304,275,279,288,-306,292);
        k.outline(BLACK,2.8,-291,1,291,1,308,295,-307,295);
        k.line(-299,276,-237,213,1.1,rgba(SEPIA,80));
        k.line(299,278,250,231,1.1,rgba(SEPIA,80));
        k.hand("雪谷渡口",-246,84,29,SEPIA);
        k.title("梁  舟   收",-31,179,42,BLACK);
        k.line(-217,217,228,217,1.7,SEPIA);
        k.dateMark(186,95,143,year,-.21,false);
        k.g.setTransform(tr);k.g.setClip(clip);
        k.g.clipRect(468,395,732,79);
        k.oval(834,397,381,10,BLACK);
        k.poly(new Color(0x352820),469,395,1199,395,1193,hinge,477,hinge);
        k.poly(METAL,469,395,1199,395,1191,hinge-8,479,hinge-8);
        k.poly(new Color(0xa55a1c),474,399,1196,399,1193,405,475,405);
        k.line(481,hinge-9,1189,hinge-9,2.5,RIM);
        k.line(483,hinge-3,1189,hinge-3,4.4,BLACK);
        for(int n=0;n<6;n++) k.line(498,hinge+n*3+1,1170,hinge+n*3+1,3.3,rgba(BLACK,153-n*27));
        if (passed>.01) {
            k.g.setColor(rgba(BLACK,(int)(passed*220)));
            k.g.fillRect(471,hinge,726,475-hinge);
        }
        k.g.setClip(clip);
        if (a.motion!=POST) {
            k.hit("send",481,360,697,483);
            k.tag("把信推入投信口，寄往 "+year+" 年",836,881,PaintKit.handwriting(26));
        } else if (a.progress>.72) {
            k.g.setColor(rgba(BLACK,(int)(255*part(a.progress,.72,1))));
            k.g.fillRect(0,0,W,H);
        }
    }
}
