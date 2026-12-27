package snowvalley.ui;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/** 同一镜头只缩放一次大幅原画。平移只改变取景，桥面状态、窗口或倍率变化时重建。 */
final class SceneCache {
    private static final int SKY = 72;
    private static final long LIMIT = 6_000_000L;
    private BufferedImage source, surface;
    private int skyHeight;
    private double resolution = -1;

    void draw(Graphics2D g, BufferedImage scene) {
        AffineTransform transform = g.getTransform();
        double scale = transform.getScaleX();
        int width = (int)Math.ceil(scene.getWidth()*scale);
        int height = (int)Math.ceil(scene.getHeight()*scale);
        int top = (int)Math.ceil(SKY*scale);
        if (width<1 || height<1 || (long)width*(height+top)>LIMIT
                || transform.getShearX()!=0 || transform.getShearY()!=0) {
            paintOriginal(g,scene);
            return;
        }
        if (surface == null || scene != source || scale != resolution) {
            source = scene;
            resolution = scale;
            skyHeight = top;
            if (surface==null || surface.getWidth()!=width || surface.getHeight()!=height+top) {
                surface = new BufferedImage(width,height+top,BufferedImage.TYPE_INT_RGB);
            }
            Graphics2D image = surface.createGraphics();
            image.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            image.translate(0,top);
            image.scale(scale,scale);
            paintOriginal(image,scene);
            image.dispose();
        }
        g.setTransform(new AffineTransform());
        g.drawImage(surface,(int)Math.round(transform.getTranslateX()),
                (int)Math.round(transform.getTranslateY())-skyHeight,null);
        g.setTransform(transform);
    }

    private void paintOriginal(Graphics2D g, BufferedImage scene) {
        g.drawImage(scene,0,-SKY,1536,1,0,24,1536,0,null);
        g.drawImage(scene,0,0,null);
    }
}
