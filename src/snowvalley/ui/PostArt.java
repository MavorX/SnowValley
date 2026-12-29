package snowvalley.ui;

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
    private final BufferedImage[] shadows=new BufferedImage[7];
    private BufferedImage logo, paper, icon, mitten, photo;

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
        BufferedImage made=Art.load("print/"+key);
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
                BufferedImage raw=Art.trim(Art.load("print/mitten"),155);
                mitten=Art.resize(raw,224,224*raw.getHeight()/raw.getWidth());
            }
            return mitten;
        }
        if (items==null) {
            BufferedImage image=Art.load("print/props");
            items=new BufferedImage[6];
            for (int i=0;i<6;i++) {
                BufferedImage crop=image.getSubimage(i%3*512+4,i/3*512+4,504,504);
                items[i]=Art.trim(crop,165);
            }
        }
        return items[index];
    }

    BufferedImage shade(int index) {
        if (shadows[index]==null) {
            BufferedImage source=item(index);
            BufferedImage mask=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D g=mask.createGraphics();
            g.drawImage(source,0,0,null);
            g.setComposite(java.awt.AlphaComposite.SrcIn);g.setColor(PostInk.BLACK);
            g.fillRect(0,0,mask.getWidth(),mask.getHeight());
            g.dispose();
            shadows[index]=mask;
        }
        return shadows[index];
    }

    /** 同一张合影同时装进壁炉上的相框和可以翻转的照片。 */
    BufferedImage portrait() {
        if (photo==null) {
            BufferedImage source=plate("family");
            int span=(int)(source.getHeight()*.84);
            photo=Art.resize(source.getSubimage((source.getWidth()-span)/2,0,span,source.getHeight()),242,288);
        }
        return photo;
    }

    BufferedImage title() {
        if (logo==null) logo=Art.trim(Art.load("print/title"),172);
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
