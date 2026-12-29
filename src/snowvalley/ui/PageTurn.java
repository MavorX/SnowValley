package snowvalley.ui;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/** 切换场景时淡出上一帧，按钮从第一帧就使用新页面的坐标。调整窗口大小时取消过渡。 */
final class PageTurn {
    private static final int DURATION=215;
    private BufferedImage active,previous;
    private Object last;
    private long since;
    private boolean fading;

    boolean animating() { return fading; }

    void draw(Graphics2D target,int wing,Object page,Consumer<Graphics2D> render) {
        AffineTransform view=target.getTransform();
        double scale=view.getScaleX();
        int width=(int)Math.ceil((1200+wing*2)*scale),height=(int)Math.ceil(800*scale);
        if(width<1||height<1 || (long)width*height>4_500_000 || view.getScaleY()!=scale) {
            active=previous=null;
            fading=false;
            render.accept(target);
            return;
        }
        boolean changed=last!=page;
        if(active==null || active.getWidth()!=width || active.getHeight()!=height) {
            active=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
            previous=null;
            fading=changed=false;
        } else if(changed) {
            BufferedImage temp=previous;
            previous=active;
            active=temp==null?new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB):temp;
        }
        Graphics2D canvas=active.createGraphics();
        try {
            canvas.scale(scale,scale);
            canvas.translate(wing,0);
            render.accept(canvas);
        } finally { canvas.dispose(); }
        last=page;
        if(changed) { fading=true;since=System.nanoTime(); }
        int x=(int)Math.round(view.getTranslateX()-wing*scale);
        int y=(int)Math.round(view.getTranslateY());
        Graphics2D out=(Graphics2D)target.create();
        out.setTransform(new AffineTransform());
        out.drawImage(active,x,y,null);
        if(fading) {
            float time=Math.min(1,(System.nanoTime()-since)/(DURATION*1_000_000f));
            float alpha=(1-time)*(1-time)*(1+2*time);
            if(time>=1) { fading=false; }
            else {
                out.setComposite(AlphaComposite.SrcOver.derive(Math.min(1,alpha)));
                out.drawImage(previous,x,y,null);
            }
        }
        out.dispose();
    }
}
