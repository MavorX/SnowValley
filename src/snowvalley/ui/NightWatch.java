package snowvalley.ui;

import java.awt.event.KeyEvent;
import java.util.Set;
import snowvalley.core.Journal;
import snowvalley.core.PassMap;
import snowvalley.core.RescueNight.Team;
import snowvalley.core.RescueNight;
import snowvalley.core.SnowMemory;
import static snowvalley.core.RescueNight.*;
import static snowvalley.core.SnowMemory.*;
import static snowvalley.core.PassMap.*;

/** 一套指令同时服务鼠标、键盘和时间回放。在地图或时间轴上选择时世界停在原处。 */
final class NightWatch {
    enum View { FIELD, MAP, CUT, FOLD, LINE, HELP, PAUSE, NIGHTS, CONFIRM, REPORT }
    final Journal book;
    final GameAudio audio;
    private final Art art;
    View view=View.FIELD;
    private View beforeHelp,fromNights,fromConfirm,beforeCut;
    private boolean leave,started,resumed;
    private int saveAt,startMission;
    private double iceAt,tipUntil;
    private String tip="";
    double time,age;
    int mission,selection=0,cut,aim=-1,focus=-1;
    private boolean scrubbing;
    SnowMemory memory;
    PassScene scene;

    NightWatch(Art art,Journal journal,GameAudio audio,String action) {
        this.book=journal;this.audio=audio;this.art=art;
        art.northArt.prepare(art);
        if("nights".equals(action)){enter(View.NIGHTS);return;}
        if("northHelp".equals(action)){enter(View.HELP);return;}
        SnowMemory loaded=journal.resumeNight();
        open(loaded==null?new SnowMemory(0):loaded,loaded!=null);
    }

    RescueNight world(){return memory.world();}
    boolean closed(){return leave;}
    boolean playing(){return view==View.FIELD;}
    boolean animate(){return view==View.FIELD||view==View.LINE||view==View.CUT||view==View.FOLD;}
    boolean begun(){return started;}
    boolean resumed(){return resumed;}
    int hoverMission(){return mission;}
    String hint(){return time<tipUntil?tip:"";}

    private void open(SnowMemory m,boolean restore) {
        memory=m;
        mission=world().map.mission;
        started=false;resumed=restore;
        focus=-1;iceAt=0;tipUntil=0;
        saveAt=world().ticks()+FPS*8;
        if(scene==null||scene.ground.mission!=mission) {
            scene=null;scene=new PassScene(art,world().map);
        }
        scene.resetCamera();
        enter(world().over()?View.REPORT:View.FIELD);
        if(!restore)save();
    }

    private void enter(View next) {
        view=next;age=0;scrubbing=false;
        if(next!=View.FIELD)audio.stop("watch-wind");
    }

    void save() {
        if(memory!=null)book.saveNight(memory);
    }

    void lostFocus() {
        if(view==View.FIELD||view==View.LINE){save();enter(View.PAUSE);}
        if(view==View.FOLD){finishRewind();enter(View.PAUSE);}
        scrubbing=false;
    }

    private void message(String value){tip=value;tipUntil=time+2.9;}
    private void run(int kind,int arg) {
        if(memory==null||world().over())return;
        started=true;resumed=false;tipUntil=0;
        memory.command(kind,arg);
        if(view!=View.FIELD)enter(View.FIELD);
    }
    private void newNight(int which) {
        startMission=which;
        if(book.hasNight()) {
            fromConfirm=view;enter(View.CONFIRM);
        } else open(new SnowMemory(which),false);
    }

