package snowvalley.ui;

import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;
import static snowvalley.ui.PostInk.*;

import java.awt.event.KeyEvent;

import snowvalley.core.DeadLetter;
import snowvalley.core.DeadLetter.Event;
import snowvalley.core.DeadLetter.Item;
import snowvalley.core.DeadLetter.Place;
import snowvalley.core.Journal;

/** 《退信所》的取景、手势和场景切换。剧情事实和存档独立于动画时钟。 */
final class PostGame {
    enum View {
        COVER, RESET, ROOM, CHART, NOTES, MENU, LETTER, DIAL, PHONE, PHOTO, FATHER,
        DRAWER, DESK, CIRCULAR, SCOPE, BOOK, BOX, ORDER, CHILD, END
    }
    enum Motion { STILL, LIFT, LASH, STRIKE, INSERT, UNHOOK, WIND, TURN, DRAW, HIDE, DIVE, MARK, POST, UNFOLD, FLIP, WIPE, YEARS, GIVE }
    final PostArt art=new PostArt();
    final PostGrip grip=new PostGrip();
    final PostRigging rig=new PostRigging();
    final PostSkiff skiff=new PostSkiff();
    private final Journal journal;
    final boolean letterOnly;
    final GameAudio audio;
    DeadLetter story;
    View view=View.COVER;
    Motion motion=Motion.STILL;
    boolean legacy, soundChosen, highlight, portraitBack, direct, full;
    long now, entered, started, duration, arrived, passage=-10000, flash=-10000,
        warming=-10000, resonating=-10000, rising=-10000,
        serviceAt=-10000, mailed=-10000, pickupAt=-10000, reading=-10000;
    double mx,my,dx,dy,turn,dragDist,rub,pull,progress,split;
    private double yearStart;
    boolean moveForward;
    int year,frame,menu,focus=-1;
    Item selected,picked;
    int pickupX,pickupY;
    private double unit=1,left,top,angle;
    private String pressed="";
    private String speech="",pickupMessage="";
    private long until;
    private int touchX,touchY;
    boolean drawer, drag, showIntro;
    private View notesBack=View.ROOM;
    private View menuBack=View.ROOM;
    private boolean fadeToPast,sinking;
    private static final int DIVE_MS=1050;
    static final int WARMING_MS=1430;
    // 水线从画面底部上行，约三分之二时通过提灯顶端。
    private static final int LAMP_VISIBLE_MS=980;
    private final PostViews views=new PostViews();
    private final PostRooms rooms=new PostRooms();
    private final PostDetails details=new PostDetails();

    PostGame(Journal journal,GameAudio audio) {
        this(journal,audio,false);
    }
    PostGame(Journal journal,GameAudio audio,boolean letterOnly) {
        this.letterOnly=letterOnly;
        this.journal=journal;this.audio=audio;
        story=journal.letter();
        audio.score("post-theme");
    }

    void save() { if (story!=null) journal.saveLetter(story); }
    void close() { save();art.close(); }
    boolean is(Event event) { return story!=null&&story.seen(event); }
    boolean has(Item item) { return story!=null&&story.holds(item); }
    boolean ended(int y) { return journal.readEnding(y); }
    String warning() { return journal.notice(); }
    boolean busy() { return motion!=Motion.STILL; }
    boolean down(String id) { return pressed.equals(id); }
    String speech() { return now<until?speech:""; }
    long speechLeft() { return until-now; }
    boolean warmBefore() { return fadeToPast; }
    boolean changing() {return motion==Motion.YEARS||drag&&down("year");}
    private void score() {
        boolean past=view==View.END?year!=1999:is(WARM);
        audio.score(past?"post-evening":"post-theme");
    }

    Object page() {
        if (view==View.ROOM) return story.here();
        return view;
    }

