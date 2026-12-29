package snowvalley.ui;

import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import javax.swing.SwingUtilities;

import snowvalley.core.GameSession;
import snowvalley.core.Journal;
import snowvalley.core.Player;
import snowvalley.core.QuestionBank;
import snowvalley.world.Region;
import java.awt.Rectangle;
import java.awt.Point;

/** 回放按键与鼠标事件。用独立进度检查有无材料时的按钮和实际扣费。 */
public final class ControlsTest {
    private final BufferedImage canvas = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_RGB);
    private final Journal journal;
    private final GamePanel panel;

    private ControlsTest(QuestionBank bank, Path path) {
        journal = new Journal(bank.questions(), path);
        panel = new GamePanel(bank, journal, new Random(5));
        panel.action("legacy");
        panel.setSize(1200, 800);
        panel.doLayout();
    }

    public static void main(String[] args) throws Exception {
        directions();
        QuestionBank bank = QuestionBank.load();
        Path path = Files.createTempFile(Paths.get("."), "snow-controls-", ".properties");
        try {
            SwingUtilities.invokeAndWait(() -> new ControlsTest(bank, path).play());
            try (Journal copy = new Journal(bank.questions(), path)) {
                GameSession saved = copy.resume();
                require(saved != null && saved.player().life() == 8 && saved.player().energy() == 12,
                        "补给结果没有写入存档");
            }
        } finally {
            Files.deleteIfExists(path);
        }
        System.out.println("CONTROLS PASS  36 landmarks, 3 supply points, 12 diagonal inputs, 1/2 energy, click / interrupt / retry, HUD and save");
    }

    private static void directions() {
        int[][] keys = {
            {KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_UP, KeyEvent.VK_LEFT, KeyEvent.VK_NUMPAD7, -1, -1},
            {KeyEvent.VK_W, KeyEvent.VK_D, KeyEvent.VK_UP, KeyEvent.VK_RIGHT, KeyEvent.VK_NUMPAD9, 1, -1},
            {KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_NUMPAD1, -1, 1},
            {KeyEvent.VK_S, KeyEvent.VK_D, KeyEvent.VK_DOWN, KeyEvent.VK_RIGHT, KeyEvent.VK_NUMPAD3, 1, 1}
        };
        for (int[] row : keys) {
            for (int k = 0; k <= 4; k += 2) {
                Set<Integer> held = new HashSet<>(Arrays.asList(row[k]));
                if (k < 4) { held.add(row[k + 1]); }
                require(MotionClock.horizontal(held) == row[5] && MotionClock.vertical(held) == row[6],
                        "斜向组合键方向出错");
                held.remove(row[k]);
                require(MotionClock.vertical(held) == 0 && MotionClock.horizontal(held) == (k < 4 ? row[5] : 0),
                        "松开其中一键不应保留原来的斜向");
            }
        }
    }

    private void play() {
        panel.startAnimation();
        try {
            clickJourney();
            insufficientEnergy();
            Player first = start(85, true);
            click(1030, 43);
            require(first.life() == 6 && first.energy() == 12 && first.coins() == 11, "补给检查初值不符");
            require(!clickable(950, 273) && !clickable(950, 490), "缺材料或体力满时不应显示操作");
            tap(KeyEvent.VK_H);
            tap(KeyEvent.VK_R);
            require(first.life() == 6 && first.coins() == 11, "无效补给不应扣费");
            click(927, 684);
            require(clickable(688, 304), "缺料入口应直达已发现地点");
            tap(KeyEvent.VK_M);
            click(665, 744);
            require(!clickable(760, 102), "统计区误进了行囊");
            tap(KeyEvent.VK_T);
            tap(KeyEvent.VK_ESCAPE);
            click(277, 580);

            Player second = start(24, false);
            tap(KeyEvent.VK_B);
            require(clickable(950, 273) && clickable(950, 490), "有材料且受伤时应允许补给");
            int logs = second.wood();
            click(950, 273);
            require(second.life() == 8 && second.wood() == logs - 2 && !clickable(950, 273), "热可可扣费异常");
            click(950, 490);
            require(second.energy() == 12 && second.coins() == 0 && !clickable(950, 490), "回营后体力应满");
        } finally {
            panel.close();
        }
    }

    /** 按固定时间步推进真实移动逻辑，检查鼠标意图会在到达前取消、到达后只执行一次。 */
    private void clickJourney() {
        for (Region region:Region.ALL) {
            Rectangle camp=SceneSites.provisions(region.index);
            for (int i=0; i<Region.SITES; i++) {
                int id=region.id(i);
                Rectangle r=SceneSites.bounds(id);
                require(r.width>=42 && r.height>=42 && r.getMaxX()<=1536 && r.getMaxY()<=1024,
                        "实物点击范围异常 "+id);
                require(!camp.contains(r.getCenterX(),r.getCenterY()),"补给挡住实物 "+id);
                require(SceneSites.photo(id).intersects(r),"照片里没有该实物 "+id);
            }
        }
        GameSession game=journal.startAdventure(85);
        GameAudio sound=new GameAudio();
        try {
            Expedition trip=new Expedition(game,journal,sound,0);
            Point start=trip.player.position();
            for (int zoom : new int[]{0,-4,4}) {
                trip.view.zoom(zoom);
                require(start.distance(trip.view.world(trip.view.screen(start).x,trip.view.screen(start).y))<2,
                        "坐标反算偏移");
            }
            trip.walkToSite(0,0);
            trip.tick(10,.01,1,0,false);
            advance(trip,20);
            require(game.phase()==GameSession.Phase.EXPLORE,"手动改道后仍然取信");
            trip.walkToSite(0,6100);
            advance(trip,6200);
            require(game.phase()==GameSession.Phase.LETTER,"点邮筒应自动完成取信");
            trip.accept(false,12300);
            int reserve=game.player().energy();
            trip.walkToSite(1,12400);
            require(!trip.player.moving() && game.map().explored()==0 && game.player().energy()==reserve,
                    "车票不全不能启动钟楼");
            int place=game.trail().ticketPlace(false);
            require(Pointers.kind("site"+place,game)==Pointers.DIG && Pointers.kind("site1",game)==Pointers.LOCKED,
                    "挖掘和上锁的图标不一致");
            trip.walkToSite(place,12500);
            advance(trip,12600);
            require(game.trail().tickets()==1 && game.map().explored()==1,"没有挖到图片提示的半张车票");
            reserve=game.player().energy();
            trip.walkToSite(place,19000);
            require(game.map().explored()==1 && game.player().energy()==reserve,"重复点击产生二次扣费");
        } finally {
            sound.close();
        }
    }

    private static void advance(Expedition trip,long start) {
        for (int i=0;i<300 && trip.game.phase()==GameSession.Phase.EXPLORE;i++) {
            trip.tick(start+20*i,.02,0,0,false);
        }
    }

    private void insufficientEnergy() {
        GameSession game=journal.startAdventure(9);
        game.digAt(0);
        game.accept(false);
        for (int site:new int[]{2,3,4,5,6,8,9,10,11,0}) {
            game.digAt(site);
            if (game.phase()==GameSession.Phase.QUESTION) {
                game.submit(game.question().answer);
                game.continueAfterAnswer();
            }
        }
        game.scout(1,1);
        require(game.player().energy()==1 && game.energyCost(7)==2,"已知薄冰需要两点体力");
        int coins=game.player().coins(), count=game.map().explored();
        journal.save(game);
        tap(KeyEvent.VK_1);
        click(428,396);
        require(clickable(952,492) && game.player().energy()==1,"只显示补给，不能擅自回营");
        tap(KeyEvent.VK_B);
        require(!game.map().isDug(1,1),"取消时不应挖掘");
        click(428,396);
        click(952,492);
        require(game.player().energy()==12 && game.map().explored()==count && game.player().coins()==coins,
                "补满体力不应改变物资或探索进度");
        tap(KeyEvent.VK_B);
        tap(KeyEvent.VK_ESCAPE);
        click(277,580);
    }

    private Player start(long seed, boolean rest) {
        GameSession game = journal.startAdventure(seed);
        game.digAt(0);
        game.accept(false);
        game.digAt(2);
        game.digAt(3);
        if (rest) { game.rest(); }
        journal.save(game);
        tap(KeyEvent.VK_1);
        return game.player();
    }

    private boolean clickable(int x, int y) {
        Graphics2D g = canvas.createGraphics();
        panel.printAll(g);
        g.dispose();
        panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_MOVED, 0, 0, x, y, 0, false));
        String hit=panel.hitAt();
        int type=panel.getCursor().getType();
        return !hit.isEmpty() && !"terrain".equals(hit)
                && (type==Cursor.HAND_CURSOR || type==Cursor.CUSTOM_CURSOR);
    }

    private void click(int x, int y) {
        require(clickable(x, y), "找不到操作 " + x + "," + y);
        panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, 0, 0, x, y, 1, false, MouseEvent.BUTTON1));
    }

    private void tap(int code) {
        for (KeyListener listener : panel.getKeyListeners()) {
            listener.keyPressed(new KeyEvent(panel, KeyEvent.KEY_PRESSED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
            listener.keyReleased(new KeyEvent(panel, KeyEvent.KEY_RELEASED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
        }
    }

    private static void require(boolean pass, String message) {
        if (!pass) { throw new AssertionError(message); }
    }
}