    void key(int code) {
        if(view==View.FOLD)return;
        boolean ok=code==KeyEvent.VK_ENTER||code==KeyEvent.VK_SPACE;
        if(code==KeyEvent.VK_ESCAPE){act("back");return;}
        if(code==KeyEvent.VK_F1&&(view==View.FIELD||view==View.PAUSE||view==View.HELP)) {
            act(view==View.HELP?"back":"help");return;
        }
        if(code==KeyEvent.VK_N){audio.toggle();return;}
        if(view==View.CUT) {
            if(ok||code==KeyEvent.VK_T)act("fold");
            else if(code==KeyEvent.VK_LEFT||code==KeyEvent.VK_A)adjust(-2);
            else if(code==KeyEvent.VK_RIGHT||code==KeyEvent.VK_D)adjust(2);
            else if(code==KeyEvent.VK_HOME)cut=memory.earliest();
            else if(code==KeyEvent.VK_END)cut=memory.anchor(memory.latest());
            return;
        }
        if(view==View.NIGHTS) {
            if(code==KeyEvent.VK_LEFT||code==KeyEvent.VK_UP)mission=(mission+2)%3;
            if(code==KeyEvent.VK_RIGHT||code==KeyEvent.VK_DOWN)mission=(mission+1)%3;
            if(code>=KeyEvent.VK_1&&code<=KeyEvent.VK_3)mission=code-KeyEvent.VK_1;
            if(ok)newNight(mission);
            return;
        }
        if(view==View.REPORT) {
            if(code==KeyEvent.VK_T)act("cut");
            else if(code==KeyEvent.VK_R)act("restart");
            else if(ok)act("next");
            return;
        }
        if(view==View.CONFIRM||view==View.HELP||view==View.PAUSE) {
            if(ok)act(view==View.CONFIRM?"replace":"back");
            else if(view==View.PAUSE&&code==KeyEvent.VK_R)act("restart");
            return;
        }
        if(view==View.LINE){if(ok||code==KeyEvent.VK_R)commitLine();return;}
        if(code==KeyEvent.VK_M||code==KeyEvent.VK_TAB) {act(view==View.MAP?"back":"map");return;}
        if(view==View.MAP) {
            if(code==KeyEvent.VK_DOWN||code==KeyEvent.VK_RIGHT)selection=(selection+1)%6;
            if(code==KeyEvent.VK_UP||code==KeyEvent.VK_LEFT)selection=(selection+5)%6;
            if(code>=KeyEvent.VK_1&&code<=KeyEvent.VK_6)selection=code-KeyEvent.VK_1;
            if(code==KeyEvent.VK_Q||ok)request(selection,!ok);
            return;
        }
        switch(code) {
            case KeyEvent.VK_T:act("cut");break;
            case KeyEvent.VK_P:act("pause");break;
            case KeyEvent.VK_Q:act("fox");break;
            case KeyEvent.VK_F:act("fire");break;
            case KeyEvent.VK_R:act("line");break;
            case KeyEvent.VK_E:act("assist");break;
            case KeyEvent.VK_H:act("homeward");break;
            case KeyEvent.VK_SPACE:case KeyEvent.VK_SHIFT:act("dash");break;
            case KeyEvent.VK_ENTER:
                if(!started&&resumed){started=true;resumed=false;}
                else act("assist");
                break;
            default:break;
        }
    }

    void adjust(int seconds) {
        if(view==View.CUT)cut=memory.anchor(cut+seconds*FPS);
    }

    private void scrub(int x) {
        double at=Math.max(0,Math.min(1,(x-147)/906.));
        cut=memory.anchor((int)Math.round(memory.earliest()+at*(memory.latest()-memory.earliest())));
    }

    void pointer(int x,int y,boolean dragging) {
        if(view==View.CUT&&dragging&&scrubbing) {scrub(x);return;}
        if(view==View.LINE&&y>100&&y<674) {
            int c=world().map.nearest(scene.under(x,y),3,true);
            if(c>=0)aim=c;
        }
    }
    void release(){scrubbing=false;}

