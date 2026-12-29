package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import snowvalley.core.*;
import static snowvalley.core.PassMap.*;
import static snowvalley.core.RescueNight.*;
import static snowvalley.ui.NightWatch.View;

public final class NightControlsTest {
    private final Art art=new Art();
    private final GameAudio audio=new GameAudio();
    private final Journal book;
    private final List<PaintKit.Hit> hits=new ArrayList<>();
    private final Set<Integer> keys=new HashSet<>();
    private final BufferedImage canvas=new BufferedImage(1422,800,BufferedImage.TYPE_INT_RGB);
    private NightWatch watch;
    private int frames;
    private double clock;

    private NightControlsTest(Journal book) {
        this.book=book;PaintKit.loadType();art.prepare();
        watch=new NightWatch(art,book,audio,"watch");
    }
    private static void check(boolean cond,String message){if(!cond)throw new AssertionError(message);}
    private void tick(double seconds) {
        for(int i=0;i<Math.round(seconds*FPS);i++){clock+=DT;watch.tick(DT,keys);}
    }
    private void render() {
        hits.clear();
        Graphics2D g=canvas.createGraphics();g.translate(111,0);
        watch.draw(new PaintKit(g,art,(long)(clock*1000),-500,-500,hits,111),false);
        g.dispose();frames++;
    }
    private void click(String action,boolean right) {
        render();
        for(int i=hits.size()-1;i>=0;i--) {
            PaintKit.Hit hit=hits.get(i);
            if(hit.id.equals(action)) {
                int x=(int)hit.bounds.getCenterX(),y=(int)hit.bounds.getCenterY();
                for(int j=hits.size()-1;j>=0;j--)if(hits.get(j).bounds.contains(x,y)) {
                    check(hits.get(j).id.equals(action),"按钮被覆盖 "+action+" / "+hits.get(j).id);
                    watch.click(x,y,right,action);watch.release();
                    return;
                }
            }
        }
        throw new AssertionError("没有按钮 "+action+" in "+watch.view);
    }
    private void press(int code,View next) {
        watch.key(code);check(watch.view==next,"键 "+code+" 进入 "+watch.view+" 应为 "+next);
    }
    private void run() {
        tick(5);
        check(watch.world().ticks()==0,"首个操作前风雪不应推进");
        click("map",false);
        click("person0",false);
        tick(2.55);
        check(watch.world().following(0)==1,"左键接应");
        click("homeward",false);
        tick(4);
        check(watch.world().saved()==1&&watch.world().lights(),"送回小禾");
        click("cut",false);
        int paused=watch.world().ticks();
        tick(8);check(watch.world().ticks()==paused,"选择分支时不能暗中扣时");
        watch.click(664,633,false,"scrub");watch.pointer(974,628,true);watch.release();
        check(watch.cut>0&&watch.cut<paused,"拖动时间轴");
        render();
        press(KeyEvent.VK_HOME,View.CUT);
        check(watch.cut==0,"返回开局");
        click("fold",false);tick(.48);render();tick(.56);
        check(watch.view==View.FIELD&&watch.memory.count()==1,"没有生成回声");
        click("map",false);click("person1",true);
        tick(1.2);
        check(watch.world().player().task()==OUTBOUND,"右键派狐狸");
        keys.add(KeyEvent.VK_D);tick(.9);keys.clear();tick(.4);
        check(watch.world().player().self.x()>48,"手动移动");
        watch.lostFocus();
        check(watch.view==View.PAUSE&&book.hasNight(),"失焦自动暂停");
        int then=watch.world().ticks();
        click("help",false);tick(3);render();press(KeyEvent.VK_ESCAPE,View.PAUSE);
        check(watch.world().ticks()==then,"手册中计时继续");
        click("leave",false);
        check(watch.closed(),"不能返回首页");
        watch=new NightWatch(art,book,audio,"watch");
        check(watch.memory.count()==1&&watch.world().ticks()==then&&watch.resumed(),"未恢复分支");
        tick(4);check(watch.world().ticks()==then,"读档后自行前进");
        press(KeyEvent.VK_ENTER,View.FIELD);
        tick(5);render();
        check(watch.world().people[0].saved()&&watch.world().echoSaves()==1,"读档后过去的你停止了");
        tick(11);
        check(watch.world().map.bridge(),"狐狸没有接回木匠");
        press(KeyEvent.VK_T,View.CUT);
        press(KeyEvent.VK_HOME,View.CUT);render();
        check(!watch.memory.previewAt(watch.cut).map.bridge(),"预览仍在未来");
        press(KeyEvent.VK_T,View.FOLD);tick(1.04);
        check(watch.memory.count()==2,"第三支队伍");
        press(KeyEvent.VK_R,View.LINE);
        int cell=at(64,44);
        if(!watch.world().map.stable(cell))cell=at(65,44);
        render();watch.pointer(watch.scene.screenX(cell),watch.scene.screenY(cell),false);
        press(KeyEvent.VK_R,View.FIELD);
        tick(.44);render();
        check(watch.world().map.lines.size()==1&&watch.world().player().self.onLine(),"架索和乘坐");
        tick(2);click("map",false);click("person2",false);tick(5);
        click("map",false);click("shelter2",false);tick(5);click("fire",false);tick(3);
        check(watch.world().lit(2),"东岸木屋未重启");
        press(KeyEvent.VK_ESCAPE,View.PAUSE);click("menu",false);
        press(KeyEvent.VK_2,View.NIGHTS);click("start",false);
        check(watch.view==View.CONFIRM,"放弃当前进度需要确认");
        press(KeyEvent.VK_ESCAPE,View.NIGHTS);
        press(KeyEvent.VK_ESCAPE,View.PAUSE);
        click("back",false);
        check(watch.world().map.mission==0&&watch.world().lit(2),"取消替换丢失进度");
        tick(245);render();
        check(watch.view==View.REPORT && !book.hasNight(),"结算或进度未清除");
        click("leave",false);
        System.out.println("NIGHT UI PASS  "+frames+" views, map dispatch, fork / scrub, pause / restore, cable, shelter, report");
    }

    public static void main(String[] args)throws Exception {
        Path path=Files.createTempFile(Paths.get("."),"night-controls-",".properties");
        try(Journal book=new Journal(QuestionBank.load().questions(),path)) {
            book.backgroundSaves();
            NightControlsTest test=new NightControlsTest(book);
            try {test.run();} finally{test.audio.close();}
        }finally{Files.deleteIfExists(path);}
    }
}
