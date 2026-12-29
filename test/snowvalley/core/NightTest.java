package snowvalley.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import static snowvalley.core.PassMap.*;
import static snowvalley.core.RescueNight.*;
import static snowvalley.core.SnowMemory.*;

/** 不直接写模拟状态。用玩家可发出的指令检查因果、路线变化、读档和时间分支。 */
public final class NightTest {
    private static int checks;
    private NightTest() {}
    private static void verify(boolean ok,String message) {
        checks++;
        if(!ok)throw new AssertionError(message);
    }
    private static void waitFor(SnowMemory m,double seconds) {
        for(int i=0;i<Math.round(seconds*FPS);i++)m.advance(DT);
    }
    private static void reach(SnowMemory m,int cell) {
        m.command(WALK,cell);waitArrival(m);
    }
    private static void waitArrival(SnowMemory m) {
        for(int i=0;i<50*FPS&&!m.world().over();i++) {
            m.advance(DT);
            if(m.world().player().self.free())return;
        }
        verify(m.world().over(),"未抵达目标");
    }
    private static void escort(SnowMemory m,int person) {
        if(m.world().people[person].saved())return;
        reach(m,m.world().people[person].cell());waitFor(m,1.35);
        m.command(HOME,0);waitArrival(m);waitFor(m,.4);
        verify(m.world().people[person].saved(),"未护送回家 "+person);
    }
    private static void routes() {
        for(int mission=0;mission<3;mission++) {
            PassMap map=new PassMap(mission);
            for(int stage=0;stage<3;stage++) {
                for(int i=0;i<6;i++) {
                    int[] route=map.path(PLACES[0],map.start(i));
                    verify(route.length>0 && route[route.length-1]==map.start(i),"有人无法抵达");
                    for(int k=1;k<route.length;k++) {
                        int a=route[k-1],b=route[k];
                        verify(map.passable(b)&&dist(a,b)<1.42,"脚下通行");
                        if(x(a)!=x(b)&&y(a)!=y(b))verify(map.passable(at(x(a),y(b)))&&map.passable(at(x(b),y(a))),"穿角");
                    }
                }
                for(int[] group:new int[][]{PLACES,STORES,LAMPS})for(int p:group) {
                    verify(map.path(PLACES[0],p).length>0,"地标不可达 "+x(p)+","+y(p));
                }
                if(stage==0)map.closeFord();else map.repair();
            }
        }
        SnowMemory m=new SnowMemory(0);
        int a=at(54,44),b=at(70,44);
        int old=m.world().map.path(a,b).length;
        waitFor(m,THAW+1);
        verify(!m.world().map.ford()&&m.world().map.path(a,b).length>old+20,"冰面破裂应该改变路线");
        verify(m.previewAt(11*FPS).map.ford(),"回溯前冰面应完好");
        verify(!m.previewAt((THAW+1)*FPS).map.ford(),"回放未重现破裂");
        verify(!m.world().map.ford(),"预览改变了主世界");
        reach(m,a);
        int end=m.world().opposite(m.world().player());
        verify(end>=0&&m.world().canBuild(m.world().player(),end),"隔岸落点");
        m.command(ROPE,end);m.command(WALK,end);waitFor(m,.32);
        verify(m.world().player().self.onLine(),"没有进入吊厢");
        verify(!m.world().map.lines.isEmpty()&&m.world().map.path(a,b).length<old,"架索未改变导航");
        compare(m);
        m.command(WALK,a);waitArrival(m);
        verify(m.world().player().self.cell()==a&&m.world().trips()>=2,"索道应当双向");
    }
    private static void compare(SnowMemory m) {
        String text=m.save();
        SnowMemory reopened=SnowMemory.load(text);
        verify(reopened!=null&&text.equals(reopened.save()),"操作带无法读回");
        for(int k=0;k<120;k++) {
            m.advance(DT);reopened.advance(DT);
            RescueNight a=m.world(),b=reopened.world();
            verify(a.ticks()==b.ticks()&&a.saved()==b.saved()&&a.safeMask()==b.safeMask(),"时间轴不相同");
            for(int i=0;i<=a.index();i++) {
                Team x=a.team(i),y=b.team(i);
                verify(x.self.x()==y.self.x()&&x.self.y()==y.self.y()&&x.fox.x()==y.fox.x()&&x.fox.y()==y.fox.y()
                        &&x.task()==y.task()&&x.warmth()==y.warmth()&&x.ropes()==y.ropes()&&x.wood()==y.wood(),"队伍读档漂移");
            }
            for(int i=0;i<6;i++) {
                Neighbour x=a.people[i],y=b.people[i];
                verify(x.status()==y.status()&&x.owner()==y.owner()&&x.x()==y.x()&&x.y()==y.y(),"护送关系丢失");
            }
        }
    }

