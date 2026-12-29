package snowvalley.ui;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.IdentityHashMap;
import java.util.Map;
import static snowvalley.ui.Slope.W;

/** 合成预乘透明度的景片。只采样可见行，软阴影、体积光和暗角复用小图或逐行权重。 */
final class TrailPixels {
    private static final int MASK=0xff00ff;
    private final int[] out;
    private final int width,height;
    private final double scale;
    private final Map<BufferedImage,int[]> raster=new IdentityHashMap<>();
    private final int[] xs=new int[W];
    private final int[] mix=new int[W];
    private final BufferedImage shade=radial(0x081c44,124,false);
    private final BufferedImage glow=radial(0xffb853,159,true);

    TrailPixels(BufferedImage target) {
        width=target.getWidth();height=target.getHeight();
        scale=height/(double)Slope.H;
        out=((DataBufferInt)target.getRaster().getDataBuffer()).getData();
    }

    private BufferedImage radial(int rgb,int max,boolean light) {
        BufferedImage result=new BufferedImage(96,96,BufferedImage.TYPE_INT_ARGB_PRE);
        for(int y=0;y<96;y++)for(int x=0;x<96;x++) {
            double radius=Math.hypot(x-47.5,y-47.5)/48;
            double k=Math.max(0,1-radius);
            double alpha=light?k*k*k:k*k*(3-2*k);
            result.setRGB(x,y,((int)(alpha*max)<<24)|rgb);
        }
        return result;
    }

    private static int lerp(int a,int b,int f) {
        int k=256-f;
        return ((((a&MASK)*k+(b&MASK)*f)>>>8)&MASK) | (((a>>>8&MASK)*k+(b>>>8&MASK)*f)&0xff00ff00);
    }

    private static int over(int fg,int bg,int a) {
        int k=256-a;
        return fg+(((((bg&MASK)*k)&0xff00ff00)|(((bg&0xff00)*k)&0x00ff0000))>>>8);
    }

    void bloom(int cx,int cy,int w,int h) { blit(glow,cx-w/2,cy-h/2,w,h,false,255); }
    void shadow(int cx,int cy,int w,int h) { blit(shade,cx-w/2,cy-h/2,w,h,false,255); }

    /** 中近景采用双线性采样；远处的小图由已缩小多级的原画直接取像素。 */
    void blit(BufferedImage sprite,int x,int y,int w,int h,boolean mirror,int opacity) {
        if(scale!=1) {
            x=(int)Math.round(x*scale);y=(int)Math.round(y*scale);
            w=(int)Math.round(w*scale);h=(int)Math.round(h*scale);
        }
        int a=Math.max(0,x),b=Math.min(width,x+w);
        int top=Math.max(0,y),bottom=Math.min(height,y+h);
        if(a>=b||top>=bottom||opacity<1)return;
        int sw=sprite.getWidth(),sh=sprite.getHeight();
        int[] src=raster.get(sprite);
        if(src==null) {
            src=((DataBufferInt)sprite.getRaster().getDataBuffer()).getData();
            raster.put(sprite,src);
        }
        int step=(sw<<16)/w,sy=(sh<<16)/h;
        int u=(a-x)*step+step/2;
        if(mirror){u=(sw<<16)-1-u;step=-step;}
        int v=(top-y)*sy+sy/2;
        boolean detailed=scale>=.99 && h>=152 && opacity==255 && sw>1 && sh>1;
        for(int i=a;i<b;i++,u+=step) {
            int z=Math.max(0,Math.min((sw-1)*65536-1,u-32768));
            xs[i]=detailed?z>>16:Math.max(0,Math.min(sw-1,u>>16));
            mix[i]=(z>>8)&255;
        }
        for(int j=top;j<bottom;j++,v+=sy) {
            int base=j*width;
            if(detailed) {
                int vv=Math.max(0,Math.min((sh-1)*65536-1,v-32768));
                int row=(vv>>16)*sw,fy=(vv>>8)&255;
                for(int i=a;i<b;i++) {
                    int px=row+xs[i],c=src[px],d=src[px+1],e=src[px+sw],f=src[px+sw+1];
                    if((c|d|e|f)==0)continue;
                    int z=lerp(lerp(c,d,mix[i]),lerp(e,f,mix[i]),fy);
                    int alpha=z>>>24;
                    if(alpha==0)continue;
                    out[base+i]=alpha==255?z:over(z,out[base+i],alpha);
                }
            } else {
                int row=(v>>16)*sw;
                for(int i=a;i<b;i++) {
                    int c=src[row+xs[i]],alpha=c>>>24;
                    if(alpha==0)continue;
                    if(opacity<255) {
                        int k=opacity+1;
                        c=((((c&MASK)*k)&0xff00ff00)|(((c&0xff00)*k)&0x00ff0000))>>>8;
                        alpha=alpha*k>>8;
                    }
                    out[base+i]=alpha==255?c:over(c,out[base+i],alpha);
                }
            }
        }
    }

    void edges(boolean ready) {
        int depth=(int)((ready?300:164)*scale);
        for(int j=0;j<depth;j++){
            double f=1-j/(double)depth;
            int a=(int)(ready?225*f:226*f*f);
            int b=(int)(239*f*(1.48-.48*f));
            int u=j*width,v=(height-j-1)*width;
            for(int i=0;i<width;i++) {
                out[u+i]=Slope.blend(out[u+i],0x07111e,a);
                out[v+i]=Slope.blend(out[v+i],0x061120,b);
            }
        }
    }
}
