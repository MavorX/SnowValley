package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** 沿路物体在图集内独立取景。地表采用三组颜色，以免在运行时逐像素重新调色。 */
final class RideArt {
    static final int PINE=0, SPRUCE=1, BIRCH=2, FESTIVE=3, CHALET=4, CLOCK=5, POST=6,
            ARCH=7, LIGHTHOUSE=8, CLIFF=9, LAMP=10, RED_FLAG=11, SIGN=12, BLUE_FLAG=13,
            STONE=14, LOG=15, CRYSTAL=16, RAMP=17,
            RIDGE=18, DRIFT=19, SHELF=20, COPSE=21;
    private boolean loaded;
    final BufferedImage[] sky=new BufferedImage[3], sleigh=new BufferedImage[6], props=new BufferedImage[22];
    final BufferedImage[] small=new BufferedImage[22], tiny=new BufferedImage[22];
    static final int LETTER=0, STAR=1, CRANE=2, MEDAL=3;
    final BufferedImage[] icons=new BufferedImage[4];
    private final BufferedImage[] cards=new BufferedImage[3];
    final int[][] snow=new int[3][], verge=new int[3][];
    int[] ice;
    static final int TILE=512;
    static final int SKY_W=1820,SKY_H=516;

    synchronized void prepare() {
        if(loaded)return;
        tile("rider",sleigh,0,new int[]{0,690,1400,2172},new int[]{0,724},420);
        tile("carve",sleigh,3,new int[]{0,690,1410,2172},new int[]{0,724},420);
        tile("forest",props,0,new int[]{0,386,772,1180,1536},new int[]{0,1024},780);
        tile("village",props,4,new int[]{0,512,990,1536},new int[]{0,488,1024},585);
        tile("course",props,10,new int[]{0,445,893,1330,1774},new int[]{0,480,887},440);
        tile("postmarks",icons,0,new int[]{0,682,1254},new int[]{0,599,1254},172);
        tile("banks",props,18,new int[]{0,1254},new int[]{0,340,602,889,1254},1120);
        for(int i=0;i<props.length;i++) {
            BufferedImage src=props[i];
            small[i]=Art.resize(src,Math.max(1,src.getWidth()/3),Math.max(1,src.getHeight()/3));
            tiny[i]=Art.resize(small[i],Math.max(1,src.getWidth()/8),Math.max(1,src.getHeight()/8));
        }
        String[] names={"sunset","dusk","night"};
        for(int i=0;i<3;i++) {
            BufferedImage skyImage=Art.load("ride-"+names[i]);
            sky[i]=new BufferedImage(SKY_W,SKY_H,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=sky[i].createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(skyImage,0,0,SKY_W,SKY_H,null);
            g.dispose();
        }
        int[] material=material("snow");
        for(int i=0;i<3;i++) {
            snow[i]=color(material,new int[]{0xd4daee,0x9ab6df,0x7a9aca}[i],1.06);
            verge[i]=color(material,new int[]{0x9db1da,0x708fc8,0x7791b9}[i],1.18);
        }
        ice=material("glacier");
        for(int k=0;k<ice.length;k++) {
            int c=ice[k];
            ice[k]=rgb((c>>16&255)*.68+9,(c>>8&255)*.82-15,(c&255)*.88+1);
        }
        loaded=true;
    }

    synchronized BufferedImage card(int index) {
        if(cards[0]==null) {
            BufferedImage sheet=Art.load("ride-cards");
            int w=sheet.getWidth()/3;
            for(int i=0;i<cards.length;i++) {
                cards[i]=sheet.getSubimage(i*w+8,0,w-16,sheet.getHeight());
            }
        }
        return cards[index];
    }

    private static int[] material(String name) {
        return Art.resize(Art.load("ride-"+name),TILE,TILE).getRGB(0,0,TILE,TILE,null,0,TILE);
    }

    private static int rgb(double r,double g,double b) {
        return Math.min(255,Math.max(0,(int)r))<<16|Math.min(255,Math.max(0,(int)g))<<8|Math.min(255,Math.max(0,(int)b));
    }

    private static int[] color(int[] src,int base,double amount) {
        int[] result=new int[src.length];
        for(int i=0;i<src.length;i++) {
            double shade=((src[i]>>16&255)-189)*amount;
            result[i]=rgb((base>>16&255)+shade,(base>>8&255)+shade*.93,(base&255)+shade*.59);
        }
        return result;
    }

    private static void tile(String name,BufferedImage[] to,int offset,int[] columns,int[] rows,int max) {
        BufferedImage sheet=Art.load("ride-"+name);
        int index=offset;
        for(int y=0;y<rows.length-1;y++) {
            for(int x=0;x<columns.length-1;x++) {
                BufferedImage part=sheet.getSubimage(columns[x],rows[y],columns[x+1]-columns[x],rows[y+1]-rows[y]);
                BufferedImage cut=Art.trim(part,138);
                double f=Math.min(1,max/(double)Math.max(cut.getWidth(),cut.getHeight()));
                to[index++]=Art.resize(cut,(int)Math.round(cut.getWidth()*f),(int)Math.round(cut.getHeight()*f));
            }
        }
    }

    BufferedImage prop(int index,int h) {
        if(h<tiny[index].getHeight()*1.35)return tiny[index];
        if(h<small[index].getHeight()*1.35)return small[index];
        return props[index];
    }
}
