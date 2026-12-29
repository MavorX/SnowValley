package snowvalley.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static snowvalley.core.PassMap.*;
import static snowvalley.core.SnowMemory.*;

/** 一个夜晚中所有同时行动的队伍共用河面、补给、住户、临时炉火与永久庇护所。 */
public final class RescueNight {
    public static final int FPS=25;
    public static final double DT=1.0/FPS;
    public static final int PICKUP=1, DELIVER=2, OPEN=4, GUST=8, DASH=16, BUILD=32, SLOW=64, TWIN=128, WHISTLE=256;
    public static final int WAIT=0, LEAD=1, FOX=2, RETURN=3, SAFE=4;
    public static final int NONE=-1, OUTBOUND=0, CRATE=1, GUARD=2, BACK=3;
    public static final String[] TITLES={"薄冰之夜","两岸孤灯","极夜风暴"};
    public static final String[] FORECAST={"河面即将断裂，北桥还能走","冰河已开，两岸需要索道","风雪来得更早，先点亮沿途的灯"};
    public static final String[] PEOPLE={"小禾","老杉","栗医生","岚","星婆婆","守塔人"};
    public static final String[] PERKS={"沿路的灯重新供暖","抢修南桥，送来两捆木柴","狐狸也能接回失温的人","每队获两卷长索","敲钟增援，延长 30 秒","重启灯塔，东岸多一处庇护所"};
    public static final String[] THANKS={"我来点灯，这次换我给你们带路。","南桥能走了。别绕道，赶紧去接人。","把这包药带上。狐狸也知道怎么用了。","有我在，绳子还可以再放长一点。","听见钟声了吗？山下的救援队到了。","小禾，只要你抬头，就知道我在。"};
    private static final int[] WINDOW={190,173,155};
    private static final int[] RESERVE={88,128,72,106,140,116};
    public static final int THAW=36;
    private static final int FOX_SPEED=6;
    private static final double JOIN=1.87;

    public static final class Team {
        public final int id;
        public final Patrol self,fox;
        private int logs=1,reels=1,task=NONE,who=-1,retarget;
        private double heat=100,burst,cooldown;
        private boolean idleFox=true,goHome,wasAboard;
        boolean finished;
        int dx,dy;
        private Team(int id,Patrol body,Patrol fox) {
            this.id=id;this.self=body;this.fox=fox;
        }
        public double warmth(){return heat;}
        public int wood(){return logs;}
        public int ropes(){return reels;}
        public boolean departing(){return finished;}
        public double boost(){return burst;}
        public double cooldown(){return cooldown;}
        public boolean homing(){return goHome;}
        public int task(){return task;}
        public int job(){return who;}
    }

    public static final class Neighbour {
        public final int id;
        public final Patrol body;
        private int status=WAIT,owner=NONE,atHome=-1;
        private double warmth,delay;
        private double x,y,z;
        Neighbour(PassMap map,int id) {
            this.id=id;
            body=new Patrol(map,map.start(id));
            x=body.x();y=body.y();
            warmth=RESERVE[id]*(map.mission==2?.68:1.0);
        }
        public int status(){return status;}
        public int owner(){return owner;}
        public int shelter(){return atHome;}
        public double x(){return x;}
        public double y(){return y;}
        public double lift(){return z;}
        public int cell(){return tile(x,y);}
        public double warmth(){return warmth;}
        public boolean cold(){return warmth<=0&&status==WAIT;}
        public boolean waiting(){return status==WAIT;}
        public boolean saved(){return status==SAFE;}
        public String state() {
            if(status==LEAD)return "跟队";
            if(status==FOX)return "狐狸护送";
            if(status==RETURN)return "自行返程";
            if(status==SAFE)return NAMES[atHome];
            return cold()?"失温":"求援";
        }
    }

    public static final class Fire {
        public final int cell,at;
        Fire(int cell,int tick){this.cell=cell;this.at=tick;}
        public double remaining(int time){return Math.max(0,52-(time-at)*DT);}
    }
    public static final class Moment {
        public final int time,team,person,cell;
        public final String title;
        Moment(int time,int team,int person,int cell,String title) {
            this.time=time;this.team=team;this.person=person;this.cell=cell;this.title=title;
        }
    }

