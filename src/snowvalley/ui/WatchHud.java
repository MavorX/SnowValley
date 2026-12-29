package snowvalley.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import snowvalley.core.Patrol;
import snowvalley.core.RescueNight;
import snowvalley.core.SnowMemory;
import snowvalley.core.PassMap;
import static snowvalley.ui.PaintKit.*;
import static snowvalley.core.PassMap.*;
import static snowvalley.core.RescueNight.*;

/** 雪地本身是操作区。人物、补给和暖屋的标注与场景的世界坐标一致。 */
final class WatchHud {
    static final Color CYAN=new Color(0x99f7ee),SUN=new Color(0xffd888),CORAL=new Color(0xff9d7c);
    private static final Color GLASS=new Color(6,21,35,214);
    private WatchHud(){}

    static String clock(double seconds) {
        int n=(int)Math.max(0,Math.ceil(seconds-1e-7));
        return (n/60<10?"0":"")+n/60+":"+(n%60<10?"0":"")+n%60;
    }

    static void face(PaintKit p,int id,int x,int y,int d,Color ring,boolean saved) {
        int r=d/2;
        Graphics2D g=(Graphics2D)p.g.create();
        g.setColor(new Color(7,20,38,224));
        g.fillOval(x-r-2,y-r-2,d+4,d+4);
        g.setStroke(new BasicStroke(1.5f));g.setColor(ring);g.drawOval(x-r-1,y-r-1,d+2,d+2);
        g.clip(new Ellipse2D.Double(x-r,y-r,d,d));
        g.drawImage(p.art.northArt.portraits[id],x-r,y-r,d,d,null);
        if(saved){g.setColor(new Color(4,45,53,157));g.fillRect(x-r,y-r,d,d);Glyph.draw(g,Glyph.CHECK,x,y,d*2/3,CYAN);}
        g.dispose();
    }

    private static void name(PaintKit p,int x,int y,int icon,String text,Color c,boolean hot) {
        int w=p.measure(text,16,false)+48;
        p.stroke(x,y,w,32,GLASS,alpha(c,hot?255:134));
        p.glyph(icon,x-w/2+18,y,16,c);
        p.text(text,x-w/2+32,y+5,16,hot?SUN:WHITE,false);
        p.gem(x,y+18,4,c,true);
    }

    static boolean inField(PaintKit p,int x,int y){
        return x>p.left+33&&x<p.right-33&&y>101&&y<676;
    }

    private static String objects(PaintKit p,NightWatch n) {
        RescueNight world=n.world();PassScene s=n.scene;Team t=world.player();
        String detail="";
        p.hit("snow",p.left,0,p.width,800);
        for(int i=0;i<4;i++) {
            int cell=PLACES[i],x=s.screenX(cell),y=s.screenY(cell);
            if(!inField(p,x,y))continue;
            boolean open=world.lit(i);
            int h=PassScene.heightOf(i);
            boolean hot=p.hit("shelter"+i,x-100,y-h+29,215,h-9);
            int py=y-h+5;
            if(py<113)py=Math.max(145,y-143);
            if(py<665&&(open||hot||i!=BEACON)) {
                name(p,x,py,open?Glyph.FIRE:Glyph.PIN,NAMES[i],open?SUN:WHITE,hot);
                p.hit("shelter"+i,x-66,py-19,132,42);
            }
            if(hot)detail=open?"把身后的居民带到"+NAMES[i]:i==BEACON?"接回守塔人，这里就能重新开放":"靠近"+NAMES[i]+"，按 F 点亮炉火";
        }
        for(PassMap.Line link:world.map.lines)for(int c:new int[]{link.a,link.b}) {
            int x=s.screenX(c),y=s.screenY(c);
            if(!inField(p,x,y))continue;
            if(p.hit("cableEnd"+world.map.other(c),x-41,y-102,82,114))detail="搭乘索道到另一端";
        }
        for(int i=0;i<STORES.length;i++)if(world.stocked(i)){
            int x=s.screenX(STORES[i]),y=s.screenY(STORES[i]);
            if(!inField(p,x,y))continue;
            boolean hot=p.hit("supply"+i,x-50,y-75,100,94);
            if(hot) {
                name(p,x,y-96,Glyph.BAG,ropeBox(i)?"救援索":"木柴",GOLD,true);
                detail="左键取补给，右键让狐狸去拿";
            }
        }
        for(Neighbour q:world.people) {
            if(!q.waiting())continue;
            int x=s.sx(q.x()),y=s.sy(q.y());
            if(!inField(p,x,y))continue;
            boolean hot=p.hit("person"+q.id,x-65,y-147,130,162);
            String label=PEOPLE[q.id]+(q.cold()?"  失温":world.assigned(q.id)?"  接应中":"");
            int tag=y-119;
            if(tag<103)tag=y+35;
            name(p,x,tag,q.cold()?Glyph.SNOW:Glyph.HEART,label,world.assigned(q.id)?CYAN:CORAL,hot);
            p.hit("person"+q.id,x-55,tag-17,110,39);
            if(hot)detail="接回"+PEOPLE[q.id]+"   ·   "+PERKS[q.id];
        }
        for(int i=0;i<world.index();i++)if(world.visible(i)) {
            Patrol echo=world.team(i).self;
            int x=s.sx(echo.x()),y=s.sy(echo.y());
            if(inField(p,x,y)&&echo.gap(t.self.cell())>2.6&&world.team(i).task()==NONE) {
                p.stroke(x,y-126,83,27,new Color(3,34,51,198),alpha(CYAN,140));
                p.center("回声 0"+(i+1),x,y-126,14,CYAN,false);
            }
        }
        return detail;
    }

