package snowvalley.ui;

import java.awt.Color;
import java.awt.event.KeyEvent;
import snowvalley.core.Journal;
import snowvalley.core.SleighRun;
import static snowvalley.ui.PaintKit.*;
import static snowvalley.core.SleighTrack.REGIONS;

/** 检视已经送到的家书所换来的三张明信片。可分多趟收齐。 */
final class Postcards {
    private static final String[] TITLES={"快一分钟的怀表","最后一盏灯","两双冰鞋"};
    private static final String[] FROM={"钟楼的修表匠","桥边的小满","冰湖的阿澈"};
    private static final String[] HINTS={
        "过了第一根倒木，沿着右边的星光走。",
        "从峡谷的第一座跳台落下，跟着星光转到右边。",
        "在冰湖上穿过靠右的灯门，沿星光回到左边。"
    };
    private static final String[][] TEXT={
        {"多谢你把妈妈的信捎来。","她说那块怀表总是快一分钟。","我翻出旧账本，才记起那是爸爸调的。","他总怕妈妈赶不上车，","就悄悄把她的表拨快了一分钟。"},
        {"姐姐写信说，夜里过桥很害怕。","我沿桥挂了十七盏灯，","她数到十六，就已经跑起来了。","因为最后那一盏，","是我提在手里的。"},
        {"爷爷在信里问我，","还记不记得怎么在湖上转弯。","我把他的旧冰鞋磨亮了。","明早我会牵着他的手，","就像他当年牵着我那样。"}
    };
    private final Journal book;
    private int selected;

    Postcards(Journal book) {
        this.book=book;
        open();
    }

    void open() {
        selected=0;
        for(int i=0;i<3;i++)if(book.postcard(i)){selected=i;break;}
    }

    boolean key(int code) {
        if(code==KeyEvent.VK_LEFT||code==KeyEvent.VK_A)selected=(selected+2)%3;
        else if(code==KeyEvent.VK_RIGHT||code==KeyEvent.VK_D)selected=(selected+1)%3;
        else if(code>=KeyEvent.VK_1&&code<=KeyEvent.VK_3)selected=code-KeyEvent.VK_1;
        else return false;
        return true;
    }

    boolean select(String id) {
        for(int i=0;i<3;i++)if(("card"+i).equals(id)) {selected=i;return true;}
        return false;
    }

    void draw(PaintKit p,boolean fromRun) {
        p.background(p.art.refuge.get());
        p.exit(fromRun?"rideBack":"back","返回","Esc");
        int count=book.cardCount();
        p.caps("WINTER  POST",67,66,14,GOLD);
        p.title("雪谷回信",65,122,36,WHITE);
        p.text("已收 "+count+" / 3",251,119,18,GOLD,false);
        for(int i=0;i<3;i++)p.tab("card"+i,REGIONS[i],535+i*192,173,selected==i);
        p.line(67,145,1136,145,LINE);
        boolean received=book.postcard(selected);
        int left=80,top=191,width=378,height=510;
        p.plate(p.art.sled.card(selected),left,top,width,height,received);
        if(!received) {
            p.rect(left,top,width,height,new Color(6,18,39,130));
            p.fade(left,top+180,width,330,alpha(DEEP,0),alpha(DEEP,195),false);
            p.sprite(p.art.sled.icons[RideArt.LETTER],left+width/2,431,100);
            p.center("尚未收到",left+width/2,517,21,WHITE,false);
        }
        int x=534;
        p.caps("0"+(selected+1)+"   /   03",x,216,16,GOLD);
        p.title(TITLES[selected],x-2,271,34,WHITE);
        if(received) {
            p.g.drawImage(p.art.sled.icons[RideArt.LETTER],1024,204,84,66,null);
            String[] lines=TEXT[selected];
            for(int i=0;i<lines.length;i++) {
                int y=339+i*44;
                p.line(x,y+11,1116,y+11,alpha(MUTED,44));
                p.script(lines[i],x+3,y,25,INK);
            }
            p.script("—— "+FROM[selected],872,572,22,GOLD);
        } else {
            p.script("这里还空着一张明信片。",x,358,26,WHITE);
            p.paragraph(HINTS[selected],x,423,557,20,36,INK,false);
            p.paragraph("带上那里的家书，滑到灯塔，就能收到回信。三张明信片可以分几趟收齐。",
                    x,513,548,18,31,MUTED,false);
        }
        p.line(x,615,1124,615,LINE);
        if(book.rideTime()>0) {
            p.text("送达  "+book.rideTrips()+" 趟",x,662,17,INK,false);
            p.text("最快  "+SleighRun.time(book.rideTime()),x+151,662,17,INK,false);
            p.text("最高  "+book.rideBest()+" 分",x+373,662,17,INK,false);
        } else {
            p.text("第一次送信，沿着雪道上的金色星光走就好。",x,662,18,INK,false);
        }
        p.text("按  ←  →  翻页",80,755,16,MUTED,false);
        if(book.rideAlbum())p.action(fromRun?"rideAlbum":"savedAlbum","珍藏合影",714,737,174,false);
        if(fromRun)p.action("rideBack","返回旅程",990,737,218,true);
        else p.button("ride",book.hasRide()?"继续滑行":"去送信","",990,737,218);
    }
}
