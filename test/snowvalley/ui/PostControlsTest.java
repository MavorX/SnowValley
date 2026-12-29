package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import snowvalley.core.DeadLetter;
import snowvalley.core.Journal;
import snowvalley.core.QuestionBank;
import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;

/** 使用实际绘图提供的命中区域驱动手势，包含轻点、拖动物件、拖一半折返和两次改戳。 */
public final class PostControlsTest {
    private final EnumSet<PostGame.View> views=EnumSet.noneOf(PostGame.View.class);
    private final EnumSet<DeadLetter.Event> events=EnumSet.noneOf(DeadLetter.Event.class);
    private final EnumSet<DeadLetter.Place> past=EnumSet.noneOf(DeadLetter.Place.class);
    private final EnumSet<DeadLetter.Place> present=EnumSet.noneOf(DeadLetter.Place.class);
    private final List<PaintKit.Hit> hits=new ArrayList<>();
    private final BufferedImage screen=new BufferedImage(1138,640,BufferedImage.TYPE_INT_RGB);
    private final Art art=new Art();
    private final GameAudio sound=new GameAudio();
    private final PostGame game;
    private int x=-1,y=-1,wing=111,presses;
    private long time=100;

    private PostControlsTest(Journal journal) {
        PaintKit.loadType();
        game=new PostGame(journal,sound);
        game.soundChosen=true;
    }
    private void check(boolean ok,String label) {
        if (!ok) throw new AssertionError(label+" in "+game.view);
    }
    private void paint() {
        game.tick(time);
        views.add(game.view);
        for (DeadLetter.Event e:DeadLetter.Event.values()) if (game.is(e)) events.add(e);
        if (game.view==PostGame.View.ROOM&&!game.busy()) {
            (game.is(WARM)?past:present).add(game.story.here());
        }
        hits.clear();
        Graphics2D g=screen.createGraphics();
        try {
            g.scale(.8,.8);g.translate(111,0);
            game.draw(new PaintKit(g,art,time,x,y,hits,wing),false,false);
        } finally {g.dispose();}
    }
    private void tick(int ms) {time+=ms;paint();}
    private String over() {
        for (int i=hits.size()-1;i>=0;i--) if (hits.get(i).bounds.contains(x,y)) return hits.get(i).id;
        return "";
    }
    private void move(String id) {
        for (PaintKit.Hit h:hits) {
            if (!id.equals(h.id)) continue;
            Rectangle area=h.bounds;
            for (double r:new double[]{.5,.75,.25}) {
                x=(int)area.getCenterX();y=area.y+(int)(area.height*r);
                if (over().equals(id)) { game.pointer(x,y);return; }
            }
        }
        throw new AssertionError("missing hit "+id+" at "+game.view+" after "+presses);
    }
    private void press(String id) { paint();move(id);game.press(id,false);presses++; }
    private void release() {
        game.release(over());
        if (game.busy()) {
            tick((int)game.duration/2);
            check(hits.isEmpty(),"input locked during "+game.motion);
            tick((int)game.duration/2+2);
        }
        tick(80);
    }
    private void click(String ids) {
        for (String id:ids.split(" ")) {press(id);release();}
    }
    private void drag(String from,String to) {
        press(from);move(to);tick(95);release();
    }
    private void moveBy(int dx,int dy) {
        x+=dx;y+=dy;game.pointer(x,y);tick(48);
    }

