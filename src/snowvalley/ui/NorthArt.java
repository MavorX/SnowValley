package snowvalley.ui;

import java.awt.image.BufferedImage;
import snowvalley.core.PassMap;

/** 夜巡的角色小像、营地和地貌。每张图集只拆一次，回溯时复用绘图资源。 */
final class NorthArt {
    final BufferedImage[] spans=new BufferedImage[3],relics=new BufferedImage[6];
    final BufferedImage[] buildings=new BufferedImage[6], wild=new BufferedImage[6];
    final BufferedImage[] people=new BufferedImage[8], tools=new BufferedImage[12];
    final BufferedImage[] passengers=new BufferedImage[8],ghosts=new BufferedImage[32],vixens=new BufferedImage[32];
    final BufferedImage[] portraits=new BufferedImage[6],ghostSled=new BufferedImage[8];
    final int[] cast={5,2,1,3,4,0};
    BufferedImage lantern,echoCart;
    private boolean ready;
    private PassTerrain terrain;
    private BufferedImage echo,fireplace;
    final int[] cutHeights={58,78,76,86,70,88};

    synchronized void prepare(Art other) {
        if(ready)return;
        BufferedImage crosses=Art.load("dawn-crossings");
        spans[0]=crop(crosses,0,0,1274,411,650);
        spans[1]=crop(crosses,0,411,1274,874,650);
        spans[2]=crop(crosses,0,883,1274,1235,650);
        BufferedImage gold=Art.load("dawn-relics");
        row(gold,relics,0,0,512,214,0,512,1024,1536);
        row(gold,relics,3,512,1024,188,0,474,1046,1536);
        BufferedImage lodge=Art.load("dawn-lodges");
        buildings[0]=crop(lodge,0,0,611,532,393);
        buildings[1]=crop(lodge,611,0,970,523,322);
        buildings[2]=crop(lodge,975,0,1536,491,333);
        buildings[3]=crop(lodge,0,542,503,1024,258);
        buildings[4]=crop(lodge,509,542,1003,1024,258);
        buildings[5]=crop(lodge,1040,490,1536,1024,372);
        BufferedImage forest=Art.load("dawn-wild");
        for(int i=0;i<3;i++) {
            int y=i==0?459:490;
            wild[i]=crop(forest,i*512,0,(i+1)*512,y,290);
            wild[i+3]=crop(forest,i*512,y,(i+1)*512,1024,290);
        }
        BufferedImage crew=Art.load("dawn-crew");
        row(crew,people,0,0,515,331,0,410,767,1163,1536);
        row(crew,people,4,515,1024,331,0,382,757,1134,1536);
        BufferedImage kit=Art.load("dawn-tools");
        row(kit,tools,0,0,356,181,0,389,698,1084,1448);
        row(kit,tools,4,356,705,185,0,364,740,1100,1448);
        row(kit,tools,8,705,1086,207,0,392,670,1038,1448);
        BufferedImage sleds=Art.load("dawn-evac");
        row(sleds,passengers,0,0,443,187,0,451,887,1338,1774);
        row(sleds,passengers,4,443,887,187,0,448,899,1337,1774);
        for(int i=0;i<passengers.length;i++)ghostSled[i]=frost(passengers[i]);
        lantern=Art.resize(tools[9],22,31);
        for(int i=0;i<people.length;i++) {
            BufferedImage cut=people[i];
            int size=Math.min(cut.getWidth(),(int)(cut.getHeight()*.54));
            int cx=i==1||i==4?cut.getWidth()*6/10:cut.getWidth()/2;
            int ix=Math.min(cut.getWidth()-size,Math.max(0,cx-size/2));
            for(int j=0;j<cast.length;j++)if(cast[j]==i) {
                portraits[j]=Art.resize(cut.getSubimage(ix,0,size,size),112,112);
            }
        }
        for(int i=0;i<32;i++) {
            ghosts[i]=frost(other.scout[i]);
            vixens[i]=frost(other.fox[i]);
        }
        echoCart=frost(tools[1]);
        ready=true;
    }

    private static void row(BufferedImage sheet,BufferedImage[] dst,int start,int y,int end,int max,int... cuts) {
        for(int j=0;j<cuts.length-1;j++)dst[start+j]=crop(sheet,cuts[j],y,cuts[j+1],end,max);
    }

    private static BufferedImage crop(BufferedImage sheet,int x,int y,int right,int bottom,int size) {
        BufferedImage cut=Art.trim(sheet.getSubimage(x,y,right-x,bottom-y),147);
        double s=Math.min(1,size/(double)Math.max(cut.getWidth(),cut.getHeight()));
        BufferedImage result=Art.resize(cut,(int)Math.round(cut.getWidth()*s),(int)Math.round(cut.getHeight()*s));
        int[] colors=result.getRGB(0,0,result.getWidth(),result.getHeight(),null,0,result.getWidth());
        for(int p=0;p<colors.length;p++) {
            int a=colors[p]>>>24;
            if(a<62)colors[p]=0;
            else if(a<157)colors[p]=(colors[p]&0xffffff)|((a-62)*157/95<<24);
        }
        result.setRGB(0,0,result.getWidth(),result.getHeight(),colors,0,result.getWidth());
        return result;
    }

    private static BufferedImage frost(BufferedImage src) {
        int w=src.getWidth(),h=src.getHeight();
        BufferedImage dst=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB_PRE);
        int[] c=src.getRGB(0,0,w,h,null,0,w);
        for(int i=0;i<c.length;i++) {
            int a=c[i]>>>24;
            if(a==0)continue;
            int v=((c[i]>>16&255)*3+(c[i]>>8&255)*5+(c[i]&255)*2)/10;
            int low=Slope.blend(0x073f69,0x4de5e7,Math.min(256,v*2));
            c[i]=Slope.blend(low,0xe3fffa,Math.max(0,(v-128)*2)) | (a*222/255<<24);
        }
        dst.setRGB(0,0,w,h,c,0,w);
        return dst;
    }

    synchronized BufferedImage opening() {
        if(echo==null)echo=Art.load("dawn-cover");
        return echo;
    }
    synchronized BufferedImage ending() {
        if(fireplace==null)fireplace=Art.load("dawn-hearth");
        return fireplace;
    }
    synchronized PassTerrain land(PassMap map) {
        if(terrain==null || terrain.mission!=map.mission) {
            terrain=null;
            terrain=new PassTerrain(this,map);
        }
        return terrain;
    }
}