    void openLegacy() {
        if (letterOnly) return;
        save();legacy=true;cancel();audio.score("night");
    }
    void cover() {
        legacy=false;cancel();audio.score("post-theme");
        menu=0;focus=-1;open(View.COVER);
    }
    void sound() {
        soundChosen=true;
        audio.toggle();
    }
    private void start(boolean fresh) {
        if (fresh||story==null) {
            story=new DeadLetter();
            showIntro=true;
            pickupAt=passage=rising=resonating=warming=reading=serviceAt=flash=mailed=-10000;
            picked=null;
            drawer=false;
        }
        if (!soundChosen&&!audio.enabled()) { soundChosen=true;audio.toggle(); }
        save();
        if (story.posted()) {
            year=story.endingCode();
            open(View.END);
        } else {
            arrive(story.here());
            if (showIntro) {
                say("邮局明天就拆。偏在今晚，有人打来了电话。",5200);
                showIntro=false;
            }
        }
    }

    private void open(View next) {
        cancel();grip.clear();
        view=next;frame=0;focus=-1;entered=now;until=0;selected=null;
        direct=false;portraitBack=false;
        switch (next) {
            case COVER:menu=0;art.prefetch("cover","office");break;
            case LETTER:case DRAWER:case DESK:case CIRCULAR:art.prefetch("book");break;
            case PHOTO:art.prefetch("family","book");break;
            case END:score();break;
            case CHILD:art.prefetch("child","home");break;
            case BOX:art.prefetch(story.date()==1979?"past":"today");break;
            default:break;
        }
    }
    private void arrive(Place place) {
        if (!story.go(place)) return;
        open(View.ROOM);arrived=now;drawer=false;rig.tick(this);score();
        if(is(WOUND)) art.prefetch(story.background(is(WARM)),story.background(!is(WARM)));
        if (place==PIER||place==WOODS) audio.play("watch-wind");
        switch (place) {
            case OFFICE:art.prefetch("desk","call",is(WARM)?"forest79":"forest",is(WARM)?"pier79":"pier");break;
            case HOUSE:art.prefetch("dial","memory","cottage");break;
            case BELOW:art.prefetch("book","father","dry");break;
            case PIER:if (is(BOAT)) art.prefetch("sunken");break;
            case WOODS:art.prefetch("cottage","box");break;
            default:break;
        }
        save();
    }
    private void travel(Place place) {
        if (place==BELOW&&!is(BOAT)) {
            say(is(BEAM)?"渡口水下有一条船。雾钟能把它叫上来。":"老候船厅沉在湖底。先去渡口找船。");return;
        }
        if (place==story.here()) { back();return; }
        if (place==BELOW) {
            if (view==View.CHART) open(View.ROOM);
            art.prefetch("sunken");
            int wait=(int)Math.max(0,rising+PostSkiff.LANDING_MS-now);
            sinking=false;
            moving(Motion.DIVE,DIVE_MS+wait);
            if (wait>0) say("等船靠稳，就能上船了。",wait);
        } else {
            boolean surfacing=story.here()==BELOW;
            arrive(place);
            if (surfacing) passage=now;
        }
    }
    private void notes() {
        if (view==View.NOTES) { back();return; }
        notesBack=view;
        open(View.NOTES);
    }
    private void chart() {
        if (view==View.CHART) { back();return; }
        open(View.CHART);
    }
    private void back() {
        if (busy()) return;
        if (!pressed.isEmpty()) {cancel();selected=null;until=0;return;}
        if (selected!=null) {selected=null;until=0;return;}
        switch(view) {
            case COVER:break;
            case RESET:cover();break;
            case ROOM:menuBack=view;open(View.MENU);break;
            case MENU:open(menuBack);break;
            case NOTES:open(notesBack);break;
            case END:cover();break;
            default:open(View.ROOM);break;
        }
    }

