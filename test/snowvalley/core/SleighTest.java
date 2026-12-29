package snowvalley.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

import static snowvalley.core.SleighTrack.*;
import static snowvalley.core.SleighRun.STEP;

/** 以真实操作推进两种路线，检查落地、分段、同槽续玩和损坏记录。 */
public final class SleighTest {
    private static final SleighTrack TRACK=new SleighTrack();
    private SleighTest() {}

    public static void main(String[] args) throws Exception {
        motion();
        SleighRun left=travel(false,false);
        SleighRun right=travel(true,false);
        SleighRun express=travel(true,true);
        require(left.shortcuts()==0 && left.passes()>=right.passes(),"灯道");
        require(right.shortcuts()==2 && right.clock()<left.clock(),"近道必须节省时间");
        require(express.clock()<right.clock() && express.rating()==3,"冲刺与三星");
        require(express.stars()>150 && express.letters()==3 && express.fallen()==0,"星光、家书与跳跃");
        require(express.peak()>=20 && express.points()>0,"连击");
        records(express,left);
        System.out.printf(Locale.ROOT,"SLEIGH PASS  %.2fs / %.2fs / %.2fs, %d stars, %d letters, %d gates%n",
                left.clock(),right.clock(),express.clock(),express.stars(),express.letters(),express.passes());
    }

    private static void motion() {
        SleighRun a=new SleighRun(TRACK),b=new SleighRun(TRACK);
        require(!a.dash(),"未充满能量");
        a.jump();b.jump();
        for(int n=0;n<120;n++) {
            if(n%4==0)a.advance(STEP*4,.28);
            b.advance(STEP,.28);
            if(n==59)require(b.height()>2 && !b.ground(),"起跳高度");
        }
        require(a.snapshot().equals(b.snapshot()),"帧率改变了模拟");
        a.advance(.15,0);
        require(a.ground() && (a.takeEvents()&SleighRun.LAND)!=0,"落地");
        for(int i=0;i<120;i++)a.advance(.1,0);
        require(a.waiting()&&!a.finished(),"停止操作后自动停住");
        double stopped=a.distance();
        int ticks=a.ticks();
        a.advance(.2,0);
        require(a.distance()==stopped && a.ticks()==ticks,"等候不应暗中计时");
        a.advance(.25,-1);
        require(a.distance()>stopped,"转向唤醒");
        SleighRun hit=new SleighRun(TRACK);
        for(int n=0;n<2500&&hit.distance()<137;n++)hit.advance(1./60,hit.steerTo(hit.distance()<90?-.5:1.1));
        require(hit.fallen()==1 && hit.impact()>0 && hit.combo()==0,"撞击减速和断连");
        require(SleighRun.restore(TRACK,"bad")==null && SleighRun.restore(TRACK,hit.snapshot()+",0")==null,"损坏的进度");
        String[] fields=hit.snapshot().split(",");
        fields[12]="NaN";
        require(SleighRun.restore(TRACK,String.join(",",fields))==null,"非有限位置");
        require("02:00.00".equals(SleighRun.time(119.999)),"时间进位");
    }

    private static double target(SleighRun run,boolean fast) {
        int fork=forkAhead(run.distance());
        if(fork>=0 && fork-run.distance()<41)return fast?3.3:-3.4;
        for(int k=run.cursor();k<TRACK.items.size();k++) {
            Item it=TRACK.items.get(k);
            if(!it.visible(run.branches())||it.obstacle()||it.kind==Kind.FORK)continue;
            if(it.kind==Kind.STAR && it.s-run.distance()<run.speed()*.19)continue;
            if(it.s-run.distance()<55)return it.x;
            break;
        }
        return run.x();
    }

