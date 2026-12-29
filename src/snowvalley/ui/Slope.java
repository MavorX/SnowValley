package snowvalley.ui;

import static snowvalley.core.SleighTrack.*;
import static snowvalley.ui.RideArt.*;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

import snowvalley.core.SleighRun;

/** 摄像机跟随路面切线。逐行反求坡面交点，再用世界坐标采样积雪或冰面。 */
final class Slope {
    static final int W=1422,H=800, MID=W/2;
    static final double BACK=8.65;
    private int[] pixels;
    private int width,height;
    private double scale;
    private final int[] roadLine=new int[TILE],edgeLine=new int[TILE];
    private final double[] heights=new double[END+270],axis=new double[END+270];
    private final RideArt art;
    private static final int[] FOG={0x6e8acd,0x718fd2,0x729ec8};
    double distance,angle,focal,origin,horizon,level,cameraX,playerX;
    int groundTop;

    Slope(RideArt art) {
        this.art=art;
        for(int i=0;i<axis.length;i++) {
            axis[i]=center(i-20);
            heights[i]=altitude(i-20)*.68;
        }
    }

    void viewport(BufferedImage target) {
        pixels=((DataBufferInt)target.getRaster().getDataBuffer()).getData();
        width=target.getWidth();height=target.getHeight();
        scale=height/(double)H;
    }

    private static double between(double[] arr,double s) {
        double j=clamp(s+20,0,arr.length-1.001);
        int i=(int)j;
        return arr[i]+(arr[i+1]-arr[i])*(j-i);
    }

    double cx(double s) {return between(axis,s);}
    double terrain(double s) {return between(heights,s);}
    double factor(double s) {return focal/Math.max(1.25,s-origin);}
    double x(double s,double offset) {
        return MID+(cx(s)+offset-cameraX-(s-distance)*angle)*factor(s);
    }
    double y(double s) {return horizon+(level-terrain(s))*factor(s);}

    void aim(SleighRun run) {
        distance=run.distance();origin=distance-BACK;
        double boost=ease((run.speed()-21)/10);
        focal=706-52*boost;
        angle=(cx(distance+19)-cx(distance-4))/23+run.lean()*.041;
        double follow=run.x()*.36;
        cameraX=cx(distance)+follow;
        horizon=290+clamp((terrain(distance+21)-terrain(distance-5))*13,-42,42)-run.height()*4;
        level=terrain(distance)+(653-horizon)*BACK/focal+run.height()*.42;
        playerX=x(distance,run.x());
    }

    void draw(Graphics2D g) {
        double wood=ease((distance-WOODS+140)/225);
        double lake=ease((distance-LAKE+125)/193);
        int off=(int)Math.round((W-SKY_W)*.50-clamp(angle*219,-190,190));
        int top=(int)Math.round(horizon-SKY_H+52);
        int a=wood<1?0:1;
        double mix=wood<1?wood:lake;
        if(mix<1)g.drawImage(art.sky[a],off,top,null);
        if(mix>0) {
            Composite old=g.getComposite();
            if(mix<1)g.setComposite(AlphaComposite.SrcOver.derive((float)mix));
            g.drawImage(art.sky[a+1],off,top,null);g.setComposite(old);
        }
        int fog=blend(FOG[a],FOG[a+1],(int)(mix*256));
        double near=origin+2.84;
        double bottom=y(near);
        int line=height-1;
        while(near<=distance+173 && line>1) {
            double far=near+Math.max(.18,(near-origin)*.035);
            double upper=y(far);
            while(line>=upper*scale && line>0 && upper<bottom) {
                double k=(bottom-line/scale)/(bottom-upper);
                row(line,near+(far-near)*k,fog);
                line--;
            }
            near=far;bottom=upper;
        }
        groundTop=(int)Math.round((line+1)/scale);
    }

    static int blend(int c,int d,int level) {
        int f=256-level;
        return (((c&0xff00ff)*f+(d&0xff00ff)*level)&0xff00ff00 |
                ((c&0x00ff00)*f+(d&0x00ff00)*level)&0x00ff0000)>>>8;
    }

