package snowvalley.ui;

import java.awt.Component;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.Window;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** 使用所在显示器的边界，不切换系统分辨率。窗口重建期间保留同一个游戏面板和输入焦点。 */
final class DisplayMode {
    private Rectangle restored;
    private int state;

    boolean fullscreen() { return restored!=null; }

    void toggle(GamePanel panel) {
        Window window=SwingUtilities.getWindowAncestor(panel);
        if(!(window instanceof JFrame)) { return; }
        JFrame frame=(JFrame)window;
        Component focus=frame.getFocusOwner();
        boolean enter=!fullscreen();
        Rectangle target;
        if(enter) {
            restored=frame.getBounds();
            state=frame.getExtendedState();
            target=frame.getGraphicsConfiguration().getBounds();
        } else {
            target=restored;
            restored=null;
        }
        frame.dispose();
        frame.setExtendedState(Frame.NORMAL);
        frame.setUndecorated(enter);
        frame.setBounds(target);
        frame.setVisible(true);
        if(!enter) { frame.setExtendedState(state); }
        SwingUtilities.invokeLater(()->{
            if(focus!=null && focus.isShowing()) { focus.requestFocusInWindow(); }
            else { panel.requestFocusInWindow(); }
        });
    }
}
