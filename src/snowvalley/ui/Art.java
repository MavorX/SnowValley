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

/** 原画与印章均来自独立 PNG 图集。按图集留白分帧，只在打开窗口时解码。 */
final class Art {
    static final int HEART = 0, ENERGY = 1, COIN = 2, WOOD = 3;
    static final int GEM = 4, BELL = 5, GIFT = 6, SCROLL = 7;
    static final int SPADE = 8, COCOA = 9, SOCK = 10, STAR = 11;
    static final int LANTERN = 12, BOOK = 13, CHEST = 14, ICE = 15;
    static final int PINE = 16, CHIME = 17, FLAKE = 18, PAW = 19;
    static final int LENS = 20, SPIKES = 21, MAIL = 22, KEY = 23;
    static final int SLED = 24, POST = 25, TOWER = 26, HOUSE = 27;
    static final int FOX = 28, QUILL = 29, MAP = 30, HORN = 31;
    static final int TRACKS = 36, DRIFT = 37, HOLE = 38, FLAG = 39;
    static final int GLINT = 40, SNOW = 41, FIRE = 43;
    static final int KEEPER = 44, POSTMASTER = 45, CHECK = 47;

    final BufferedImage[] pointers = new BufferedImage[6];
    final BufferedImage[] tags = new BufferedImage[3];
    final Scene note=new Scene("winterNote",1200,800), reply=new Scene("replySlip",1080,300);
    final Scene pocket=new Scene("pocket",672,222), postcard=new Scene("postcard",540,360);
    final BufferedImage cover = resize(load("cover"), 1200, 800);
    final Scene mapFolio=new Scene("mapFolio",1200,800), tickets=new Scene("tickets",1200,800);
    final Scene folio=new Scene("folio",1200,800), letter=new Scene("paper",1200,800);
    final Scene photo=new Scene("christmasPhoto",1200,800);
    final Gallery finds=new Gallery("finds", 3, new int[] {0, 512, 1024}, 180);
    final Gallery lamps=new Gallery("lampPair", 2, new int[] {0, 1024}, 364);
    private final Scene town=new Scene("town"), taken=new Scene("townTaken");
    private final Scene opened=new Scene("townGate"), eve=new Scene("townEve");
    private final Scene forest=new Scene("forest"), iced=new Scene("forestWinter");
    private final Scene thawed=new Scene("forestNorth"), repaired=new Scene("forestSouth");
    private final Scene lake=new Scene("iceLake"), lightTrail=new Scene("lightTrail");
    private final Scene dusk=new Scene("dusk"), relit=new Scene("relit");
    final BufferedImage[] items = new BufferedImage[48];
    final BufferedImage[] scout = new BufferedImage[32];
    final Gallery stamps=new Gallery("letters", 2, new int[] {0, 613, 1254}, 420);
    final BufferedImage[] details = new BufferedImage[4];
    final BufferedImage[] ribbons = new BufferedImage[2];
    final BufferedImage[] tools = new BufferedImage[16];
    final BufferedImage[] buttons = new BufferedImage[4];
    final BufferedImage[] fox = new BufferedImage[32];
    final Gallery vignettes=new Gallery("provisions", 2, new int[] {0, 526, 1024}, 410);
    final BufferedImage[] names = new BufferedImage[3];
    private final Map<BufferedImage, BufferedImage> reduced = new IdentityHashMap<>();

    Art() {
        sheet(details, 0, "footing", 2, new int[] {0, 512, 1024}, 500);
        sheet(pointers, 0, "mailCursors", 3, new int[] {0, 512, 1024}, 160);
        sheet(buttons, 0, "enamel", 2, new int[] {0, 423, 846}, 800);
        sheet(items, 0, "inventory", 4, new int[] {0, 328, 618, 920, 1254}, 150);
    }

    /** 封面单独加载。其余图片在第一次显示封面后由后台任务准备。 */
    void prepare() {
        town.get();
        sheet(tags, 0, "speech", 1, new int[] {42, 445, 843, 1228}, 530);
        sheet(items, 16, "marks", 4, new int[] {0, 250, 463, 723, 1024}, 200);
        sheet(items, 32, "companion", 4, new int[] {0, 262, 460, 641, 1024}, 155);
        sheet(scout, 0, "actors", 4, new int[] {0, 317, 632, 935, 1262}, 235);
        sheet(ribbons, 0, "letterhead", 1, new int[] {0, 362, 724}, 2172);
        sheet(tools, 0, "navigation", 4, new int[] {0, 333, 618, 926, 1254}, 144);
        sheet(fox, 0, "foxSteps", 4, new int[] {0, 323, 624, 895, 1217}, 240);
        sheet(scout, 16, "rabbitTurns", 4, new int[] {0, 319, 626, 930, 1262}, 235);
        sheet(fox, 16, "foxTurns", 4, new int[] {0, 316, 601, 876, 1216}, 240);
        sheet(names, 0, "names", 1, new int[] {0, 420, 837, 1254}, 790);
        // 两条横栏每帧都要显示，预先按设计分辨率采样，保留透明边缘。
        ribbons[0]=resize(ribbons[0],1152,73);
        ribbons[1]=resize(ribbons[1],1152,82);
    }

    /** 每个状态使用一张完整的环境画。点击时若恰好还没预读到该图，只等这一张。 */
    static final class Scene {
        private final String resource;
        private final int width, height;
        private BufferedImage image;
        Scene(String name) { this(name,0,0); }
        Scene(String name,int w,int h) { resource=name; width=w; height=h; }
        synchronized BufferedImage get() {
            if (image==null) {
                BufferedImage full=load(resource);
                image=width>0 ? resize(full,width,height) : full;
            }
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
        finds.get(0);
        for (Scene scene:new Scene[]{note,postcard,taken,pocket,mapFolio,tickets,folio,opened,iced,thawed,
                repaired,lake,lightTrail,dusk,relit,eve,forest,reply,photo,letter}) {
            if (Thread.currentThread().isInterrupted()) { break; }
            scene.get();
        }
        for (Gallery book:new Gallery[]{stamps,vignettes,lamps}) {
            if (Thread.currentThread().isInterrupted()) { return; }
            book.get(0);
        }
    }

    BufferedImage landscape(int area, PostRoute route) {
        if (area==0) {
            if (route.lit()) { return eve.get(); }
            if (route.acquired()>0) { return opened.get(); }
            return route.stop()==PostRoute.Stop.BOX ? town.get() : taken.get();
        }
        if (area==1) {
            if (route.visited(2)) { return forest.get(); }
            if (route.stoneOpen()) { return thawed.get(); }
            if (route.woodOpen()) { return repaired.get(); }
            return iced.get();
        }
        if (route.lit()) { return relit.get(); }
        if (route.way()==PostRoute.Way.LENS && route.pierOpen()) { return lightTrail.get(); }
        return lake.get();
    }

    BufferedImage beacon(boolean lit) { return (lit?relit:dusk).get(); }
    BufferedImage beforeRepair(int area) { return (area==1?iced:lake).get(); }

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

    private static BufferedImage load(String name) {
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

    private static BufferedImage resize(BufferedImage source, int w, int h) {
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
                BufferedImage sprite = trim(frame, "letters".equals(name) ? 12 : "mailCursors".equals(name) ? 232 : 140);
                double scale = Math.min(1, (double) size / Math.max(sprite.getWidth(), sprite.getHeight()));
                frames[offset + row * columns + col] = resize(sprite, (int) Math.round(scale * sprite.getWidth()),
                        (int) Math.round(scale * sprite.getHeight()));
            }
        }
    }

    private static BufferedImage trim(BufferedImage image, int threshold) {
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
