package snowvalley.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import snowvalley.core.GameSession.Mode;
import snowvalley.core.GameSession.Phase;

/**
 * 本地手账。存随机种子和已执行的操作，续玩时用相同规则重放。
 * 只保存普通文本数据，不反序列化外部对象，不联网。
 */
public final class Journal implements AutoCloseable {
    private final List<Question> questions;
    private final Path path;
    private final Properties data = new Properties();
    private final String edition;
    private GameSession active;
    private volatile String notice = "";
    private ExecutorService writer;
    private volatile long revision;

    public Journal(List<Question> questions, Path path) {
        this.questions = questions;
        this.path = path.toAbsolutePath().normalize();
        StringBuilder signature = new StringBuilder("post-1");
        for (Question q : questions) {
            signature.append(q.id).append(q.type).append(q.text).append(q.options).append(q.answer);
        }
        edition = Integer.toHexString(signature.toString().hashCode());
        try {
            if (Files.isRegularFile(path) && Files.size(path) < 1024 * 1024) {
                try (InputStream in = Files.newInputStream(path)) {
                    data.load(in);
                }
                if (!data.isEmpty() && !edition.equals(data.getProperty("edition"))) {
                    data.clear();
                    notice = "题库已变更，本次使用新进度。";
                }
            }
        } catch (IOException | IllegalArgumentException | SecurityException ex) {
            data.clear();
            notice = "旧手账无法读取，已安全跳过。";
        }
        data.setProperty("edition", edition);
        restoreAdventure();
    }

    public static Journal open(QuestionBank bank) {
        Path dir = Paths.get(System.getProperty("snow.home",
                Paths.get(System.getProperty("user.home"), ".snowvalley").toString()));
        return new Journal(bank.questions(), dir.resolve("snowtrail.properties"));
    }

    /** 独立发行的故事没有题库，使用单独的存档。 */
    public static Journal openLetter() {
        Path dir=Paths.get(System.getProperty("snow.home",
                Paths.get(System.getProperty("user.home"),".snowvalley").toString()));
        return new Journal(java.util.Collections.emptyList(),dir.resolve("deadletter.properties"));
    }

    public GameSession startAdventure(long seed) {
        clearRun();
        data.setProperty("run.seed", Long.toString(seed));
        data.setProperty("run.legacy", "0");
        active = new GameSession(Mode.ADVENTURE, questions, new Random(seed));
        save(active);
        return active;
    }

    /** 只在游戏第一次接受答案后调用。重放存档不再累计手账。 */
    public void record(Quiz.Result result) {
        String prefix = "q." + result.question.id;
        data.setProperty(prefix, result.correct() ? "ok" : "retry");
        add("answered", 1);
        if (result.correct()) { add("correct", 1); }
    }

    public void save(GameSession game) {
        if (active != null && game == active) {
            if (game.phase() == Phase.END) {
                data.setProperty("best", Integer.toString(Math.max(best(), game.total())));
                add("games", 1);
                if (game.won()) {
                    add("wins", 1);
                    if (game.trail().photos() == 3) { data.setProperty("album", "1"); }
                }
                clearRun();
            } else {
                List<String> log = game.history();
                data.setProperty("run.size", Integer.toString(log.size()));
                data.setProperty("run.seen", Long.toString(game.map().surveyed()));
                for (int i = 0; i < log.size(); i++) {
                    data.setProperty("run." + i, log.get(i));
                }
            }
        }
        flush();
    }

    public DeadLetter letter() {
        String current=data.getProperty("post.current");
        DeadLetter letter=DeadLetter.decode(current);
        if (current!=null&&letter==null) {
            data.remove("post.current");
            notice="退信所的现场记录不完整，已保留读过的结局。";
        }
        return letter;
    }

    public boolean readEnding(int year) {
        return "1".equals(data.getProperty("post.ending."+year));
    }

    public void saveLetter(DeadLetter letter) {
        if (letter==null) return;
        String encoded=letter.encode();
        if (encoded.equals(data.getProperty("post.current"))) return;
        data.setProperty("post.current",encoded);
        if (letter.posted()) data.setProperty("post.ending."+letter.endingCode(),"1");
        flush();
    }

    /** 只记操作与分支时刻，继续时重新演算同一场风雪，不保存也不信任结算事件。 */
    public SnowMemory resumeNight() {
        if(!hasNight())return null;
        SnowMemory memory=SnowMemory.load(data.getProperty("watch.active"));
        if(memory==null) {
            data.remove("watch.active");
            notice="这次夜巡的记录不完整，已保留以往的成绩。";
        }
        return memory;
    }

    public boolean hasNight(){return data.containsKey("watch.active");}
    public int mostRescued(int mission){return count("watch.people."+mission);}
    public int fastestNight(int mission){return count("watch.time."+mission);}

