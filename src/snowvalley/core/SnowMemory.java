package snowvalley.core;

import java.util.ArrayList;
import java.util.List;
import static snowvalley.core.PassMap.*;
import static snowvalley.core.RescueNight.*;

/**
 * 每次折返只新增一条操作记录。最初那支队伍始终执行原来的输入，后来的队伍在选定的一刻加入。
 * 所有队伍共享当下的地图与居民。没有重放获救事件，也没有为旧行动预留积分。
 */
public final class SnowMemory {
    public static final int ECHOES=2;
    public static final int MOVE=0, WALK=1, SEND=2, FETCH=3, RECALL=4, FIRE=5, ROPE=6,
            SPRINT=7, HOME=8, RIDE=9, ASSIST=10;
    private static final int MAX_TICKS=FPS*260;
    private static final int MAX_ACTIONS=6500;
    private static final class Action {
        final int tick,kind,arg;
        Action(int tick,int kind,int arg){this.tick=tick;this.kind=kind;this.arg=arg;}
    }

    public static final class Track {
        private final List<Action> commands=new ArrayList<>();
        public final int start;
        private int end=MAX_TICKS;
        private final float[] fx=new float[MAX_TICKS+1],fy=new float[MAX_TICKS+1];
        private final boolean[] foot=new boolean[MAX_TICKS+1];

        Track(int start){this.start=start;}
        public int end(){return end;}
        public double x(int t){return fx[t];}
        public double y(int t){return fy[t];}
        public boolean grounded(int t){return foot[t];}
        private void mark(int t,Patrol actor) {
            fx[t]=(float)actor.x();fy[t]=(float)actor.y();foot[t]=!actor.onLine();
        }
    }

    private final Track[] tracks=new Track[ECHOES+1];
    private final int[] read=new int[ECHOES+1],previewRead=new int[ECHOES+1];
    private RescueNight scene,preview;
    private int active,actionCount;
    private double remainder;

    public SnowMemory(int mission) {
        tracks[0]=new Track(0);
        scene=new RescueNight(mission);
        tracks[0].mark(0,scene.player().self);
    }

    public RescueNight world(){return scene;}
    public int count(){return active;}
    public Track current(){return tracks[active];}
    public Track track(int i){return tracks[i];}
    public int earliest(){return current().start;}
    public int latest(){return scene.ticks()-FPS*2;}
    public boolean canRewind(){return active<ECHOES&&latest()>=earliest();}

    public int anchor(int proposed) {
        if(!canRewind())return -1;
        int t=Math.max(earliest(),Math.min(latest(),proposed));
        while(t>earliest()&&!current().grounded(t))t--;
        return t;
    }

    /** 地图上的脚印也是时间轴。重叠时优先选接近滑块的那个时刻。 */
    public int footprint(double x,double y,int preferred,double radius) {
        if(!canRewind())return -1;
        int at=-1;
        double min=Double.MAX_VALUE;
        for(int t=earliest();t<=latest();t++) {
            double dx=x-current().x(t),dy=y-current().y(t),d=dx*dx+dy*dy;
            if(!current().grounded(t)||d>radius*radius)continue;
            double cost=d+Math.abs(t-preferred)*.00012;
            if(cost<min){min=cost;at=t;}
        }
        return at;
    }

    public boolean rewind(int tick) {
        int to=anchor(tick);
        if(to<0)return false;
        current().end=scene.ticks();
        tracks[++active]=new Track(to);
        rebuild(to);
        scene.say("时间已分开   ·   刚才的你会继续行动",3.6);
        return true;
    }

    private void rebuild(int tick) {
        int mission=scene.map.mission;
        scene=new RescueNight(mission);
        java.util.Arrays.fill(read,0);
        preview=null;
        remainder=0;
        spawn(scene,true);
        while(scene.ticks()<tick&&!scene.over())step(scene,read,true);
        if(scene.ticks()!=tick)throw new IllegalArgumentException("时间轴越界");
        scene.takeSounds();
    }

    private void spawn(RescueNight night,boolean record) {
        int now=night.ticks();
        while(night.index()<active&&tracks[night.index()+1].start==now)night.split();
        if(!record)return;
        for(int k=0;k<=night.index();k++) {
            if(now<=tracks[k].end)tracks[k].mark(now,night.team(k).self);
        }
    }

    /** 时间轴预览只读操作带。经过一座已修复的桥时，回拨到修桥之前应看到原来的断桥。 */
    public RescueNight previewAt(int tick) {
        int t=Math.max(earliest(),Math.min(scene.ticks(),tick));
        if(preview==null||t<preview.ticks()) {
            preview=new RescueNight(scene.map.mission);
            java.util.Arrays.fill(previewRead,0);
            spawn(preview,false);
        }
        while(preview.ticks()<t&&!preview.over())step(preview,previewRead,false);
        return preview;
    }

