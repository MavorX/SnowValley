package snowvalley.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import snowvalley.world.Explorer;

/** 按世界路程落脚。相机平移、暂停或缩放都不会把足迹带离落脚位置。 */
final class SnowTracks {
    private static final int COUNT=28;
    private final double[] x=new double[COUNT],y=new double[COUNT],angle=new double[COUNT];
    private final long[] at=new long[COUNT];
    private int cursor;
    private double oldX,oldY;
    private boolean started;

    void draw(PaintKit p,Explorer explorer) {
        double px=explorer.x(),py=explorer.y();
        double dx=px-oldX,dy=py-oldY;
        if(!started||Math.hypot(dx,dy)>140) {
            started=true;oldX=px;oldY=py;
            java.util.Arrays.fill(at,0);
        } else if(Math.hypot(dx,dy)>23) {
            double a=Math.atan2(dy,dx),side=cursor%2==0?6:-6;
            x[cursor]=oldX-side*Math.sin(a);
            y[cursor]=oldY+side*Math.cos(a);
            angle[cursor]=a; at[cursor]=p.time;
            cursor=(cursor+1)%COUNT;
            oldX=px; oldY=py;
        }
        boolean ice=explorer.region().index==2;
        Graphics2D g=p.g;
        AffineTransform base=g.getTransform();
        for(int i=0;i<COUNT;i++) {
            long age=p.time-at[i];
            if(at[i]==0 || age>5200 || age<0) { continue; }
            boolean bridge=explorer.region().index==1 && y[i]>786 && x[i]>470 && x[i]<805;
            if(bridge) { continue; }
            g.translate(x[i],y[i]);
            g.rotate(angle[i]);
            if(!ice) {
                int a=(int)(102*(1-age/5200.));
                g.setColor(new Color(197,219,244,a));
                g.fillOval(-7,-3,14,9);
                g.setColor(new Color(20,52,88,a));g.fillOval(-7,-4,14,8);
            }
            if(age<385) {
                double f=age/385.;
                g.setColor(new Color(230,249,255,(int)(180*(1-f))));
                for(int j=0;j<5;j++) {
                    int sx=(int)(-5-f*(9+3*j)), sy=(int)((j-2)*(2+f*8));
                    g.fillOval(sx,sy,3+j%3,3+j%3);
                }
            }
            g.setTransform(base);
        }
    }
}
