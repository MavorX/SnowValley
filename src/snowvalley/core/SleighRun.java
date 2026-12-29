package snowvalley.core;

import static snowvalley.core.SleighTrack.*;

import java.util.Locale;

/** 以每秒 120 步推进；计时、弯道、落地和碰撞都与屏幕帧率无关。 */
public final class SleighRun {
    public static final double STEP=1.0/120, CHARGE=50;
    public static final int PICKUP=1, BUMP=2, TAKEOFF=4, LAND=8, SURGE=16, MAIL=32, CHIME=64;
    private static final double GRAVITY=16.8;
    static final int SAMPLE=6;
    public final SleighTrack track;
    private final int[] trace=new int[END/SAMPLE+1];
    private final int[] lanes=new int[trace.length];
    private int cursor,ticks,points,chain,peak,stars,letters,avoided,bumps,passes,branches,events;
    private double s,x,speed=7.5,vx,height,vy,lean,energy=26,buffer,boost,spring,impact,turbo,drift,comboLife;
    private double launch,popAt=-100,burstAt=-100,landingAt=-100,remainder;
    private int popupPoints;
    private String popup="";
    private double quiet;
    private boolean airTrick,offPiste;

    public SleighRun(SleighTrack course) {track=course;}

    public double distance() {return s;}
    public double x() {return x;}
    public double speed() {return speed;}
    public double lean() {return lean;}
    public double lateral() {return vx;}
    public double height() {return height;}
    public double lift() {return vy;}
    public int ticks() {return ticks;}
    public double clock() {return ticks*STEP;}
    public double boost() {return boost;}
    public double energy() {return energy;}
    public double impact() {return impact;}
    public double spring() {return spring;}
    public double drift() {return drift;}
    public double pulse() {return clock()-burstAt;}
    public double landed() {return clock()-landingAt;}
    public double comboLife() {return comboLife;}
    public int cursor() {return cursor;}
    public int branches() {return branches;}
    public int stars() {return stars;}
    public int peak() {return peak;}
    public int combo() {return chain;}
    public int letters() {return Integer.bitCount(letters);}
    public boolean letter(int i) {return (letters&(1<<i))!=0;}
    public int passes() {return passes;}
    public int fallen() {return bumps;}
    public int dodges() {return avoided;}
    public int points() {return points;}
    public int multiplier() {return 1+Math.min(4,chain/7);}
    public double popupAge() {return clock()-popAt;}
    public String popup() {return popup;}
    public int bonus() {return popupPoints;}
    public boolean finished() {return s>=END;}
    public boolean banked() {return offPiste;}
    public boolean waiting() {return quiet>5.5&&speed<4;}
    public int timeBonus() {return (int)Math.max(0,Math.round((165-clock())*35));}
    public int total() {return points+(finished()?timeBonus():0);}
    public int rating() {return !finished()?0:1+(letters()==3?1:0)+(clock()<=120?1:0);}
    public int shortcuts() {return ((branches&3)==2?1:0)+((branches>>2)==2?1:0);}
    public int takeEvents() {int e=events;events=0;return e;}
    public boolean ground() {return height==0&&vy==0;}

    public void jump() { if(!finished()) {buffer=.16;quiet=0;} }
    public boolean dash() {
        if(finished() || boost>0) {return false;}
        quiet=0;
        if(energy<CHARGE) {say("再拾几颗星光",0);return false;}
        energy-=CHARGE;boost=2.05;
        speed=Math.max(speed,22.5);
        events|=SURGE;
        say("踏风冲刺",0);
        return true;
    }

    /** 鼠标以雪道横向位置为目标；键盘直接控制侧向速度。 */
    public double steerTo(double target) {
        double diff=clamp(target,-5.3,5.3)-x;
        return clamp(diff*.69-vx*(.064+.066*ice(s)),-1,1);
    }

    public void advance(double seconds,double steering) {
        if(!Double.isFinite(seconds)||!Double.isFinite(steering)||seconds<=0||finished())return;
        remainder+=Math.min(.25,seconds);
        while(remainder+1e-10>=STEP && !finished()) {
            remainder-=STEP;
            integrate(clamp(steering,-1,1));
        }
        if(Math.abs(remainder)<1e-10)remainder=0;
    }