    public void saveNight(SnowMemory memory) {
        RescueNight run=memory.world();
        if(run.over()) {
            int mission=run.map.mission;
            data.remove("watch.active");
            if(run.saved()>mostRescued(mission))data.setProperty("watch.people."+mission,String.valueOf(run.saved()));
            if(run.saved()==run.people.length&&(fastestNight(mission)==0||run.ticks()<fastestNight(mission))) {
                data.setProperty("watch.time."+mission,String.valueOf(run.ticks()));
            }
        } else data.setProperty("watch.active",memory.save());
        flush();
    }

    /** 雪橇有自己的槽位，放弃本次滑行不会清空经典模式的投递、错题或珍藏。 */
    public void saveRide(SleighRun run) {
        if(run.finished()) {
            data.remove("ride.current");
            add("ride.trips",1);
            for(int i=0;i<3;i++)if(run.letter(i))data.setProperty("ride.card."+i,"1");
            if(run.letters()==3)data.setProperty("ride.album","1");
            if(run.total()>rideBest())data.setProperty("ride.score",Integer.toString(run.total()));
            if(run.rating()>rideMedals())data.setProperty("ride.medals",Integer.toString(run.rating()));
            if(rideTime()==0 || run.clock()<rideTime()) {
                data.setProperty("ride.time",Integer.toString((int)Math.round(run.clock()/SleighRun.STEP)));
                data.setProperty("ride.splits",run.record().encode());
            }
        } else {
            data.setProperty("ride.current",run.snapshot());
        }
        flush();
    }

    public SleighRun resumeRide(SleighTrack track) {
        return SleighRun.restore(track,data.getProperty("ride.current"));
    }
    public int rideBest() {return count("ride.score");}
    public int rideTrips() {return count("ride.trips");}
    public boolean postcard(int index) {return index>=0 && index<3 && count("ride.card."+index)==1;}
    public int cardCount() {
        int count=0;
        for(int i=0;i<3;i++)if(postcard(i))count++;
        return count;
    }
    public boolean rideAlbum() {return count("ride.album")==1;}
    public boolean hasRide() {return data.containsKey("ride.current");}
    public int rideMedals() {return count("ride.medals");}
    public double rideTime() {return count("ride.time")*SleighRun.STEP;}
    public SleighRecord rideRecord() {
        return SleighRecord.decode(data.getProperty("ride.splits",""),count("ride.time"));
    }
    public boolean showCrane() {return !"0".equals(data.getProperty("ride.crane"));}
    public void showCrane(boolean on) {
        data.setProperty("ride.crane",on?"1":"0");
        flush();
    }

    private void flush() {
        if (writer==null) {
            write(data);
        } else {
            // 后台只接触本次快照。若队列已有更新版本，跳过尚未开始写入的旧快照。
            Properties snapshot=new Properties();
            snapshot.putAll(data);
            long current=++revision;
            writer.execute(() -> {
                if (revision==current) { write(snapshot); }
            });
        }
    }

    /** 仅图形界面启用。磁盘忙或 Windows 临时占用文件时，角色仍能继续移动。 */
    public void backgroundSaves() {
        if (writer==null) {
            writer=Executors.newSingleThreadExecutor(job -> new Thread(job,"snow-journal"));
        }
    }

