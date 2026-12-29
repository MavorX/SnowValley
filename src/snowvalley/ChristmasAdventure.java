package snowvalley;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import snowvalley.console.ConsoleGame;
import snowvalley.core.Journal;
import snowvalley.core.QuestionBank;
import snowvalley.ui.GamePanel;

/** 图形版入口。传入 --console，或在无桌面环境下运行时，切换到文本版。 */
public final class ChristmasAdventure {
    private ChristmasAdventure() {
    }

    public static void main(String[] args) {
        if ((args.length > 0 && "--console".equals(args[0])) || GraphicsEnvironment.isHeadless()) {
            ConsoleGame.main(args);
        } else {
            SwingUtilities.invokeLater(ChristmasAdventure::openWindow);
        }
    }

    private static void openWindow() {
        boolean letterOnly=Boolean.getBoolean("snow.letterOnly");
        QuestionBank bank = letterOnly?new QuestionBank():QuestionBank.load();
        for (String warning : bank.warnings()) { System.err.println(warning); }
        GamePanel panel;
        try {
            Journal journal=letterOnly?Journal.openLetter():Journal.open(bank);
            panel = new GamePanel(bank,journal,new Random(),true,letterOnly);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "雪谷寻星", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFrame frame = new JFrame("雪谷寻星  ·  退信所");
        frame.setIconImage(panel.windowIcon());
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setContentPane(panel);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { panel.close(); }
        });
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        double scale = Math.min(1, Math.min((screen.width - 44) / 1600.0, (screen.height - 67) / 900.0));
        panel.setPreferredSize(new Dimension((int) (1600 * scale), (int) (900 * scale)));
        frame.pack();
        frame.setMinimumSize(new Dimension(Math.min(952, frame.getWidth()), Math.min(558, frame.getHeight())));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.startAnimation();
    }
}
