package snowvalley.core;

import java.util.Arrays;
import static snowvalley.core.SleighRun.SAMPLE;
import static snowvalley.core.SleighRun.STEP;
import static snowvalley.core.SleighTrack.END;
import static snowvalley.core.SleighTrack.HALF;

/** 按等距路标记录最佳一趟的通过时间和横向位置。纸鹤跟随旧路线，不参与碰撞。 */
public final class SleighRecord {
    private final int[] ticks,lanes;

    SleighRecord(int[] ticks,int[] lanes) {
        this.ticks=ticks.clone();
        this.lanes=lanes.clone();
    }

    public double distanceAt(int time) {
        if(time<=0)return 0;
        if(time>=ticks[ticks.length-1])return END;
        int k=Arrays.binarySearch(ticks,time);
        if(k>=0)return k*SAMPLE;
        int i=-k-2;
        return SAMPLE*(i+(time-ticks[i])/(double)(ticks[i+1]-ticks[i]));
    }

    public double xAt(double distance) {return interpolate(lanes,distance)*.01;}

    public double gap(SleighRun current) {
        return STEP*(current.ticks()-interpolate(ticks,current.distance()));
    }

    private static double interpolate(int[] values,double distance) {
        double u=SleighTrack.clamp(distance/SAMPLE,0,values.length-1);
        int i=Math.min(values.length-2,(int)u);
        return values[i]+(u-i)*(values[i+1]-values[i]);
    }

    String encode() {
        StringBuilder b=new StringBuilder();
        for(int k=1;k<ticks.length;k++)b.append(ticks[k]).append(',').append(lanes[k]).append(',');
        return b.toString();
    }

    static SleighRecord decode(String value,int total) {
        if(value==null||value.length()>12000||total<=0)return null;
        String[] fields=value.split(",");
        if(fields.length!=2*(END/SAMPLE))return null;
        int[] times=new int[END/SAMPLE+1], positions=new int[times.length];
        try {
            for(int i=1;i<times.length;i++) {
                times[i]=Integer.parseInt(fields[2*i-2]);
                positions[i]=Integer.parseInt(fields[2*i-1]);
                if(times[i]<=times[i-1]||Math.abs((long)positions[i])>HALF*100)return null;
            }
        } catch(NumberFormatException ex) {return null;}
        return times[times.length-1]==total?new SleighRecord(times,positions):null;
    }
}