    private static void bar(PaintKit p,int x,int y,int width,double progress,Color c) {
        p.rect(x,y,width,4,alpha(WHITE,70));
        p.rect(x,y,(int)Math.round(width*Math.max(0,Math.min(1,progress))),4,c);
    }

    private static void prompt(PaintKit p,String message,Color ink) {
        int width=p.measure(message,17,false)+44;
        p.stroke(600,633,Math.max(189,width),39,new Color(5,22,39,219),alpha(ink,132));
        p.center(message,600,632,17,ink,false);
    }

    private static void option(PaintKit p,String id,int x,BufferedImage img,String label,String key,Color color) {
        boolean hover=p.hit(id,x-48,682,96,103);
        Color c=hover?SUN:color;
        if(hover)WinterLight.glow(p.g,x,713,83,73,true);
        p.sprite(img,x,710,hover?46:40);
        p.center(label,x,752,16,c,false);
        p.keycap(key,x,779,c);
    }

    static void field(PaintKit p,NightWatch n) {
        RescueNight w=n.world();Team t=w.player();
        int l=p.left+39,r=p.right-39;
        String detail=objects(p,n);
        p.fade(p.left,0,p.width,144,alpha(DEEP,104),alpha(DEEP,0),false);
        p.title("已救回",l,48,23,WHITE);
        p.number(w.saved()+" / 6",l+95,49,27,SUN);
        p.text("目标 "+w.required()+" 人",l+183,47,15,INK,false);
        for(int i=0;i<w.people.length;i++){
            int x=l+20+i*48;
            Neighbour q=w.people[i];
            boolean hot=p.hit("person"+i,x-22,58,44,52);
            face(p,i,x,84,hot?42:36,hot?SUN:q.cold()?CORAL:q.waiting()?alpha(WHITE,156):CYAN,q.saved());
            if(hot)detail=PEOPLE[i]+"   ·   "+q.state()+"   /   "+PERKS[i];
        }
        int next=w.nextStorm();
        int windIn=(int)Math.ceil(w.stormStart(next)-w.elapsed());
        p.digits(clock(w.remaining()),600,39,33,w.remaining()<30?CORAL:WHITE);
        int width=212;
        bar(p,600-width/2,65,width,w.remaining()/w.limit(),w.storm()?CYAN:SUN);
        String status=w.storm()?"风雪过境":windIn<w.remaining()?windIn+" 秒后起风":TITLES[w.map.mission];
        if(w.map.ford()&&THAW-w.elapsed()<14)status="薄冰断裂   "+(int)Math.ceil(THAW-w.elapsed())+" 秒";
        p.center(status,600,90,16,WHITE,false);
        boolean hot=p.hit("sound",r-100,14,51,51);
        p.glyph(n.audio.enabled()?Glyph.SOUND:Glyph.SILENT,r-76,39,23,hot?SUN:WHITE);
        p.line(r-49,28,r-49,51,LINE);
        boolean pause=p.hit("pause",r-43,14,58,51);
        p.rect(r-21,29,4,21,pause?GOLD:WHITE);p.rect(r-10,29,4,21,pause?GOLD:WHITE);
        boolean map=p.hit("map",r-304,11,190,67);
        p.sprite(p.art.northArt.relics[4],r-271,43,49);
        p.text("全谷调度",r-238,48,18,map?SUN:WHITE,true);
        p.keycap("M",r-144,42,map?SUN:WHITE);
        int toward=n.focus>=0&&w.people[n.focus].waiting()?n.focus:w.nearestRequest(false);
        if(t.self.target()!=-1) {
            String goal=t.homing()?"暖屋":"目的地";
            for(Neighbour q:w.people)if(q.waiting()&&q.cell()==t.self.target())goal=PEOPLE[q.id];
            direction(p,n,t.self.target(),goal,SUN);
        }
        else if(w.following(t.id)>0) {
            int[] places=PLACES;int index=BASE;
            for(int i=1;i<4;i++)if(w.lit(i)&&t.self.gap(places[i])<t.self.gap(places[index]))index=i;
            direction(p,n,places[index],NAMES[index],SUN);
        } else if(toward>=0)direction(p,n,w.people[toward].cell(),PEOPLE[toward],CORAL);
        if(w.announced()>=0) {
            int k=w.announced();
            String message=(w.announcedEcho()>=0?"回声 0"+(w.announcedEcho()+1)+" 接回了"+PEOPLE[k]:PEOPLE[k]+"已到家")+"   ·   "+PERKS[k];
            int ww=Math.max(290,p.measure(message,17,false)+73);
            p.stroke(600,142,ww,47,GLASS,alpha(SUN,177));
            face(p,k,600-ww/2+30,142,32,SUN,false);
            p.text(message,600-ww/2+55,148,17,WHITE,false);
        }
        String line=detail;
        if(line.isEmpty()&&!n.hint().isEmpty())line=n.hint();
        if(line.isEmpty()&&!w.message().isEmpty())line=w.message();
        if(line.isEmpty()&&!n.begun())line=n.resumed()?"现场已恢复   ·   移动或按 Enter 继续":"左键接人，右键派狐狸   ·   按 M 自选救援目标";
        if(line.isEmpty()&&w.darkHut(t.self.cell())!=-1)line="按 F 点亮这间木屋，附近队伍会改道来这里";
        if(line.isEmpty()&&t.warmth()<26)line="快失温了   ·   就地生火，或返回暖屋";
        if(line.isEmpty()&&w.following(t.id)>0&&!t.homing())line="按 H 带队回暖屋   ·   或生火让他们自己走";
        if(line.isEmpty()&&w.saved()>0&&n.memory.count()==0&&w.elapsed()<32)line="按 T 折返   ·   让刚才的你重复救援，自己走另一条路";
        if(!line.isEmpty())prompt(p,line,detail.isEmpty()?WHITE:SUN);
        echoes(p,n,l);
        bottom(p,n,l,r);
    }

