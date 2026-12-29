package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** 用宽幅原画补齐安全区以外的风景。只缓存两侧，不让宽屏版中间的地标偏离寻路坐标。 */
final class Panorama {
    static final int EXTRA=150;
    private static final int OVERLAP=48;
    private final String name;
    private final int left,right,top,bottom;
    private BufferedImage margins;

    Panorama(String name,int left,int right,int top,int bottom) {
        this.name=name;this.left=left;this.right=right;this.top=top;this.bottom=bottom;
    }

    synchronized void prepare() {
        if(margins!=null) { return; }
        BufferedImage wide=Art.load("aurora-"+name);
        int side=EXTRA+OVERLAP;
        int padding=(int)Math.round((right-left)*EXTRA/1536.0);
        int blend=(int)Math.round((right-left)*OVERLAP/1536.0);
        BufferedImage both=new BufferedImage(side*2,1024,BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g=both.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(wide,0,0,side,1024,left-padding,top,left+blend,bottom,null);
        g.drawImage(wide,side,0,side*2,1024,right-blend,top,right+padding,bottom,null);
        g.setComposite(AlphaComposite.DstIn);
        Color clear=new Color(0,true);
        g.setPaint(new GradientPaint(EXTRA,0,Color.BLACK,side,0,clear));
        g.fillRect(EXTRA,0,OVERLAP,1024);
        g.setPaint(new GradientPaint(side,0,clear,side+OVERLAP,0,Color.BLACK));
        g.fillRect(side,0,OVERLAP,1024);
        g.dispose();
        margins=both;
    }

    void draw(Graphics2D g,BufferedImage scene) {
        prepare();
        g.drawImage(scene,0,0,null);
        int w=margins.getWidth()/2;
        g.drawImage(margins,-EXTRA,0,OVERLAP,1024,0,0,w,1024,null);
        g.drawImage(margins,1536-OVERLAP,0,1536+EXTRA,1024,w,0,w*2,1024,null);
    }
}
