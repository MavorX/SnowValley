package snowvalley.ui;

import static snowvalley.core.SleighTrack.*;
import static snowvalley.ui.PaintKit.*;
import static snowvalley.ui.RideArt.*;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import snowvalley.core.SleighRecord;
import snowvalley.core.SleighRun;
import snowvalley.core.SleighTrack;

/** 以路程排序的场景。树、路灯、障碍、雪橇和拾取物都投影到同一片雪坡。 */
final class CourseScene {
    private static final int LEFT=-1, RIGHT=1;
    private static final int FENCE=22, SPOOL=23;
    private static final Color HONEY=new Color(0xffdb75), FOAM=new Color(0xdbfaff);
    private final RideArt art;
    private final Slope cam;
    private final ArrayList<Prop> scene=new ArrayList<>();
    private BufferedImage surface;
    private final SceneScale scaler=new SceneScale();
    private SleighRun staged;
    private TrailPixels pixels;
    private SleighRecord pace;
    private final boolean adaptive="auto".equals(System.getProperty("snow.render","auto"));
    private int samples;
    private long frameTime;
    private final double[] wakes=new double[70];
    private final double[] distances=new double[70];
    private int tail;
    private double last=-100,when;
    private SleighRun run;
    private Graphics2D g;

    private static final class Prop {
        final double z,side,h;
        final int kind;
        final boolean mirror;
        Prop(int kind,double z,double x,double h,boolean flip) {
            this.kind=kind;this.z=z;side=x;this.h=h;mirror=flip;
        }
    }

