package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import snowvalley.core.DeadLetter;
import snowvalley.core.Journal;
import snowvalley.core.QuestionBank;
import static snowvalley.core.DeadLetter.Event.*;
import static snowvalley.core.DeadLetter.Place.*;

/** 使用实际绘图提供的命中区域驱动手势，包含轻点、拖动物件、拖一半折返和两次改戳。 */
public final class PostControlsTest {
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

    private void play() {
        rotations();
        for (int extension:new int[]{0,40,87,111}) {
            wing=extension;paint();move("begin");move("legacy");move("fullscreen");move("audio");
        }
        click("begin notes help back phone more more more letter breakSeal key");
        click("glasses specs chart visitWOODS tree right");
        check(game.story.here()==OFFICE,"ring road");
        click("right");
        drag("carrySCARF","tie");
        press("pull");moveBy(0,74);release();
        check(game.is(BELL)&&!game.is(BOAT),"early bell");
        click("chart visitHOUSE picture flip back");
        drag("carryKEY","dial");
        press("wind");moveBy(143,152);release();
        tick(1730);
        check(game.is(WARM),"clock switched");
        click("glass left");
        drag("carryGLASS","fit");
        press("crank");moveBy(-105,45);release();
        check(game.is(BEAM),"turn crank");
        click("scope visitPIER pull");tick(2000);
        check(game.is(BOAT),"current light summons boat");
        click("boat");tick(1800);
        check(game.story.here()==BELOW&&!game.is(WARM),"dive");
        drag("carrySPECS","man");
        click("more more more ledger");
        press("smudge");
        for (int i=0;i<4;i++) moveBy(i%2==0?-178:178,18);
        release();
        check(game.is(READ),"wipe reveals text");
        click("collect");
        press("year");moveBy(202,0);moveBy(-137,0);release();
        check(!game.is(WARM),"let go near origin");
        press("year");moveBy(448,80);
        check(game.changing()&&game.split>.36&&game.split<.72,"two scenes in one gesture");
        release();
        check(game.is(WARM),"drag to past");
        click("mitten chart visitOFFICE drawer");
        press("date79");moveBy(548,46);release();
        check(game.story.date()==1979,"dragging the date stamp");
        click("date99 leaveDesk left mailbox");
        press("send");moveBy(0,-155);release();
        check(game.story.posted()&&game.story.endingCode()==1999,"present");
        tick(5000);
        click("again date79 leaveDesk left mailbox send");tick(5000);
        check(game.ended(1979)&&game.ended(1999),"both stamps");
        click("again back left");
        drag("carryMITTEN","child");
        click("give");tick(5200);
        check(game.ended(0)&&game.story.endingCode()==0,"personal delivery");
        click("cover read79 cover readHome cover read99 cover fresh");
        check(game.story.here()==OFFICE&&!game.is(OPEN)&&game.ended(0),"new play");
        click("chart visitTOWER");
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
