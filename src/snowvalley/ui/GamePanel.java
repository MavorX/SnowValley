package snowvalley.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;

import snowvalley.core.GameSession;
import snowvalley.core.GameSession.Mode;
import snowvalley.core.GameSession.Phase;
import snowvalley.core.Journal;
import snowvalley.core.PostRoute.Stop;
import snowvalley.core.Question;
import snowvalley.core.QuestionBank;
import snowvalley.core.SleighTrack;
import snowvalley.world.Region;

/** 把鼠标、键盘和文本框转换为操作。规则只在核心模块中执行。 */
@SuppressWarnings("serial") // 不序列化 Swing 组件，进度由 Journal 以文本保存。
public final class GamePanel extends JPanel {
    private enum Overlay { NONE, ARCHIVE, GUIDE, CARDS, BOOK, REPLACE, LEAVE, ATLAS, BAG, SCORE, PAUSE, ALBUM }

    private final Art art;
    private final Pointers pointers;
    private int pointer = -1;
    private boolean pressed;
    private final GameAudio audio = new GameAudio();
    private final PostGame post;
    private final QuestionBank bank;
    private final Journal journal;
    private final Random random;
    private final List<PaintKit.Hit> hits = new ArrayList<>();
    private final QuizInput input = new QuizInput(this);
    private final Set<Integer> held = new HashSet<>();
    private final long start = System.nanoTime();
    private final MotionClock timer = new MotionClock(this::tick);
    private final PageTurn turn = new PageTurn();
    private final DisplayMode display = new DisplayMode();
    private GameSession game;
    private Expedition trip;
    private final SleighTrack sledTrack = new SleighTrack();
    private SleighJourney ride;
    private NightWatch watch;
    private final Postcards cards;
    private int menuFocus=-1;
    private boolean switchingDisplay;
    private Overlay overlay = Overlay.NONE;
    private List<Question> round = new ArrayList<>();
    private String notice = "";
    private long noticeEnd;
    private long beaconTime = -5000;
    private String seals = "";
    private boolean showSeals;
    private String receipt = "";
    private int tab;
    private boolean closed, tracks, findingFuel, photoSeen;
    private Overlay returnTo = Overlay.NONE;
    private int mouseX = -1, mouseY = -1, page;

    private SwingWorker<Void,Void> loading,rideLoading;
    private String requested="";
    private boolean ready,rideReady;

    public GamePanel(QuestionBank bank, Journal journal, Random random) {
        this(bank,journal,random,false);
    }

    /** 桌面入口优先显示可点击的封面，嵌入面板的程序也可选择同步准备。 */
    public GamePanel(QuestionBank bank, Journal journal, Random random, boolean showCoverFirst) {
        this(bank,journal,random,showCoverFirst,false);
    }

