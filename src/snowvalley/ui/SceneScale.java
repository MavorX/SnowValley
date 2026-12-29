package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

/** 把不透明雪景放到窗口。分两次做线性插值，相邻扫描行可以复用同一行横向插值。 */
final class SceneScale {
    private BufferedImage output;
    private int[] top,bottom,sample,weight,rgb;
    private int lastWidth,margin;

    private void prepare(int w,int h,int from,int pad) {
        if(output==null || w!=output.getWidth() || h!=output.getHeight()) {
            output=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            rgb=((DataBufferInt)output.getRaster().getDataBuffer()).getData();
            top=new int[w];bottom=new int[w];
            sample=new int[w];weight=new int[w];
        } else if(lastWidth==from && margin==pad)return;
        margin=pad;lastWidth=from;
        for(int i=0;i<w;i++) {
            double x=Math.max(0,Math.min(from-1.00001,pad+(i+.5)*(from-pad*2)/w-.5));
            sample[i]=(int)x;
            weight[i]=(int)((x-sample[i])*256);
        }
    }

    private void horizontal(int[] src,int offset,int[] out) {
        for(int i=0;i<out.length;i++) {
            int j=offset+sample[i];
            out[i]=Slope.blend(src[j],src[j+1],weight[i]);
        }
    }

    void draw(PaintKit p,BufferedImage source) {
        AffineTransform t=p.g.getTransform();
        int w=(int)Math.round(t.getScaleX()*p.width),h=(int)Math.round(t.getScaleY()*800);
        int sw=source.getWidth(),sh=source.getHeight();
        int pad=(int)Math.round((111+p.left)*sw/(double)Slope.W);
        if(w==sw-2*pad && h==sh || w<2 || h<2 || (long)w*h>4100000 || t.getShearX()!=0 || t.getShearY()!=0) {
            p.g.drawImage(source,p.left,0,p.right,800,pad,0,sw-pad,sh,null);
            return;
        }
        prepare(w,h,sw,pad);
        int[] src=((DataBufferInt)source.getRaster().getDataBuffer()).getData();
        int previous=-2;
        for(int row=0;row<h;row++) {
            double y=Math.max(0,Math.min(sh-1.00001,(row+.5)*sh/h-.5));
            int k=(int)y;
            if(previous!=k) {
                if(k==previous+1) {
                    int[] hold=bottom;bottom=top;top=hold;
                } else horizontal(src,k*sw,top);
                horizontal(src,(k+1)*sw,bottom);
                previous=k;
            }
            int f=(int)((y-k)*256);
            int index=row*w;
            for(int i=0;i<w;i++)rgb[index+i]=Slope.blend(top[i],bottom[i],f);
        }
        Graphics2D out=(Graphics2D)p.g.create();
        out.setTransform(new AffineTransform());
        out.drawImage(output,(int)Math.round(t.getTranslateX()+p.left*t.getScaleX()),(int)Math.round(t.getTranslateY()),null);
        out.dispose();
    }
}