    @Override public void close() {
        if (writer==null) { return; }
        writer.shutdown();
        try {
            // 正常退出前等待最后一个快照，超时后仍由非守护线程写完。
            if (!writer.awaitTermination(2,TimeUnit.SECONDS)) {
                System.err.println("正在完成最后一次手账保存。");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void write(Properties snapshot) {
        try {
            Files.createDirectories(path.getParent());
            Path temp = Files.createTempFile(path.getParent(), "journal-", ".tmp");
            try {
                try (OutputStream output = Files.newOutputStream(temp)) {
                    snapshot.store(output, "Snow Valley - local progress");
                }
                replaceFile(temp);
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException | SecurityException ex) {
            notice = "手账暂时无法写入，本次进度仅保存在内存。";
            System.err.println(notice + " " + ex);
        }
    }

    private void replaceFile(Path temp) throws IOException {
        // Windows 的同步或索引进程有时会短暂锁住旧文件。重试只替换已写完的副本，
        // 绝不先清空旧存档。一直不可写时保留内存进度并由上层给出提示。
        for (int attempt = 0; ; attempt++) {
            try {
                try {
                    Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
                }
                if (notice.startsWith("手账暂时无法写入")) { notice = ""; }
                return;
            } catch (FileSystemException ex) {
                if (attempt >= 5) { throw ex; }
                try {
                    Thread.sleep(6L << attempt);
                } catch (InterruptedException stop) {
                    Thread.currentThread().interrupt();
                    throw new IOException(stop);
                }
            }
        }
    }

    private void restoreAdventure() {
        if (!data.containsKey("run.seed")) {
            return;
        }
        try {
            long seed = Long.parseLong(data.getProperty("run.seed"));
            int count = Integer.parseInt(data.getProperty("run.size"));
            if (count < 0 || count > 12000) { throw new IllegalArgumentException(); }
            GameSession game = new GameSession(Mode.ADVENTURE, questions, new Random(seed));
            int oldSize = Integer.parseInt(data.getProperty("run.legacy", String.valueOf(count)));
            if (oldSize < 0 || oldSize > count) { throw new IllegalArgumentException(); }
            data.setProperty("run.legacy", Integer.toString(oldSize));
            if (oldSize > 0) { game.replayOriginal(true); }
            for (int i = 0; i < count; i++) {
                if (i == oldSize) { game.replayOriginal(false); }
                replay(game, data.getProperty("run." + i, ""));
            }
            game.replayOriginal(false);
            game.map().restoreSurvey(Long.parseLong(data.getProperty("run.seen", "0")));
            if (game.phase() == Phase.END) { throw new IllegalArgumentException(); }
            active = game;
        } catch (IllegalArgumentException ex) {
            clearRun();
            notice = "上次探险记录不完整，仍可开启新旅程。";
        }
    }

    private static void replay(GameSession game, String command) {
        if (game.phase() == Phase.QUESTION && command.startsWith("A")) {
            game.submit(command.substring(1));
            if (game.phase() != Phase.FEEDBACK) { throw new IllegalArgumentException(); }
        } else if (game.phase() == Phase.FEEDBACK && "C".equals(command)) {
            game.continueAfterAnswer();
        } else if (game.phase() == Phase.LETTER && ("L0".equals(command) || "L1".equals(command))) {
            game.accept("L1".equals(command));
        } else if (game.phase() == Phase.RELAY && command.matches("K[012]")) {
            game.switchLamp(command.charAt(1) - '0');
        } else if (game.phase() == Phase.RELAY && "J".equals(command)) {
            game.resetLamps();
        } else if (game.phase() == Phase.LOCK && command.matches("P[012]{3}")) {
            if (!game.lightTower(command.substring(1))) { throw new IllegalArgumentException(); }
        } else if (game.phase() != Phase.EXPLORE) {
            throw new IllegalArgumentException();
        } else if ("D".equals(command) || "I".equals(command) || "T".equals(command)) {
            int size = game.history().size();
            game.dig();
            if (game.history().size() != size + 1 || !command.equals(game.history().get(size))) {
                throw new IllegalArgumentException();
            }
        } else if (command.matches("V[0-2]")) {
            if (!game.travel(command.charAt(1) - '0')) { throw new IllegalArgumentException(); }
        } else if ("R".equals(command)) {
            game.rest();
        } else if ("H".equals(command)) {
            game.heal();
        } else if (command.matches("F[0-9][0-9]")) {
            if (!game.scout(command.charAt(1) - '0', command.charAt(2) - '0')) {
                throw new IllegalArgumentException();
            }
        } else if (command.matches("@[0-9][0-9]")) {
            int x = command.charAt(1) - '0';
            int y = command.charAt(2) - '0';
            if (!GameMap.contains(x, y) || y / 2 != game.area()) { throw new IllegalArgumentException(); }
            int dx = x - game.player().x();
            int dy = y - game.player().y();
            for (int i = 0; i < Math.abs(dx); i++) { game.move(Integer.signum(dx), 0); }
            for (int i = 0; i < Math.abs(dy); i++) { game.move(0, Integer.signum(dy)); }
        } else {
            throw new IllegalArgumentException();
        }
    }

    private void clearRun() {
        active = null;
        data.keySet().removeIf(key -> key.toString().startsWith("run."));
    }

    private int count(String key) {
        try {
            return Math.max(0, Integer.parseInt(data.getProperty(key, "0")));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void add(String key, int amount) {
        data.setProperty(key, Integer.toString(count(key) + amount));
    }

    public List<Question> chapter(int number) {
        List<Question> group = new ArrayList<>();
        for (Question q : questions) {
            if (q.chapter.equals("第" + number + "站")) { group.add(q); }
        }
        return group;
    }

    public List<Question> mistakes() {
        List<Question> retry = new ArrayList<>();
        for (Question q : questions) {
            if ("retry".equals(data.getProperty("q." + q.id))) { retry.add(q); }
        }
        return retry;
    }

    public int mastered(List<Question> group) {
        int total = 0;
        for (Question q : group) {
            if ("ok".equals(data.getProperty("q." + q.id))) { total++; }
        }
        return total;
    }

    public GameSession resume() { return active; }
    public void position(int area, int x, int y) {
        if (active != null) {
            data.setProperty("run.area", Integer.toString(area));
            data.setProperty("run.x", Integer.toString(x));
            data.setProperty("run.y", Integer.toString(y));
        }
    }
    public int area() { return count("run.area"); }
    public int x() { return count("run.x"); }
    public int y() { return count("run.y"); }
    public int best() { return count("best"); }
    public boolean hasAlbum() { return count("album") == 1; }
    public int games() { return count("games"); }
    public int wins() { return count("wins"); }
    public int answered() { return count("answered"); }
    public int correct() { return count("correct"); }
    public String notice() { return notice; }
}
