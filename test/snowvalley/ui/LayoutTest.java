package snowvalley.ui;

import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import snowvalley.core.Journal;
import snowvalley.core.Question;
import snowvalley.core.QuestionBank;

/** 原比例、宽屏和高分辨率窗口都经过同一套实际鼠标事件与中文输入框。 */
public final class LayoutTest {
    private final QuestionBank bank=QuestionBank.load();
    private final Journal journal;
    private final GamePanel panel;
    private final Path pictures;
    private BufferedImage canvas;
    private double scale;
    private int left,top;
    private int inputs;

    private LayoutTest(Path state,Path pictures) {
        journal=new Journal(bank.questions(),state);
        panel=new GamePanel(bank,journal,new Random(5));
        panel.action("legacy");
        this.pictures=pictures;
    }

    private void size(int w,int h) {
        scale=Math.min(w/1200.,h/800.);
        left=(int)Math.round((w-1200*scale)/2);
        top=(int)Math.round((h-800*scale)/2);
        panel.setSize(w,h);
        panel.doLayout();
        canvas=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
    }

    private void render() {
        Graphics2D g=canvas.createGraphics();
        panel.printAll(g);
        g.dispose();
    }

    private void snapshot(String name) {
        if(pictures==null) { return; }
        render();
        try { ImageIO.write(canvas,"png",pictures.resolve(name+".png").toFile()); }
        catch(IOException ex) { throw new IllegalStateException(ex); }
    }

    private void click(String expected,int x,int y) {
        render();
        int sx=left+(int)Math.round(x*scale),sy=top+(int)Math.round(y*scale);
        panel.dispatchEvent(new MouseEvent(panel,MouseEvent.MOUSE_MOVED,0,0,sx,sy,0,false));
        check(expected.equals(panel.hitAt()),expected+" at "+sx+","+sy+" hit "+panel.hitAt());
        panel.dispatchEvent(new MouseEvent(panel,MouseEvent.MOUSE_PRESSED,0,
                MouseEvent.BUTTON1_DOWN_MASK,sx,sy,1,false,MouseEvent.BUTTON1));
        panel.dispatchEvent(new MouseEvent(panel,MouseEvent.MOUSE_RELEASED,0,0,sx,sy,1,false,MouseEvent.BUTTON1));
        panel.dispatchEvent(new MouseEvent(panel,MouseEvent.MOUSE_EXITED,0,0,-1,-1,0,false));
    }

    private void run() {
        try {
            for(int[] bounds:new int[][]{{1200,800},{960,540},{1600,900},{1280,960}}) {
                int w=bounds[0],h=bounds[1];
                size(w,h);
                snapshot("menu-"+w);
                click("northHelp",166,514);
                click("back",1065,59);
                click("nights",165,452);
                click("choose2",190,410);
                click("back",1065,59);
                click("archive",165,574);
                click("help",212,611);
                click("guide0",506,105);
                click("guide3",355,105);
                click("back",1065,59);
                click("cards",218,395);
                click("card1",727,105);
                click("card2",919,105);
                click("back",1065,59);
                click("archive",165,574);
                click("ride",215,323);
                click("rideHome",1065,59);
                click("archive",165,574);
                click("book",215,467);
                click("back",1065,59);
                click("archive",165,574);
                click("book",215,467);
                click("practice",990,663);
                click("opt0",274,289);
                click("home",1057,58);
                click("confirm",759,543);
                check(journal.answered()==0,"unsubmitted selection persisted");
            }
            size(1422,800);
            click("archive",164,573);
            click("book",215,467);
            click("practice",990,663);
            int i=0;
            for(Question q:bank.questions()) {
                i++;
                if(q.type==Question.Type.FILL) {
                    String[] parts=q.answer.split("\\|");
                    int field=0;
                    for(Component component:panel.getComponents()) {
                        if(component instanceof JTextField) {
                            JTextField input=(JTextField)component;
                            Rectangle r=input.getBounds(),logical=QuizView.fieldBounds(field);
                            check(input.isVisible()&&r.x==left+logical.x&&r.y==logical.y&&
                                    r.width==logical.width&&r.height==logical.height,"input "+q.id);
                            input.setText(q.blanks()>2?q.answer:parts[field++]);
                            inputs++;
                        }
                    }
                    check(q.blanks()>2||field==q.blanks(),"missing fields "+q.id);
                } else {
                    for(char answer:q.answer.toCharArray()) {
                        int slot=answer-'A';
                        click("opt"+slot,278,288+64*slot);
                    }
                }
                if(i==1||i==21||i==30||i==31||i==38||i==40) { snapshot("selected-"+i); }
                click("submit",659,705);
                if(i==1||i==21||i==30||i==31||i==38||i==40) { snapshot("graded-"+i); }
                check(journal.correct()==i&&journal.answered()==i,"score "+q.id);
                click("next",667,700);
            }
            snapshot("grade");
            click("home",635,687);
            click("archive",164,573);
            click("new",204,240);
            check(journal.resume()!=null,"start");
            click("atlas",1056,44);
            click("back",1066,57);
            click("bag",1184,44);
            click("bagTab1",580,103);
            snapshot("inventory");
            click("back",1056,57);
            click("pause",1248,43);
            snapshot("pause");
            click("back",237,357);
            click("score",595,752);
            click("back",1064,56);
            snapshot("village");
            check(journal.resume().map().explored()==0,"overlay click leaked into map");
            System.out.println("LAYOUT PASS  4 viewports, "+i+" questions, "+inputs+" fields, HUD, map, bag, pause, score");
        } finally { panel.close(); }
    }

    private static void check(boolean valid,String label) {
        if(!valid) { throw new AssertionError(label); }
    }

    public static void main(String[] args) throws Exception {
        Path file=Files.createTempFile(Paths.get("."),"snow-layout-",".properties");
        Path output=args.length==0?null:Files.createDirectories(Paths.get(args[0]));
        try { SwingUtilities.invokeAndWait(()->new LayoutTest(file,output).run()); }
        finally { Files.deleteIfExists(file); }
    }
}