    public GamePanel(QuestionBank bank,Journal journal,Random random,boolean showCoverFirst,boolean letterOnly) {
        art=new Art(letterOnly);
        pointers=letterOnly?null:new Pointers(art);
        PaintKit.loadType();
        this.bank = bank;
        this.journal = journal;
        post=new PostGame(journal,audio,letterOnly);
        cards=new Postcards(journal);
        this.random = random;
        setPreferredSize(new Dimension(1440, 810));
        setBackground(new Color(0x061423));
        setLayout(null);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { layoutFields(); }
        });
        addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) {
                held.clear();
                post.cancel();
                if(ride!=null&&!switchingDisplay) {ride.lostFocus();repaint();}
                if(watch!=null&&!switchingDisplay) {watch.lostFocus();hits.clear();repaint();}
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent event) {
                if (held.add(event.getKeyCode())) { key(event.getKeyCode()); }
            }
            @Override public void keyReleased(KeyEvent event) { held.remove(event.getKeyCode()); }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                if(e.getID()==MouseEvent.MOUSE_MOVED)menuFocus=-1;
                mouseX = (int) ((e.getX() - offsetX()) / scale());
                mouseY = (int) ((e.getY() - offsetY()) / scale());
                if (!post.legacy) {
                    if (e.getID()==MouseEvent.MOUSE_MOVED) post.focus=-1;
                    post.pointer(mouseX,mouseY);
                }
                if(watch!=null&&(e.getID()==MouseEvent.MOUSE_MOVED||e.getID()==MouseEvent.MOUSE_DRAGGED))
                    watch.pointer(mouseX,mouseY,e.getID()==MouseEvent.MOUSE_DRAGGED);
                if(ride!=null && (e.getID()==MouseEvent.MOUSE_MOVED || e.getID()==MouseEvent.MOUSE_DRAGGED)) {
                    ride.pointer(mouseX,mouseY);
                }
                updatePointer();
                if (!exploring() && !driving() && (watch==null||!watch.playing())) { repaint(); }
            }
            @Override public void mouseEntered(MouseEvent e) { mouseMoved(e); }
            @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }
            @Override public void mouseExited(MouseEvent e) {
                mouseX = mouseY = -1;
                if(ride!=null)ride.clearPointer();
                pressed = false;
                updatePointer();
                repaint();
            }
            @Override public void mouseReleased(MouseEvent e) {
                pressed = false;
                if(watch!=null)watch.release();
                mouseMoved(e);
                if (!post.legacy&&SwingUtilities.isLeftMouseButton(e)) {
                    post.tick(now());
                    post.release(hitAt());
                    afterPost();
                }
                repaint();
            }
            @Override public void mousePressed(MouseEvent e) {
                pressed = (e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0;
                mouseMoved(e);
                String id = hitAt();
                if (!post.legacy) {
                    post.tick(now());
                    if ("fullscreen".equals(id)&&SwingUtilities.isLeftMouseButton(e)) action(id);
                    else if (SwingUtilities.isLeftMouseButton(e)||SwingUtilities.isRightMouseButton(e)) {
                        post.press(id,SwingUtilities.isRightMouseButton(e));
                        if (SwingUtilities.isRightMouseButton(e)) afterPost();
                    }
                } else if(watch!=null) {
                    if("fullscreen".equals(id))action(id);
                    else if(SwingUtilities.isLeftMouseButton(e)||SwingUtilities.isRightMouseButton(e)) {
                        NightWatch.View previous=watch.view;
                        watch.click(mouseX,mouseY,SwingUtilities.isRightMouseButton(e),id);
                        afterWatch(previous);
                    }
                } else if(driving() && SwingUtilities.isRightMouseButton(e)) {
                    action("rideDash");
                } else if(driving() && SwingUtilities.isLeftMouseButton(e) && id.isEmpty()) {
                    action("rideJump");
                } else if (SwingUtilities.isLeftMouseButton(e) && !id.isEmpty()) {
                    action(id);
                } else if (SwingUtilities.isRightMouseButton(e) && id.startsWith("site")) {
                    trip.scout(Integer.parseInt(id.substring(4)), now());
                    repaint();
                } else if (SwingUtilities.isRightMouseButton(e) && id.startsWith("pin")
                        && overlay == Overlay.ATLAS && page == game.area()) {
                    notice = trip.scout(Integer.parseInt(id.substring(3)), now());
                    noticeEnd = now() + 2600;
                    repaint();
                }
            }
        };
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
        addMouseWheelListener(e -> {
            if(watch!=null){watch.adjust(-e.getWheelRotation());repaint();}
            else if (exploring()) { trip.view.zoom(e.getWheelRotation()); repaint(); }
        });
        if (!showCoverFirst&&!letterOnly) { art.prepare(); ready=rideReady=true; }
    }

    private void prepareRide() {
        rideLoading=new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() {
                art.sled.prepare();
                return null;
            }
            @Override protected void done() {
                if(closed||isCancelled())return;
                try {
                    get();
                    rideReady=true;
                    if("ride".equals(requested)||"cards".equals(requested))action(requested);
                } catch(InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch(ExecutionException ex) {
                    notice="雪橇图片加载失败，请检查是否完整解压。";
                    System.err.println(ex.getCause());
                    requested="";noticeEnd=Long.MAX_VALUE;
                }
                repaint();
            }
        };
        rideLoading.execute();
    }

    private void prepareArt(boolean scenes) {
        loading=new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() {
                if (scenes) { art.northArt.opening(); }
                else {
                    art.prepare();
                    art.northArt.prepare(art);
                    art.northArt.land(new snowvalley.core.PassMap(0));
                }
                return null;
            }
            @Override protected void done() {
                if (closed || isCancelled()) { return; }
                try {
                    get();
                    if (!scenes) {
                        ready=true;
                        String next=requested;
                        requested="";
                        prepareArt(true);
                        if (!next.isEmpty()) { action(next); }
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ready=false;
                    requested="";
                    notice="图片加载失败，请检查是否完整解压。";
                    System.err.println(ex.getCause());
                    home();
                    noticeEnd=Long.MAX_VALUE;
                }
                repaint();
            }
        };
        loading.execute();
    }

    public void startAnimation() {
        journal.backgroundSaves();
        timer.start();
        focusInput();
    }

    public void close() {
        if (closed) { return; }
        closed=true;
        if (loading!=null) { loading.cancel(true); }
        if (rideLoading!=null) { rideLoading.cancel(true); }
        timer.stop();
        save();
        post.close();
        audio.close();
        journal.close();
    }

    private void save() {
        if(watch!=null)watch.save();
        else if (ride!=null) { ride.save(); }
        else if (trip != null) { trip.save(); }
        else if (game != null) { journal.save(game); }
    }

    public java.awt.Image windowIcon() { return post.art.icon(); }
    private long now() { return (System.nanoTime() - start) / 1_000_000L; }
    // 1200×800 是交互安全区。较宽的窗口把画面向两侧展开，鼠标和输入框仍用同一坐标系。
    private double scale() {
        return Math.max(.01, Math.min(getWidth()/1200.0, getHeight()/800.0));
    }
    private int offsetX() { return (int) Math.round((getWidth() - 1200 * scale()) / 2); }
    private int offsetY() { return (int) Math.round((getHeight() - 800 * scale()) / 2); }
    private boolean exploring() { return trip != null && game.phase() == Phase.EXPLORE && overlay == Overlay.NONE; }
    private boolean driving() { return ride!=null && ride.driving(); }

    private void updatePointer() {
        if (!post.legacy) {
            int kind=hitAt().isEmpty()?Cursor.DEFAULT_CURSOR:Cursor.HAND_CURSOR;
            if (pointer!=-2-kind) {
                pointer=-2-kind;
                setCursor(Cursor.getPredefinedCursor(kind));
            }
            return;
        }
        int next = pressed ? Pointers.HOLD : Pointers.kind(hitAt(), game);
        if (next != pointer) {
            pointer = next;
            setCursor(pointers.get(next));
        }
    }

    String hitAt() {
        for (int i = hits.size() - 1; i >= 0; i--) {
            PaintKit.Hit hit = hits.get(i);
            if (hit.bounds.contains(mouseX, mouseY)) { return hit.id; }
        }
        return "";
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(offsetX(), offsetY());
        g.scale(scale(), scale());
        int wing = Math.min(111, Math.max(0,(int)Math.ceil(offsetX()/scale())));
        g.clipRect(-wing, 0, 1200+2*wing, 800);
        if(isPaintingForPrint() || !timer.running()) { drawScene(g,wing); }
        else { turn.draw(g,wing,pageIdentity(),frame->drawScene(frame,wing)); }
        g.dispose();
    }

    private Object pageIdentity() {
        if (!post.legacy) return post.page();
        if(watch!=null)return watch.view;
        if(ride!=null)return ride.screen();
        if(overlay!=Overlay.NONE || game==null) { return overlay; }
        if(game.phase()==Phase.END && showPhoto()) { return Overlay.ALBUM; }
        if(game.phase()==Phase.FEEDBACK) { return Phase.QUESTION; }
        return game.phase();
    }

    private void drawScene(Graphics2D g,int wing) {
        hits.clear();
        PaintKit p = new PaintKit(g, art, now(), mouseX, mouseY, hits, wing);
        if (!post.legacy) {
            post.draw(p,display.fullscreen(),held.contains(KeyEvent.VK_SPACE));
            updatePointer();
            return;
        } else if(watch!=null) {
            watch.draw(p,display.fullscreen());
        } else if(ride!=null) {
            ride.draw(p,display.fullscreen());
        } else if (overlay == Overlay.NONE) {
            if (game == null) {
                Pages.title(p,journal,bank,audio.label(),!requested.isEmpty(),menuFocus);
                boolean hot=p.hit("postCover",p.right-222,29,185,52);
                p.center("返回退信所",p.right-130,63,20,hot?PaintKit.GOLD:PaintKit.INK,true);
                p.displaySwitch(display.fullscreen());
            } else {
                switch (game.phase()) {
                    case END:
                        if (showPhoto()) { StoryPages.photo(p); }
                        else { Pages.results(p, game, journal); }
                        break;
                    case RELAY: StoryPages.relay(p, game); break;
                    case LETTER: StoryPages.letter(p, game, p.time-beaconTime); break;
                    case LOCK: StoryPages.lock(p, game, seals, showSeals); break;
                    case EXPLORE:
                        trip.view.soundOn = audio.enabled();
                        trip.view.draw(p, game);
                        break;
                    default: QuizView.draw(p, game, input.selected); break;
                }
            }
        } else {
            switch (overlay) {
                case ALBUM: StoryPages.photo(p); break;
                case ARCHIVE: WatchPages.archive(p,journal); break;
                case CARDS: cards.draw(p,false); break;
                case BOOK: Pages.book(p, journal, bank); break;
                case GUIDE: TravelGuide.draw(p,page); break;
                case LEAVE: case REPLACE: Pages.confirm(p, overlay == Overlay.REPLACE); break;
                case BAG: Backpack.draw(p, game, tab, receipt); break;
                case SCORE: Backpack.score(p, game); break;
                case PAUSE:
                    TravelPages.pause(p,audio.label());
                    p.displaySwitch(display.fullscreen());
                    break;
                case ATLAS: TravelPages.atlas(p, game, page, tracks, findingFuel); break;
                default: break;
            }
        }
        if (p.time < noticeEnd) { p.toast(notice); }
        updatePointer();
        pointers.snapshot(g,pointer,mouseX,mouseY);
    }

    private boolean showPhoto() {
        return game != null && game.won() && game.trail().photos() == 3 && !photoSeen;
    }

    private void key(int code) {
        if(code==KeyEvent.VK_F11) { action("fullscreen"); return; }
        if (!post.legacy) {
            post.tick(now());
            if (!post.letterOnly&&post.view==PostGame.View.COVER&&code>=KeyEvent.VK_1&&code<=KeyEvent.VK_4) {
                post.openLegacy();
                afterPost();
            } else {
                post.key(code,hitAt());
                afterPost();
                return;
            }
        }
        if(watch!=null) {
            NightWatch.View old=watch.view;
            watch.key(code);
            afterWatch(old);return;
        }
        if(ride!=null) {
            String cmd=ride.key(code);
            if(!cmd.isEmpty())action(cmd);
            return;
        }
        if (overlay != Overlay.NONE) {
            if(overlay==Overlay.ARCHIVE&&(code==KeyEvent.VK_1||code==KeyEvent.VK_ENTER)) {
                action(journal.resume()==null?"new":"resume");
            } else if(overlay==Overlay.CARDS && cards.key(code)) {
                hits.clear();repaint();
            } else if(overlay==Overlay.CARDS && (code==KeyEvent.VK_ENTER||code==KeyEvent.VK_SPACE)) {
                action("ride");
            } else if (overlay==Overlay.ALBUM && (code==KeyEvent.VK_ENTER || code==KeyEvent.VK_SPACE || code==KeyEvent.VK_ESCAPE)) {
                action("back");
            } else if (overlay==Overlay.GUIDE && code>=KeyEvent.VK_1 && code<=KeyEvent.VK_4) {
                action("guide"+((code-KeyEvent.VK_1+3)%4));
            } else if (overlay==Overlay.GUIDE && (code==KeyEvent.VK_LEFT || code==KeyEvent.VK_RIGHT)) {
                action("guide"+((page+(code==KeyEvent.VK_LEFT?3:1))%4));
            } else if (overlay==Overlay.BAG && code>=KeyEvent.VK_1 && code<=KeyEvent.VK_3) {
                action("bagTab"+(code-KeyEvent.VK_1));
            } else if (overlay==Overlay.BAG && (code==KeyEvent.VK_LEFT || code==KeyEvent.VK_RIGHT)) {
                action("bagTab"+((tab+(code==KeyEvent.VK_LEFT?2:1))%3));
            } else if (overlay == Overlay.ATLAS && code >= KeyEvent.VK_1 && code <= KeyEvent.VK_3) {
                action("area"+(code-KeyEvent.VK_1));
            } else if (overlay==Overlay.ATLAS && page==game.area() && code==KeyEvent.VK_TAB) {
                action("footprints");
            } else if (overlay == Overlay.ATLAS && code == KeyEvent.VK_ENTER) { action("travel"); }
            else if (overlay == Overlay.BAG && code == KeyEvent.VK_M) { action("atlas"); }
            else if (overlay == Overlay.REPLACE || overlay == Overlay.LEAVE) {
                if (code == KeyEvent.VK_ESCAPE) { action("back"); }
                else if (code == KeyEvent.VK_ENTER) { action("confirm"); }
            }
            else if (overlay == Overlay.BAG && (code == KeyEvent.VK_H || code == KeyEvent.VK_R)) {
                action(code == KeyEvent.VK_H ? "heal" : "rest");
            } else if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_F1
                    || (code == KeyEvent.VK_M && overlay == Overlay.ATLAS)
                    || (code == KeyEvent.VK_B && overlay == Overlay.BAG)
                    || (code == KeyEvent.VK_T && overlay == Overlay.SCORE)
                    || (code == KeyEvent.VK_ENTER && overlay == Overlay.GUIDE)) {
                action("back");
            }
            return;
        }
        if (showPhoto()) {
            if (code==KeyEvent.VK_ESCAPE || code==KeyEvent.VK_ENTER || code==KeyEvent.VK_SPACE) { action("keepPhoto"); }
            return;
        }
        if (code == KeyEvent.VK_F1) { action(game==null?"northHelp":"help"); return; }
        if (code == KeyEvent.VK_ESCAPE && exploring() && trip.view.showPlaces()) {
            action("places");
            return;
        }
        if (code == KeyEvent.VK_ESCAPE) { action(game==null?"postCover":exploring() ? "pause" : "home"); return; }
        if (game == null) {
            if(code==KeyEvent.VK_ENTER || code==KeyEvent.VK_SPACE) {
                action(Pages.entry(journal,Math.max(0,menuFocus)));
            } else if(code==KeyEvent.VK_UP || code==KeyEvent.VK_DOWN) {
                menuFocus=(Math.max(0,menuFocus)+(code==KeyEvent.VK_UP?3:1))%4;
                repaint();
            } else if(code==KeyEvent.VK_M) {action("sound");}
            else if(code==KeyEvent.VK_4) {action("cards");}
            else if (code == KeyEvent.VK_1) {
                action(journal.resume() == null ? "new" : "resume");
            } else if (code == KeyEvent.VK_2) { action("practice"); }
            else if (code == KeyEvent.VK_3) { action("book"); }
            return;
        }
        String command = JourneyKeys.action(game, code, input.isChoice());
        if (!command.isEmpty()) { action(command); }
    }

    private void afterWatch(NightWatch.View previous) {
        if(watch.closed()) {
            watch=null;hits.clear();held.clear();menuFocus=-1;
            timer.reset();focusInput();
        } else if(previous!=watch.view) {
            hits.clear();timer.reset();
        }
        repaint();
    }

    private void afterPost() {
        hits.clear();
        if (post.legacy) {
            if (!ready&&loading==null) prepareArt(false);
            menuFocus=-1;
            timer.reset();
            focusInput();
        }
        repaint();
    }

    void action(String id) {
        if("fullscreen".equals(id)) {
            held.clear();
            hits.clear();
            switchingDisplay=true;
            try {display.toggle(this);}
            finally {SwingUtilities.invokeLater(()->switchingDisplay=false);}
            layoutFields();
            repaint();
            return;
        }
        if ("postCover".equals(id)&&game==null&&watch==null&&ride==null) {
            requested="";overlay=Overlay.NONE;post.cover();afterPost();return;
        }
        if (!post.legacy) {
            post.act(id);afterPost();return;
        }
        if(watch!=null) {
            NightWatch.View previous=watch.view;
            watch.act(id);
            afterWatch(previous);return;
        }
        boolean needsRide="ride".equals(id);
        boolean useSled=needsRide||"cards".equals(id);
        if(useSled&&!rideReady&&rideLoading==null)prepareRide();
        if(ride==null && !"sound".equals(id) && !(useSled?rideReady:ready)) {
            if (noticeEnd!=Long.MAX_VALUE) { requested="home".equals(id) ? "" : id; }
            repaint();
            return;
        }
        if(!"sound".equals(id)){requested="";menuFocus=-1;}
        if(game==null&&ride==null&&("watch".equals(id)||"nights".equals(id)||"northHelp".equals(id))) {
            hits.clear();overlay=Overlay.NONE;noticeEnd=0;
            watch=new NightWatch(art,journal,audio,id);
            timer.reset();focusInput();
        } else if(needsRide && ride==null && game==null) {
            overlay=Overlay.NONE;
            ride=new SleighJourney(art,journal,audio,sledTrack);
            noticeEnd=0;timer.reset();hits.clear();
        } else if(ride!=null) {
            if("rideHome".equals(id)) {
                ride.save();ride=null;held.clear();hits.clear();timer.reset();
            } else if("sound".equals(id)) {
                audio.toggle();
            } else {
                SleighJourney.Screen before=ride.screen();
                ride.action(id);
                if(ride.screen()!=before){hits.clear();timer.reset();}
            }
        } else if (overlay==Overlay.CARDS && cards.select(id)) {
            hits.clear();
        } else if (id.startsWith("opt")) {
            input.select(game.question(),id.charAt(3)-'0');
        } else if (id.startsWith("guide")) {
            page=id.charAt(5)-'0';
            hits.clear();
        } else if (id.startsWith("bagTab")) {
            tab = id.charAt(6)-'0';
            receipt = "";
            hits.clear();
        } else if (id.startsWith("chapter")) {
            practice(Mode.PRACTICE, journal.chapter(id.charAt(7) - '0'));
        } else if (id.startsWith("area")) {
            page = id.charAt(4) - '0';
            tracks = false;
            findingFuel = false;
            hits.clear();
            noticeEnd=0;
        } else if (id.startsWith("switch")) {
            if (game.switchLamp(id.charAt(6)-'0')) {
                if (!trip.completeAction(now())) { save(); }
                else { prepareQuestion(); }
                audio.play("coin");
            }
        } else if (id.startsWith("seal")) {
            pickSeal(id.charAt(4));
        } else if (id.startsWith("mapSpot")) {
            if (overlay!=Overlay.ATLAS || page!=game.area()) { return; }
            overlay(Overlay.NONE);
            visitSite(Integer.parseInt(id.substring(7)));
        } else if (id.startsWith("site")) {
            visitSite(Integer.parseInt(id.substring(4)));
        } else if (id.startsWith("pin")) {
            if (page!=game.area()) { return; }
            overlay(Overlay.NONE);
            trip.revisit(Integer.parseInt(id.substring(3)),now());
        } else {
            command(id);
        }
        repaint();
    }

    /** 远处也可以先知道体力代价。只打开补给页，不自动回营或扣除材料。 */
    private void visitSite(int local) {
        if (!exploring() || local<0 || local>=Region.SITES) { return; }
        int id=trip.player.region().id(local);
        int cost=game.energyCost(id);
        if (cost>game.player().energy()) {
            tab=0;
            receipt="探索"+SceneSites.name(id)+"需要 "+cost+" 点体力。可以免费回营，或返回雪地。";
            overlay(Overlay.BAG);
            return;
        }
        trip.walkToSite(local,now());
        if (!exploring()) { prepareQuestion(); }
    }

    private void pickSeal(char digit) {
        if (game.phase() != Phase.LOCK) { return; }
        if (seals.indexOf(digit) >= 0) {
            notice = "这枚邮印已经放好了。按退格键可撤回上一枚。";
            noticeEnd = now() + 1800;
            return;
        }
        noticeEnd = 0;
        seals += digit;
        if (seals.length() < 3) { audio.play("coin"); return; }
        if (game.lightTower(seals)) {
            beaconTime = now();
            audio.play("star");
            prepareQuestion();
            save();
        } else { audio.play("ice"); }
        seals = "";
    }

    private void command(String id) {
        switch (id) {
            case "new":
                if (journal.resume() != null) { overlay(Overlay.REPLACE); }
                else { begin(journal.startAdventure(random.nextLong())); }
                break;
            case "resume": begin(journal.resume()); break;
            case "practice": practice(Mode.PRACTICE, bank.questions()); break;
            case "mistakes": practice(Mode.REVIEW, journal.mistakes()); break;
            case "retry": practice(Mode.REVIEW, game.score().mistakes()); break;
            case "archive":overlay(Overlay.ARCHIVE);break;
            case "cards":
                art.sled.prepare();cards.open();overlay(Overlay.CARDS);break;
            case "book": overlay(Overlay.BOOK); break;
            case "help": returnTo=overlay; page=game==null?3:0; overlay(Overlay.GUIDE); break;
            case "back":
                overlay(overlay==Overlay.GUIDE || overlay==Overlay.ALBUM ? returnTo : Overlay.NONE);
                returnTo=Overlay.NONE;
                break;
            case "sound": audio.toggle(); break;
            case "home":
                if (game != null && game.mode() != Mode.ADVENTURE && game.phase() != Phase.END) {
                    overlay(Overlay.LEAVE);
                } else { home(); }
                break;
            case "confirm":
                if (overlay == Overlay.REPLACE) { begin(journal.startAdventure(random.nextLong())); }
                else { home(); }
                break;
            case "again":
                if (game.mode() == Mode.ADVENTURE) { begin(journal.startAdventure(random.nextLong())); }
                else { practice(game.mode(), round); }
                break;
            case "pause": overlay(Overlay.PAUSE); break;
            case "bag": tab=0; receipt=""; overlay(Overlay.BAG); break;
            case "score": overlay(Overlay.SCORE); break;
            case "savedAlbum": returnTo=overlay;overlay(Overlay.ALBUM); break;
            case "keepPhoto":
                if (overlay == Overlay.ALBUM) { overlay(returnTo);returnTo=Overlay.NONE; }
                else { photoSeen = true; hits.clear(); }
                break;
            case "album": photoSeen=false; hits.clear(); break;
            case "resetLamps": game.resetLamps(); save(); hits.clear(); break;
            case "footprints": tracks=!tracks; findingFuel=false; noticeEnd=0; hits.clear(); break;
            case "atlas":
                findingFuel = overlay == Overlay.BAG && tab == 0 && game.player().lifeGain() > 0
                        && !game.player().canBrew();
                tracks = findingFuel;
                page = trip.player.region().index;
                overlay(Overlay.ATLAS);
                break;
            case "travel": visitPage(); break;
            case "accept": case "alt":
                trip.accept(id.equals("alt"), now());
                prepareQuestion();
                break;
            case "hint": showSeals = !showSeals; break;
            case "erase":
                if (!seals.isEmpty()) { seals = seals.substring(0, seals.length()-1); }
                noticeEnd = 0;
                break;
            case "finish":
                game.finishTrip();
                overlay(Overlay.NONE);
                save();
                break;
            case "places": trip.view.togglePlaces(); hits.clear(); break;
            case "terrain": trip.goTo(trip.view.world(mouseX, mouseY), now()); break;
            case "sniff": trip.sniff(now()); break;
            case "scout": trip.scout(trip.player.closestSite(game, 81), now()); break;
            case "dig":
                trip.interact(now());
                if (!exploring()) { prepareQuestion(); }
                break;
            case "rest": case "heal":
                receipt = id.equals("rest") ? trip.rest(now()) : trip.heal(now());
                tab=0;
                hits.clear();
                break;
            case "submit": submit(input.answer()); break;
            case "skip": submit("?"); break;
            case "next": case "retryGate":
                afterAnswer("retryGate".equals(id));
                break;
            default: break;
        }
    }

    private void afterAnswer(boolean retry) {
        boolean repeat=retry && game.needsPass() && !game.lastAnswer().correct() && game.player().life()>0;
        game.continueAfterAnswer();
        if (repeat && exploring()) {
            // 仍在原地。GameSession 识别已挖过的关卡，不再扣体力或再发宝物。
            trip.walkToSite(game.route().stop().id%Region.SITES,now());
        } else if (trip==null || !trip.completeAction(now())) {
            save();
            if (exploring()) { trip.view.message(Expedition.named(game.message()),now()); }
        }
        prepareQuestion();
    }

    private void visitPage() {
        if (!game.route().visited(page)) {
            notice = game.route().barrier(page);
            noticeEnd = now() + 2400;
            return;
        }
        noticeEnd = 0;
        overlay(Overlay.NONE);
        if (page != trip.player.region().index) { trip.travel(page, now()); }
    }

    private void home() {
        save();
        game = null;
        trip = null;
        noticeEnd = 0;
        prepareQuestion();
        overlay(Overlay.NONE);
    }

    private void begin(GameSession session) {
        game = session;
        photoSeen = false;
        if (game == null) { return; }
        beaconTime = -5000;
        trip = game.mode() == Mode.ADVENTURE ? new Expedition(game, journal, audio, now()) : null;
        if (trip!=null) { trip.completeAction(now()); }
        noticeEnd = 0;
        overlay = Overlay.NONE;
        prepareQuestion();
        audio.play("coin");
    }

    private void practice(Mode mode, List<Question> questions) {
        if (questions.isEmpty()) {
            notice = "暂无可用题目，请检查题库或先去探险。";
            noticeEnd = now() + 3000;
            return;
        }
        round = new ArrayList<>(questions);
        begin(new GameSession(mode, round, random));
    }

    private void overlay(Overlay next) {
        overlay = next;
        timer.reset();
        noticeEnd = 0;
        hits.clear();
        if (trip != null) { trip.stop(); }
        focusInput();
    }

    private void focusInput() { input.focus(overlay==Overlay.NONE); }

    private void prepareQuestion() {
        hits.clear();
        seals="";
        showSeals=false;
        input.reset(game!=null && game.phase()==Phase.QUESTION ? game.question() : null);
        layoutFields();
        timer.reset();
        focusInput();
    }

    private void layoutFields() { input.layout(scale(),offsetX(),offsetY()); }

    private void submit(String answer) {
        if (game.phase() != Phase.QUESTION) { return; }
        game.submit(answer);
        if (game.phase() == Phase.FEEDBACK) {
            journal.record(game.lastAnswer());
            save();
            audio.play(game.lastAnswer().correct() ? "star" : game.lastAnswer().points > 0 ? "coin" : "ice");
            prepareQuestion();
        }
    }

    private void tick() {
        if (closed) { return; }
        boolean running = exploring();
        boolean field=watch!=null&&watch.playing();
        double seconds = timer.elapsed(running||driving()||field,driving()||field);
        if (!post.legacy) {
            post.tick(now());
            repaint();
            return;
        }
        if(watch!=null) {
            NightWatch.View before=watch.view;
            watch.tick(seconds,held);
            if(before!=watch.view)afterWatch(before);
            else if(watch.animate()||turn.animating()||!watch.hint().isEmpty())repaint();
        } else if(ride!=null) {
            boolean animated=ride.animated();
            SleighJourney.Screen before=ride.screen();
            ride.tick(seconds,held);
            if(before!=ride.screen()) {hits.clear();held.clear();timer.reset();}
            if(animated||turn.animating())repaint();
        } else if (running) {
            trip.tick(now(), seconds, MotionClock.horizontal(held), MotionClock.vertical(held),
                    held.contains(KeyEvent.VK_SHIFT));
            if (!exploring()) { prepareQuestion(); }
            repaint();
        } else {
            // 阅读信纸、答题和整理行囊时只响应输入。封面飘雪与灯塔闪光仍需连续刷新。
            boolean animate=overlay==Overlay.NONE && (game==null ||
                    (game.phase()==Phase.LETTER && game.route().stop()==Stop.BEACON));
            if (noticeEnd!=0 && noticeEnd<=now()) { noticeEnd=0; repaint(); }
            else if (animate || turn.animating()) { repaint(); }
        }
    }
}