    private void say(String line) { say(line,3650); }
    private void say(String line,int time) { speech=line;until=now+time; }
    private void moving(Motion action,int ms) {
        started=now;duration=ms;motion=action;progress=0;until=0;
    }
    void tick(long time) {
        now=time;
        if (busy()) {
            if (motion==Motion.DIVE) {
                long remaining=duration-(time-started);
                progress=clamp(1-remaining/(double)DIVE_MS);
                if (remaining<=DIVE_MS&&!sinking) {sinking=true;audio.play("post-sink");}
            } else progress=clamp((double)(time-started)/duration);
            if (motion==Motion.YEARS) split=yearStart+(moveForward?1-yearStart:-yearStart)*ease(progress);
            if (motion==Motion.MARK&&progress>=PostGrip.IMPACT&&story.date()!=year) {
                story.stamp(year);audio.play("post-punch");save();
            }
            if (progress>=1) finish();
        }
        rig.tick(this);
    }
    private void finish() {
        Motion old=motion;
        motion=Motion.STILL;
        switch(old) {
            case UNHOOK:takeGlass();break;
            case LIFT:
                open(View.ROOM);say(pickupMessage);break;
            case LASH:
                if (story.doEvent(TIED)) say("围巾系牢了。往下拉。");
                break;
            case STRIKE:
                boolean had=is(BOAT);
                if (story.doEvent(BELL)) {
                    audio.play("post-bell");resonating=now;
                    if (!had&&is(BOAT)) {rising=now;art.prefetch("sunken");}
                    if (!is(BEAM)) say("钟响了。船没有来。灯塔还是黑的。");
                    else if (!had) say("水底的船，正翻过来。");
                    else say("有人在水下，敲了两声作为回答。");
                }
                break;
            case INSERT:
                if (story.doEvent(FITTED)) say("灯片嵌进去了。试试下面的红摇柄。");
                break;
            case DRAW:
                drawer=true;
                if (story.seen(ORDER)) open(View.DESK);
                else say("两枚日戳。旧的那枚，竟然还沾着湿印泥。");
                break;
            case HIDE:drawer=false;break;
            case UNFOLD:story.doEvent(OPEN);break;
            case FLIP:portraitBack=!portraitBack;break;
            case WIND:
                fadeToPast=is(WARM);
                story.doEvent(is(WOUND)?WARM:WOUND);
                score();audio.play("watch-echo");open(View.ROOM);
                art.prefetch(is(WARM)?"forest79":"forest",is(WARM)?"tower79":"tower");warming=now;
                say(is(WARM)?"一九七九年。炉子还热着。拖动左上角的年份，能把时间拨回去。":"二十年过去，桌上只剩一只杯子。",5700);
                break;
            case YEARS:
                if (moveForward) {
                    story.doEvent(WARM);score();
                    if (story.here()==BELOW&&is(WARM)&&!is(MITTEN)) say("木椅上，落着我的一只手套。");
                    else if (story.here()==WOODS&&is(WARM)) say("她还没去湖边。");
                }
                split=yearStart=0;warming=-10000;
                break;
            case GIVE:
                if (story.returnMitten()) {
                    year=0;open(View.END);mailed=now;audio.play("watch-echo");
                }
                break;
            case TURN:
                story.doEvent(BEAM);audio.play("watch-echo");
                say("红光扫过旧渡口。有条船，倒扣在水底。",4500);break;
            case DIVE:
                if (is(WARM)) story.doEvent(WARM);
                arrive(BELOW);passage=now;
                say("水里的钟，也停在十点十分。",4200);break;
            case WIPE:discover();break;
            case MARK:
                if (story.date()!=year) story.stamp(year);
                say("寄往 "+year+" 年。把信送到白桦林的红邮筒。",4800);
                break;
            case POST:
                if (story.mail()) {
                    open(View.END);mailed=now;
                    audio.play(year==1979?"post-bell":"watch-echo");
                }
                break;
            default:break;
        }
        turn=pull=0;grip.clear();
        save();
    }
    private void takeGlass() {
        take(FILTER,Item.GLASS,1264,309,"红玻璃边上刻着一座灯塔。");
    }

    private void take(Event fact,Item item,int x,int y,String message) {
        if (!story.doEvent(fact)) return;
        picked=item;pickupAt=now;pickupX=x;pickupY=y;
        selected=null;
        if (view!=View.ROOM) {
            pickupMessage=message;
            moving(Motion.LIFT,440);
        } else say(message);
        save();
    }

    void cancel() {
        if (!busy()&&drag&&!pressed.isEmpty()) grip.drop(this,pressed);
        pressed="";drag=false;dragDist=0;dx=dy=0;
        if (!busy()) {turn=pull=split=0;}
    }