    private void integrate(double steering) {
        if(waiting()&&ground()&&Math.abs(steering)<=.05) {speed=0;return;}
        ticks++;
        double ice=ice(s);
        boost=Math.max(0,boost-STEP);turbo=Math.max(0,turbo-STEP);
        impact=Math.max(0,impact-STEP);
        spring=Math.max(0,spring-STEP);
        if(Math.abs(steering)>.05) {quiet=0;} else {quiet+=STEP;}
        if(comboLife>0) {
            comboLife=Math.max(0,comboLife-STEP);
            if(comboLife==0)chain=0;
        }
        if(buffer>0&&ground()) {launch(8.55);buffer=0;}
        buffer=Math.max(0,buffer-STEP);
        if(!ground()) {
            height+=vy*STEP-.5*GRAVITY*STEP*STEP;
            vy-=GRAVITY*STEP;
            if(height<=0&&vy<=0) {
                height=0;vy=0;landingAt=clock();
                events|=LAND;
                if(airTrick) {
                    double flight=s-launch;
                    int reward=15+(int)flight*3;
                    add(reward);say("飞跃 "+(int)Math.round(flight)+" 米",reward);
                    turbo=Math.max(turbo,.48);
                }
                airTrick=false;
            }
        }
        double turn=bend(s);
        double control=ground()?1:.73;
        double traction=(9.3-4.25*ice)*control;
        double target=steering*(8.75+ice*.65);
        double push=clamp(-turn*speed*speed*.60,-6.4,6.4);
        vx+=(traction*(target-vx)+push)*STEP;
        x+=vx*STEP;
        if(Math.abs(x)>HALF-.15) {
            x=Math.copySign(HALF-.15,x);
            if(vx*x>0)vx=0;
        }
        int chosen=(branches>>(s>1100?2:0))&3;
        double split=division(s);
        if(split>0&&chosen!=0) {
            double dir=chosen==1?-1:1;
            if(dir*x<split*1.40) {x=dir*split*1.40;if(vx*dir<0)vx=0;}
        }
        lean+=(clamp(.74*vx/9+.18*steering+turn*8,-1,1)-lean)*STEP*8;
        offPiste=ground() && Math.abs(x)>5.53;
        double targetSpeed=(18.1+ice*1.88+Math.min(2.2,.13*chain)+1.0*Math.sin(s*.021));
        if(boost>0)targetSpeed=31.0;
        else if(turbo>0)targetSpeed=26.7;
        if(impact>0)targetSpeed=8;
        if(offPiste)targetSpeed*=.52;
        // 放下操作后会自然滑停；没有倒计时扣分，随时可重新出发。
        if(quiet>5.5)targetSpeed=0;
        speed+=(targetSpeed-speed)*(1-Math.exp(-(targetSpeed>speed?1.85:2.75)*STEP));
        if(speed<.035&&targetSpeed==0)speed=0;
        if(ground()&&!offPiste&&Math.abs(vx)>3 && Math.abs(turn)>.003 && turn*vx>0 && speed>14) {
            drift+=STEP;
            if(drift>=.25) {energy=Math.min(100,energy+STEP*14);}
        } else {
            if(drift>.42&&impact==0) {
                int value=(int)Math.round(65*drift);
                add(value);say("压弯蓄能",value);
            }
            drift=0;
        }
        double was=s;
        // 右侧沿直线飞跨弯道。把行进距离映射回两条路共用的里程标。
        double pathScale=chosen==2?1+.32*split:1;
        s=Math.min(END,s+speed*STEP*pathScale);
        int marker=(int)(s/SAMPLE);
        if(marker!=(int)(was/SAMPLE)) {
            trace[marker]=ticks;
            lanes[marker]=(int)Math.round(x*100);
        }
        while(cursor<track.items.size() && track.items.get(cursor).s<=s) {
            Item item=track.items.get(cursor++);
            if(item.visible(branches))cross(item);
        }
    }

    private void launch(double velocity) {
        vy=velocity;height=0;launch=s;events|=TAKEOFF;
    }
    private void add(int n) {points+=n;}
    private void say(String message,int points) {popup=message;popupPoints=points;popAt=clock();}
    private void combo(int amount) {
        chain++;peak=Math.max(peak,chain);comboLife=3.40;
        energy=Math.min(100,energy+(boost>0?amount*.18:amount));
    }
    private void cross(Item item) {
        double miss=Math.abs(x-item.x);
        switch(item.kind) {
            case FORK:
                boolean fast=x>.18;
                branches|=(fast?2:1)<<(item.value*2);
                x=fast?Math.max(x,1.35):Math.min(x,-1.35);
                if(fast) {say("飞跃近道",0);}
                else {say("沿灯道前行",0);}
                break;
            case RAMP:
                if(miss<=item.radius) {
                    if(item.value==1) {
                        launch(11.8);turbo=3.65;speed=Math.max(speed,26);
                    } else if(height<1.35) {
                        launch(10.3);turbo=Math.max(turbo,1.25);speed=Math.max(speed,21.7);
                    }
                    airTrick=true; spring=.74;
                }
                break;
            case GATE:
                if(miss<=item.radius) {
                    passes++; combo(12);
                    int reward=miss<.78?175:100;
                    add(reward);say(miss<.78?"正中灯门":"穿过灯门",reward);
                    turbo=Math.max(turbo,1.15);events|=CHIME;
                }
                break;
            case LETTER:
                if(miss<=item.radius+(boost>0?.55:0)) {
                    letters|=1<<item.value;combo(24);
                    add(500);say("捎上来信   "+letters()+" / 3",500);events|=MAIL;
                }
                break;
            case STAR:
                if(miss<=(boost>0?3.5:item.radius)
                        && (item.value==0 || height>.55 || boost>0)) {
                    combo(4);stars++;burstAt=clock();events|=PICKUP;
                    add((item.value==1?24:15)*multiplier());
                    if(item.value==1 && !ground())airTrick=true;
                }
                break;
            default:
                if(miss<=item.radius) {
                    if(height>=item.height || boost>0) {
                        avoided++;combo(7);
                        if(height>0)airTrick=true;
                        add(100);say(boost>0?"破风穿越":"越过障碍",100);
                        events|=CHIME;
                    } else if(impact==0) {
                        bumps++;impact=.78;speed=Math.max(4,speed*.44);
                        vx+=(x>=item.x?1:-1)*3;
                        chain=0;comboLife=0;turbo=0;
                        say("碰到障碍，速度降低",0);events|=BUMP;
                    }
                } else if(miss<item.radius+.75 && height<1.2) {
                    avoided++;combo(11);add(125);say("擦身而过",125);events|=CHIME;
                }
                break;
        }
    }