    public final PassMap map;
    public final Neighbour[] people=new Neighbour[6];
    private final Team[] teams=new Team[ECHOES+1];
    private final List<Fire> burning=new ArrayList<>();
    private final List<Moment> milestones=new ArrayList<>();
    public final List<Fire> fires=Collections.unmodifiableList(burning);
    public final List<Moment> events=Collections.unmodifiableList(milestones);
    private int active,tick,stored,hearths=1,safe,sounds,noteUntil,paired,evacuations,transits,echoSaves;
    private String note="";
    private int announced=-1,announcedEcho=-1,until;
    private boolean storm;

    RescueNight(int mission) {
        map=new PassMap(mission);
        for(int i=0;i<people.length;i++)people[i]=new Neighbour(map,i);
        teams[0]=new Team(0,new Patrol(map,at(46,48)),new Patrol(map,at(44,49)));
        if(mission==1)teams[0].reels=2;
        if(mission==2)teams[0].logs=2;
    }

    public Team player(){return teams[active];}
    public Team team(int n){return teams[n];}
    public int index(){return active;}
    public int ticks(){return tick;}
    public double elapsed(){return tick*DT;}
    public int limit(){return WINDOW[map.mission]+(people[4].saved()?30:0);}
    public int required(){return map.mission==0?4:5;}
    public int saved(){return safe;}
    public int paired(){return paired;}
    public int echoSaves(){return echoSaves;}
    public int trips(){return transits;}
    public int retreats(){return evacuations;}
    public double remaining(){return Math.max(0,limit()-elapsed());}
    public boolean won(){return safe>=required();}
    public boolean over(){return safe==people.length||tick>=limit()*FPS;}
    public int safeMask(){return hearths;}
    public boolean lit(int i){return i>=0&&i<4&&(hearths&(1<<i))!=0;}
    public boolean stocked(int i){return (stored&(1<<i))==0;}
    public static boolean ropeBox(int i){return i==1||i==5||i==8;}
    public String message(){return tick<noteUntil?note:"";}
    public int announced(){return tick<=until?announced:-1;}
    public int announcedEcho(){return tick<=until?announcedEcho:-1;}
    public int takeSounds(){int n=sounds;sounds=0;return n;}
    void say(String text,double seconds){note=text;noteUntil=tick+(int)Math.round(seconds*FPS);}
    private void tell(Team team,String text){if(team==player())say(text,2.65);}
    private void record(Team t,int person,int cell,String title) {
        milestones.add(new Moment(tick,t.id,person,cell,title));
    }

    public int following(int id) {
        int n=0;for(Neighbour p:people)if(p.status==LEAD&&p.owner==id)n++;
        return n;
    }
    public boolean visible(int id) {
        Team t=teams[id];
        return !t.finished||!t.self.free()||following(id)>0||t.task!=NONE;
    }

    /** 岔路前的队伍继续执行自己原有的决定，乘客仍由原队伍护送。 */
    void split() {
        Team then=player();
        Patrol hero=then.self.branch();
        Team fresh=new Team(++active,hero,new Patrol(map,hero.cell()));
        fresh.logs=then.logs;fresh.reels=then.reels;fresh.heat=then.heat;fresh.cooldown=then.cooldown;
        teams[active]=fresh;
    }

    void release(Team team) {
        team.finished=true;team.dx=team.dy=0;
        if(following(team.id)>0)home(team);
        else team.self.stop();
        if(team.task==GUARD)recall(team);
    }

    public boolean lights(){return people[0].saved()||people[5].saved();}
    public boolean physician(){return people[2].saved();}
    public double ropeLimit(){return people[3].saved()?29:19;}
    public int stormStart(int k){return (map.mission==2?11:18)+k*(map.mission==2?45:54);}
    public int stormLength(){return map.mission==2?30:23;}
    public int nextStorm() {
        for(int i=0;i<5;i++)if(elapsed()<stormStart(i)+stormLength())return i;
        return 5;
    }
    public boolean storm(){return storm;}
    public double frontX() {
        int i=nextStorm();
        double progress=(elapsed()-stormStart(i))/stormLength();
        return (i%2==0?progress:1-progress)*(COLS+44)-22;
    }
    public double wind(double x,double y) {
        if(!storm)return 0;
        double d=Math.abs(x-frontX()+4*Math.sin(y*.113+elapsed()*.24));
        double val=Math.max(0,1-d/29.0);
        return val*val*(3-2*val);
    }
    public boolean warm(int cell) {
        for(int i=0;i<4;i++)if(lit(i)&&dist(cell,PLACES[i])<5.4)return true;
        for(Fire f:burning)if(dist(cell,f.cell)<5.2)return true;
        if(lights())for(int l:LAMPS)if(dist(cell,l)<2.8)return true;
        return false;
    }
    public int closeHouse(int cell,double radius) {
        for(int i=0;i<4;i++)if(lit(i)&&dist(cell,PLACES[i])<=radius)return i;
        return -1;
    }
    public int darkHut(int cell) {
        for(int i=1;i<=2;i++)if(!lit(i)&&dist(cell,PLACES[i])<=3.2)return i;
        return -1;
    }