    private static void simultaneous() {
        SnowMemory m=new SnowMemory(0);
        verify(!m.rewind(0),"无记录不应消耗回声");
        escort(m,0);int old=m.world().ticks();
        verify(m.world().lights(),"接回小禾应开灯");
        verify(!m.previewAt(0).lights()&&m.previewAt(old).lights(),"时间轴上的照明状态");
        verify(m.rewind(0)&&m.world().saved()==0&&m.world().index()==1,"未重置世界");
        m.command(WALK,m.world().people[1].cell());m.command(SEND,3);
        waitFor(m,old*DT);
        verify(m.world().people[0].saved()&&m.world().echoSaves()==1,"旧队伍没有继续救回小禾");
        verify(m.world().player().self.x()<28&&m.world().team(0).self.x()>42,"队伍不能独立移动");
        waitArrival(m);m.command(HOME,0);waitArrival(m);waitFor(m,7);
        verify(m.world().saved()==3&&m.world().map.bridge(),"木匠应修桥，狐狸应能独立接人");
        verify(!m.previewAt(1).map.bridge()&&m.previewAt(m.world().ticks()).map.bridge(),"修桥预览");
        verify(m.rewind(0),"第二次折返");
        m.command(SEND,4);reach(m,at(54,44));
        int b=m.world().opposite(m.world().player());
        m.command(ROPE,b);m.command(WALK,b);waitFor(m,.48);
        verify(m.world().player().self.onLine(),"第三队应可使用索道");
        compare(m);verify(!m.canRewind()&&!m.rewind(0),"回响预算");
        reach(m,m.world().people[2].cell());reach(m,PLACES[2]);
        m.command(FIRE,0);waitFor(m,6);
        verify(m.world().lit(2)&&m.world().physician(),"开门后没有接纳居民");
        escort(m,5);waitFor(m,15);
        RescueNight w=m.world();
        verify(w.saved()==6&&w.won()&&w.over()&&w.echoSaves()>=2,"三队未完成全员救援");
        int mask=0,done=0;
        for(Moment e:w.events)if(e.person>=0){mask|=1<<e.person;done++;}
        verify(mask==63&&done==6,"居民被重复计算");
        System.out.printf(Locale.ROOT,"PARALLEL PASS  %.2fs, %d saved, %d echoed, %d crossings%n",w.elapsed(),w.saved(),w.echoSaves(),w.trips());
    }

    private static void branching() {
        SnowMemory m=new SnowMemory(0);
        m.command(WALK,at(47,34));waitFor(m,5);
        verify(m.world().saved()==0&&m.world().people[0].waiting(),"第一队不应碰到小禾");
        m.rewind(0);m.command(WALK,at(55,42));waitFor(m,3);
        verify(m.world().paired()==1&&m.world().people[0].status()==RETURN,"灯线没有接到两队之间的人");
        waitFor(m,4);verify(m.world().people[0].saved(),"灯线目标没有返程");
        m=new SnowMemory(0);escort(m,0);m.rewind(0);escort(m,0);
        verify(m.world().saved()==1,"双方接同一个人不得叠加");
        m=new SnowMemory(1);
        int landing=m.world().people[4].cell();
        m.command(WALK,landing);waitFor(m,8);
        verify(m.rewind(0),"改道测试");
        reach(m,at(53,44));
        int far=m.world().opposite(m.world().player());
        m.command(ROPE,far);waitFor(m,5);
        verify(m.world().trips()>0,"过去的人应能改走后来的人架的索");
        SnowMemory trial=new SnowMemory(0);
        trial.command(FIRE,0);waitFor(trial,.12);
        verify(trial.world().fires.isEmpty(),"暖屋内不消耗木柴");
        reach(trial,at(51,42));trial.command(FIRE,0);waitFor(trial,5);
        verify(trial.world().fires.size()==1&&trial.world().people[0].saved(),"炉火自主护送");
        waitFor(trial,51);verify(trial.world().fires.isEmpty(),"炉火耗尽");
        SnowMemory bad=new SnowMemory(2);
        waitFor(bad,220);verify(!bad.world().won()&&bad.world().over(),"挂机不能自动获胜");
        verify(bad.rewind(0)&&!bad.world().over(),"未达标仍可回到过去");
    }

    private static void saveFiles() throws Exception {
        Path path=Files.createTempFile(Paths.get("."),"echo-",".properties");
        QuestionBank bank=QuestionBank.load();
        try {
            SnowMemory m=new SnowMemory(0);
            escort(m,0);m.rewind(FPS);m.command(SEND,1);waitFor(m,1.8);
            try(Journal book=new Journal(bank.questions(),path)) {
                book.backgroundSaves();
                GameSession g=book.startAdventure(175);g.digAt(0);book.save(g);
                SleighRun ride=new SleighRun(new SleighTrack());ride.jump();ride.advance(.2,0);book.saveRide(ride);
                book.saveNight(m);
            }
            try(Journal book=new Journal(bank.questions(),path)) {
                verify(book.resumeNight()!=null&&book.resumeNight().save().equals(m.save()),"夜巡进度");
                verify(book.resume()!=null&&book.resume().phase()==GameSession.Phase.LETTER,"经典进度");
                verify(book.resumeRide(new SleighTrack()).height()>0,"雪橇进度");
                SnowMemory solo=new SnowMemory(0);
                for(int i=0;i<6;i++)escort(solo,i);
                book.saveNight(solo);
                verify(book.hasRide()&&!book.hasNight()&&book.mostRescued(0)==6&&book.fastestNight(0)>0,"独立结算");
            }
        }finally{Files.deleteIfExists(path);}
    }

    public static void main(String[] args)throws Exception {
        routes();simultaneous();branching();saveFiles();
        for(String s:new String[]{"1",null,"1,0,5,0,0,6500,6","1,6,200,1,1","1,0,0,2,0,0,0","1,0,1,0,0,6500,1,0,1,-1"})
            verify(SnowMemory.load(s)==null,"损坏的记录");
        for(int i=0;i<3;i++) {
            SnowMemory m=new SnowMemory(i);
            for(int k=0;k<6;k++)escort(m,k);
            verify(m.world().won()&&m.world().saved()==6&&m.count()==0,"应允许不使用时间能力");
        }
        System.out.println("NIGHT PASS "+checks+" checks, three nights, independent saves, weather and rewinds");
    }
}