    private static SleighRun travel(boolean fast,boolean dash) {
        SleighRun run=new SleighRun(TRACK);
        boolean sampledJump=false;
        int next=100;
        for(int n=0;n<15000&&!run.finished();n++) {
            if(run.ground()) {
                for(int k=run.cursor();k<TRACK.items.size();k++) {
                    Item it=TRACK.items.get(k);
                    if(it.s-run.distance()>run.speed()*.49)break;
                    if(it.obstacle()&&Math.abs(it.x-run.x())<it.radius)run.jump();
                }
            }
            if(dash && run.energy()>=84 && run.boost()==0) {
                require(run.dash() && !run.dash(),"冲刺不可叠加");
            }
            if(run.distance()>=next || !sampledJump&&run.height()>1.5) {
                if(run.height()>1.5)sampledJump=true;
                if(run.distance()>=next)next+=100;
                String saved=run.snapshot();
                SleighRun restored=SleighRun.restore(TRACK,saved);
                require(restored!=null && saved.equals(restored.snapshot()),"中途读档 "+run.distance());
                double steer=run.steerTo(target(run,fast));
                restored.advance(1./60,steer);
                run.advance(1./60,steer);
                require(restored.snapshot().equals(run.snapshot()),"续玩不应重置速度或重复拾取");
                run=restored;
            } else {
                run.advance(1./60,run.steerTo(target(run,fast)));
            }
            require(Math.abs(run.x())<=HALF && run.height()>=0 && run.energy()<=100,"位置或能量越界");
        }
        require(sampledJump && run.finished() && run.distance()==END,"未到终点 "+run.distance());
        int total=run.total();
        run.advance(.1,1);run.jump();
        require(run.total()==total && !run.dash(),"送达后继续计分");
        return run;
    }

    private static void records(SleighRun fastest,SleighRun slower) throws Exception {
        Path file=Files.createTempFile(Paths.get("."),"snow-ride-",".properties");
        QuestionBank bank=QuestionBank.load();
        try {
            PostRoute.Stop original;
            try(Journal book=new Journal(bank.questions(),file)) {
                book.backgroundSaves();
                GameSession classic=book.startAdventure(516);
                classic.digAt(0);
                require(classic.phase()==GameSession.Phase.LETTER,"经典模式应在读信中");
                original=classic.route().stop();
                book.position(classic.area(),582,390);
                book.save(classic);
                book.saveRide(fastest);
                book.saveRide(slower);
                book.showCrane(false);
                SleighRun partial=new SleighRun(TRACK);
                partial.jump();partial.advance(.235,.5);
                book.saveRide(partial);
                require(book.resume()==classic,"覆盖经典冒险");
            }
            try(Journal book=new Journal(bank.questions(),file)) {
                require(book.resume()!=null && book.resume().phase()==GameSession.Phase.LETTER &&
                        book.resume().route().stop()==original && book.x()==582 && book.y()==390,"经典冒险丢失 "+book.notice());
                require(book.resumeRide(TRACK)!=null && book.resumeRide(TRACK).height()>0,"飞行中读档");
                require(book.cardCount()==3&&book.rideTrips()==2,"多趟收录明信片");
                require(book.rideMedals()==3 && book.rideAlbum() && !book.showCrane(),"奖励和纸鹤偏好");
                require(book.rideTime()==fastest.clock(),"最快时间被较慢一趟覆盖");
                require(book.rideBest()==Math.max(fastest.total(),slower.total()),"最高得分");
                SleighRecord best=book.rideRecord();
                require(best!=null && best.gap(fastest)==0 && best.gap(slower)>0,"时间差");
                double last=0;
                for(int t=1;t<=fastest.ticks();t++) {
                    double d=best.distanceAt(t);
                    require(d>last && Math.abs(best.xAt(d))<=HALF,"纸鹤轨迹异常");
                    last=d;
                }
                require(last==END,"纸鹤终点");
                require(SleighRecord.decode(best.encode()+"1,",fastest.ticks())==null,"损坏的纪录");
                book.saveRide(slower);
                require(!book.hasRide() && book.resumeRide(TRACK)==null,"终点应清除途中存档");
            }
        } finally {Files.deleteIfExists(file);}
    }

    private static void require(boolean ok,String message) {
        if(!ok)throw new AssertionError(message);
    }
}
