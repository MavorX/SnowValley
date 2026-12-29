package snowvalley.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;
import snowvalley.core.PassMap;
import static snowvalley.core.PassMap.*;

/** 只有稳定地表被合成一次。临时冰面、桥、索道、取暖点和所有队伍在此之上独立绘制。 */
final class PassTerrain {
    static final int SX=35,SY=29,W=COLS*SX,H=ROWS*SY;
    static final int MAP_W=1000,MAP_H=605;
    final BufferedImage valley=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
    final BufferedImage atlas;
    final int mission;
    private final BufferedImage ice;
    private final int iceX,iceY;
    private final PassMap terrain;
    private final NorthArt art;
    private final Random random=new Random(908317);
    static final BufferedImage SHADE=light(5,20,59,177);
    static final BufferedImage GOLD=light(255,167,65,218);
    static final BufferedImage COOL=light(75,248,255,200);
    static final BufferedImage ROSE=light(255,85,56,211);

    PassTerrain(NorthArt source,PassMap map) {
        terrain=map;art=source;mission=map.mission;
        BufferedImage mask=roads();
        int[] snow=texture("ride-snow"),glacier=texture("ride-glacier");
        fill(snow,glacier,mask);
        int iw=(int)Math.round((map.width(FORD)+2.28)*SX)*2;
        iceX=px(river(FORD))-iw/2;iceY=py(FORD)-SY*5/2;
        ice=Art.resize(art.spans[2],iw,SY*5);
        for(int row=0;row<ice.getHeight();row++)for(int x=0;x<iw;x++) {
            int c=ice.getRGB(x,row);
            double d=Math.min(x,iw-1-x);
            double k=Math.min(1,d/46.0);
            if(k<1)ice.setRGB(x,row,(c&0xffffff)|(int)((c>>>24)*k*k*(3-2*k))<<24);
        }
        Graphics2D g=valley.createGraphics();
        setup(g);
        drawBanks(g);
        drawVegetation(g);
        bridge(g,NORTH,true);
        for(int c:new int[]{at(40,38),at(29,57),at(79,37),at(97,51),at(49,62)})feet(g,art.relics[2],cx(c),cy(c),72,false);
        g.dispose();
        atlas=Art.resize(valley,MAP_W,MAP_H);
    }

