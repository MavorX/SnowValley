package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/** 相机只平移时复用已采样的底画。宽屏在两端的近景树枝背后保留 150 单位的出血。 */
final class SceneCache {
    private static final int EXTRA=Panorama.EXTRA;
    private static final long LIMIT=8_500_000L;
    private BufferedImage source,surface;
    private int pad;
    private double resolution=-1;

    void draw(Graphics2D g, BufferedImage scene, Panorama edges) {
        AffineTransform transform=g.getTransform();
        double scale=transform.getScaleX();
        int side=(int)Math.ceil(EXTRA*scale),w=(int)Math.ceil(1536*scale)+side*2;
        int h=(int)Math.ceil(1024*scale);
        if(w<1 || h<1 || (long)w*h>LIMIT || transform.getShearX()!=0 || transform.getShearY()!=0) {
            edges.draw(g,scene);
            return;
        }
        if(surface==null || scene!=source || scale!=resolution) {
            source=scene;
            resolution=scale;
            pad=side;
            if(surface==null || surface.getWidth()!=w || surface.getHeight()!=h) {
                surface=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            }
            Graphics2D image=surface.createGraphics();
            image.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            image.translate(side,0);
            image.scale(scale,scale);
            edges.draw(image,scene);
            image.dispose();
        }
        g.setTransform(new AffineTransform());
        g.drawImage(surface,(int)Math.round(transform.getTranslateX())-pad,
                (int)Math.round(transform.getTranslateY()),null);
        g.setTransform(transform);
    }

}