    private static void echoes(PaintKit p,NightWatch n,int x) {
        RescueNight w=n.world();
        int y=134;
        for(int i=0;i<w.index();i++) {
            if(!w.visible(i))continue;
            Team t=w.team(i);
            boolean fox=t.departing()&&w.following(i)==0&&t.task()!=NONE;
            Patrol a=fox?t.fox:t.self;
            int sx=n.scene.sx(a.x()),sy=n.scene.sy(a.y());
            if(sx>p.left+81&&sx<p.right-80&&sy>148&&sy<680)continue;
            int width=232,h=124;
            n.scene.inset(p,a,x,y,width,h);
            p.fade(x,y+h-44,width,44,alpha(DEEP,0),alpha(DEEP,242),false);
            p.frame(x-2,y-2,width+4,h+4,alpha(CYAN,169));
            p.gem(x,y,4,CYAN,true);
            p.text("回声 0"+(i+1),x+10,y+h-10,15,CYAN,true);
            String status=fox?"狐狸接应":"赶路中";
            if(a.onLine())status="正在过河";
            else if(t.task()==BACK&&fox)status="送"+PEOPLE[t.job()]+"回家";
            else if(t.task()!=NONE&&fox)status="狐狸接应";
            else if(w.following(i)>0)for(Neighbour q:w.people) {
                if(q.status()==LEAD&&q.owner()==i){status="护送"+PEOPLE[q.id];break;}
            }
            p.right(status,x+width-10,y+h-10,15,WHITE,false);
            SnowMemory.Track route=n.memory.track(i);
            double life=(w.ticks()-route.start)/(double)Math.max(1,route.end()-route.start);
            p.rect(x,y+h-1,(int)(width*Math.min(1,life)),2,CYAN);
            p.hit("map",x,y,width,h);
            y+=143;
        }
    }

