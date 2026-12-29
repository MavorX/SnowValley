package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.function.Consumer;

/** 缓存一层不随鼠标或时间改变的底画，文字和交互仍然直接绘制在当前帧上。 */
final class Backdrop {
    private BufferedImage frame;
    private Object source;
    private int wing=-1,mode=-1;
    private double resolution;

    void draw(PaintKit p,Object asset,int kind,Consumer<PaintKit> renderer) {
        Graphics2D g=p.g;
        AffineTransform transform=g.getTransform();
        double scale=transform.getScaleX();
        int width=(int)Math.ceil(p.width*scale),height=(int)Math.ceil(800*scale);
        if(width<1||height<1||(long)width*height>8_500_000 ||
                transform.getShearX()!=0 ||transform.getShearY()!=0 || transform.getScaleY()!=scale) {
            renderer.accept(p);
            return;
        }
        if(frame==null||asset!=source||scale!=resolution||wing!=p.wing||kind!=mode) {
            if(frame==null || frame.getWidth()!=width || frame.getHeight()!=height) {
                frame=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
            }
            Graphics2D buffer=frame.createGraphics();
            try {
                buffer.scale(scale,scale);
                buffer.translate(p.wing,0);
                PaintKit layer=new PaintKit(buffer,p.art,0,-1,-1,Collections.emptyList(),p.wing);
                renderer.accept(layer);
            } finally { buffer.dispose(); }
            source=asset;resolution=scale;wing=p.wing;mode=kind;
        }
        int x=(int)Math.round(transform.getTranslateX()+p.left*scale);
        int y=(int)Math.round(transform.getTranslateY());
        g.setTransform(new AffineTransform());
        g.drawImage(frame,x,y,null);
        g.setTransform(transform);
    }
}