    void pointer(int x,int y) {
        mx=(x-left)/unit;my=(y-top)/unit;
        if (pressed.isEmpty()) return;
        dx=mx-touchX;dy=my-touchY;
        double step=Math.hypot(dx,dy);
        drag=drag||step>8;
        if (!drag) return;
        if ("year".equals(pressed)) split=clamp(mx/W);
        if ("smudge".equals(pressed)) {
            if (mx>844&&mx<1440&&my>170&&my<740) {
                details.wipe((int)mx,(int)my);
                rub=clamp(rub+Math.hypot(mx-lastX,my-lastY)/570);
                if (rub>=.97&&!is(READ)) discover();
            }
        }
        lastX=mx;lastY=my;
        dragDist=Math.max(dragDist,step);
        if ("crank".equals(pressed)||"wind".equals(pressed)) {
            double next=pointerAngle();
            double delta=Math.atan2(Math.sin(next-angle),Math.cos(next-angle));
            boolean key="wind".equals(pressed);
            double r=Math.hypot(mx-(key?PostGrip.CLOCK_X:PostGrip.AXLE_X),my-(key?PostGrip.CLOCK_Y:PostGrip.AXLE_Y));
            if (r>12) {
                if (Double.isFinite(angle)) turn=Math.max(-TAU,Math.min(TAU,turn+delta));
                angle=next;
            } else angle=Double.NaN;
        } else if ("pull".equals(pressed)) pull=clamp(dy/88);
        else if ("send".equals(pressed)) pull=clamp(-dy/286);
        else if ("offer".equals(pressed)) pull=clamp(-dx/380);
    }
    private double lastX,lastY;
    /** 松手之后从最后的角度完成这一圈，不让手柄突然跳回起点。 */
    double rotation() { return grip.angle(this); }
    private double pointerAngle() {
        return PostGrip.polar("wind".equals(pressed),mx,my);
    }
    void press(String id,boolean right) {
        if (busy()) return;
        if (right) { back();return; }
        grip.clear();
        if (id.startsWith("carry")&&picked!=null&&id.equals("carry"+picked.name())) pickupAt=-10000;
        pressed=id;touchX=(int)mx;touchY=(int)my;
        drag=false;dragDist=0;turn=pull=0;
        lastX=mx;lastY=my;angle=pointerAngle();
        if (("wind".equals(id)&&Math.hypot(mx-PostGrip.CLOCK_X,my-PostGrip.CLOCK_Y)<12)||
                ("crank".equals(id)&&Math.hypot(mx-PostGrip.AXLE_X,my-PostGrip.AXLE_Y)<12)) angle=Double.NaN;
    }
    void release(String id) {
        if (pressed.isEmpty()||busy()) {cancel();return;}
        String from=pressed;
        grip.drop(this,from);
        pressed="";
        if ("year".equals(from)) {
            if (!drag) split=0;
            changeYear(!drag||dx>165);
        } else if (from.startsWith("carry")&&drag) {
            selected=null;until=0;
            if (!id.isEmpty()&&!id.startsWith("carry")) {
                selected=Item.valueOf(from.substring(5));
                use(id);
            }
        } else if ("smudge".equals(from)&&!is(READ)) {
            if (!drag||rub>.69) moving(Motion.WIPE,600);
            else say("再擦几下，墨迹下面还有字。",1750);
        } else if (drag) {
            // 拖回原位或中途松手时，不能再把同一次松手当成轻点。
            switch (from) {
                case "drawer":case "shut":
                    if (drawer&&dy<-28) act("shut");
                    else if (!drawer&&dy>28) act("drawer");
                    break;
                case "offer":if (pull>.67||"give".equals(id)) act("give");break;
                case "send":if (pull>.46) act(from);break;
                case "pull":if (pull>.34) act(from);break;
                case "crank":case "wind":
                    if (Math.abs(turn)>.7||(Math.abs(turn)>.30&&dragDist>95)) act(from);
                    break;
                case "date79":case "date99":
                    if (PostDetails.onOrder(mx,my)) act(from);
                    break;
                default:if (from.equals(id)) act(id);break;
            }
        } else if (from.equals(id)) act(id);
        cancel();
    }

    private void changeYear(boolean change) {
        if (!is(WOUND)||view!=View.ROOM) return;
        selected=null;
        yearStart=split;moveForward=change;
        if (change) audio.play("watch-echo");
        moving(Motion.YEARS,(int)(320+450*(change?1-split:split)));
    }