    private static void direction(PaintKit p,NightWatch n,int cell,String name,Color color) {
        int x=n.scene.screenX(cell),y=n.scene.screenY(cell);
        if(inField(p,x,y))return;
        double dx=x-600,dy=y-407;
        double v=Math.min((p.width*.5-95)/Math.max(1,Math.abs(dx)),220/Math.max(1,Math.abs(dy)));
        int cx=600+(int)(dx*v),cy=404+(int)(dy*v);
        int d=(int)Math.round(n.world().player().self.gap(cell)*3);
        String label=name+"  "+d+" m";
        int w=p.measure(label,16,false)+50;
        p.stroke(cx,cy,w,36,GLASS,alpha(color,152));
        Graphics2D g=(Graphics2D)p.g.create();
        g.rotate(Math.atan2(dy,dx),cx-w/2+18,cy);
        Glyph.draw(g,Glyph.ARROW,cx-w/2+18,cy,19,color);g.dispose();
        p.text(label,cx-w/2+33,cy+6,16,WHITE,false);
    }

    private static void bottom(PaintKit p,NightWatch n,int l,int r) {
        RescueNight w=n.world();Team t=w.player();
        Color heat=t.warmth()<30?CORAL:SUN;
        p.sprite(p.art.northArt.tools[9],l+23,724,62);
        p.text("体温",l+66,714,17,WHITE,true);
        p.text(w.warm(t.self.cell())?"取暖中":t.warmth()<30?"偏低":"正常",l+122,714,15,heat,false);
        bar(p,l+66,728,171,t.warmth()*.01,heat);
        String fox=t.task()==NONE?"狐狸随行":t.task()==CRATE?"正取补给":t.task()==BACK?"护送"+PEOPLE[t.job()]:
                t.task()==GUARD?"守护"+PEOPLE[t.job()]:"接应"+PEOPLE[t.job()];
        p.glyph(Glyph.PAW,l+77,762,18,CYAN);
        p.text(fox,l+99,768,16,WHITE,false);
        boolean working=t.task()!=NONE;
        NorthArt art=p.art.northArt;
        int count=SnowMemory.ECHOES-n.memory.count();
        boolean hot=p.hit("cut",325,679,260,105);
        boolean invite=n.memory.count()==0&&w.saved()>0&&w.elapsed()<36;
        if(invite) {
            int halo=105+(int)(14*Math.sin(n.time*4));
            WinterLight.glow(p.g,371,728,halo,halo,false);
        }
        p.sprite(art.relics[3],371,727,hot?73:68);
        p.text("时间回响",419,722,19,hot?SUN:CYAN,true);
        p.keycap("T",532,716,hot?SUN:CYAN);
        for(int i=0;i<SnowMemory.ECHOES;i++)p.gem(428+26*i,750,7,i<count?CYAN:MUTED,i<count);
        p.text(count==0?"用尽":"可用 "+count+" 次",482,756,15,MUTED,false);
        option(p,"homeward",r-441,art.tools[11],"返程","H",WHITE);
        option(p,"fox",r-335,art.relics[5],working?"召回狐狸":"派狐狸","Q",WHITE);
        option(p,"fire",r-229,art.tools[4],"生火 "+t.wood(),"F",t.wood()==0?MUTED:WHITE);
        option(p,"line",r-123,art.tools[2],"架索 "+t.ropes(),"R",t.ropes()==0?MUTED:WHITE);
        option(p,"dash",r-17,p.art.items[Art.SPIKES],t.cooldown()>.1?(int)Math.ceil(t.cooldown())+" 秒":"疾行","Space",t.cooldown()>0?MUTED:WHITE);
    }

