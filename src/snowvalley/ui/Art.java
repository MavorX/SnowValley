package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.IOException;
import java.io.InputStream;
import java.util.IdentityHashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

import snowvalley.core.PostRoute;

/** 原画按需加载。地图、照片和现场使用相同的状态合成图。 */
final class Art {
    static final int COIN=0, WOOD=1, GEM=2, BELL=3, GIFT=4, SCROLL=5, SPADE=6, COCOA=7;
    static final int STAR=8, ICE=9, KEY=10, SLED=11, HOUSE=12, LENS=13, SPIKES=14, LANTERN=15;
    // 其他反馈直接用 HUD 线稿。
    static final int MAIL=16, ENERGY=17, FOX=18, FLAG=19, CHECK=20, FIRE=21;

    final BufferedImage[] pointers = new BufferedImage[6];
    final BufferedImage[] items = new BufferedImage[16];
    final BufferedImage[] scout = new BufferedImage[32], fox = new BufferedImage[32];
    final BufferedImage[] cast = new BufferedImage[4];
    final BufferedImage cover;
    final NorthArt northArt = new NorthArt();
    final BufferedImage emblem, wordmark;
    final Scene letter = new Scene("letter"), album = new Scene("album");
    final Scene refuge = new Scene("refuge"), beacon = new Scene("beacon");
    final Scene wings = new Scene("wings");
    final Scene study = new Scene("study");
    final Scene lit = new Scene("lit");
    private final Scene lakeLit = new Scene("lakeLit");
    final Scene reply = new Scene("reply");
    final Panorama[] borders = {
        new Panorama("townWide",197,1496,32,889),
        new Panorama("forestWide",244,1490,38,881),
        new Panorama("lakeWide",166,1520,41,924)
    };
    final Scene journey = new Scene("journey"), crossing = new Scene("crossing");
    final Gallery lamps = new Gallery("aurora-lamps",2,new int[]{0,887},390);
    private final Scene town = new Scene("town"), opened = new Scene("townOpen");
    private final Scene forest = new Scene("forest"), repaired = new Scene("forestOpen");
    private final Scene lake = new Scene("lake");
    private final Map<BufferedImage, BufferedImage> reduced = new IdentityHashMap<>();
    private BufferedImage taken, north, south, road;
    final Backdrop pages=new Backdrop(), illuminated=new Backdrop();
    final RideArt sled=new RideArt();
    private final BufferedImage[] panels=new BufferedImage[8];

    Art() { this(false); }

    Art(boolean letterOnly) {
        if (letterOnly) {
            cover=emblem=wordmark=null;
        } else {
            cover=load("dawn-echo");
            emblem=resize(load("aurora-emblem"),256,256);
            wordmark=trim(load("aurora-wordmark"),160);
            sheet(pointers, 0, "mailCursors", 3, new int[] {0, 512, 1024}, 160);
        }
    }

    void prepare() {
        town.get();
        wings.get();
        borders[0].prepare();
        sheet(items,0,"aurora-treasures",4,new int[]{0,303,625,933,1254},196);
        directions(scout, "aurora-hare", new int[]{0,278,554,826,1106,1402});
        directions(fox, "aurora-fox", new int[]{0,218,428,603,809,1024});
        people();
    }

    // 正面、背面、侧面、斜前、斜后五套步态。左右对称的角度共享同一张底片。
    private static void directions(BufferedImage[] actors, String name, int[] rows) {
        BufferedImage[] frames = new BufferedImage[20];
        sheet(frames,0,name,4,rows,310);
        int[] mapping = {0,1,2,2,3,3,4,4};
        for (int i=0; i<mapping.length; i++) {
            System.arraycopy(frames,4*mapping[i],actors,4*i,4);
        }
    }

    private void people() {
        BufferedImage atlas = load("aurora-cast");
        int[] cuts={0,535,1010,1425,atlas.getWidth()};
        for (int i=0; i<4; i++) {
            int x=cuts[i];
            cast[i]=trim(atlas.getSubimage(x,0,cuts[i+1]-x,atlas.getHeight()),120);
        }
    }

    static final class Scene {
        private final String resource;
        private BufferedImage image;
        Scene(String name) { resource="aurora-"+name; }
        synchronized BufferedImage get() {
            if (image==null) { image=load(resource); }
            return image;
        }
    }

    /** 任务页的小画册只在首次使用时分帧。后台预读与前台切页共用同一个结果。 */
    static final class Gallery {
        private final String name;
        private final int columns,size;
        private final int[] rows;
        private BufferedImage[] pictures;

        Gallery(String name,int columns,int[] rows,int size) {
            this.name=name;
            this.columns=columns;
            this.rows=rows;
            this.size=size;
        }

        synchronized BufferedImage get(int index) {
            if (pictures==null) {
                BufferedImage[] images=new BufferedImage[(rows.length-1)*columns];
                sheet(images,0,name,columns,rows,size);
                pictures=images;
            }
            return pictures[index];
        }
    }

    void warmScenes() {
        for (Scene scene:new Scene[]{letter,study,opened,forest,repaired,lake,lakeLit,refuge,journey,crossing,beacon,lit,album,reply}) {
            if (Thread.currentThread().isInterrupted()) { return; }
            scene.get();
        }
        lamps.get(0);
        for (Panorama border:borders) { border.prepare(); }
    }