    private void use(String id) {
        if (selected!=null) {
            boolean ok=false;
            switch (selected) {
                case KEY:ok="dial".equals(id);break;
                case SCARF:ok="tie".equals(id);break;
                case GLASS:ok="fit".equals(id);break;
                case SPECS:ok="man".equals(id);break;
                case MITTEN:ok="child".equals(id);break;
                case ORDER:ok="drawer".equals(id)||"mailbox".equals(id)||"order".equals(id);break;
                default:break;
            }
            if (!ok) { say(itemClue(selected));selected=null;return; }
            selected=null;
        }
        interact(id);
    }
    private String itemClue(Item item) {
        switch(item) {
            case KEY:return "方孔的钥匙。老宅的落地钟上也有个方孔。";
            case GLASS:return "灯片边上刻着一座塔。";
            case SCARF:return "围巾很结实，能当旧渡口的钟绳。";
            case SPECS:return "镜腿上刻着父亲的名字。得还给他。";
            case MITTEN:return "一九七九年的白桦林。那个孩子还在等我。";
            default:return story.date()==0?"停航单上还缺一枚退信所的日戳。":"单子盖了戳，可以投进林中的红邮筒了。";
        }
    }
    void act(String id) {
        if (busy()||id==null||id.isEmpty()) return;
        if (id.startsWith("visit")) { travel(Place.valueOf(id.substring(5)));return; }
        if (id.startsWith("carry")) {
            Item item=Item.valueOf(id.substring(5));
            if (has(item)) {
                if (item==Item.ORDER&&selected==item) { open(View.ORDER);return; }
                selected=selected==item?null:item;
                if (selected!=null) say(itemClue(item),2950);
                else until=0;
            }
            return;
        }
        switch (id) {
            case "begin":start(false);break;
            case "fresh":if (story==null||story.posted()) start(true);else open(View.RESET);break;
            case "resetNow":start(true);break;
            case "legacy":openLegacy();break;
            case "audio":sound();break;
            case "cover":save();cover();break;
            case "pause":menuBack=view;open(View.MENU);break;
            case "chart":chart();break;
            case "year":changeYear(true);break;
            case "notes":notes();break;
            case "help":direct=!direct;break;
            case "back":back();break;
            case "left":case "right":travel(story.here().next("left".equals(id)?-1:1));break;
            case "again":
                if (story.chooseAgain()) {
                    drawer=true;arrived=now;save();open(View.DESK);score();
                }
                break;
            case "read79":case "read99":case "readHome":
                year="read79".equals(id)?1979:"readHome".equals(id)?0:1999;
                if (ended(year)) {mailed=-10000;open(View.END);}
                break;
            default:
                if (view==View.ROOM) use(id);else interact(id);
                break;
        }
        if (view!=View.COVER) save();
    }