    static void line(PaintKit p,NightWatch n) {
        RescueNight w=n.world();
        boolean valid=w.canBuild(w.player(),n.aim);
        p.fade(p.left,0,p.width,194,alpha(DEEP,136),alpha(DEEP,0),false);
        p.brush("架一条救援索",600,54,30,WHITE);
        p.center("从脚下拉到另一片雪地，所有队伍都能往返。",600,103,18,INK,false);
        p.exit("back","取消","Esc");
        String label=n.aim<0?"选择落点":valid?"两端就绪   ·   点击落点搭乘":"请把落点移到圈内的空地";
        p.stroke(600,625,351,45,GLASS,alpha(valid?CYAN:CORAL,169));
        p.center(label,600,625,18,valid?CYAN:CORAL,false);
        p.button("build","架索并搭乘","R",600,724,271);
    }

    static int sliderX(int t,SnowMemory m) {
        int total=Math.max(1,m.latest()-m.earliest());
        return 147+(int)(906L*(Math.max(0,Math.min(total,t-m.earliest())))/total);
    }

    static void timeline(PaintKit p,NightWatch n,int tick) {
        SnowMemory m=n.memory;
        boolean running=n.view==NightWatch.View.FOLD;
        p.fade(p.left,0,p.width,218,alpha(DEEP,213),alpha(DEEP,0),false);
        p.fade(p.left,455,p.width,345,alpha(DEEP,0),alpha(DEEP,242),false);
        RescueNight past=m.previewAt(tick);
        p.spaced("ECHO    /    0"+(m.count()+1),600,39,14,CYAN);
        p.brush(running?"回到雪地里的那一刻":"选一枚足迹，回到过去",600,88,34,WHITE);
        p.center("过去的你会继续执行原来的指令。现在的你，可以走另一条路。",600,139,19,INK,false);
        String status="已到家 "+past.saved()+" 人    ·    "+(past.map.bridge()?"南桥已通":"南桥未修")+"    ·    索道 "+past.map.lines.size()+" 条";
        p.stroke(600,529,406,37,GLASS,alpha(CYAN,103));
        p.center(status,600,528,16,CYAN,false);
        int x=sliderX(tick,m);
        p.rect(146,626,909,3,alpha(WHITE,75));
        p.rect(147,626,x-147,3,SUN);p.rect(x,626,1054-x,3,CYAN);
        for(int i=0;i<41;i++) {
            int sx=147+(int)Math.round(i*906/40.);
            p.line(sx,636,sx,636+(i%5==0?12:5),alpha(WHITE,i%5==0?168:89));
        }
        for(Moment e:n.world().events)if(e.time>=m.earliest()&&e.time<=m.latest()) {
            int mx=sliderX(e.time,m);
            p.gem(mx,627,e.person<0?5:8,WHITE,true);
        }
        if(!running) {
            p.exit("back","取消","Esc");
            p.hit("scrub",131,578,938,93);
        }
        WinterLight.glow(p.g,x,628,100,100,true);
        p.gem(x,627,14,DEEP,true);p.gem(x,627,14,CYAN,false);
        p.spark(x,627,9,WHITE);
        p.stroke(x,586,118,37,GLASS,alpha(CYAN,158));
        p.digits(clock(tick*DT),x,585,23,CYAN);
        p.text("分岔处",129,691,16,MUTED,false);
        p.right("刚才",1072,691,16,MUTED,false);
        p.text("拖动光点或按 ← →",146,742,16,INK,false);
        p.right("回声将重走 "+clock((n.world().ticks()-tick)*DT),1054,742,17,CYAN,false);
        if(!running)p.button("fold","从这里分身","T",600,727,268);
    }
}
