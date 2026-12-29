package snowvalley.ui;

import java.awt.Color;
import java.awt.image.BufferedImage;
import snowvalley.core.Journal;
import snowvalley.core.RescueNight;
import static snowvalley.core.RescueNight.*;
import static snowvalley.ui.PaintKit.*;
import static snowvalley.ui.WatchHud.*;

final class WatchPages {
    private WatchPages(){}

    private static void backdrop(PaintKit p,BufferedImage image) {
        p.plain(image);
        p.fade(p.left,0,1124,800,alpha(DEEP,244),alpha(DEEP,0),true);
        p.fade(p.left,0,779,800,alpha(NIGHT,150),alpha(NIGHT,0),true);
        p.fade(p.left,606,p.width,194,alpha(DEEP,0),alpha(DEEP,198),false);
    }

    static void help(PaintKit p) {
        backdrop(p,p.art.cover);
        p.exit("back","返回","Esc");
        p.caps("FIELD   GUIDE",60,61,15,SUN);
        p.title("两盏灯，三条路",58,120,40,WHITE);
        String[] titles={"挑一个人去接","把走过的路交给回声","让人沿着光回家","过河和取暖"};
        String[] tips={
            "按 M 查看全谷，左键亲自去，右键派狐狸。靠近居民后，按 H 送回暖屋。失温的人需要在身边多停一秒。",
            "按 T 暂停。拖动时间轴或点雪地足迹，再按 T 回到那时。刚才的你会重复原来的行动，你可以去别处。每夜两次。",
            "两个你靠近时，灯光会连在一起。让光扫过受困者，他们就能自己回家。也可以在他们身边按 F 生火。",
            "走到岸边按 R，点对岸架索。你和同伴都能搭乘。在空木屋前按 F 供暖。木柴和索具可以让狐狸去拿。"
        };
        for(int i=0;i<4;i++) {
            int y=198+127*i;
            p.number("0"+(i+1),62,y,18,CYAN);
            p.title(titles[i],112,y,23,SUN);
            p.paragraph(tips[i],112,y+36,530,17,28,INK,false);
        }
        p.line(63,678,637,678,LINE);
        p.text("WASD 移动      空格 疾行      N 声音      Esc 暂停      F11 全屏",63,731,16,INK,false);
    }

    static void nights(PaintKit p,NightWatch mode) {
        int selected=mode.hoverMission();
        backdrop(p,p.art.northArt.opening());
        p.exit("back","返回","Esc");
        int left=p.left+114;
        p.caps("WEATHER    LOG",left,80,15,SUN);
        p.title("选择夜巡",left-2,149,42,WHITE);
        for(int i=0;i<3;i++) {
            int y=225+i*95;
            boolean active=selected==i;
            boolean hot=p.hit("choose"+i,left-14,y-36,501,87);
            if(active||hot) {
                p.fade(left-12,y-35,506,84,alpha(active?CYAN:WHITE,37),alpha(CYAN,0),true);
                p.rect(left-12,y-35,2,84,active?CYAN:WHITE);
            }
            p.number("0"+(i+1),left+10,y,23,active?CYAN:MUTED);
            p.title(TITLES[i],left+65,y,25,active?SUN:WHITE);
            String value=mode.book.mostRescued(i)>0?"最多救回 "+mode.book.mostRescued(i)+" 人":"尚未出发";
            p.text(value,left+253,y-1,16,INK,false);
            p.text(FORECAST[i],left+66,y+32,17,MUTED,false);
        }
        p.line(left,499,left+461,499,LINE);
        int high=mode.book.fastestNight(selected);
        p.text("目标   "+(selected==0?"救回至少四人":"救回至少五人")+(high>0?"      全员最快   "+clock(high*DT):""),left,555,18,WHITE,false);
        p.text("自由选择救援顺序，结局会随你的行动改变。",left,602,16,MUTED,false);
        p.button("start","从这里出发","",left+139,696,269);
        p.text("←  →  切换夜巡",left+318,701,15,INK,false);
    }