    public int anchor(Team t) {
        int cell=t.self.cell();
        return map.stable(cell)&&map.other(cell)<0&&!t.self.onLine()?cell:-1;
    }
    public boolean canBuild(Team t,int c) {
        int a=anchor(t);
        return a>=0&&t.reels>0&&map.stable(c)&&map.other(c)<0&&dist(a,c)>=4&&dist(a,c)<=ropeLimit();
    }
    /** 从河岸自动寻找另一侧的可靠落点。仍允许玩家自己指定方向。 */
    public int opposite(Team t) {
        int c=anchor(t);
        if(c<0)return -1;
        int dir=x(c)<river(y(c))?1:-1;
        for(int j=4;j<=ropeLimit();j++) {
            int end=at(x(c)+dir*j,y(c));
            if((x(end)-river(y(c)))*dir>map.width(y(c))+.75&&canBuild(t,end))return end;
        }
        return -1;
    }
    public int localLift(int pos) {
        for(PassMap.Line line:map.lines) {
            if(dist(pos,line.a)<2.5)return line.a;
            if(dist(pos,line.b)<2.5)return line.b;
        }
        return -1;
    }

    public int nearestRequest(boolean forFox) {
        double min=Double.MAX_VALUE;
        int result=-1;
        for(Neighbour p:people)if(p.waiting()&&(!forFox||!p.cold()||physician())&&!assigned(p.id)) {
            double d=player().self.gap(p.cell());
            if(d<min){min=d;result=p.id;}
        }
        return result;
    }
    public boolean assigned(int i) {
        for(int j=0;j<=active;j++){
            Team t=teams[j];
            if((t.task==OUTBOUND||t.task==GUARD)&&t.who==i)return true;
        }
        return false;
    }

    private void home(Team t) {
        t.dx=t.dy=0;
        t.self.home(hearths);
        t.goHome=true;
    }

    private void recall(Team t) {
        t.task=NONE;t.who=-1;t.idleFox=false;t.retarget=0;
        t.fox.stop();
    }

    private void send(Team t,boolean crate,int i) {
        if(t.task==BACK){tell(t,"狐狸正在送人回家");return;}
        if(crate&&!stocked(i)){tell(t,"物资已取走");return;}
        if(!crate&&!people[i].waiting()){tell(t,"已经有人前去护送");return;}
        int c=crate?STORES[i]:people[i].cell();
        if(!t.fox.go(c))return;
        t.task=crate?CRATE:OUTBOUND;t.who=i;t.idleFox=false;
        tell(t,crate?"狐狸去取补给了":"狐狸已出发   ·   "+PEOPLE[i]);
        sounds|=WHISTLE;
    }

