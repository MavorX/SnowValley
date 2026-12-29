package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import snowvalley.core.Journal;
import snowvalley.core.QuestionBank;
import snowvalley.core.SleighRun;
import snowvalley.core.SleighTrack;
import static snowvalley.ui.SleighJourney.Screen;

/** 仅发送方向、按键与界面动作，验证没有精确跳跃、没有收集门槛也能送达。 */
public final class SleighControlsTest {
    private final Art art=new Art();
    private final GameAudio sound=new GameAudio();
    private final SleighTrack track=new SleighTrack();
    private final Set<Integer> held=new HashSet<>();
    private final List<PaintKit.Hit> hits=new ArrayList<>();
    private final Journal book;
    private SleighJourney ride;
    private int captures;

    private SleighControlsTest(Journal book) {
        this.book=book;
        PaintKit.loadType();
        art.prepare();
        ride=new SleighJourney(art,book,sound,track);
    }

    public static void main(String[] args) throws Exception {
        Path path=Files.createTempFile(Paths.get("."),"snow-sled-",".properties");
        try(Journal journal=new Journal(QuestionBank.load().questions(),path)) {
            journal.backgroundSaves();
            SleighControlsTest test=new SleighControlsTest(journal);
            try {test.play();} finally {test.sound.close();}
        } finally {Files.deleteIfExists(path);}
    }

    private void draw(int w,int h,String... buttons) {
        int wing=Math.min(111,Math.max(0,(int)Math.ceil((w*800./h-1200)*.5)));
        BufferedImage screen=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=screen.createGraphics();
        double scale=Math.min(w/1200.,h/800.);
        g.translate((w-1200*scale)*.5,(h-800*scale)*.5);
        g.scale(scale,scale);
        hits.clear();
        ride.draw(new PaintKit(g,art,1200,-1,-1,hits,wing),false);
        g.dispose();
        for(String id:buttons) {
            boolean found=false;
            for(PaintKit.Hit hit:hits) {
                if(hit.id.equals(id)) {
                    double x=hit.bounds.getCenterX(),y=hit.bounds.getCenterY();
                    found=x>=-wing&&x<=1200+wing&&y>0&&y<800;
                }
            }
            require(found,"找不到按钮 "+id+" "+ride.screen());
        }
        captures++;
    }

    private void press(int key,Screen screen) {
        ride.action(ride.key(key));
        require(ride.screen()==screen,"按键 "+key+" "+ride.screen()+" / "+screen);
    }

    private void play() {
        for(int[] size:new int[][]{{960,540},{1200,800},{1600,900},{1280,960}}) {
            draw(size[0],size[1],"rideHome","rideGuide","rideStart","sound");
        }
        press(KeyEvent.VK_F1,Screen.MANUAL);
        draw(1200,800,"rideBack");
        press(KeyEvent.VK_ESCAPE,Screen.READY);
        press(KeyEvent.VK_ENTER,Screen.RUN);
        draw(1422,800,"ridePause","sound","rideDash");
        SleighRun run=ride.run();
        for(int i=0;i<220;i++)ride.tick(1./60,held);
        require(run.energy()>=50,"首段应提供一次冲刺");
        press(KeyEvent.VK_SHIFT,Screen.RUN);
        require(run.boost()>0,"Shift 冲刺");
        press(KeyEvent.VK_SPACE,Screen.RUN);
        ride.pointer(780,421);
        for(int i=0;i<22;i++)ride.tick(1./60,held);
        require(run.height()>1.5 && run.x()>.5,"起跳与鼠标转向");
        ride.lostFocus();
        require(ride.screen()==Screen.PAUSE && book.hasRide(),"失焦暂停存档");
        draw(1200,800,"rideGuide","rideAgain","rideResume","rideHome");
        String snapshot=run.snapshot();
        ride.tick(2,held);
        press(KeyEvent.VK_F1,Screen.MANUAL);
        ride.tick(.2,held);
        press(KeyEvent.VK_ESCAPE,Screen.PAUSE);
        require(snapshot.equals(run.snapshot()),"暂停和指南中计时没有停止");
        ride=new SleighJourney(art,book,sound,track);
        require(snapshot.equals(ride.run().snapshot()),"空中续玩");
        draw(960,540,"rideAgain","rideStart");
        press(KeyEvent.VK_ENTER,Screen.RUN);
        held.add(KeyEvent.VK_LEFT);
        double x=ride.run().x();
        for(int i=0;i<36;i++)ride.tick(1./60,held);
        require(ride.run().x()<x,"键盘接管转向");
        held.clear();
        press(KeyEvent.VK_ESCAPE,Screen.PAUSE);
        press(KeyEvent.VK_R,Screen.AGAIN);
        press(KeyEvent.VK_ESCAPE,Screen.PAUSE);
        press(KeyEvent.VK_R,Screen.AGAIN);
        press(KeyEvent.VK_ENTER,Screen.READY);
        require(ride.run().distance()==0,"重新出发");
        press(KeyEvent.VK_ENTER,Screen.RUN);
        press(KeyEvent.VK_F1,Screen.MANUAL);
        press(KeyEvent.VK_ESCAPE,Screen.RUN);
        run=ride.run();
        // 新手只做左右小幅方向修正，不跳、不冲刺、不理会家书。
        int next=450;
        for(int frame=0;frame<9500 && !run.finished();frame++) {
            double aim=Math.sin(frame*.073)*.75;
            held.clear();
            if(run.x()<aim-.17)held.add(KeyEvent.VK_D);
            else if(run.x()>aim+.17)held.add(KeyEvent.VK_A);
            ride.tick(1./30,held);
            if(run.distance()>next && !run.finished()) {
                draw(960,540,"ridePause","rideDash");
                next+=450;
            }
            require(ride.screen()==Screen.RUN||ride.screen()==Screen.ARRIVAL,"送信时不应遇到其他门槛");
        }
        require(run.finished() && run.fallen()>0 && run.letters()<3 && run.rating()>=1,"新手路线 "+run.distance());
        require(!book.hasRide() && book.rideBest()==run.total(),"到站结算");
        ride.tick(3,Collections.emptySet());
        draw(1200,800,"rideResult");
        ride.tick(3,Collections.emptySet());
        require(ride.screen()==Screen.RESULTS,"抵达演出应自行结束");
        draw(1200,800,"rideRetry","rideHome","rideCards");
        require(book.cardCount()==run.letters()&&book.rideTrips()==1,"家书未送达或重复结算");
        press(KeyEvent.VK_C,Screen.CARDS);
        draw(1200,800,"card0","card1","card2","rideBack");
        press(KeyEvent.VK_LEFT,Screen.CARDS);
        press(KeyEvent.VK_RIGHT,Screen.CARDS);
        press(KeyEvent.VK_ESCAPE,Screen.RESULTS);
        press(KeyEvent.VK_ENTER,Screen.READY);
        draw(960,540,"ridePace","rideStart");
        press(KeyEvent.VK_TAB,Screen.READY);
        require(!book.showCrane(),"关闭纸鹤");
        press(KeyEvent.VK_TAB,Screen.READY);
        require(book.showCrane(),"显示纸鹤");
        System.out.println("RIDE UI PASS  "+captures+" views, casual finish "+SleighRun.time(run.clock())
                +", "+run.fallen()+" bumps, "+run.letters()+" letters, no jumps or dashes");
    }

    private static void require(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }
}