    private void request(int id,boolean fox) {
        Neighbour n=world().people[id];selection=id;
        if(n.saved()) {message(PEOPLE[id]+"已在"+NAMES[n.shelter()]);return;}
        if(!n.waiting()) {
            if(n.status()==LEAD&&n.owner()==world().index())run(HOME,0);
            else message(PEOPLE[id]+"正在回家的路上");
            return;
        }
        if(fox&&world().assigned(id)) {message("狐狸正在接应"+PEOPLE[id]);return;}
        focus=id;run(fox?SEND:WALK,fox?id:n.cell());
    }

    private void selectLine() {
        Team t=world().player();
        if(t.ropes()<1){message("缺少绳索，去找缠着绳圈的补给箱");return;}
        if(world().anchor(t)<0){message("请先走到一处空旷的雪地");return;}
        aim=world().opposite(t);
        if(aim<0) {
            int x=PassMap.x(t.self.cell()),y=PassMap.y(t.self.cell());
            aim=world().map.nearest(at(x+(x>COLS/2?-9:9),y),4,true);
        }
        enter(View.LINE);
    }
    private void commitLine() {
        if(!world().canBuild(world().player(),aim)){message("选一处范围内的空地，离起点至少四格");return;}
        int destination=aim;
        run(ROPE,destination);run(WALK,destination);
    }
    private void selectCut() {
        if(!memory.canRewind()){
            message(memory.count()==ECHOES?"今晚的两次回响已用完":"先走上几步，留下至少两秒的足迹");
            return;
        }
        beforeCut=view;tipUntil=0;
        cut=memory.anchor(world().ticks()-FPS*22);
        enter(View.CUT);
    }
    private void finishRewind() {
        if(!memory.rewind(cut)){enter(beforeCut);return;}
        iceAt=0;tipUntil=0;focus=-1;
        started=true;resumed=false;
        scene.resetCamera();saveAt=world().ticks()+FPS*8;
        enter(View.FIELD);save();audio.play("star");
    }

    private void back() {
        switch(view) {
            case FIELD:lostFocus();break;
            case PAUSE:case MAP:case LINE:enter(View.FIELD);break;
            case HELP:if(beforeHelp==null)leave=true;else enter(beforeHelp);break;
            case CUT:enter(beforeCut);break;
            case CONFIRM:enter(fromConfirm);break;
            case NIGHTS:if(fromNights==null)leave=true;else enter(fromNights);break;
            case REPORT:leave=true;break;
            default:break;
        }
    }

    void click(int x,int y,boolean right,String id) {
        if(view==View.FOLD)return;
        if(id.startsWith("person")){request(id.charAt(6)-'0',right);return;}
        if(id.startsWith("supply")) {
            int i=Integer.parseInt(id.substring(6));
            run(right?FETCH:WALK,right?i:STORES[i]);return;
        }
        if(id.startsWith("shelter")){run(WALK,PLACES[id.charAt(7)-'0']);return;}
        if(id.startsWith("choose")){mission=id.charAt(6)-'0';return;}
        if(id.startsWith("cableEnd")){run(WALK,Integer.parseInt(id.substring(8)));return;}
        if(!id.isEmpty()&&!"snow".equals(id)&&!"mapLand".equals(id)) {
            if("scrub".equals(id)){scrubbing=true;scrub(x);}
            else if(!right)act(id);
            return;
        }
        if(view==View.MAP) {
            if(!right&&"mapLand".equals(id))run(WALK,WatchMap.tileUnder(x,y));
            else if(right)back();
        } else if(view==View.CUT) {
            if(right){back();return;}
            int index=memory.footprint(scene.wx(x),scene.wy(y),cut,2.1);
            if(index>=0)cut=index;
        } else if(view==View.LINE) {
            if(right)back();else {pointer(x,y,false);commitLine();}
        } else if(view==View.FIELD) {
            if(right)act("fox");
            else {focus=-1;run(WALK,scene.under(x,y));}
        }
    }