    BufferedImage station(int area) {
        return area==0 ? town.get() : area==1 ? forest.get() : lake.get();
    }

    BufferedImage landscape(int area, PostRoute route) {
        if (area==0) {
            if (route.acquired()>0) { return opened.get(); }
            if (route.stop()==PostRoute.Stop.BOX) { return town.get(); }
            if (taken==null) { taken=blend(town.get(),opened.get(),649,491,883,782); }
            return taken;
        }
        if (area==1) {
            if (route.visited(2)) { return repaired.get(); }
            if (route.stoneOpen()) {
                if (north==null) { north=blend(forest.get(),repaired.get(),516,234,1027,511); }
                return north;
            }
            if (route.woodOpen()) {
                if (south==null) { south=blend(forest.get(),repaired.get(),435,709,825,943); }
                return south;
            }
            return forest.get();
        }
        if (route.lit()) { return lakeLit.get(); }
        if (route.way()==PostRoute.Way.LENS && route.pierOpen()) {
            if (road==null) { road=WinterLight.pathAcross(lake.get()); }
            return road;
        }
        return lake.get();
    }

    /** 两幅画在邮筒和桥以外的笔触略有差别。沿补丁边界渐隐，保留其他地点的状态。 */
    private static BufferedImage blend(BufferedImage base, BufferedImage changed, int x, int y, int endX, int endY) {
        BufferedImage image = new BufferedImage(1536,1024,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        g.drawImage(base,0,0,null);
        BufferedImage patch = new BufferedImage(endX-x,endY-y,BufferedImage.TYPE_INT_ARGB);
        for (int j=y; j<endY; j++) {
            for (int i=x; i<endX; i++) {
                int edge=Math.min(Math.min(i-x,endX-i),Math.min(j-y,endY-j));
                int a=Math.min(255,edge*10);
                patch.setRGB(i-x,j-y,(a<<24) | (changed.getRGB(i,j)&0xffffff));
            }
        }
        g.drawImage(patch,x,y,null);
        g.dispose();
        return image;
    }

    BufferedImage panel(int number) {
        if (panels[number]!=null) { return panels[number]; }
        BufferedImage sheet=(number<4?journey:crossing).get();
        int w=sheet.getWidth()/2, h=sheet.getHeight()/2;
        panels[number]=sheet.getSubimage((number%2)*w+6,((number/2)%2)*h+6,w-12,h-12);
        return panels[number];
    }

    /** 先逐级减半再按屏幕尺寸显示，让小尺寸的图案保留柔和边缘，避免在移动时闪烁。 */
    BufferedImage detailLevel(BufferedImage source, double pixels) {
        while (Math.max(source.getWidth(), source.getHeight()) > 2 * Math.max(4, pixels)) {
            BufferedImage half = reduced.get(source);
            if (half == null) {
                half = resize(source, Math.max(1, source.getWidth()/2), Math.max(1, source.getHeight()/2));
                reduced.put(source, half);
            }
            source = half;
        }
        return source;
    }

    static BufferedImage load(String name) {
        String path = "/art/" + name + ".png";
        try (InputStream input = Art.class.getResourceAsStream(path)) {
            if (input != null) {
                BufferedImage image = ImageIO.read(new MemoryCacheImageInputStream(input));
                if (image != null) { return image; }
            }
        } catch (IOException ex) {
            System.err.println("无法读取 " + path + "，" + ex.getMessage());
        }
        throw new IllegalStateException("图片资源缺失：" + path + "\n请把 resources 加入类路径，或运行控制台版。");
    }

    static BufferedImage resize(BufferedImage source, int w, int h) {
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(source, 0, 0, w, h, null);
        g.dispose();
        return image;
    }

    private static void sheet(BufferedImage[] frames, int offset, String name,
            int columns, int[] rows, int size) {
        BufferedImage sheet = load(name);
        for (int row = 0; row < rows.length - 1; row++) {
            for (int col = 0; col < columns; col++) {
                int x = col * sheet.getWidth() / columns;
                int y = rows[row];
                BufferedImage frame = sheet.getSubimage(x, y, sheet.getWidth() / columns, rows[row + 1] - y);
                BufferedImage sprite = trim(frame,"mailCursors".equals(name) ? 232 : 140);
                double scale = Math.min(1, (double) size / Math.max(sprite.getWidth(), sprite.getHeight()));
                frames[offset + row * columns + col] = resize(sprite, (int) Math.round(scale * sprite.getWidth()),
                        (int) Math.round(scale * sprite.getHeight()));
            }
        }
    }

    static BufferedImage trim(BufferedImage image, int threshold) {
        int left = image.getWidth(), top = image.getHeight(), right = 0, bottom = 0;
        Raster opacity=image.getAlphaRaster();
        if (opacity==null) { return image; }
        int[] pixels = new int[image.getWidth()];
        for (int y=0; y<image.getHeight(); y++) {
            opacity.getSamples(0,y,pixels.length,1,0,pixels);
            for (int x=0;x<pixels.length;x++) {
                if (pixels[x]>threshold) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        if (right < left) { return image; }
        left = Math.max(0, left-2);
        top = Math.max(0, top-2);
        right = Math.min(image.getWidth()-1, right+2);
        bottom = Math.min(image.getHeight()-1, bottom+2);
        return image.getSubimage(left, top, right-left+1, bottom-top+1);
    }
}