    void apply(Team t,int kind,int arg) {
        Patrol a=t.self;
        switch(kind) {
            case MOVE:
                t.dx=arg%3-1;t.dy=arg/3-1;
                if(t.dx!=0||t.dy!=0){a.stop();t.goHome=false;}
                break;
            case WALK:
                int c=map.nearest(arg,7,false);
                if(c<0||!a.go(c)){tell(t,"附近没有能落脚的雪地");break;}
                t.dx=t.dy=0;t.goHome=false;
                break;
            case FIRE:heat(t);break;
            case SEND:send(t,false,arg);break;
            case FETCH:send(t,true,arg);break;
            case RECALL:
                if(t.task==BACK)tell(t,"等狐狸把人送到屋里");
                else {recall(t);tell(t,"已召回狐狸");}
                break;
            case SPRINT:
                if(t.cooldown<=0&&!a.onLine()) {
                    t.burst=.74;t.cooldown=3.7;
                    sounds|=DASH;
                }
                break;
            case ROPE:
                int start=anchor(t);
                if(!canBuild(t,arg)||!map.link(start,arg,ropeLimit())) {
                    tell(t,"需要两个空旷的落点");break;
                }
                t.reels--;
                record(t,-1,start,"架起索道");
                sounds|=BUILD;
                tell(t,"双向索道已通行   ·   点击对面可搭乘");
                rethink();
                break;
            case HOME:home(t);break;
            case RIDE:
                int lift=localLift(a.cell());
                if(lift>=0){a.go(map.other(lift));t.goHome=false;t.dx=t.dy=0;}
                else tell(t,"先靠近索架");
                break;
            case ASSIST:
                if(darkHut(a.cell())>=0)heat(t);
                else if(localLift(a.cell())>=0)apply(t,RIDE,0);
                else if(following(t.id)>0)home(t);
                else {
                    int id=nearestRequest(false);
                    if(id!=-1)apply(t,WALK,people[id].cell());
                }
                break;
            default:break;
        }
    }

    private void heat(Team t) {
        if(t.self.onLine())return;
        int cell=t.self.cell(),hut=darkHut(cell);
        if(t.logs==0){tell(t,"需要木柴   ·   找带斧头的补给堆");return;}
        if(hut!=-1) {
            hearths|=1<<hut;t.logs--;
            t.heat=100;sounds|=OPEN;
            record(t,-1,cell,NAMES[hut]+"开门");
            say(NAMES[hut]+"已开放   ·   同伴改走最近的暖屋",3);
            rethink();return;
        }
        if(!map.stable(cell)||closeHouse(cell,3)>=0){tell(t,"离开冰面和驿站，在雪地里生火");return;}
        for(Fire f:burning)if(dist(f.cell,cell)<3){tell(t,"这里已有炉火");return;}
        burning.add(new Fire(cell,tick));t.logs--;t.heat=100;sounds|=OPEN;
        record(t,-1,cell,"升起炉火");
        tell(t,"火光能让附近居民自行回家");
    }

    private void collect(Team t,int i,boolean fox) {
        if(!stocked(i))return;
        boolean cable=ropeBox(i);
        if(cable)t.reels++;
        else t.logs++;
        stored|=1<<i;
        tell(t,(fox?"狐狸带回":"补给   ·   ")+(cable?"绳索 +1":"木柴 +1"));
        sounds|=PICKUP;
    }

    private void rethink() {
        for(int i=0;i<=active;i++) {
            Team t=teams[i];
            if(t.goHome)t.self.home(hearths);
            if(t.task==BACK)t.fox.home(hearths);
        }
        for(Neighbour n:people)if(n.status==RETURN)n.body.home(hearths);
    }

    private void unlock(int id) {
        if(id==1) {
            map.repair();
            for(int i=0;i<=active;i++)teams[i].logs+=2;
        } else if(id==3) {
            for(int i=0;i<=active;i++)teams[i].reels+=2;
        } else if(id==5)hearths|=1<<BEACON;
        if(id==1||id==5)rethink();
    }

    private void deliver(Neighbour p,int i) {
        if(p.saved())return;
        Team team=teams[p.owner];
        if(p.status==FOX)recall(team);
        if(team!=player())echoSaves++;
        p.status=SAFE;p.atHome=i;
        p.x=x(PLACES[i]);p.y=y(PLACES[i]);p.z=0;
        announced=p.id;announcedEcho=team==player()?-1:team.id;until=tick+4*FPS;safe++;
        record(team,p.id,PLACES[i],PEOPLE[p.id]+"抵达");
        unlock(p.id);
        sounds|=DELIVER;noteUntil=0;
    }

    private void sendAlone(Neighbour p,int owner,boolean light) {
        if(p.saved()||p.status==RETURN)return;
        if(p.status==FOX)recall(teams[p.owner]);
        int cell=map.nearest(p.cell(),10,false);
        if(cell<0)return;
        p.body.reset(cell);
        p.owner=owner;p.status=RETURN;
        p.body.home(hearths);
        if(light) {
            paired++;
            record(teams[owner],-1,cell,"双灯接引");
            say("两盏灯照到了"+PEOPLE[p.id]+"   ·   正在自行回家",3.2);
            sounds|=TWIN;
        } else {
            say(PEOPLE[p.id]+"烤暖了身子，已经能自己回家",2.6);
        }
    }