    static void pause(PaintKit p,NightWatch n,boolean full) {
        backdrop(p,p.art.refuge.get());
        RescueNight w=n.world();
        int x=256-p.wing/3;
        p.spaced("NIGHT   WATCH",x,90,15,SUN);
        p.brush("风雪暂歇",x,151,41,WHITE);
        p.center(TITLES[w.map.mission]+"   /   "+w.saved()+" 人到家   /   剩余 "+clock(w.remaining()),x,212,17,MUTED,false);
        p.button("back","继续救援","",x,294,271);
        p.action("help","救援手册",x,373,237,false);
        p.action("menu","选择夜巡",x,435,237,false);
        p.action("restart","重新出发",x,497,237,false);
        p.action("sound",n.audio.label(),x,559,237,false);
        p.action("leave","保存并返回主菜单",x,622,267,false);
        p.center("按 Esc 继续，暂停时风雪和计时都会停止。",x,714,16,MUTED,false);
        p.displaySwitch(full);
    }

    static void confirm(PaintKit p) {
        p.background(p.art.northArt.opening());
        p.sprite(p.art.northArt.relics[3],600,192,90);
        p.brush("开始新的夜巡？",600,316,43,WHITE);
        p.center("当前夜巡和它的回声会被替换。以往的成绩和其他旅程都将保留。",600,402,19,INK,false);
        p.action("back","取消",435,535,224,false);
        p.button("replace","重新出发","",766,535,230);
    }

    static void report(PaintKit p,NightWatch n) {
        RescueNight w=n.world();
        boolean all=w.saved()==6;
        boolean together=w.people[0].saved()&&w.people[5].saved();
        backdrop(p,together?p.art.northArt.ending():p.art.northArt.opening());
        p.fade(p.left,0,809,800,alpha(DEEP,133),alpha(DEEP,0),true);
        int x=66;
        p.caps("NIGHT  0"+(w.map.mission+1)+"    /    "+clock(w.elapsed()),x,84,15,SUN);
        p.title(all?"雪谷的灯全亮了":w.won()?"风雪里的归人":"长夜未尽",x-3,163,41,WHITE);
        String letter=together?"小禾把手里的信递给爸爸。炉子上，水刚好烧开。":
                w.won()?"灯火沿着雪道亮起。有人在门口，替迟归的人留着灯。":"还有脚印留在风雪里。你可以换条路，再去接他们。";
        p.paragraph(letter,x,221,529,19,31,INK,false);
        for(int i=0;i<6;i++) {
            int c=x+27+i*83;
            face(p,i,c,325,57,w.people[i].saved()?SUN:MUTED,w.people[i].saved());
            p.center(PEOPLE[i],c,382,15,w.people[i].saved()?INK:MUTED,false);
        }
        p.line(x,420,x+493,420,LINE);
        String[] labels={"平安到家","回声护送","双灯接引"};
        String[] values={w.saved()+" / 6",""+w.echoSaves(),""+w.paired()};
        for(int i=0;i<3;i++) {
            p.text(labels[i],x+171*i,470,17,MUTED,false);
            p.number(values[i],x+171*i,527,38,i==0?GOLD:WHITE);
        }
        p.text("分出回声 "+n.memory.count()+" 次     架设索道 "+w.map.lines.size()+" 条     暖屋 "+Integer.bitCount(w.safeMask())+" 处",x,585,17,INK,false);
        p.button("next",w.won()?"下一夜":"再试一次","",x+110,687,211);
        if(!all&&n.memory.canRewind())p.action("cut","回到过去",x+320,687,184,false);
        else p.action("restart","重走今夜",x+320,687,184,false);
        p.action("leave","主菜单",x+485,687,140,false);
        if(w.won()&&!all)p.text("目标已完成。如果回声还有余量，你可以回去接余下的人。",x,757,15,MUTED,false);
    }

    static void archive(PaintKit p,Journal book) {
        backdrop(p,p.art.northArt.opening());
        p.exit("back","返回","Esc");
        int x=216;
        p.caps("TRAVEL   ARCHIVE",77,78,15,SUN);
        p.title("往日旅程",75,144,41,WHITE);
        String id=book.resume()==null?"new":"resume";
        p.button(id,book.resume()==null?"经典冒险":"续玩经典","1",x,240,278);
        if(book.resume()!=null)p.action("new","从头开始",456,240,173,false);
        p.action("ride",book.hasRide()?"继续滑行":"雪橇送信",x,323,271,false);
        p.action("cards","雪谷回信",x,395,271,false);
        p.action("book","驿站手记",x,467,271,false);
        p.action("practice","谜题挑战",x,539,271,false);
        p.action("help","旅行指南",x,611,271,false);
        if(book.hasAlbum()||book.rideAlbum())p.action("savedAlbum","珍藏合影",x,683,271,false);
    }
}