    private void interact(String id) {
        switch(id) {
            case "phone":story.doEvent(CALL);open(View.PHONE);break;
            case "more":
                if (++frame>=dialogue().length) back();else entered=now;
                break;
            case "letter":open(View.LETTER);break;
            case "breakSeal":moving(Motion.UNFOLD,780);break;
            case "key":take(KEY,Item.KEY,724,620,"这把钥匙是给家里那座落地钟上弦的。");break;
            case "sort":story.doEvent(RACK);open(View.CIRCULAR);break;
            case "glasses":open(View.DRAWER);break;
            case "specs":take(GLASSES,Item.SPECS,534,496,"镜腿上刻着两个字。梁舟。");break;
            case "officeTime":say(is(WARM)?"晚上七点。再过三个多小时，整个湖区都会停电。":"十点十分。那天，整个湖区一起停了电。");break;
            case "drawer":
                if (!drawer) moving(Motion.DRAW,405);
                else open(View.DESK);
                break;
            case "shut":moving(Motion.HIDE,320);break;
            case "lamp":story.doEvent(LAMP);flash=now;
                if (is(LAMP)) say(is(ORDER)?"那人在门口等我的回信。":"门后，站着一个人。");
                break;
            case "shadow":say(is(LAMP)?"光一亮，鱼的影子就变成了他的侧脸。":"它在朝门外游。玻璃的另一边，明明没有水。");break;
            case "window":say(is(BEAM)?"灯塔亮了。光落在渡口右边。":"湖面静得像张没冲洗的相纸。");break;
            case "boat":travel(BELOW);break;
            case "woods":travel(WOODS);break;
            case "child":
                if (has(Item.MITTEN)&&has(Item.ORDER)) open(View.CHILD);
                else if (has(Item.MITTEN)) say("她说，她在找爸爸。也许值班簿上有他的去向。");
                else say("「我在找一只手套。你去过候船厅吗？」",4400);
                break;
            case "offer":case "give":moving(Motion.GIVE,1640);break;
            case "lantern":say("那盏灯烧了一整夜。两只红靴子，排得整整齐齐。");break;
            case "tree":take(SCARF,Item.SCARF,610,457,"围巾上缝着我的名字。湿的。");break;
            case "prints":say("脚印从屋里出来，一直通到树下。没有回去的。");break;
            case "tie":
                if (has(Item.SCARF)) {
                    moving(Motion.LASH,415);
                } else say("钟绳断了。白桦林里挂着一条长围巾。");
                break;
            case "pull":
                if (is(TIED)) { rig.strike(grip);moving(Motion.STRIKE,195); }
                break;
            case "jetty":say(is(BEAM)?"钟声能把倒影唤上岸。":"红灯引路，雾钟接船。这是渡口的老规矩。");break;
            case "hidden":say("船在水下。要让雾钟响起来。");break;
            case "clock":
            case "dial":open(View.DIAL);break;
            case "wind":
                if (is(WOUND)||has(Item.KEY)) { audio.play("post-windup");moving(Motion.WIND,1260); }
                else say("少了一把方孔钥匙。退信所桌上那封信，摸着很沉。");
                break;
            case "glass":
                if (has(Item.GLASS)||is(FITTED)) say("提灯里只剩一圈旧铜。");
                else if (is(WARM)) {
                    long wait=warming+LAMP_VISIBLE_MS-now;
                    if (wait>0) moving(Motion.UNHOOK,(int)wait);else takeGlass();
                }
                else say("灯罩碎了。照片上，这儿原先有块红玻璃。");
                break;
            case "cups":say(is(WARM)?"他的茶不放糖。我的那杯有两块。":"另一只杯子留下的印子，怎么也擦不掉。");break;
            case "picture":story.doEvent(PORTRAIT);open(View.PHOTO);break;
            case "flip":moving(Motion.FLIP,480);break;
            case "fish":story.doEvent(WINDOWS);say(is(WARM)?"月亮挂在原来那尾鱼的位置。":"鱼在窗外游。这里可是山坡上。");break;
            case "hearth":say(is(WARM)?"毛线手套烤在炉边，只有右手那只。":"灰里有半截烧焦的红线。");break;
            case "boots":say("八岁那年，我只穿这双红靴子。");break;
            case "fit":
                if (has(Item.GLASS)) moving(Motion.INSERT,435);
                else if (!is(FITTED)) say("缺一片圆形红玻璃。老宅壁炉上有一盏同样的灯。");
                else say(is(BEAM)?"灯镜正对着旧渡口。":"还得转动下面的摇柄。");
                break;
            case "crank":
                if (is(BEAM)) {open(View.SCOPE);break;}
                if (!is(FITTED)) {say("光是白的。先把红色灯片装进灯镜中央。");break;}
                audio.play("post-windup");moving(Motion.TURN,1060);break;
            case "radio":story.doEvent(RADIO);
                say(is(BEAM)?"「收到红灯信号。请在旧渡口敲响雾钟。」":"「红灯引路，雾钟接船。再重复一遍……」",4800);break;
            case "scope":open(View.SCOPE);break;
            case "waterTime":changeYear(true);break;
            case "mitten":take(MITTEN,Item.MITTEN,256,679,"这一只没掉进冰窟。她还在白桦林里找它。");break;
            case "hat":say("一顶湿漉漉的帽子。方才还戴在他的头上。");break;
            case "man":
                if (has(Item.SPECS)) story.doEvent(FACE);
                if (is(FACE)) open(View.FATHER);
                else say("他伸手推了推鼻梁上的空气。眼镜还在退信所的分信柜里。",4750);
                break;
            case "service":serviceAt=now;audio.play("post-bell");say("铃声散开。他的手指，落在值班簿上。");break;
            case "stack":say("二十封退信。每年生日，他都给我写一封。");break;
            case "floor":story.doEvent(FLOOR);say("每一封的收件人，都是八岁的我。");break;
            case "underbox":say(is(WARM)?"邮筒里传来水声。":"投进这只邮筒的东西，只能寄到水下。岸边那只还在林子里。");break;
            case "ledger":
                rub=is(READ)?1:0;open(View.BOOK);break;
            case "smudge":if (!is(READ)) moving(Motion.WIPE,600);break;
            case "collect":take(ORDER,Item.ORDER,1128,620,"停航单还没盖戳。日戳就放在退信所的书桌抽屉里。");break;
            case "order":open(View.ORDER);break;
            case "date79":case "date99":
                if (!has(Item.ORDER)) {say("柜里只有两枚日戳。应该还有一封没送出去的信。");break;}
                year="date79".equals(id)?1979:1999;
                if (story.date()==year) {say("信上的日期已经是 "+year+" 年了。");break;}
                grip.previousDate=story.date();
                moving(Motion.MARK,865);break;
            case "leaveDesk":open(View.ROOM);drawer=false;say("林中的红邮筒通往 "+story.date()+" 年。");break;
            case "mailbox":
                if (!has(Item.ORDER)) say("投信口里有水声。底下似乎还有一只邮筒。");
                else if (story.date()==0) say("没有日戳，信不知道该去哪一年。回退信所拉开书桌抽屉。");
                else {year=story.date();open(View.BOX);}
                break;
            case "send":
                if (story.date()!=0&&has(Item.ORDER)) {year=story.date();moving(Motion.POST,985);}
                break;
            default:break;
        }
    }

