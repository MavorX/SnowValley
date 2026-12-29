package snowvalley.ui;

import static snowvalley.ui.PostInk.*;
import static snowvalley.ui.PostGrip.*;
import static snowvalley.ui.PostGame.Motion.*;
import static snowvalley.core.DeadLetter.Item.*;

import java.awt.Color;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import snowvalley.core.DeadLetter.Item;

/** 场景里的物件、提起中的物件和随身道具共享同一组形状与拾取点。 */
final class PostItems {
    private static final Color RIM=new Color(0xe2962b), OXBLOOD=new Color(0x7d221b);
    private PostItems() {}

    /** 镜架的两条腿折向纸面，镜片透出下方纸色。 */
    static void spectacles(PostInk k,int x,int y,double width,double angle,double lift) {
        AffineTransform saved=k.g.getTransform();
        k.g.translate(x,y);k.g.rotate(angle);k.g.scale(width/392,width/392);
        for(int d:new int[]{-1,1}) {
            Path2D arm=new Path2D.Double();
            arm.moveTo(181*d,-23);arm.curveTo(177*d,17,142*d,50,109*d,78);
            arm.curveTo(92*d,91,64*d,98,58*d,91);
            AffineTransform at=k.g.getTransform();
            k.g.translate(5+lift*8,6+lift*10);
            k.paint(arm,null,rgba(SEPIA,96),11);
            k.g.setTransform(at);k.paint(arm,null,BLACK,11);k.paint(arm,null,RIM,4.8);
            k.line(d*85,91,d*60,92,13,BLACK);k.line(d*84,89,d*62,90,6,SEPIA);
        }
        Path2D bridge=new Path2D.Double();
        bridge.moveTo(-23,-10);bridge.curveTo(-22,-49,22,-49,23,-10);
        AffineTransform at=k.g.getTransform();
        k.g.translate(6+8*lift,12+11*lift);
        for(int d:new int[]{-1,1}) k.rim(d*94,-10,74,69,13,rgba(SEPIA,80));
        k.paint(bridge,null,rgba(SEPIA,85),9);k.g.setTransform(at);
        k.paint(bridge,null,BLACK,12);k.paint(bridge,null,RIM,6);
        k.line(-18,-5,18,-5,9,BLACK);k.line(-18,-6,18,-6,3,RIM);
        for(int d:new int[]{-1,1}) {
            int cx=d*94;
            k.line(166*d,-17,184*d,-22,20,BLACK);
            k.line(166*d,-17,184*d,-22,11,RIM);
            k.disk(182*d,-22,4,SEPIA);k.disk(181*d,-23,2,BONE);
            k.oval(cx,-10,73,67,new Color(137,186,189,106));
            k.rim(cx,-10,74,69,13,BLACK);k.rim(cx,-10,74,69,6,RIM);
            k.g.setColor(PAPER);k.stroke(2);k.g.drawArc(cx-76,-81,152,142,65,82);
            k.poly(rgba(BONE,210),cx-57,-10,cx-53,-32,cx-22,-62,cx-4,-65);
            k.line(cx-49,-4,cx-16,-38,3.7,rgba(BONE,220));
            k.line(cx+34,29,cx+43,19,2,rgba(BONE,193));
        }
        k.g.setTransform(saved);
    }

    static void key(PostInk k,int x,int y,int size,double angle,double height) {
        AffineTransform saved=k.g.getTransform();
        k.g.translate(x,y);k.g.rotate(angle);
        k.shade(PostArt.KEY,8+(int)(height*12),-2-(int)(height*6),size,.23);
        k.shade(PostArt.KEY,3,0,size,.26*(1-height));
        k.prop(PostArt.KEY,0,0,size);
        k.g.setTransform(saved);
    }

    /** 手套掌心躺在座板上，袖口从座板前沿垂下。 */
    static void glove(PostInk k,double x,double y,double width,double lift) {
        AffineTransform saved=k.g.getTransform();
        k.g.translate(x,y);k.g.scale(width/106,width/106);
        if(lift<1) {
            k.oval(6,3,53,6,rgba(BLACK,(int)(215*(1-lift))));
            k.oval(-22,6,28,5,rgba(BLACK,(int)(180*(1-lift))));
        }
        k.g.rotate(-.14*lift);
        k.g.scale(1,.51+.49*lift);
        Path2D palm=new Path2D.Double();
        palm.moveTo(-34,-4);
        palm.curveTo(-25,-15,-3,-37,5,-38);
        palm.curveTo(17,-36,8,-23,5,-21);
        palm.curveTo(37,-33,53,-25,51,-6);
        palm.curveTo(50,18,13,20,-26,12);
        palm.closePath();
        k.paint(palm,VERMILION,BLACK,2.6);
        k.poly(RED,-29,-1,-22,-1,-6,6,21,11,39,8,33,12,5,15,-26,12);
        k.line(39,-19,45,-14,2.8,new Color(0xf77842));
        for(int i=0;i<3;i++) {
            AffineTransform s=k.g.getTransform();k.g.rotate(Math.PI*i/3,20,-5);
            k.line(20,-18,20,8,1.9,BONE);
            k.line(16,-15,20,-11,1.3,BONE);k.line(24,-15,20,-11,1.3,BONE);
            k.line(16,5,20,1,1.3,BONE);k.line(24,5,20,1,1.3,BONE);
            k.g.setTransform(s);
        }
        k.g.scale(1,1/(.51+.49*lift));
        k.g.rotate(lift*1.04,-31,0);
        k.poly(RED,-43,-5,-22,-3,-13,6,-16,24,-42,21,-46,9);
        k.outline(BLACK,2.2,-43,-5,-22,-3,-13,6,-16,24,-42,21,-46,9);
        k.poly(VERMILION,-42,-4,-20,-2,-15,6,-44,4);
        k.line(-42,5,-16,7,1.6,OXBLOOD);
        for(int i=-39;i<=-19;i+=5)k.line(i,9,i-1,18,2.2,BLACK);
        k.g.setTransform(saved);
    }