    CourseScene(RideArt art) {
        this.art=art;
        art.prepare();
        cam=new Slope(art);
        resolution("economy".equals(System.getProperty("snow.render"))?450:800);
        Random r=new Random(6134);
        for(int sign:new int[]{LEFT,RIGHT}) {
            for(int z=10;z<=END+110;z+=7+r.nextInt(7)) {
                int index=region(z);
                int kind=index==0&&r.nextDouble()<.36?FESTIVE:index==1&&r.nextDouble()<.42?BIRCH:r.nextInt(2);
                double x=7.8+r.nextDouble()*5.9;
                if(index==2) {
                    x+=10+r.nextDouble()*17;
                    if(r.nextBoolean())continue;
                }
                if((z<55||z>END-84)&&sign>0)continue;
                if(z<37&&sign<0)continue;
                scene.add(new Prop(kind,z,sign*x,6.1+r.nextDouble()*6,r.nextBoolean()));
            }
            for(int z=46;z<=END+100;z+=7+r.nextInt(10)) {
                int kind=r.nextInt(2);
                int index=region(z);
                if(index==1)kind=r.nextDouble()<.13?CLIFF:kind;
                if(index==2)continue;
                scene.add(new Prop(kind,z,sign*(15+r.nextInt(12)),9+r.nextDouble()*11,r.nextBoolean()));
            }
            for(int z=22;z<=END+115;z+=13+r.nextInt(11)) {
                boolean ice=z>=LAKE;
                double height=ice?1.1+r.nextDouble()*1.2:.88+r.nextDouble()*.66;
                double offset=7.02+height*(ice?2.7:3.45)+r.nextDouble()*2.1;
                scene.add(new Prop(ice?SHELF:DRIFT,z,sign*offset,height,r.nextBoolean()));
                if(ice && r.nextInt(3)==0)continue;
                double farHeight=3.6+r.nextDouble()*3.7;
                scene.add(new Prop(ice?SHELF:COPSE,z+7,sign*(16+farHeight*2.55+r.nextDouble()*8),
                        farHeight,r.nextBoolean()));
            }
            for(int z=26;z<WOODS-40;z+=61+r.nextInt(26)) {
                if(z<80)continue;
                scene.add(new Prop(r.nextBoolean()?CHALET:POST,z,sign*(9.4+r.nextDouble()*5),6.3+r.nextDouble(),sign<0));
            }
            for(int z=7;z<END;z+=24) {
                if(division(z)>.05)continue;
                boolean lighthouse=z>=LAKE;
                int kind=lighthouse?(z%4==0?RED_FLAG:BLUE_FLAG):LAMP;
                if(lighthouse && (z/24)%4==0)kind=LAMP;
                if(lighthouse && kind!=LAMP && (z/24)%2==0)kind=RED_FLAG;
                scene.add(new Prop(kind,z,sign*6.97,lighthouse?2.65:3.23,sign>0));
            }
            for(int z=13;z<END-7;z+=7+r.nextInt(12)) {
                if(division(z)>0)continue;
                int kind=region(z)==2?CRYSTAL:STONE;
                scene.add(new Prop(kind,z,sign*(7.8+r.nextDouble()*3),.5+r.nextDouble()*.98,sign<0));
            }
            for(int z=23;z<LAKE;z+=79+r.nextInt(41)) {
                if(division(z)>.05)continue;
                for(int j=0;j<5;j++)scene.add(new Prop(FENCE,z+3*j,sign*6.84,.88,false));
            }
            for(int fork:new int[]{FIRST,SECOND}) {
                for(int j=0;j<7;j++) {
                    int s=fork+4+j*13;
                    scene.add(new Prop(sign<0?LAMP:SIGN,s,sign*6.86,sign<0?3.1:2.54,sign>0));
                }
            }
        }
        for(int fork:new int[]{FIRST,SECOND}) {
            for(int i=0;i<6;i++) {
                scene.add(new Prop(i%2==0?SPRUCE:STONE,fork+12+12*i,0,i%2==0?4.1:1.44,i%2==0));
            }
        }
        scene.add(new Prop(CLOCK,25,-12.35,13.3,false));
        scene.add(new Prop(POST,13,10.42,7.15,false));
        scene.add(new Prop(CHALET,34,10.6,6.9,true));
        scene.add(new Prop(FESTIVE,6,-8.9,7.25,false));
        scene.add(new Prop(SPRUCE,19,7.91,6.32,true));
        scene.add(new Prop(CHALET,13,-14,7,true));
        scene.add(new Prop(LIGHTHOUSE,END+19,11,17.6,false));
        scene.add(new Prop(CHALET,END+12,-10,7.2,true));
        for(int z:new int[]{71,260,507,812,1100,1354,1590,2023,2405})scene.add(new Prop(SPOOL,z,0,6.4,false));
        scene.sort(Comparator.comparingDouble(a->a.z));
    }

    void pace(SleighRecord record) {pace=record;}

    private void resolution(int h) {
        surface=new BufferedImage((int)Math.round(h*Slope.W/(double)Slope.H),h,BufferedImage.TYPE_INT_RGB);
        pixels=new TrailPixels(surface);
        cam.viewport(surface);
    }

    // 仅调节雪景的采样密度。界面仍按窗口的实际分辨率绘制。
    private void measure(long nanos) {
        if(!adaptive||surface.getHeight()<=510)return;
        if(++samples>10)frameTime+=nanos;
        if(samples<35)return;
        if(frameTime>760_000_000L)resolution(surface.getHeight()>620?620:510);
        samples=0;frameTime=0;
    }

    void draw(PaintKit p,SleighRun run,double time,boolean resting) {
        long start=System.nanoTime();
        this.run=run;when=time;
        if(resting && staged==run) {
            scaler.draw(p,surface);
            foreground(p);
            return;
        }
        staged=resting?run:null;
        cam.aim(run);
        g=surface.createGraphics();
        g.scale(surface.getWidth()/(double)Slope.W,surface.getHeight()/(double)Slope.H);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        cam.draw(g);
        distantTrees();
        panoramaGleam();
        drawWorld();
        if(pace!=null&&!resting)paceBird();
        streaks();
        rider(false);
        g.dispose();
        pixels.edges(resting);
        scaler.draw(p,surface);
        foreground(p);
        if(!resting)measure(System.nanoTime()-start);
    }

