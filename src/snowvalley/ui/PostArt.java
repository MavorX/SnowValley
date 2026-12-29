package snowvalley.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 一张画用原来的印刷比例。缓存最近的场景，避免把所有章节一起装进内存。 */
final class PostArt {
    static final int KEY=0, GLASS=1, SCARF=2, SEAL=3, MAIL=4, SPECS=5;
    private final Map<String,BufferedImage> plates=new LinkedHashMap<>(12,.75f,true);
    private final ExecutorService reader=Executors.newSingleThreadExecutor(job->{
        Thread t=new Thread(job,"lake-plates");
        t.setPriority(Thread.NORM_PRIORITY-1);
        t.setDaemon(true);
        return t;
    });
    private BufferedImage[] items;
    private BufferedImage boat, logo, paper, icon, mitten;

    PostArt() {
        plate("cover");
        prefetch("office","desk","chart","call");
    }

    void prefetch(String... keys) {
        if (reader.isShutdown()) return;
        reader.execute(()->{
            for (String key:keys) {
                if (Thread.currentThread().isInterrupted()) return;
                plate(key);
            }
        });
    }

    BufferedImage plate(String key) {
        synchronized(plates) {
            BufferedImage pic=plates.get(key);
            if (pic!=null) return pic;
        }
        BufferedImage made=Art.load("post-"+key);
        synchronized(plates) {
            BufferedImage other=plates.get(key);
            if (other!=null) return other;
            if (plates.size()>=14) plates.remove(plates.keySet().iterator().next());
            plates.put(key,made);
        }
        return made;
    }

    BufferedImage item(int index) {
        if (index==6) {
            if (mitten==null) {
                BufferedImage raw=Art.trim(Art.load("post-mitten"),155);
                mitten=Art.resize(raw,224,224*raw.getHeight()/raw.getWidth());
            }
            return mitten;
        }
        if (items==null) {
            BufferedImage image=Art.load("post-props");
            items=new BufferedImage[6];
            for (int i=0;i<6;i++) {
                BufferedImage crop=image.getSubimage(i%3*512+12,i/3*512+12,488,488);
                items[i]=Art.trim(crop,165);
            }
        }
        return items[index];
    }

    BufferedImage skiff() {
        if (boat==null) {
            BufferedImage image=Art.trim(Art.load("post-skiff"),180);
            boat=Art.resize(image,680,(int)Math.round(680.0*image.getHeight()/image.getWidth()));
        }
        return boat;
    }

    /** 对标题的字形做一次漏墨处理，小字号保留完整笔画。 */
    BufferedImage title() {
        if (logo!=null) return logo;
        logo=new BufferedImage(1120,380,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=logo.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Font face=PaintKit.display(318);
        g.setFont(face);
        g.setColor(new Color(0x172826));
        for (int i=0;i<3;i++) {
            String ch="退信所".substring(i,i+1);
            g.drawString(ch,196+i*366-g.getFontMetrics().stringWidth(ch)/2,302);
        }
        g.dispose();
        int seed=0x69b87f;
        for (int y=0;y<logo.getHeight();y++) for (int x=0;x<logo.getWidth();x++) {
            int argb=logo.getRGB(x,y);
            if ((argb>>>24)==0) continue;
            seed=1664525*seed+1013904223;
            int r=seed>>>24;
            if (r<19) logo.setRGB(x,y,(r*13<<24)|(argb&0xffffff));
            if (r==0&&x>1) logo.setRGB(x-1,y,0);
        }
        return logo;
    }

    BufferedImage paper() {
        if (paper==null) {
            BufferedImage source=plate("book");
            paper=new BufferedImage(455,396,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=paper.createGraphics();
            g.drawImage(source,0,0,455,396,922,150,1377,546,null);
            g.dispose();
        }
        return paper;
    }

    BufferedImage icon() {
        if (icon==null) {
            icon=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=icon.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(item(MAIL),1,17,126,92,null);
            g.dispose();
        }
        return icon;
    }

    void close() {
        reader.shutdownNow();
        synchronized(plates) { plates.clear(); }
    }
}