    /** 两个时间分支在视野内连起灯光。线段扫过的人可以自己沿路回家。 */
    public boolean linked(int a,int b) {
        if(a==b||!visible(a)||!visible(b))return false;
        Patrol one=teams[a].self,two=teams[b].self;
        double d=Math.hypot(one.x()-two.x(),one.y()-two.y());
        return d>2.6&&d<=17.5;
    }

    private boolean illuminated(Neighbour p) {
        for(int i=0;i<active;i++)for(int j=i+1;j<=active;j++)if(linked(i,j)) {
            Patrol a=teams[i].self,b=teams[j].self;
            double dx=b.x()-a.x(),dy=b.y()-a.y();
            double u=((p.x-a.x())*dx+(p.y-a.y())*dy)/(dx*dx+dy*dy);
            if(u>.055&&u<.945&&Math.hypot(p.x-a.x()-u*dx,p.y-a.y()-u*dy)<1.60)return true;
        }
        return false;
    }

    private double rate(Patrol a) {
        int pos=a.cell();
        double snow=map.road(pos)?1.0:map.isFord(pos)?.93:.78;
        double exposure=warm(pos)?0:wind(a.x(),a.y());
        return snow*(1-.44*exposure);
    }

    private void walk(Team t) {
        Patrol a=t.self;
        a.begin();
        int n=following(t.id);
        if(t.finished&&n>0&&!t.goHome)home(t);
        t.cooldown=Math.max(0,t.cooldown-DT);
        t.burst=Math.max(0,t.burst-DT);
        double speed=(4.95-.56*n)*rate(a)*(t.burst>0?1.95:1);
        if(t.goHome||!a.free())a.advance(DT,speed);
        else a.steer(DT,speed,t.dx,t.dy);
        if(t.goHome&&a.free())t.goHome=false;
        if(a.onLine()&&!t.wasAboard){transits++;sounds|=BUILD;}
        t.wasAboard=a.onLine();
        a.finish(DT);
        if(t.finished&&n==0)return;
        boolean heat=warm(a.cell());
        double loss=(map.mission==2?1.67:1.1)+5.1*wind(a.x(),a.y())+(t.burst>0?2.2:0);
        t.heat=Math.max(0,Math.min(100,t.heat+DT*(heat?21.5:-loss)));
        if(t.heat<=0&&!a.onLine()) {
            for(Neighbour p:people)if(p.status==LEAD&&p.owner==t.id) {
                int c=map.nearest(p.cell(),12,false);
                p.status=WAIT;p.owner=NONE;p.warmth=18;
                p.x=x(c);p.y=y(c);p.z=0;p.body.reset(c);
            }
            int[] path=map.homePath(a.cell(),hearths);
            a.reset(path.length==0?PLACES[0]:path[path.length-1]);
            t.heat=77;t.dx=t.dy=0;t.goHome=false;
            if(t==player()){evacuations++;say("失温获救   ·   已返回暖屋，原地的居民仍需要接应",4.3);}
            sounds|=SLOW;
        }
        if(t.finished||a.onLine())return;
        for(int i=0;i<STORES.length;i++)if(stocked(i)&&a.gap(STORES[i])<1.65)collect(t,i,false);
    }