    private void foreground(PaintKit p) {
        g=(Graphics2D)p.g.create();
        g.translate(-111,0);
        rider(true);
        flakes();
        g.dispose();
    }

    private void distantTrees() {
        int w=860,h=(int)(125-ice(run.distance())*55);
        int x=-(int)(cam.angle*315+Math.sin(run.distance()*.002)*65);
        int y=cam.groundTop-h+12;
        BufferedImage ridge=art.props[RIDGE];
        int opacity=(int)(184-ice(run.distance())*59);
        for(int i=-1;i<=2;i++) {
            pixels.blit(ridge,x+i*(w-102),y,w,h,i%2==0,opacity);
        }
    }

    private void paceBird() {
        double s=pace.distanceAt(run.ticks()),lead=s-run.distance();
        if(lead<.5||lead>82||s>=END)return;
        double x=cam.x(s,pace.xAt(s));
        double y=cam.y(s)-cam.factor(s)*(2.32+.18*Math.sin(when*3.6));
        double alpha=ease((lead-.5)/4.5)*(1-ease((lead-45)/37));
        int w=(int)Math.max(24,cam.factor(s)*1.43);
        for(int i=1;i<12;i++) {
            double d=s-i*.28;
            int tx=(int)cam.x(d,pace.xAt(d)),ty=(int)(cam.y(d)-cam.factor(d)*(2.32+.18*Math.sin(when*3.6-i*.17)));
            int r=Math.max(1,(int)(w*.045*(1-i/12.)));
            g.setColor(new Color(143,255,255,(int)(alpha*(12-i)*17)));
            g.fillOval(tx-r,ty-r,r*2,r*2);
        }
        BufferedImage bird=art.icons[CRANE];
        int h=w*bird.getHeight()/bird.getWidth();
        pixels.blit(bird,(int)x-w/2,(int)y-h/2,w,h,false,(int)(235*alpha));
    }

    private void panoramaGleam() {
        if(run.distance()<LAKE-45)return;
        int intensity=(int)(ease((run.distance()-LAKE+45)/92)*84);
        int column=(int)(780-290*cam.angle);
        for(int k=0;k<19;k++) {
            double s=run.distance()+5+(k*k)/5.;
            int y=(int)cam.y(s);
            int dx=(int)(16*Math.sin(when*1.4+k*42.43));
            int w=(int)(cam.factor(s)*1.72);
            g.setColor(new Color(154,255,220,Math.min(53,intensity/3+k)));
            g.fillOval(column+dx-w,y,w*2,2);
        }
    }

    private void drawWorld() {
        double d=run.distance();
        List<SleighTrack.Item> items=run.track.items;
        int a=items.size()-1,b=scene.size()-1;
        while(a>=0&&items.get(a).s>d+110)a--;
        while(b>=0&&scene.get(b).z>d+165)b--;
        while(a>=0||b>=0) {
            double iz=a<0?-100:items.get(a).s,sz=b<0?-100:scene.get(b).z;
            if(Math.max(iz,sz)<d-3.80)break;
            if(iz>=sz) {
                SleighTrack.Item item=items.get(a--);
                if(!item.visible(run.branches()))continue;
                if(iz<d && item.kind!=Kind.GATE && item.kind!=Kind.RAMP && item.kind!=Kind.FORK)continue;
                if(iz<d-1.3 && item.kind==Kind.RAMP)continue;
                pickup(item);
            } else {
                Prop tree=scene.get(b--);
                if(tree.z>d+106 && tree.kind!=LIGHTHOUSE && tree.kind!=CLIFF)continue;
                if(tree.kind==FENCE) {fence(tree);continue;}
                if(tree.kind==SPOOL) {garland(tree);continue;}
                object(tree.kind,tree.z,tree.side,tree.h,tree.mirror,false);
            }
        }
    }

