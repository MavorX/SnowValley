package snowvalley.ui;

import java.awt.event.KeyEvent;
import java.util.Set;
import snowvalley.core.Journal;
import snowvalley.core.SleighRun;
import snowvalley.core.SleighRecord;
import snowvalley.core.SleighTrack;

import static snowvalley.core.SleighRun.*;

/** 一次送信的演出与输入。后台加载仅解码素材，游戏状态只由事件线程修改。 */
final class SleighJourney {
    enum Screen { READY, RUN, PAUSE, MANUAL, ARRIVAL, RESULTS, CARDS, ALBUM, AGAIN }
    private final GameAudio audio;
    private final Journal book;
    private final SleighTrack track;
    private final CourseScene scene;
    private final Postcards cards;
    private Screen screen=Screen.READY,returnScreen=Screen.READY;
    private SleighRun run;
    private SleighRecord best;
    private int previousScore;
    private double previousTime,elapsed,iceCooldown,saveAt;
    private boolean pointer,restored;
    private int target;
    private double lastPickup=-1;
    private int jumps;

    SleighJourney(Art art,Journal journal,GameAudio audio,SleighTrack track) {
        this.audio=audio;
        this.track=track;
        book=journal;
        cards=new Postcards(book);
        scene=new CourseScene(art.sled);
        start(true);
    }

    private void start(boolean resume) {
        run=resume?book.resumeRide(track):null;
        restored=run!=null;
        if(run==null)run=new SleighRun(track);
        best=book.rideRecord();
        scene.pace(book.showCrane()?best:null);
        previousScore=book.rideBest(); previousTime=book.rideTime();
        pointer=false;
        iceCooldown=0;lastPickup=-1;jumps=0;
        saveAt=run.distance()+130;
        enter(Screen.READY);
    }

    private void enter(Screen next) {
        if(driving()&&next!=Screen.RUN) {
            audio.stop("ride-iceglide");
            iceCooldown=0;
        }
        screen=next;
        elapsed=0;
        pointer=false;
    }

    void save() {
        if(!run.finished()&&(run.distance()>0 || screen==Screen.RUN))book.saveRide(run);
    }

    void lostFocus() {
        if(screen==Screen.RUN){save();enter(Screen.PAUSE);}
    }

    void pointer(int x,int y) {
        if(screen!=Screen.RUN||y<93)return;
        pointer=true;
        target=x;
    }

    void clearPointer() {pointer=false;}
    Screen screen() {return screen;}
    SleighRun run() {return run;}
    boolean driving() {return screen==Screen.RUN;}
    boolean animated() {return screen==Screen.RUN||screen==Screen.READY||screen==Screen.ARRIVAL;}

    String key(int code) {
        boolean enter=code==KeyEvent.VK_SPACE||code==KeyEvent.VK_ENTER;
        if(screen==Screen.CARDS && cards.key(code))return "turnPage";
        if(screen==Screen.RESULTS && code==KeyEvent.VK_C)return "rideCards";
        if(code==KeyEvent.VK_ESCAPE) {
            if(screen==Screen.RUN)return "ridePause";
            if(screen==Screen.MANUAL||screen==Screen.AGAIN||screen==Screen.ALBUM||screen==Screen.PAUSE||screen==Screen.CARDS)return "rideBack";
            if(screen==Screen.ARRIVAL)return "rideResult";
            return "rideHome";
        }
        if(code==KeyEvent.VK_F1 && (screen==Screen.READY||screen==Screen.PAUSE||screen==Screen.RUN))return "rideGuide";
        if(code==KeyEvent.VK_M)return "sound";
        if(code==KeyEvent.VK_TAB && best!=null && (screen==Screen.READY||screen==Screen.RUN||screen==Screen.PAUSE))return "ridePace";
        if(screen==Screen.RUN) {
            if(code==KeyEvent.VK_P)return "ridePause";
            if(code==KeyEvent.VK_SPACE||code==KeyEvent.VK_UP||code==KeyEvent.VK_W)return "rideJump";
            if(code==KeyEvent.VK_SHIFT||code==KeyEvent.VK_X)return "rideDash";
            if(code==KeyEvent.VK_LEFT||code==KeyEvent.VK_RIGHT||code==KeyEvent.VK_A||code==KeyEvent.VK_D)pointer=false;
            return "";
        }
        if(screen==Screen.READY && (enter||code==KeyEvent.VK_LEFT||code==KeyEvent.VK_RIGHT||
                code==KeyEvent.VK_A||code==KeyEvent.VK_D))return "rideStart";
        if(enter) {
            if(screen==Screen.ARRIVAL)return "rideResult";
            if(screen==Screen.RESULTS)return "rideRetry";
            if(screen==Screen.AGAIN)return "rideRestart";
            return "rideBack";
        }
        if((screen==Screen.PAUSE||screen==Screen.READY)&&code==KeyEvent.VK_R)return "rideAgain";
        return "";
    }

