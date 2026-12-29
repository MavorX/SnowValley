package snowvalley.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JTextField;

import snowvalley.core.Question;

/** 处理答题输入的焦点、中文输入法、多个空和缩放。界面切换时不保留上一题的勾选。 */
final class QuizInput {
    private final GamePanel panel;
    private final List<JTextField> fields = new ArrayList<>();
    final boolean[] selected = new boolean[4];

    QuizInput(GamePanel panel) { this.panel=panel; }

    void select(Question question, int index) {
        if (question.type==Question.Type.SINGLE) { Arrays.fill(selected,false); }
        selected[index]=!selected[index];
    }

    boolean isChoice() { return fields.isEmpty(); }

    void focus(boolean active) {
        for (JTextField field : fields) { field.setVisible(active); }
        if (active && !fields.isEmpty()) { fields.get(0).requestFocusInWindow(); }
        else { panel.requestFocusInWindow(); }
    }

    void reset(Question q) {
        Arrays.fill(selected,false);
        for (JTextField field : fields) { panel.remove(field); }
        fields.clear();
        int blanks=q==null ? 0 : q.blanks();
        for (int i=0; i<(blanks>2?1:blanks); i++) {
            final int index=i;
            JTextField field=new JTextField() {
                private static final long serialVersionUID=1L;
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D copy=(Graphics2D)g.create();
                    copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    super.paintComponent(copy);
                    copy.dispose();
                }
            };
            field.setBorder(BorderFactory.createEmptyBorder(0,7,0,7));
            field.setForeground(PaintKit.INK);
            field.setOpaque(false);
            field.setCaretColor(PaintKit.GREEN);
            field.getAccessibleContext().setAccessibleName("第 "+(i+1)+" 空");
            field.addActionListener(e -> {
                if (index+1 < fields.size()) { fields.get(index+1).requestFocusInWindow(); }
                else { panel.action("submit"); }
            });
            field.addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode()==KeyEvent.VK_ESCAPE) { panel.action("home"); }
                    if (e.getKeyCode()==KeyEvent.VK_F1) { panel.action("help"); }
                    if (e.getKeyCode()==KeyEvent.VK_F11) { panel.action("fullscreen"); }
                }
            });
            fields.add(field);
            panel.add(field);
        }
        panel.revalidate();
    }

    void layout(double ratio, int left, int top) {
        for (int i=0; i<fields.size(); i++) {
            Rectangle area=QuizView.fieldBounds(i);
            JTextField field=fields.get(i);
            field.setBounds(left+(int)Math.round(area.x*ratio),top+(int)Math.round(area.y*ratio),
                    (int)Math.round(area.width*ratio),(int)Math.round(area.height*ratio));
            field.setFont(PaintKit.font(Math.max(12,(int)Math.round(22*ratio)),false));
        }
    }

    String answer() {
        StringBuilder value=new StringBuilder();
        if (fields.isEmpty()) {
            for (int i=0; i<selected.length; i++) {
                if (selected[i]) { value.append((char)('A'+i)); }
            }
        } else {
            for (int i=0; i<fields.size(); i++) {
                if (i>0) { value.append('|'); }
                value.append(fields.get(i).getText().trim());
            }
        }
        return value.toString();
    }
}