    private void object(int id,double s,double offset,double height,boolean mirror,boolean onRoad) {
        double f=cam.factor(s);
        int x=(int)Math.round(cam.x(s,offset)), y=(int)Math.round(cam.y(s));
        int h=Math.max(1,(int)Math.round(f*height));
        BufferedImage src=art.prop(id,h);
        int w=Math.max(1,(int)Math.round(h*src.getWidth()/(double)src.getHeight()));
        boolean pole=id==BLUE_FLAG||id==RED_FLAG;
        if(pole)x+=(int)(w*(mirror?-.35:.35));
        if(x+w/2<0||x-w/2>=Slope.W||y<cam.groundTop-37||h<3)return;
        double rel=s-run.distance();
        float alpha=(float)((id==LIGHTHOUSE?1-ease((rel-96)/65):1-ease((rel-58)/47)));
        if(alpha<.01)return;
        if(alpha<.065)return;
        if(id>=RIDGE) {
            pixels.blit(src,x-w/2,y-h+(id==SHELF?h/14:h/10),w,h,mirror,Math.round(255*alpha));
            return;
        }
        Composite old=g.getComposite();
        int baseX=(int)cam.x(s,offset);
        if(h>20) {
            int left=(int)(baseX-(pole?.15:id==LAMP?.28:.48)*w);
            int len=pole?w/3:id==LAMP?w*2/3:w;
            pixels.shadow(left+len/2,y,len+15,Math.max(5,len/5));
            if(id<=FESTIVE||id==LAMP||id==CHALET||id==POST) {
                int q=(int)Math.min(h*.8,5.1*f);
                int half=id==LAMP?w/6:w/4;
                g.setColor(new Color(19,36,82,35));
                g.fillPolygon(new int[]{baseX-half,baseX+half,baseX+q+half,baseX+q-half},
                        new int[]{y,y,y+q/5,y+q/5},4);
            }
            if(id==LAMP)pixels.bloom(baseX,y,h,Math.max(2,h/3));
            if(s>LAKE && (pole||id==CRYSTAL||id==LAMP||id==LIGHTHOUSE||onRoad)) {
                g.setComposite(AlphaComposite.SrcOver.derive(.21f*alpha));
                g.drawImage(src,x+(mirror?1:-1)*w/2,y+h*4/5,mirror?-w:w,-h*4/5,null);
                g.setComposite(old);
            }
        }
        pixels.blit(src,x-w/2,y-h,w,h,mirror,Math.round(255*alpha));
        if(id==LAMP) {
            int lightX=x+(mirror?-1:1)*w/4;
            pixels.bloom(lightX,y-h*66/100,Math.max(14,h*3/5),Math.max(14,h*3/5));
        }
        if(id==LIGHTHOUSE)pixels.bloom(x-w/5,y-h*83/100,h/2,h/2);
        if(id==POST||id==CHALET)pixels.bloom(x,y-h/3,w/2,h/2);
        g.setComposite(old);
    }

    private void fence(Prop t) {
        int x=(int)cam.x(t.z,t.side), y=(int)cam.y(t.z);
        int xx=(int)cam.x(t.z+3,t.side), yy=(int)cam.y(t.z+3);
        int h=(int)(t.h*cam.factor(t.z)), hh=(int)(t.h*cam.factor(t.z+3));
        if((x<0&&xx<0)||(x>Slope.W&&xx>Slope.W)||h<9)return;
        int r=Math.max(1,h/10);
        g.setColor(new Color(0x4c3041));
        g.setStroke(new BasicStroke(Math.max(1,h/8)));
        g.drawLine(x,y-h*3/4,xx,yy-hh*3/4);
        g.drawLine(x,y-h/3,xx,yy-hh/3);
        g.setColor(new Color(0xe8efff));
        g.setStroke(new BasicStroke(Math.max(1,h/18)));
        g.drawLine(x,y-h*4/5,xx,yy-hh*4/5);
        post(x,y,h,r);
        post(xx,yy,hh,Math.max(1,hh/10));
    }