    public static String time(double seconds) {
        int hundredths=(int)Math.round(seconds*100);
        return String.format(Locale.ROOT,"%02d:%02d.%02d",hundredths/6000,hundredths/100%60,hundredths%100);
    }

    SleighRecord record() {return new SleighRecord(trace,lanes);}

    /** 雪橇和老版寻宝的进度分开。存储动力学状态和已通过的分段时间，不写入任何屏幕对象。 */
    public String snapshot() {
        StringBuilder b=new StringBuilder("2");
        int[] whole={ticks,points,chain,peak,stars,letters,avoided,bumps,passes,branches};
        for(int i:whole)b.append(',').append(i);
        double[] values={s,x,speed,vx,height,vy,lean,energy,boost,spring,impact,turbo,drift,comboLife,launch,quiet,buffer,remainder};
        for(double d:values)b.append(',').append(d);
        b.append(',').append(airTrick?1:0);
        for(int i=1;i<=s/SAMPLE;i++)b.append(',').append(trace[i]).append(',').append(lanes[i]);
        return b.toString();
    }

    public static SleighRun restore(SleighTrack course,String value) {
        if(value==null||value.length()>12000)return null;
        String[] f=value.split(",",-1);
        if(f.length<30 || !"2".equals(f[0]))return null;
        try {
            SleighRun a=new SleighRun(course);
            int[] ints=new int[10];
            for(int i=0;i<10;i++) {
                ints[i]=Integer.parseInt(f[i+1]);
                if(ints[i]<0||ints[i]>100000000)return null;
            }
            a.ticks=ints[0];a.points=ints[1];a.chain=ints[2];a.peak=ints[3];a.stars=ints[4];
            a.letters=ints[5];a.avoided=ints[6];a.bumps=ints[7];a.passes=ints[8];a.branches=ints[9];
            double[] v=new double[18];
            for(int i=0;i<v.length;i++) {
                v[i]=Double.parseDouble(f[11+i]);
                if(!Double.isFinite(v[i])||Math.abs(v[i])>5000)return null;
            }
            a.s=v[0];a.x=v[1];a.speed=v[2];a.vx=v[3];a.height=v[4];a.vy=v[5];a.lean=v[6];
            a.energy=v[7];a.boost=v[8];a.spring=v[9];a.impact=v[10];a.turbo=v[11];a.drift=v[12];
            a.comboLife=v[13];a.launch=v[14];a.quiet=v[15];a.buffer=v[16];a.remainder=v[17];
            if(!"0".equals(f[29])&&!"1".equals(f[29]))return null;
            a.airTrick="1".equals(f[29]);
            if(a.s<0||a.s>=END||Math.abs(a.x)>HALF||a.speed<0||a.speed>32||Math.abs(a.vx)>18
                    ||a.height<0||a.height>6||Math.abs(a.vy)>15||a.energy<0||a.energy>100
                    ||Math.abs(a.lean)>1.01||a.letters>7||a.branches>10||a.chain>a.peak
                    ||a.boost<0||a.boost>2.06||a.spring<0||a.spring>.75||a.impact<0||a.impact>.79
                    ||a.turbo<0||a.turbo>3.66||a.drift<0||a.comboLife<0||a.comboLife>3.41
                    ||a.quiet<0||a.buffer<0||a.buffer>.17||a.remainder< -1e-9||a.remainder>STEP
                    ||f.length!=30+2*(int)(a.s/SAMPLE))return null;
            int first=a.branches&3,second=a.branches>>2;
            if(first>2 || (first==0)!=(a.s<FIRST) || (second==0)!=(a.s<SECOND))return null;
            a.offPiste=a.ground()&&Math.abs(a.x)>5.53;
            for(int k=1;k<=a.s/SAMPLE;k++){
                a.trace[k]=Integer.parseInt(f[28+2*k]);
                a.lanes[k]=Integer.parseInt(f[29+2*k]);
                if(Math.abs((long)a.lanes[k])>650)return null;
                if(a.trace[k]<=a.trace[k-1]||a.trace[k]>a.ticks)return null;
            }
            while(a.cursor<course.items.size()&&course.items.get(a.cursor).s<=a.s)a.cursor++;
            return a;
        } catch(NumberFormatException ex) {return null;}
    }
}