    String[][] dialogue() {
        if (view==View.FATHER) {
            return new String[][]{
                {"「小禾。你怎么长这么高了？」","他摊开手。","是我丢在冰上的那只手套。"},
                {"「爸爸，你怎么知道我在那儿？」","「你把围巾系在了钟上。","我听得见。」"},
                {"我问他，冷不冷。","他想了想，反问我，","「那晚的汤，你喝了吗？」"}
            };
        }
        if (is(ORDER)) return new String[][]{
                {"「姐姐，你拿到了吗？」","我看着停航单上的名字。"},
                {"「如果寄给爸爸，","他还会来找我吗？」"}};
        return new String[][]{
            {"「喂？是退信所吗？」","「我在冰上。","你看得见爸爸的船吗？」"},
            {"「你叫什么名字？」","「梁禾。八岁。」","那是我的名字。"},
            {"「爸爸把钥匙寄给你了。","钟一响，家里的灯就亮了。」","听筒里，只剩下水声。"}
        };
    }

    private void discover() {
        if (story.doEvent(READ)) {
            rub=1;reading=now;audio.play("watch-echo");save();
        }
    }

    String[] clue() {
        if (story!=null&&story.posted()) return new String[]{"今晚的调查告一段落。","封面留着读过的结局。","选择「重温结局」，再点「重选邮戳」。"};
        if (!is(OPEN)) return new String[]{"桌上有封写给我的信。","信角硌着一块硬东西。","回退信所，拆开桌上的火漆信封。"};
        if (!is(KEY)) return new String[]{"纸上压着一把黄铜钥匙。","它的齿，是个空心的方口。","翻开退信所桌上的信，拿走上弦钥匙。"};
        if (!is(WOUND)) return new String[]{"家里的钟停了整整二十年。","父亲说，钥匙还在，钟就能走。","去老宅，点落地钟，转动表盘上的钥匙。"};
        if (!is(FILTER)) return new String[]{"红色的玻璃能给水下的船引路。","记得它在壁炉上头。",is(WARM)?"取下老宅壁炉上的红色灯片。":"把老宅的钟拨回过去，再去看壁炉上的灯。"};
        if (!is(FITTED)) return new String[]{"玻璃边上刻着塔的形状。","灯塔的光缺了一种颜色。","进入灯塔，把灯片嵌进透镜中心。"};
        if (!is(BEAM)) return new String[]{"灯镜也有自己的发条。","转动它，就能把光送到湖上。","转动灯塔透镜右下方的红摇柄。"};
        if (!is(SCARF)) return new String[]{"雾钟的绳子早就断了。","那条红围巾，或许还在树上。","去白桦林，取下树枝上的红围巾。"};
        if (!is(TIED)) return new String[]{"围巾的末端打了一个旧绳结。","是父亲教我系船的结。","去旧渡口，把围巾系在铜钟下方。"};
        if (!is(BOAT)) return new String[]{"雾钟能让湖底的人听见我们。","我还想再听一遍它的声音。","拉动围巾，让渡口的钟响起来。"};
        if (!story.visited(BELOW)) return new String[]{"那条船在等我。","船桨还是干的。","登上旧渡口右侧的小船。"};
        if (!is(ORDER)) return new String[]{"值班簿上有一页始终没干。","那天夜里，究竟是谁上了船？","查看水下候船厅桌上的值班簿，擦去墨迹，取走停航单。"};
        if (story.date()==0) return new String[]{"停航单没有日期。","退信所的日戳还在老地方。","回退信所拉开书桌的长抽屉，给停航单盖戳。"};
        return new String[]{"这封信可以寄往任何一年。","但我只能把它投进去一次。","在白桦林点红邮筒，把信往上推入投信口。"};
    }