    private void post(int x,int y,int h,int r) {
        g.setColor(new Color(0x513744));g.fillRect(x-r,y-h,2*r,h);
        g.setColor(new Color(0x8c5c41));g.fillRect(x-r,y-h,r,h);
        g.setColor(WHITE);g.fillOval(x-r-1,y-h-r,2*r+2,r*2);
    }

    private void garland(Prop t) {
        int n=(int)cam.factor(t.z);
        if(n<8||t.z<run.distance()+1)return;
        int l=(int)cam.x(t.z,-6.9),r=(int)cam.x(t.z,6.9);
        int bottom=(int)cam.y(t.z);
        int y=bottom-(int)(n*t.h);
        if(y+n*2<0)return;
        g.setColor(new Color(0x3d3240));g.setStroke(new BasicStroke(Math.max(1,n*.11f)));
        g.drawLine(l,bottom,l,y);g.drawLine(r,bottom,r,y);
        Path2D p=new Path2D.Double();
        p.moveTo(l,y);p.quadTo((l+r)*.5,y+2.55*n,r,y);
        g.setStroke(new BasicStroke(Math.max(1,n*.047f)));g.draw(p);
        int bulbs=22;
        for(int i=1;i<bulbs;i++) {
            double a=i/(double)bulbs;
            int x=(int)(l+a*(r-l)),v=y+(int)(5.1*n*a*(1-a));
            int radius=Math.max(1,(int)(n*.075));
            if(i%3==0)pixels.bloom(x,v,radius*7+6,radius*7+6);
            g.setColor(i%4==0?HONEY:WHITE);
            g.fillOval(x-radius,v-radius,radius*2,radius*2);
        }
        Glyph.spark(g,(l+r)/2,y+(int)(1.50*n),Math.max(3,n/3),GOLD);
    }

    private void pickup(SleighTrack.Item item) {
        double s=item.s,dx=item.x;
        int x=(int)Math.round(cam.x(s,dx)),y=(int)Math.round(cam.y(s));
        double f=cam.factor(s);
        switch(item.kind) {
            case FORK:
                object(LAMP,s,-5.95,3.25,false,true);
                object(SIGN,s,5.9,3.18,false,true);break;
            case GATE:
                gate(item,x,y,f);break;
            case STONE:object(STONE,s,dx,1.52,false,true);break;
            case LOG:object(LOG,s,dx,1.39,false,true);break;
            case CRYSTAL:object(CRYSTAL,s,dx,2.09,false,true);break;
            case RAMP:object(RAMP,s,dx,2.13,false,true);break;
            default:
                if(x< -100||x>Slope.W+100)return;
                boolean letter=item.kind==Kind.LETTER;
                if(s-run.distance()>72)return;
                double bob=.076*Math.sin(5.2*when+s*.36);
                int cy=(int)(y-f*(item.height+bob)),r=Math.max(4,(int)(f*(letter?.55:.36)));
                if(ice(s)>.6)pixels.bloom(x,y+r,4*r,2*r);
                g.setColor(new Color(36,50,74,42));g.fillOval(x-r,y-r/5,2*r,r/2+1);
                pixels.bloom(x,cy,5*r+5,5*r+5);
                if(letter) {
                    int size=Math.max(20,(int)(f*1.92));
                    int h=size*4/5;
                    pixels.bloom(x,cy,2*size,2*size);
                    pixels.blit(art.icons[LETTER],x-size/2,cy-h/2,size,h,false,255);
                    Glyph.spark(g,x+size/3,cy-h/2,Math.max(4,r/3),WHITE);
                } else {
                    int w=Math.max(8,(int)((1.94+.22*Math.sin(when*4+s))*r));
                    pixels.blit(art.icons[STAR],x-w/2,cy-r-3,w,2*r+6,false,255);
                    if(r>15)Glyph.spark(g,x,cy,r/3,WHITE);
                }
        }
    }