    public void command(int kind,int arg) {
        if(scene.over()||!allowed(kind,arg)||actionCount>=MAX_ACTIONS)return;
        List<Action> log=current().commands;
        int time=scene.ticks();
        if(log.size()>=8&&log.get(log.size()-8).tick==time)return;
        log.add(new Action(time,kind,arg));actionCount++;
    }

    public void steer(int x,int y) {
        int dx=Integer.signum(x),dy=Integer.signum(y);
        Team team=scene.player();
        int value=(dy+1)*3+dx+1;
        List<Action> log=current().commands;
        for(int i=log.size()-1;i>=0&&log.get(i).tick==scene.ticks();i--) {
            Action action=log.get(i);
            if(action.kind==MOVE){if(action.arg!=value)command(MOVE,value);return;}
        }
        if(team.dx!=dx||team.dy!=dy)command(MOVE,value);
    }

    private static boolean allowed(int cmd,int arg) {
        switch(cmd) {
            case MOVE:return arg>=0&&arg<=8;
            case WALK:case ROPE:return valid(arg);
            case SEND:return arg>=0&&arg<6;
            case FETCH:return arg>=0&&arg<STORES.length;
            case RECALL:case FIRE:case HOME:case SPRINT:case RIDE:case ASSIST:return arg==0;
            default:return false;
        }
    }

    public void advance(double seconds) {
        if(!Double.isFinite(seconds)||seconds<=0||scene.over())return;
        remainder+=Math.min(.25,seconds);
        while(remainder+1e-9>=DT&&!scene.over()){remainder-=DT;step(scene,read,true);}
        if(Math.abs(remainder)<1e-9)remainder=0;
    }

    private void step(RescueNight night,int[] cursor,boolean trace) {
        int now=night.ticks();
        for(int i=0;i<=night.index();i++) {
            Track tape=tracks[i];
            Team team=night.team(i);
            if(now>=tape.end) {
                if(!team.finished)night.release(team);
                continue;
            }
            while(cursor[i]<tape.commands.size()&&tape.commands.get(cursor[i]).tick==now) {
                Action a=tape.commands.get(cursor[i]++);
                night.apply(team,a.kind,a.arg);
            }
        }
        night.step();
        spawn(night,trace);
    }

    /** 存入有界的十进制操作序列。读档重算天气、索道和所有护送关系。 */
    public String save() {
        StringBuilder b=new StringBuilder("1,").append(scene.map.mission).append(',').append(scene.ticks()).append(',').append(active);
        for(int i=0;i<=active;i++) {
            Track tape=tracks[i];
            b.append(',').append(tape.start).append(',').append(tape.end).append(',').append(tape.commands.size());
            for(Action a:tape.commands)b.append(',').append(a.tick).append(',').append(a.kind).append(',').append(a.arg);
        }
        return b.toString();
    }

    public static SnowMemory load(String data) {
        if(data==null||data.length()<10||data.length()>110000)return null;
        try {
            String[] parts=data.split(",",-1);
            if(!"1".equals(parts[0]))return null;
            int mission=Integer.parseInt(parts[1]),tick=Integer.parseInt(parts[2]),active=Integer.parseInt(parts[3]);
            if(tick<0||tick>MAX_TICKS||active<0||active>ECHOES)return null;
            SnowMemory memory=new SnowMemory(mission);
            memory.active=active;
            int cursor=4,lastStart=0;
            for(int i=0;i<=active;i++) {
                int start=Integer.parseInt(parts[cursor++]),end=Integer.parseInt(parts[cursor++]);
                int size=Integer.parseInt(parts[cursor++]);
                if(size<0||size>MAX_ACTIONS-memory.actionCount||start<lastStart||start>tick||i==0&&start!=0
                        ||i==active&&end!=MAX_TICKS||i<active&&(end>MAX_TICKS||end<start+FPS*2)
                        ||i>0&&start>memory.tracks[i-1].end-FPS*2)return null;
                Track tape=memory.tracks[i]=new Track(start);
                tape.end=end;lastStart=start;
                int last=start;
                for(int k=0;k<size;k++) {
                    int t=Integer.parseInt(parts[cursor++]),cmd=Integer.parseInt(parts[cursor++]),arg=Integer.parseInt(parts[cursor++]);
                    if(t<last||t>end||i==active&&t>tick||!allowed(cmd,arg)||k>=8&&tape.commands.get(k-8).tick==t)return null;
                    last=t;tape.commands.add(new Action(t,cmd,arg));
                }
                memory.actionCount+=size;
            }
            if(cursor!=parts.length)return null;
            memory.rebuild(tick);
            return memory;
        } catch(IllegalArgumentException|IndexOutOfBoundsException ex){return null;}
    }
}