    private void fox(Team t) {
        Patrol f=t.fox;
        f.begin();
        if(t.task==NONE) {
            if(t.idleFox&&!t.self.onLine()&&f.gap(t.self.cell())<3.6) {
                f.atHeel(t.self,6);
            } else if(!t.finished) {
                t.idleFox=false;
                if(f.gap(t.self.cell())<1.35&&!f.onLine()) {
                    f.stop();t.idleFox=true;
                } else if(!t.self.onLine() && tick>=t.retarget && !f.onLine()) {
                    f.go(t.self.cell());t.retarget=tick+17;
                }
                f.advance(DT,7.5*rate(f));
            }
        } else if(t.task==CRATE) {
            if(!stocked(t.who))recall(t);
            else {
                f.advance(DT,FOX_SPEED*rate(f));
                if(f.gap(STORES[t.who])<1.28&&!f.onLine()) {
                    collect(t,t.who,true);
                    recall(t);
                }
            }
        } else {
            Neighbour p=people[t.who];
            if(t.task==BACK) {
                if(p.status!=FOX||p.owner!=t.id)recall(t);
                else f.advance(DT,4.86*rate(f));
            } else if(!p.waiting())recall(t);
            else {
                f.advance(DT,FOX_SPEED*rate(f));
                if(!f.onLine()&&f.gap(p.cell())<1.47) {
                    if(p.cold()&&!physician()) {
                        if(t.task!=GUARD)tell(t,PEOPLE[p.id]+"失温了   ·   狐狸在守护，请亲自接应");
                        t.task=GUARD;
                        if(t.finished)recall(t);
                    } else {
                        p.status=FOX;p.owner=t.id;
                        t.task=BACK;f.home(hearths);
                        tell(t,"狐狸接到了"+PEOPLE[p.id]+"，正送往暖屋");
                        sounds|=PICKUP;
                    }
                }
            }
        }
        f.finish(DT);
    }

    private void visit(Neighbour p) {
        if(p.saved())return;
        if(p.status==WAIT) {
            double exposure=wind(p.x,p.y);
            if(warm(p.cell()))p.warmth=Math.min(125,p.warmth+DT*3);
            else p.warmth=Math.max(0,p.warmth-(1+4*exposure)*DT);
            if(illuminated(p))sendAlone(p,active,true);
        }
        if((p.status==WAIT||p.status==LEAD||p.status==FOX)&&p.z<.01) {
            for(Fire f:burning)if(dist(p.cell(),f.cell)<4.85) {
                sendAlone(p,p.owner<0?active:p.owner,false);
                break;
            }
        }
        if(p.status==WAIT) {
            for(int i=0;i<=active;i++) {
                Team t=teams[i];
                if(!t.finished&&!t.self.onLine()&&following(i)<2&&t.self.gap(p.cell())<JOIN) {
                    if(p.cold()) {
                        p.delay+=DT;
                        if(p.delay<1.2){tell(t,"正为"+PEOPLE[p.id]+"裹上毛毯");return;}
                    }
                    p.owner=i;p.status=LEAD;
                    record(t,-1,p.cell(),"接到"+PEOPLE[p.id]);
                    tell(t,"已接到"+PEOPLE[p.id]+"   ·   点暖屋返程，或在雪地生火");
                    sounds|=PICKUP;
                    break;
                }
            }
        }
        if(p.status==WAIT)return;
        Team t=teams[p.owner];
        if(p.status==RETURN) {
            p.body.begin();p.body.advance(DT,4.56*rate(p.body));p.body.finish(DT);
            p.x=p.body.x();p.y=p.body.y();p.z=p.body.altitude();
            if(!p.body.onLine()) {
                int home=closeHouse(p.body.cell(),2.22);
                if(home>=0)deliver(p,home);
            }
        } else {
            Patrol a=p.status==LEAD?t.self:t.fox;
            int lag=8;
            if(p.status==LEAD)for(int i=0;i<p.id;i++)if(people[i].status==LEAD&&people[i].owner==p.owner)lag+=7;
            p.x=a.tailX(lag);p.y=a.tailY(lag);p.z=a.tailZ(lag);
            if(!a.onLine()) {
                int home=closeHouse(a.cell(),2.3);
                if(home>=0)deliver(p,home);
            }
        }
    }

    private void weather() {
        int front=nextStorm(),start=stormStart(front);
        boolean hit=elapsed()>=start&&elapsed()<start+stormLength();
        if(hit&&!storm){sounds|=GUST;say("暴风雪正在过境   ·   循路走，在灯下取暖",3.1);}
        storm=hit;
        if(map.ford()&&tick==FPS*(THAW-12))say("中段薄冰将在 12 秒后破裂   ·   可以提前架索",4.1);
        if(map.ford()&&tick>=THAW*FPS) {
            map.closeFord();
            rethink();
            sounds|=GUST;
            say("薄冰已断   ·   架设索道或绕道北桥",3.7);
        }
        for(int i=burning.size()-1;i>=0;i--)if(burning.get(i).remaining(tick)<=0)burning.remove(i);
    }

    void step() {
        weather();
        for(int i=0;i<=active;i++){walk(teams[i]);fox(teams[i]);}
        for(Neighbour p:people)visit(p);
        tick++;
    }
}