    private void row(int row,double s,int fog) {
        double px=factor(s)*scale, center=x(s,0)*scale;
        double edge=HALF+.05*Math.sin(s*.72)+.14*Math.sin(s*.237);
        double divide=division(s);
        int i0=(int)clamp(center-px*edge,0,width), i1=(int)clamp(center+px*edge,0,width);
        int index=row*width;
        int stage=region(s);
        double glow=ice(s);
        double z=s-distance;
        int haze=(int)(ease((z-16)/95)*252);
        int[] verge=art.verge[stage];
        int[] surface=stage==2?art.ice:art.snow[stage];
        double v=-s*27;
        int floor=(int)Math.floor(v);
        int tv=(floor&511)<<9, ty=((floor+1)&511)<<9;
        int frac=(int)((v-floor)*256);
        int start=(int)((9.0-center*27/px)*65536);
        int step=(int)(27/px*65536);
        int shade=(int)(31+15*Math.sin(s*.077)+13*Math.sin(s*.225));
        if(stage==0)shade/=2;
        int color=stage==0?0x343560:0x082657;
        int innerGlow=(int)(divide*1.04*px);
        int a=(int)center-innerGlow,b=(int)center+innerGlow;
        int r1=Math.max(1,(int)(px*.045));
        double wave=Math.sin(s*.079)*.37;
        int groove0=(int)(center+px*(wave-2.64)),groove1=(int)(center+px*(wave+2.95));
        int fogTone=blend(color,fog,Math.min(256,(int)(haze*256.0/(haze+shade+1))));
        int amount=Math.min(256,haze+shade*(256-haze)/256);
        int shine=(int)(clamp(1-(z-6)/110,0,1)*36);
        // 先做纵向过滤和雾色，再横向取样。每行最多处理两组 512 色，不在像素内计算弯道。
        int t=(int)(glow*256);
        for(int j=0;j<TILE;j++) {
            int c=blend(surface[tv+j],surface[ty+j],frac);
            if(t>0&&t<256) {
                int a0=blend(art.snow[1][tv+j],art.snow[1][ty+j],frac);
                int b0=blend(art.ice[tv+j],art.ice[ty+j],frac);
                c=blend(a0,b0,t);
            }
            roadLine[j]=blend(c,fogTone,amount);
            edgeLine[j]=blend(blend(verge[tv+j],verge[ty+j],frac),fogTone,amount);
        }
        boolean smooth=px>21;
        span(index,0,i0,start,step,edgeLine,smooth);
        span(index,i0,i1,start,step,roadLine,smooth);
        span(index,i1,width,start,step,edgeLine,smooth);
        if(innerGlow>0) {
            int lo=Math.max(0,a),hi=Math.min(width,b),shadeMix=(int)(divide*95);
            for(int i=lo;i<hi;i++) {
                int c=edgeLine[((start+i*step)>>16)&511];
                pixels[index+i]=blend(c,0x415178,shadeMix);
            }
        }
        if(i1>i0&&shine>0) {
            groove(index,groove0,r1,shine);
            groove(index,groove1,r1,shine);
        }
        if(i1>i0) {
            int r=Math.max(1,(int)(px*.087));
            if(i0>0)rim(index,i0,r,shine);
            if(i1<width)rim(index,i1,r,shine);
        }
    }

    private void span(int index,int from,int to,int start,int step,int[] tex,boolean smooth) {
        int q=start+from*step;
        if(smooth) {
            for(int x=from;x<to;x++,q+=step) {
                int i=(q>>16)&511;
                pixels[index+x]=blend(tex[i],tex[(i+1)&511],(q>>8)&255);
            }
        } else {
            for(int x=from;x<to;x++,q+=step)pixels[index+x]=tex[(q>>16)&511];
        }
    }

    private void groove(int row,int pos,int radius,int alpha) {
        for(int i=Math.max(pos-radius,0);i<Math.min(pos+radius,width);i++)
            pixels[row+i]=blend(pixels[row+i],0x303559,alpha);
    }

    private void rim(int row,int pos,int radius,int alpha) {
        for(int i=Math.max(pos-radius,0);i<Math.min(pos+radius,width);i++)
            pixels[row+i]=blend(pixels[row+i],0xf4f9ff,alpha*2);
    }
}