    private void returnToOrigin(String id,int dx,int dy) {
        press(id);
        moveBy(dx,dy);
        moveBy(-dx,-dy);
        check(game.drag&&id.equals(over()),"test must finish over "+id);
        game.release(over());
        check(!game.busy(),"cancelled drag must not activate "+id);
        tick(80);
    }
    private void dropKeyOnWall() {
        press("carryKEY");
        x=600;y=95;game.pointer(x,y);
        check(game.drag&&over().isEmpty(),"empty wall");
        release();
        check(game.selected==null&&game.has(DeadLetter.Item.KEY),"drop on empty space releases selection");
    }
    /** 同一图案转动四分之一圈，物理尺寸没有变，轮廓不应突然变虚。 */
    private long contour(int index,int quarterTurns) {
        BufferedImage sample=new BufferedImage(256,256,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=sample.createGraphics();
        g.translate(111,0);
        try (PostInk ink=new PostInk(new PaintKit(g,art,0,-1,-1,hits,111),game.art)) {
            ink.g.setTransform(new java.awt.geom.AffineTransform());
            ink.g.rotate(quarterTurns*Math.PI*.5,128,128);
            ink.prop(index,128,128,140);
        } finally {g.dispose();}
        long result=0;
        for (int j=1;j<256;j++) for (int i=1;i<256;i++) {
            int value=sample.getRGB(i,j)>>>24;
            int dx=value-(sample.getRGB(i-1,j)>>>24);
            int dy=value-(sample.getRGB(i,j-1)>>>24);
            result+=dx*dx+dy*dy;
        }
        return result;
    }

    private void rotations() {
        for (int item:new int[]{PostArt.KEY,PostArt.GLASS}) {
            long base=contour(item,0);
            check(base>0,"empty sprite");
            for (int quarter=1;quarter<=3;quarter++) {
                long score=contour(item,quarter);
                check(score>.90*base,"soft edge at "+quarter*90+" degrees, "+score+" vs "+base);
            }
        }
        System.out.println("POST ART PASS  key and filter edges at 0/90/180/270 degrees");
    }

    private void key(int code) {
        game.key(code,over());
        if (game.busy()) tick((int)game.duration+1);
        tick(80);
    }

    private void inspectBeforeOpening() {
        key(KeyEvent.VK_F1);key(KeyEvent.VK_ENTER);
        check(game.view==PostGame.View.NOTES&&game.direct,"help before first save");
        key(KeyEvent.VK_H);
        key(KeyEvent.VK_UP);key(KeyEvent.VK_DOWN);key(KeyEvent.VK_ENTER);
        check(game.view==PostGame.View.ROOM,"keyboard starts investigation");
        key(KeyEvent.VK_T);
        check(!game.is(WARM),"no time switch before clock");
        click("sort back shadow lamp shadow officeTime window");
        check(game.is(RACK)&&game.is(LAMP),"letter rack and lamp");
        click("lamp drawer shut");
        check(!game.drawer&&!game.is(LAMP),"shut drawer and switch off");
        checkSlide();
        click("drawer drawer date79 date99");
        check(game.story.date()==0,"cannot stamp before collecting the order");
        click("back shut visitPIER jetty tie");
        check(!game.is(TIED)&&game.speech().contains("围巾"),"missing scarf");
        click("visitTOWER fit crank radio scope back");
        check(game.is(RADIO)&&!game.is(BEAM),"unlit tower");
        key(KeyEvent.VK_D);
        click("fish hearth boots glass cups dial wind");
        check(game.story.here()==HOUSE&&game.is(WINDOWS)&&!game.is(WOUND),"locked clock");
        key(KeyEvent.VK_BACK_SPACE);key(KeyEvent.VK_RIGHT);
        click("prints mailbox visitHOUSE");
        check(game.story.here()==HOUSE,"woodland door");
        key(KeyEvent.VK_A);key(KeyEvent.VK_LEFT);
        check(game.story.here()==PIER,"keyboard travel");
        key(KeyEvent.VK_M);click("visitPIER");
        check(game.view==PostGame.View.ROOM,"return from map");
        click("pause notes help back");
        check(game.view==PostGame.View.MENU,"notes return to pause menu");
        click("cover fresh resetNow");
        check(game.story.here()==OFFICE&&!game.is(RADIO),"confirmed reset");
    }

    private void inspectItems() {
        dropKeyOnWall();
        drag("carryKEY","lamp");
        check(!game.is(LAMP)&&game.selected==null&&game.has(DeadLetter.Item.KEY),"wrong target");
        click("carryKEY");game.press("",true);
        check(game.view==PostGame.View.ROOM&&game.selected==null,"right click puts key away");
        click("carryKEY");key(KeyEvent.VK_ESCAPE);
        check(game.view==PostGame.View.ROOM&&game.selected==null,"Esc puts key away");
        click("letter");key(KeyEvent.VK_ENTER);
        check(game.view==PostGame.View.ROOM&&!game.is(WOUND),"reread without duplicate key");
    }

    private void inspectShore() {
        click("cups fish hearth chart visitOFFICE officeTime window");
        check(game.speech().contains("湖面"),"past office");
        click("chart visitWOODS child");
        check(game.view==PostGame.View.ROOM&&!game.has(DeadLetter.Item.MITTEN),"child before mitten");
        click("chart visitHOUSE dial wind");
        check(!game.is(WARM),"second wind returns to present");
        key(KeyEvent.VK_T);
        check(game.is(WARM),"time shortcut");
    }

    private void inspectStation() {
        click("man");
        check(!game.is(FACE)&&game.speech().contains("眼镜"),"man needs spectacles");
        click("underbox floor service stack waterTime");
        check(game.is(FLOOR)&&game.is(WARM),"station clock");
        click("hat underbox waterTime visitPIER chart visitBELOW");
        check(game.story.here()==BELOW&&!game.is(WARM),"surface then dive from map");
        click("chart visitOFFICE glasses specs glasses back chart visitBELOW");
    }

    private void inspectOrder() {
        click("carryORDER carryORDER");
        check(game.view==PostGame.View.ORDER,"inspect unstamped order");
        click("back chart visitWOODS mailbox");
        check(game.view==PostGame.View.ROOM&&game.speech().contains("日戳"),"order needs stamp");
        click("chart visitOFFICE phone");
        check(game.dialogue().length==2,"phone after order");
        key(KeyEvent.VK_SPACE);key(KeyEvent.VK_ENTER);
        check(game.view==PostGame.View.ROOM,"finish second call");
        click("chart visitBELOW");
    }

    private void checkSlide() {
        press("drawer");moveBy(0,14);release();
        check(!game.drawer,"short drawer drag returns");
        tick(310);
        check(game.grip.drawer(game)==0,"drawer at rest");
        press("drawer");moveBy(0,41);
        double open=game.grip.drawer(game);
        check(open>.3&&open<.85,"drawer follows rails");
        game.release(over());
        check(game.motion==PostGame.Motion.DRAW&&game.grip.drawer(game)==open,"drawer continues from hand");
        tick((int)game.duration+1);
        check(game.drawer&&game.grip.drawer(game)==1,"drawer reached stop");
        press("shut");moveBy(0,-48);release();
        check(!game.drawer&&game.grip.drawer(game)==0,"push drawer back");
    }

    private void checkWind() {
        returnToOrigin("wind",18,0);
        press("wind");moveBy(0,-109);release();
        check(!game.is(WOUND),"radial motion without torque");
        press("wind");moveBy(143,152);
        double angle=game.rotation();
        game.release(over());
        check(game.motion==PostGame.Motion.WIND&&game.rotation()==angle,"wind angle on release");
        tick(280);
        check(Math.abs(game.rotation())>Math.abs(angle),"clock turning");
        tick((int)game.duration);
    }

    private void checkCrank() {
        for (int i=0;i<=24;i++) {
            double theta=PostInk.TAU*i/24;
            double dx=(PostInstruments.crankX(theta)-PostGrip.AXLE_X)/PostGrip.CRANK_ASPECT;
            double dy=PostInstruments.crankY(theta)-PostGrip.AXLE_Y;
            check(Math.abs(Math.hypot(dx,dy)-71)<.0001,"fixed crank radius");
        }
        returnToOrigin("crank",0,15);
        press("crank");moveBy(-105,45);
        double opening=PostInstruments.aperture(game);
        check(opening>0&&opening<1,"partial light while cranking");
        game.release(over());
        check(game.motion==PostGame.Motion.TURN&&PostInstruments.aperture(game)==opening,"continuous aperture");
        tick((int)game.duration+1);
        check(PostInstruments.aperture(game)==1,"beacon fully open");
    }

    private void checkRigAndSkiff() {
        press("pull");moveBy(47,83);
        check(Math.abs(game.rig.ringX-PostRigging.PIN_X)>1,"moving ring");
        check(game.rig.longestLink()<1.001,"scarf not stretched by tug");
        game.release(over());
        check(!game.is(BOAT)&&game.motion==PostGame.Motion.STRIKE,"boat waits for hammer");
        tick((int)game.duration+1);
        check(game.is(BOAT),"boat summoned on impact");
        press("boat");game.release(over());
        check(game.motion==PostGame.Motion.DIVE,"buffer early boarding");
        double pitch=game.rig.body;
        for(int step:new int[]{35,64,88,149,196,67,195,53,142,95,114,67,115,223,146,201}) {
            tick(step);
            if(time-game.rising<1650) check(game.progress==0&&game.story.here()==PIER,"wait for hull to surface");
            check(game.rig.longestLink()<1.001,"scarf length on uneven frames");
            double radius=Math.hypot(game.rig.ringX-PostRigging.PIN_X,game.rig.ringY-PostRigging.PIN_Y);
            check(radius>156&&radius<169.001,"hammer attached to hinge");
            check(game.skiff.height()>56,"solid hull throughout roll");
        }
        check(Math.abs(game.rig.body)<Math.abs(pitch)*.1,"swing decays");
        tick(2700);
        double flotation=game.skiff.freeboard();
        check(flotation>35&&flotation<game.skiff.height()-5,"hull crosses waterline");
        check(game.skiff.waterline()>585&&game.story.here()==BELOW,"boat at landing before diving");
        game.skiff.prepare(time,-10000);
        check(game.skiff.freeboard()>35,"saved boat does not replay emergence");
    }

    private void checkImprint() {
        press("date79");moveBy(548,46);
        PostGrip.Seal held=game.grip.seal(game,1979);
        game.release(over());
        PostGrip.Seal released=game.grip.seal(game,1979);
        check(held.x==released.x&&held.y==released.y&&held.z==released.z,"no jump at release");
        tick((int)(game.duration*PostGrip.IMPACT));
        check(game.story.date()==0,"paper unmarked before contact");
        tick(20);
        PostGrip.Seal pressed=game.grip.seal(game,1979);
        check(pressed.x==PostGrip.MARK_X&&pressed.y==PostGrip.MARK_Y&&pressed.z==0&&pressed.pressure>.85,
                "impression beneath stamp");
        check(game.story.date()==1979,"stamp saved at contact");
        tick((int)game.duration);
    }

    private void checkFeed() {
        press("send");moveBy(0,-28);release();
        check(!game.story.posted()&&game.grip.feed(game)>0,"short push springs back");
        tick(320);
        check(game.grip.feed(game)==0,"letter stays in guide");
        press("send");moveBy(0,-155);
        double inserted=game.grip.feed(game);
        game.release(over());
        check(game.motion==PostGame.Motion.POST&&game.grip.feed(game)==inserted,"mail continues from release");
        tick(430);
        check(game.grip.feed(game)>inserted&&!game.story.posted(),"feed before final commit");
        tick((int)game.duration);
    }

    private void checkGift() {
        press("offer");moveBy(-92,20);release();
        check(!game.story.posted()&&game.has(DeadLetter.Item.MITTEN),"child waits for release");
        tick(350);
        check(PostExchange.reach(game)==0,"hand returns with glove");
        press("offer");moveBy(-320,68);
        double reach=PostExchange.reach(game);
        game.release(over());
        check(game.motion==PostGame.Motion.GIVE&&reach==PostExchange.reach(game),"handover from grip");
        tick(960);
        check(PostExchange.reach(game)==1&&!game.story.posted(),"child holding glove");
        tick((int)game.duration);
    }

    private void checkCoverage() {
        for (PostGame.View view:PostGame.View.values()) check(views.contains(view),"missing screen "+view);
        for (DeadLetter.Event event:DeadLetter.Event.values()) check(events.contains(event),"missing event "+event);
        for (DeadLetter.Place room:DeadLetter.Place.values()) {
            check(present.contains(room)&&past.contains(room),"missing time layer "+room);
        }
        System.out.println("POST SURVEY PASS  "+views.size()+" views, "+events.size()+" events, "+
                present.size()+" locations in both years");
    }

    private void play() {
        rotations();
        for (int extension:new int[]{0,40,87,111}) {
            wing=extension;paint();move("begin");move("legacy");move("fullscreen");move("audio");
        }
        inspectBeforeOpening();
        click("notes help back phone more more more letter breakSeal key");
        inspectItems();
        click("chart visitWOODS tree right");
        check(game.story.here()==OFFICE,"ring road");
        click("right");
        drag("carrySCARF","tie");
        press("pull");moveBy(0,12);release();
        check(!game.is(BELL),"short pull");
        press("pull");moveBy(0,74);release();
        check(game.is(BELL)&&!game.is(BOAT),"early bell");
        click("chart visitHOUSE picture flip");
        check(game.portraitBack&&game.is(PORTRAIT),"photo back");
        key(KeyEvent.VK_SPACE);check(!game.portraitBack,"photo front");click("back");
        drag("carryKEY","dial");
        checkWind();
        press("glass");game.release(over());
        check(!game.is(FILTER)&&game.busy(),"no pickup through the old year");
        tick(600);
        check(!game.is(FILTER),"wait for lamp to appear");
        tick(1130);
        check(game.has(DeadLetter.Item.GLASS),"buffered pickup completes");
        check(game.is(WARM),"clock switched");
        inspectShore();
        click("glass glass left");
        drag("carryGLASS","fit");
        checkCrank();
        check(game.is(BEAM),"turn crank");
        click("fit radio crank back scope visitPIER lantern hidden jetty");
        checkRigAndSkiff();
        check(game.is(BOAT),"current light summons boat");
        tick(1800);
        check(game.story.here()==BELOW&&!game.is(WARM),"dive");
        inspectStation();
        drag("carrySPECS","man");
        click("more more more ledger");
        press("smudge");moveBy(20,0);release();
        check(!game.is(READ)&&game.rub>0,"light rub only reveals a part");
        press("smudge");
        for (int i=0;i<4;i++) moveBy(i%2==0?-178:178,18);
        release();
        check(game.is(READ),"wipe reveals text");
        click("collect");
        inspectOrder();
        press("year");moveBy(202,0);moveBy(-137,0);release();
        check(!game.is(WARM),"let go near origin");
        press("year");moveBy(448,80);
        check(game.changing()&&game.split>.36&&game.split<.72,"two scenes in one gesture");
        release();
        check(game.is(WARM),"drag to past");
        click("mitten chart visitOFFICE");
        drag("carryORDER","drawer");
        returnToOrigin("date79",400,10);
        check(game.story.date()==0,"no mark on cancelled drag");
        press("date79");moveBy(450,236);release();
        check(game.story.date()==0,"dropped below paper");
        press("date99");moveBy(-420,33);key(KeyEvent.VK_ESCAPE);release();
        check(game.view==PostGame.View.DESK&&game.story.date()==0,"Esc cancels stamp without leaving desk");
        checkImprint();
        check(game.story.date()==1979,"dragging the date stamp");
        click("date99");
        returnToOrigin("date79",245,33);
        check(game.story.date()==1999,"cancelled restamp keeps the chosen date");
        click("leaveDesk left mailbox");
        press("send");moveBy(0,-155);game.press("",true);release();
        check(game.view==PostGame.View.BOX&&!game.story.posted(),"right click cancels before release");
        checkFeed();
        check(game.story.posted()&&game.story.endingCode()==1999,"present");
        tick(5000);
        click("again date79 leaveDesk left mailbox send");tick(5000);
        check(game.ended(1979)&&game.ended(1999),"both stamps");
        click("again back left");
        drag("carryMITTEN","child");
        click("back child");checkGift();tick(5200);
        check(game.ended(0)&&game.story.endingCode()==0,"personal delivery");
        click("cover");
        game.key(KeyEvent.VK_H,"");click("help");
        check(game.clue()[2].contains("重选邮戳"),"notes after an ending");
        click("back read79 cover readHome cover read99 cover fresh");
        check(game.story.here()==OFFICE&&!game.is(OPEN)&&game.ended(0),"new play");
        click("chart visitTOWER pause cover read79");
        for (PaintKit.Hit hit:hits) check(!"again".equals(hit.id),"replay must preserve active save");
        click("cover begin");
        check(game.story.here()==TOWER&&!game.is(OPEN),"active route survives replay");
        game.key(KeyEvent.VK_M,"");paint();
        game.key(KeyEvent.VK_ESCAPE,"");paint();
        game.press("",true);paint();
        click("cover fresh back");
        check(game.story.here()==TOWER,"cancel reset");
        click("begin");
        check(game.story.here()==TOWER&&game.view==PostGame.View.ROOM,"continue");
        click("chart visitBELOW");
        check(game.story.here()==TOWER&&game.view==PostGame.View.CHART,"locked room stays locked");
        game.key(KeyEvent.VK_ESCAPE,"");
        click("pause cover legacy");
        check(game.legacy,"prior games reachable");
        checkCoverage();
        System.out.println("POST CONTACT PASS  drawer / clock / gear / bell / hull / stamp / slot / handover");
        System.out.println("POST INPUT PASS  "+presses+" mouse gestures, two time layers, 3 endings, 4 aspect ratios");
    }
    public static void main(String[] args) throws Exception {
        Path save=Files.createTempFile(Paths.get("."),"post-input",".properties");
        try {
            try (Journal journal=new Journal(QuestionBank.load().questions(),save)) {
                PostControlsTest test=new PostControlsTest(journal);
                try {test.play();}
                finally {test.game.close();test.sound.close();}
            }
            try (Journal saved=new Journal(QuestionBank.load().questions(),save)) {
                DeadLetter game=saved.letter();
                if (game==null||game.here()!=TOWER||!saved.readEnding(0)) throw new AssertionError("saved route");
            }
        } finally { Files.deleteIfExists(save); }
    }
}