    static int px(double x){return (int)Math.round((x+.5)*SX);}
    static int py(double y){return (int)Math.round((y+.5)*SY);}
    static int cx(int c){return px(x(c));}
    static int cy(int c){return py(y(c));}
    static int tileAt(double sx,double sy){return tile(sx/SX-.5,sy/SY-.5);}
    static void setup(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    private static BufferedImage light(int r,int g,int b,int max) {
        BufferedImage src=new BufferedImage(160,160,BufferedImage.TYPE_INT_ARGB_PRE);
        int color=r<<16|g<<8|b;
        for(int y=0;y<160;y++)for(int x=0;x<160;x++) {
            double k=Math.max(0,1-Math.hypot(x-79.5,y-79.5)/80);
            int a=(int)(max*k*k*(2.2-1.2*k));
            src.setRGB(x,y,a<<24|color);
        }
        return src;
    }
    static void glow(Graphics2D g,BufferedImage src,int x,int y,int w,int h) {
        g.drawImage(src,x-w/2,y-h/2,w,h,null);
    }

    static void feet(Graphics2D g,BufferedImage image,int x,int y,int h,boolean flip) {
        int w=(int)Math.round(h*image.getWidth()/(double)image.getHeight());
        g.drawImage(image,x+(flip?1:-1)*w/2,y-h,flip?-w:w,h,null);
    }

    private BufferedImage roads() {
        BufferedImage mask=new BufferedImage(W/2,H/2,BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g=mask.createGraphics();
        g.scale(.5,.5);setup(g);
        for(int pass=0;pass<9;pass++) {
            int v=pass<5?pass*26+9:125+((pass-5)*41);
            g.setColor(new Color(v,v,v));
            g.setStroke(new BasicStroke(130-10*pass,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int[] r:ROADS) {
                Path2D path=new Path2D.Double();
                path.moveTo(px(r[0]),py(r[1]));
                for(int i=2;i<r.length-2;i+=2) {
                    path.quadTo(px(r[i]),py(r[i+1]),px(.5*(r[i]+r[i+2])),py(.5*(r[i+1]+r[i+3])));
                }
                path.lineTo(px(r[r.length-2]),py(r[r.length-1]));
                g.draw(path);
            }
            for(int p:PLACES) {
                int radius=(p==PLACES[BASE]?184:107)-9*pass;
                g.fillOval(cx(p)-radius,cy(p)-radius/2,radius*2,radius+25);
            }
        }
        g.dispose();
        return mask;
    }

    private static int[] texture(String name) {
        BufferedImage mat=Art.resize(Art.load(name),1024,1024);
        int[] src=mat.getRGB(0,0,1024,1024,null,0,1024);
        // 两条纹理轴在接缝处各交叠 160 像素，长距离移动时不会看见整齐的重复边界。
        final int n=864;
        int[] tile=new int[n*n];
        for(int y=0;y<n;y++)for(int x=0;x<n;x++) {
            int offset=y*1024+x;
            int u=Math.min(256,x*256/160),v=Math.min(256,y*256/160);
            int value=x<160?Slope.blend(src[offset+n],src[offset],u):src[offset];
            if(y<160) {
                int j=offset+n*1024;
                int other=x<160?Slope.blend(src[j+n],src[j],u):src[j];
                value=Slope.blend(other,value,v);
            }
            tile[y*n+x]=value;
        }
        return tile;
    }

    private static int rgb(int r,int g,int b) {
        return Math.min(255,Math.max(0,r))<<16|Math.min(255,Math.max(0,g))<<8|Math.min(255,Math.max(0,b));
    }

    private void fill(int[] snow,int[] glacier,BufferedImage roads) {
        int[] pix=((DataBufferInt)valley.getRaster().getDataBuffer()).getData();
        byte[] mask=((DataBufferByte)roads.getRaster().getDataBuffer()).getData();
        int[] waves=new int[W+H*2+50];
        for(int i=0;i<waves.length;i++)waves[i]=(int)(10*Math.sin(i*.0181)+5*Math.sin(i*.0051)+4*Math.cos(i*.068));
        for(int y=0;y<H;y++) {
            double row=y/(double)SY-.5;
            int riverX=px(river(row)),w=(int)(SX*terrain.width(row));
            int base=(y>>1)*(W>>1);
            int fy=(y%864)*864;
            for(int i=0;i<W;i++) {
                int tex=snow[fy+(i%864)];
                int f=(tex>>16&255)-186;
                int sway=(int)(waves[i+2*y]*.47+waves[W-i+y]*.47);
                int drift=f+sway;
                int lane=mask[base+(i>>1)]&255;
                int dx=Math.abs(i-riverX)-w+sway/2+f/4;
                int c;
                if(dx<0) {
                    int ice=glacier[(y*2%864)*864+(i+y/6)%864];
                    int deep=(ice>>8&255)-103;
                    int shine=Math.max(0,26+dx);
                    c=rgb(19+deep/4+shine,65+deep/2+shine*2,98+deep*2/3+shine*2);
                    if(dx>-5)c=Slope.blend(c,0xbce7f5,165);
                } else {
                    int trail=(lane+12)/4;
                    int shade=dx<17?45-dx*2:0;
                    int color=drift+trail-shade;
                    c=rgb(117+color+trail/3,149+color*5/6,192+color*3/5);
                    if(dx<7)c=Slope.blend(c,0xf4fbff,181);
                }
                pix[y*W+i]=c;
            }
        }
    }

    private void drawBanks(Graphics2D g) {
        for(int sign:new int[]{-1,1})for(int y=24;y<H;y+=22+random.nextInt(48)) {
            double gy=y/(double)SY-.5;
            if(Math.min(Math.abs(gy-NORTH),Math.min(Math.abs(gy-FORD),Math.abs(gy-SOUTH)))<3.3)continue;
            int x=px(river(gy)+sign*terrain.width(gy));
            int h=23+random.nextInt(59);
            glow(g,SHADE,x+10,y+9,h*2,h);
            feet(g,art.wild[gy>50?5:1],x+sign*h/4,y+7,h,random.nextBoolean());
            if(random.nextDouble()<.38)feet(g,art.wild[4],x+sign*56,y+4,54,sign>0);
        }
        for(int i=0;i<3600;i++) {
            int x=random.nextInt(W),y=random.nextInt(H),cell=tileAt(x,y);
            if(terrain.riverCell(cell)) {
                g.setColor(new Color(178,241,247,58));
                g.drawLine(x,y,x+2,y+random.nextInt(14)+1);
            } else if(!terrain.road(cell)&&random.nextInt(6)==0) {
                int h=15+random.nextInt(21);
                feet(g,art.wild[random.nextBoolean()?4:1],x,y,h,random.nextBoolean());
            }
        }
    }

    private void drawVegetation(Graphics2D g) {
        ArrayList<Landmark> trees=new ArrayList<>(terrain.decor);
        trees.sort(Comparator.comparingInt(t->t.cell));
        for(Landmark tree:trees) {
            int x=cx(tree.cell),y=cy(tree.cell),h=tree.size;
            int w=(int)(h*1.27);
            glow(g,SHADE,x,y+5,w,h/2);
            AffineTransform old=g.getTransform();
            g.translate(x-10,y);g.rotate(-.43);
            glow(g,SHADE,h/3,0,h*2,h/2);
            g.setTransform(old);
        }
        for(Landmark tree:trees) {
            int x=cx(tree.cell),y=cy(tree.cell),h=tree.size;
            if(!terrain.passable(tree.cell)&&tree.kind==3)h=(int)(h*1.48);
            feet(g,art.wild[tree.kind],x,y+8,h,tree.mirror);
        }
        for(int i=0;i<PLACES.length;i++) {
            int c=PLACES[i],x=cx(c),y=cy(c);
            glow(g,SHADE,x,y-46,i==BASE?636:494,207);
            if(i!=BELL) {
                feet(g,art.tools[3],x-128,y-17,61,true);
                feet(g,art.tools[7],x+119,y-14,86,false);
            }
        }
    }

    void crossings(Graphics2D g,PassMap map) {
        if(map.ford())g.drawImage(ice,iceX,iceY,null);
        bridge(g,SOUTH,map.bridge());
    }

    private void bridge(Graphics2D g,int row,boolean complete) {
        int x=px(river(row)),y=py(row);
        int span=(int)(SX*terrain.width(row))+52;
        int h=complete?157:172;
        glow(g,SHADE,x+9,y+15,2*span+114,170);
        g.drawImage(art.spans[complete?0:1],x-span,y-h+52,2*span,h,null);
        if(complete)for(int side:new int[]{-1,1})glow(g,GOLD,x+side*(span-11),y-57,85,79);
    }
}