    void act(String id) {
        switch(id) {
            case "back":back();break;
            case "sound":audio.toggle();break;
            case "leave":save();audio.stop("watch-wind");leave=true;break;
            case "pause":lostFocus();break;
            case "menu":fromNights=view;enter(View.NIGHTS);break;
            case "help":beforeHelp=view;enter(View.HELP);break;
            case "next":newNight(world().won()?(world().map.mission+1)%3:world().map.mission);break;
            case "restart":newNight(world().map.mission);break;
            case "start":newNight(mission);break;
            case "replace":open(new SnowMemory(startMission),false);break;
            case "dash":run(SPRINT,0);break;
            case "fire":run(FIRE,0);break;
            case "assist":run(ASSIST,0);break;
            case "homeward":run(HOME,0);break;
            case "rideLine":run(RIDE,0);break;
            case "line":selectLine();break;
            case "build":commitLine();break;
            case "cut":selectCut();break;
            case "fold":
                if(view==View.CUT) {enter(View.FOLD);audio.play("watch-echo");}
                break;
            case "map":
                int k=world().nearestRequest(false);
                selection=k<0?0:k;
                enter(View.MAP);break;
            case "fox":
                if(world().player().task()!=NONE)run(RECALL,0);
                else {
                    int target=world().nearestRequest(true);
                    if(target<0)message("失温的居民需要亲自接应，或先救栗医生");
                    else request(target,true);
                }
                break;
            default:break;
        }
    }

    void tick(double dt,Set<Integer> keys) {
        time+=dt;age+=dt;
        if(view==View.FOLD) {
            if(age>=.97) {audio.stop("watch-echo");finishRewind();}
            return;
        }
        if(view!=View.FIELD)return;
        int x=MotionClock.horizontal(keys),y=MotionClock.vertical(keys);
        if(x!=0||y!=0){started=true;resumed=false;focus=-1;}
        if(!started)return;
        memory.steer(x,y);
        memory.advance(dt);
        RescueNight w=world();
        int signals=w.takeSounds();
        if((signals&(DELIVER|TWIN))!=0)audio.play("star");
        else if((signals&OPEN)!=0)audio.play("ride-land");
        else if((signals&BUILD)!=0)audio.play("coin");
        else if((signals&(PICKUP|WHISTLE))!=0)audio.play("ride-pickup");
        if((signals&DASH)!=0)audio.play("ride-jump");
        if((signals&(GUST|SLOW))!=0&&w.elapsed()>iceAt) {
            audio.play("watch-wind");iceAt=w.elapsed()+5;
        }
        if(focus>=0&&!w.people[focus].waiting())focus=-1;
        if(w.over()) {
            save();enter(View.REPORT);
        } else if(w.ticks()>=saveAt) {
            save();saveAt=w.ticks()+FPS*8;
        }
    }

    void draw(PaintKit p,boolean full) {
        switch(view) {
            case FIELD:case CUT:case FOLD:case LINE:
                int preview=-1;
                if(view==View.CUT)preview=cut;
                else if(view==View.FOLD) {
                    double t=Math.min(1,age/.97);
                    preview=(int)Math.round(world().ticks()+(cut-world().ticks())*t*t*(3-2*t));
                }
                scene.draw(p,memory,time,preview,view==View.LINE?aim:-1);
                if(view==View.FIELD)WatchHud.field(p,this);
                else if(view==View.LINE)WatchHud.line(p,this);
                else WatchHud.timeline(p,this,preview);
                break;
            case MAP:WatchMap.draw(p,this);break;
            case NIGHTS:WatchPages.nights(p,this);break;
            case CONFIRM:WatchPages.confirm(p);break;
            case PAUSE:WatchPages.pause(p,this,full);break;
            case HELP:WatchPages.help(p);break;
            case REPORT:WatchPages.report(p,this);break;
            default:break;
        }
        if(!hint().isEmpty()&&view!=View.FIELD)p.toast(hint());
        else if(!book.notice().isEmpty()&&view==View.PAUSE)p.toast(book.notice());
    }
}