    private void gate(SleighTrack.Item item,int x,int y,double scale) {
        double s=item.s;
        if(s==118 || s==921 || s==2355) {
            object(ARCH,s,item.x,6.6,false,true);
            pixels.bloom(x,y-(int)(scale*4.23),(int)(scale*2.1),(int)(scale*2.1));
            return;
        }
        int left=(int)cam.x(s,item.x-2.13),right=(int)cam.x(s,item.x+2.13);
        int sy=(int)(y-scale*3.38);
        int line=Math.max(1,(int)(scale*.054));
        g.setStroke(new BasicStroke(line));g.setColor(new Color(0x6c4841));
        g.drawLine(left,sy,left,y);g.drawLine(right,sy,right,y);
        for(int side:new int[]{-1,1}) {
            int cx=side<0?left:right;
            int yy=sy+(int)(scale*.48);
            int span=(int)(scale*.52);
            g.setColor(new Color(0xbe392b));
            g.fillPolygon(new int[]{cx,cx+side*span,cx+side*span,cx},
                    new int[]{yy,yy+line,yy+3*span,yy+3*span-line},4);
            Glyph.spark(g,cx+side*span/2,yy+span,Math.max(2,span/3),WHITE);
            pixels.bloom(cx,sy,16+span*3,16+span*3);
            Glyph.spark(g,cx,sy,Math.max(3,span/3),WHITE);
        }
        g.setColor(new Color(254,217,117,157));
        g.setStroke(new BasicStroke(Math.max(1,line*.8f)));
        g.drawLine(left,y,right,y);
        for(int i=1;i<14;i++) {
            int cx=left+(right-left)*i/14;
            int cy=sy+(int)(scale*.32*Math.sin(i*Math.PI/14));
            int r=Math.max(1,(int)(scale*.039));
            g.setColor(GOLD);g.fillOval(cx-r,cy-r,r*2,r*2);
        }
    }

    private void streaks() {
        double d=run.distance();
        if(d<last||d-last>5) {java.util.Arrays.fill(distances,-100);tail=0;}
        if(d-last>.22||d<last) {
            tail=(tail+1)%wakes.length;distances[tail]=d;wakes[tail]=run.x();last=d;
        }
        if(d<.5)return;
        int x=(int)cam.playerX,y=(int)cam.y(d);
        boolean dash=run.boost()>0;
        for(int j=0;j<15;j++) {
            int k=(tail-j+wakes.length)%wakes.length;
            if(d-distances[k]>4.6||distances[k]<.1)break;
            double z=distances[k];
            int xx=(int)cam.x(z,wakes[k]),yy=(int)cam.y(z);
            if(yy>900||run.height()>.25)break;
            g.setStroke(new BasicStroke(6+j*.20f));
            g.setColor(dash?new Color(255,221,104,142):new Color(18,58,113,97));
            for(int side:new int[]{-1,1}) {
                int gap=(int)(cam.factor(z)*.55);
                g.drawLine(x+side*(int)((gap+42)*.5),y,xx+side*gap,yy);
            }
            x=xx;y=yy;
        }
    }