    static void order(PostInk k,int x,int y,int size,boolean sealed) {
        AffineTransform saved=k.g.getTransform();
        k.g.translate(x,y);k.g.scale(size/118.,size/118.);
        k.poly(rgba(BLACK,152),-54,-32,62,-34,62,42,-53,42);
        k.poly(PAPER,-57,-37,57,-37,57,36,-57,36);
        k.outline(BLACK,3,-57,-37,57,-37,57,36,-57,36);
        k.line(-42,-12,40,-12,2.1,RED);k.line(-25,-22,26,-22,4.6,INK);
        k.line(-43,0,11,0,2.6,SEPIA);k.line(-43,10,2,10,2.6,SEPIA);
        k.line(-43,21,-19,21,2.4,SEPIA);
        k.ring(31,13,15,2.1,sealed?VERMILION:SEPIA);
        if (sealed) {k.ring(31,13,11,1.8,RED);k.line(18,15,44,11,3.2,RED);}
        k.g.setTransform(saved);
    }

    static void hand(PostInk k,PostGame a,Item item,int x,int y,int size,boolean flying) {
        switch(item) {
            case ORDER:order(k,x,y,size,a.story.date()!=0);break;
            case SPECS:spectacles(k,x,y,size,-.12,flying?1:0);break;
            case GLASS:PostInstruments.glass(k,x,y,size*.5,0,0);break;
            case MITTEN:glove(k,x,y,size,1);break;
            case KEY:if(flying)key(k,x,y,size,.18,1);else k.prop(item.picture,x,y,size);break;
            default:k.prop(item.picture,x,y,size);break;
        }
    }

    static boolean offSlot(PostGame a,Item i) {
        if (a.drag&&a.down("carry"+i.name()))return true;
        if ((i==GLASS&&a.motion==INSERT)||(i==SCARF&&a.motion==LASH))return true;
        if (i==a.picked&&a.now-a.pickupAt<610)return true;
        return !a.busy()&&a.grip.returning==i&&a.grip.decay(a,"carry"+i.name())>0;
    }

    static void flying(PostInk k,PostGame a) {
        if(a.view!=PostGame.View.ROOM&&a.motion!=LIFT) return;
        for(Item i:Item.values()) {
            if(!a.has(i))continue;
            int dst=slot(a,i);
            String id="carry"+i.name();
            if(a.down(id)&&a.drag) {
                hand(k,a,i,(int)a.mx,(int)a.my,106,true);
            } else if (!a.busy()&&a.grip.returning==i&&a.grip.decay(a,id)>0) {
                double f=1-a.grip.decay(a,id);
                int cx=lerp((int)a.grip.x,dst,f);
                int cy=lerp((int)a.grip.y,873,f)-(int)(Math.sin(f*Math.PI)*36);
                hand(k,a,i,cx,cy,lerp(106,64,f),true);
            } else if (i==a.picked&&a.now-a.pickupAt<610) {
                double t=clamp((a.now-a.pickupAt)/610.);
                double travel=part(t,.14,1),lift=part(t,0,.22);
                double arc=26*lift*(1-travel)+97*Math.sin(travel*Math.PI);
                int x=lerp(a.pickupX,dst,travel),y=lerp(a.pickupY,873,travel)-(int)arc;
                double fade=part(t,.04,.9);
                switch(i) {
                    case KEY:key(k,x,y,lerp(225,64,fade),1.05*(1-travel),lift);break;
                    case SPECS:spectacles(k,x,y,lerp(390,64,fade),-.15,lift);break;
                    case MITTEN:glove(k,x,y,lerp(106,64,fade),lift);break;
                    case GLASS:
                        PostInstruments.glass(k,x,y,mix(24,32,travel)+lift*24*(1-travel),0,0);
                        break;
                    case SCARF:
                        if(t>.11) {
                            int width=(int)((134-70*fade)*part(t,.11,.26));
                            if(width>2)k.prop(i.picture,x,y,width);
                        }
                        break;
                    case ORDER:order(k,x,y,lerp(281,64,fade),false);break;
                    default:break;
                }
            }
        }
    }
}