    void key(int key,String hot) {
        if (motion==Motion.LIFT) finish();
        if (busy()) return;
        if (key==KeyEvent.VK_ESCAPE||key==KeyEvent.VK_BACK_SPACE) {back();return;}
        if (key==KeyEvent.VK_S) {sound();return;}
        if (view==View.COVER) {
            if (key==KeyEvent.VK_H||key==KeyEvent.VK_F1) {notes();return;}
            if (key==KeyEvent.VK_DOWN||key==KeyEvent.VK_UP) {
                int length=views.entries(this).length;
                menu=(menu+length+(key==KeyEvent.VK_DOWN?1:-1))%length;
                focus=menu;
            } else if (key==KeyEvent.VK_ENTER||key==KeyEvent.VK_SPACE) {
                act(views.entries(this)[focus<0?0:menu]);
            }
            return;
        }
        if (view==View.ROOM) {
            if (key==KeyEvent.VK_LEFT||key==KeyEvent.VK_A) {act("left");return;}
            if (key==KeyEvent.VK_RIGHT||key==KeyEvent.VK_D) {act("right");return;}
            if (key==KeyEvent.VK_M) {chart();return;}
            if (key==KeyEvent.VK_T) {changeYear(true);return;}
            if (key==KeyEvent.VK_F1||key==KeyEvent.VK_H) {notes();return;}
        } else if (view==View.CHART&&key==KeyEvent.VK_M||view==View.NOTES&&
                (key==KeyEvent.VK_H||key==KeyEvent.VK_F1)) {back();return;}
        else if (key==KeyEvent.VK_DOWN&&view!=View.END) {back();return;}
        if (key==KeyEvent.VK_ENTER||key==KeyEvent.VK_SPACE&&view!=View.ROOM) {
            if (view==View.PHONE||view==View.FATHER) act("more");
            else if (view==View.LETTER) act(!is(OPEN)?"breakSeal":is(KEY)?"back":"key");
            else if (view==View.DIAL) act("wind");
            else if (view==View.BOOK) act(!is(READ)?"smudge":is(ORDER)?"back":"collect");
            else if (view==View.BOX) act("send");
            else if (view==View.PHOTO) act("flip");
            else if (view==View.CHILD) act("give");
            else if (view==View.NOTES) act("help");
            else if (!hot.isEmpty()) act(hot);
        }
    }

    void draw(PaintKit p,boolean fullscreen,boolean peek) {
        full=fullscreen;highlight=peek;
        try (PostInk k=new PostInk(p,art)) {
            unit=k.u;left=p.left;top=k.top;
            switch(view) {
                case COVER:case RESET:case END:case NOTES:case CHART:case MENU:
                    views.draw(k,this);break;
                case ROOM:
                    rooms.draw(k,this);views.hud(k,this);break;
                default:
                    details.draw(k,this);
                    if (motion!=Motion.GIVE) views.back(k,this);break;
            }
            views.foreground(k,this);
            if (busy()) p.hits.clear();
            else if (!drag) k.tooltip();
        }
    }
}