    private void rider(boolean foreground) {
        double d=run.distance(),lean=run.lean(),t=when;
        int x=(int)cam.playerX,fy=(int)cam.y(d);
        double speed=run.speed(), air=run.height();
        int y=(int)(fy-air*cam.factor(d)+Math.sin(d*1.2)*.88+Math.sin(t*3.6)*.98);
        double thump=run.landed();
        if(thump<.24)y+=(int)(Math.sin(Math.PI*thump/.24)*4);
        int tilt=Math.abs(lean)>.67?2:Math.abs(lean)>.25?1:0;
        boolean left=lean<0&&tilt>0;
        BufferedImage frame=art.sleigh[(left?3:0)+tilt];
        int h=tilt==0?194:tilt==1?190:180;
        int w=(int)Math.round((double)h*frame.getWidth()/frame.getHeight());
        int base=tilt==0?23:tilt==1?8:-5;
        int shift=left?(tilt==2?-31:-18):-base;
        boolean boost=run.boost()>0;
        if(!foreground) {
            for(int k=0;k<6;k++) {
                double a=1-k*.099;
                int width=(int)(w*a+air*11);
                g.setColor(new Color(10,24,56,Math.max(9,36-(int)(air*7))));
                g.fillOval(x-width/2,fy-9-k*2,width,(int)(29*a));
            }
            if(ice(d)>.37) {
                g.setComposite(AlphaComposite.SrcOver.derive(.27f));
                g.drawImage(frame,x+shift-w/2,fy+3+(int)(air*30)+h*4/5,w,-h*4/5,null);
                g.setComposite(AlphaComposite.SrcOver);
            }
            if(boost||run.spring()>.1) {
                WinterLight.glow(g,x,y-44,332,254,boost);
                for(int side:new int[]{-1,1}) {
                    int tx=x+44*side;
                    g.setPaint(new GradientPaint(tx,y,GOLD,tx,800,alpha(GOLD,0)));
                    g.fillPolygon(new int[]{tx-9,tx+9,tx+side*62-(int)(lean*160)},
                            new int[]{y-17,y-17,862},3);
                }
            }
            return;
        }
        AffineTransform old=g.getTransform();
        g.rotate(lean*.104+Math.sin((.78-run.impact())*64)*run.impact()*.082,x,y-35);
        g.drawImage(frame,x+shift-w/2,y-h,w,h,null);
        g.setTransform(old);
        int amount=boost?35:20;
        for(int i=0;i<amount*2;i++) {
            double a=(t*(thump<.32?2.98:2.23)+i*.618033)%1;
            int sign=(i%2)*2-1;
            int sx=(int)(x+sign*(37+a*(46+i%40))-lean*a*141);
            int sy=(int)(y+(.5+a)*a*84-Math.sin(a*Math.PI)*(i%31+12));
            int r=1+(int)(a*(i%6+3));
            if(speed<.05 || air>.16 && !boost)break;
            int opacity=(int)(clamp(speed/12,0,1)*197*(1-a));
            g.setColor(alpha(boost?GOLD:FOAM,opacity));
            if(boost&&i%4==0)Glyph.spark(g,sx,sy,r+3,alpha(GOLD,opacity));
            else g.fillOval(sx,sy,r,r);
        }
        if(run.pulse()<.24) {
            int r=(int)(25+run.pulse()*114);
            for(int i=0;i<7;i++) {
                double angle=i*Math.PI*2/7;
                Glyph.spark(g,x+(int)(Math.cos(angle)*r),y-98+(int)(Math.sin(angle)*r),4,
                        alpha(GOLD,(int)(236*(1-run.pulse()/.24))));
            }
        }
    }

    private void flakes() {
        double d=run.distance();
        for(int i=0;i<71;i++) {
            double age=(i*.7137+when*.079+d*(.005+i%4*.003))%1;
            double ratio=.04+age*age*1.31;
            int x=(int)(Slope.MID+(1037*Math.sin(17.35*i)-cam.angle*253)*ratio);
            int y=(int)(cam.horizon+(589*Math.cos(i*31.21)+83)*ratio);
            if(x<0||y<0||x>=Slope.W||y>=800)continue;
            int alpha=(int)(174*Math.sin(age*Math.PI));
            int r=(int)(1+ratio*2.25);
            g.setColor(new Color(240,250,255,alpha));
            if(run.boost()>.01 || run.speed()>23) {
                g.setStroke(new BasicStroke(Math.max(1,r*.48f)));
                g.drawLine(x,y,x+(int)((x-Slope.MID)*.026*ratio),y+(int)((y-cam.horizon)*.026*ratio));
            } else g.fillOval(x,y,r,r);
        }
    }
}