    void action(String id) {
        if(screen==Screen.CARDS&&cards.select(id))return;
        switch(id) {
            case "rideStart":case "rideResume":
                if(screen==Screen.READY||screen==Screen.PAUSE) {
                    restored=false;
                    enter(Screen.RUN);
                    audio.play("coin");
                }
                break;
            case "ridePause":lostFocus();break;
            case "ridePace":
                if(best!=null) {
                    book.showCrane(!book.showCrane());
                    scene.pace(book.showCrane()?best:null);
                }
                break;
            case "rideJump":if(driving()){run.jump();jumps++;}break;
            case "rideDash":if(driving())run.dash();break;
            case "rideGuide":
                if(driving()) {save();returnScreen=Screen.RUN;}
                else returnScreen=screen;
                enter(Screen.MANUAL);break;
            case "rideAgain":returnScreen=screen;enter(Screen.AGAIN);break;
            case "rideRestart":
                if(screen==Screen.AGAIN){start(false);book.saveRide(run);}
                break;
            case "rideRetry":if(screen==Screen.RESULTS){start(false);}break;
            case "rideCards":if(screen==Screen.RESULTS){cards.open();enter(Screen.CARDS);}break;
            case "rideAlbum":if(screen==Screen.CARDS&&book.rideAlbum())enter(Screen.ALBUM);break;
            case "rideBack":case "keepPhoto":
                if(screen==Screen.MANUAL||screen==Screen.AGAIN)enter(returnScreen);
                else if(screen==Screen.ALBUM)enter(Screen.CARDS);
                else if(screen==Screen.CARDS)enter(Screen.RESULTS);
                else if(screen==Screen.PAUSE)enter(Screen.RUN);
                break;
            case "rideResult":if(screen==Screen.ARRIVAL)enter(Screen.RESULTS);break;
            default:break;
        }
    }

    void tick(double dt,Set<Integer> keys) {
        elapsed+=dt;
        if(screen==Screen.ARRIVAL && elapsed>=5.8) {enter(Screen.RESULTS);return;}
        if(!driving())return;
        double steer=MotionClock.horizontal(keys);
        if(steer!=0)pointer=false;
        else if(pointer)steer=run.steerTo((target-600)/57.);
        run.advance(dt,steer);
        iceCooldown=Math.max(0,iceCooldown-dt);
        int flags=run.takeEvents();
        if((flags&BUMP)!=0)audio.play("ice");
        if((flags&LAND)!=0)audio.play("ride-land");
        if((flags&TAKEOFF)!=0)audio.play("ride-jump");
        // 同一瞬间只突出一次反馈，普通拾星不抢起跳、过门和来信的声音。
        if((flags&(MAIL|SURGE))!=0&&!run.finished()) {
            lastPickup=run.clock();
            audio.play("star");
        } else if((flags&CHIME)!=0) {
            lastPickup=run.clock();
            audio.play("coin");
        } else if((flags&PICKUP)!=0 && (flags&(BUMP|LAND|TAKEOFF))==0 && run.clock()-lastPickup>.51) {
            lastPickup=run.clock();
            audio.play("ride-pickup");
        }
        if(run.distance()>SleighTrack.LAKE&&run.ground()&&Math.abs(run.lateral())>3.1&&iceCooldown==0) {
            audio.play("ride-iceglide");iceCooldown=5.1;
        }
        if(run.finished()) {
            audio.play("star");
            book.saveRide(run);
            enter(Screen.ARRIVAL);
        } else if(run.distance()>=saveAt) {
            saveAt=run.distance()+130;
            save();
        }
    }

    void draw(PaintKit p,boolean full) {
        switch(screen) {
            case MANUAL:SleighPages.manual(p,false);break;
            case AGAIN:SleighPages.confirm(p);break;
            case PAUSE:SleighPages.paused(p,run,audio.label(),full);break;
            case READY:case RUN:
                scene.draw(p,run,driving()?run.clock():elapsed,!driving());
                if(driving())SleighPages.hud(p,run,book.showCrane()?best:null,audio.enabled(),jumps);
                else SleighPages.ready(p,run,restored,previousTime,audio.enabled(),best!=null,book.showCrane());
                break;
            case ARRIVAL:SleighPages.arrival(p,run,elapsed);break;
            case RESULTS:SleighPages.results(p,run,previousTime,previousScore);break;
            case CARDS:cards.draw(p,true);break;
            case ALBUM:StoryPages.photo(p);break;
            default:break;
        }
        if(!book.notice().isEmpty()&&!driving())p.toast(book.notice());
    }
}
