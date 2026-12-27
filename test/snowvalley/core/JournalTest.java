package snowvalley.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import snowvalley.core.GameSession.Phase;

/** 独立目录中测试续玩和待解列表，绝不使用玩家的存档。 */
public final class JournalTest {
    private static int snapshots;
    private static int prompts;
    private static int feedback;
    private static int surveys;
    private static int letters;
    private static int locks;

    public static void main(String[] args) throws IOException {
        List<Question> bank = QuestionBank.load().questions();
        Path path = Files.createTempFile(Paths.get("."), "snow-test-", ".properties");
        try {
            for (int seed = 0; seed < 8; seed++) {
                play(bank, path, seed);
            }
            rapidSaves(bank,path);
            legacyClue(bank, path);
            testDamage(bank, path);
            require(prompts > 0 && prompts == feedback && surveys > 0, "未覆盖卷轴或侦查分支");
            require(letters > 60 && locks == 8, "应覆盖全部信件与灯塔");
            System.out.printf("JOURNAL PASS  %d restores, %d questions, %d feedback, %d surveys, %d letters, %d locks%n",
                    snapshots, prompts, feedback, surveys, letters, locks);
        } finally {
            Files.deleteIfExists(path);
        }
    }

    private static void play(List<Question> bank, Path path, long seed) {
        try (Journal journal = new Journal(bank, path)) {
            GameSession game = journal.startAdventure(seed);
            int games = journal.games();
            boolean retried = false;
            for (int step = 0; step < 200; step++) {
                restoreAndCheck(bank, path, journal, game);
                switch (game.phase()) {
                    case EXPLORE:
                        if (game.player().energy() < 2) { game.rest(); }
                        if (game.player().life() < 6) { game.heal(); }
                        int id = TravelChecks.nextSite(game);
                        if (game.route().delivered()) {
                            for (int i = 0; i < GameMap.TOTAL; i++) {
                                if (!game.map().isDug(i % 6, i / 6)) { id = i; break; }
                            }
                            require(id != -1 && game.travel(id / 12), "交信后可返回各区");
                        }
                        if (id % 4 == 0 && game.scout(id % 6, id / 6)) { surveys++; }
                        game.digAt(id);
                        break;
                    case QUESTION:
                        prompts++;
                        boolean miss = game.needsPass() && !retried;
                        game.submit(miss ? "?" : game.question().answer);
                        if (miss) { retried = true; }
                        journal.record(game.lastAnswer());
                        break;
                    case FEEDBACK:
                        feedback++;
                        game.continueAfterAnswer();
                        break;
                    case LETTER:
                        letters++;
                        PostRoute.Stop at = game.route().stop();
                        game.accept(at == PostRoute.Stop.RANGER ? seed % 2 == 1
                                : at == PostRoute.Stop.REPLY && seed % 4 < 2);
                        break;
                    case RELAY:
                        game.switchLamp(TravelChecks.lightSwitch(game));
                        break;
                    case LOCK:
                        locks++;
                        require(!game.lightTower("000"), "不能以重复印记点灯");
                        String code = "" + game.route().mark(0) + game.route().mark(1) + game.route().mark(2);
                        require(game.lightTower(code), "根据邮印点灯");
                        break;
                    default: throw new AssertionError("意外状态");
                }
                if (game.phase() == Phase.END) {
                    journal.save(game);
                    journal.save(game);
                    try (Journal after = new Journal(bank, path)) {
                        require(after.resume() == null && after.games() == games + 1, "结算重复记账");
                    }
                    require(game.won() && (seed % 4 >= 2 || game.map().explored() == 36), "通关或全图探索失败");
                    return;
                }
            }
            throw new AssertionError("未进入结算");
        }
    }

    private static void restoreAndCheck(List<Question> bank, Path path, Journal journal, GameSession game) {
        journal.position(game.area(),400 + snapshots,310);
        game.map().observe(snapshots % 36);
        journal.save(game);
        try (Journal reopened = new Journal(bank, path)) {
            GameSession copy = reopened.resume();
            require(reopened.area() == game.area() && reopened.x() == 400 + snapshots && reopened.y() == 310,
                    "保存并恢复场景坐标");
            snapshots++;
            require(copy != null && copy.phase() == game.phase(), "第 " + snapshots
                    + " 次恢复失败，预期 " + game.phase() + "，实际 "
                    + (copy == null ? "空记录" : copy.phase()) + " " + journal.notice() + reopened.notice());
            require(journal.correct() == reopened.correct() && journal.answered() == reopened.answered()
                    && journal.mistakes().equals(reopened.mistakes()), "恢复时不可重复记分");
            require(game.map().surveyed()==copy.map().surveyed(), "邮图中的回访记录不可丢失");
            require(game.trail().tickets()==copy.trail().tickets() && game.trail().photos()==copy.trail().photos()
                    && game.trail().boards()==copy.trail().boards() && game.route().knots()==copy.route().knots(), "寻物进度");
            for (int i=0;i<3;i++) { require(game.lamps().lit(i)==copy.lamps().lit(i), "保存拨灯状态"); }
            Player a = game.player(), b = copy.player();
            require(a.life() == b.life() && a.energy() == b.energy() && a.position().equals(b.position()),
                    "恢复生命、体力和位置");
            require(a.gifts() == b.gifts() && a.coins() == b.coins() && a.wood() == b.wood()
                    && a.gems() == b.gems() && a.bells() == b.bells(), "恢复物资");
            require(game.total() == copy.total() && game.score().answered() == copy.score().answered()
                    && game.score().points() == copy.score().points(), "恢复当局分数");
            require(game.question() == copy.question() && game.needsPass() == copy.needsPass(), "恢复原问题");
            require(game.area() == copy.area() && game.route().stop() == copy.route().stop()
                    && game.route().way() == copy.route().way() && game.route().lit() == copy.route().lit()
                    && game.route().acquired() == copy.route().acquired(), "恢复邮路分支与灯塔状态");
            for (int i = 0; i < 3; i++) {
                require(game.route().mark(i) == copy.route().mark(i), "恢复本局随机邮印");
            }
            for (int y = 0; y < GameMap.SIZE; y++) {
                for (int x = 0; x < GameMap.SIZE; x++) {
                    require(game.map().visibleEvent(x, y) == copy.map().visibleEvent(x, y)
                            && game.map().isDug(x, y) == copy.map().isDug(x, y)
                            && game.map().hasVisibleStar(x, y) == copy.map().hasVisibleStar(x, y),
                            "恢复地块与线索");
                }
            }
        }
    }

    private static void rapidSaves(List<Question> bank, Path path) {
        try (Journal journal=new Journal(bank,path)) {
            journal.backgroundSaves();
            GameSession game=journal.startAdventure(234);
            game.digAt(0);
            game.accept(false);
            for (int i=1;i<=150;i++) {
                journal.position(0,680+i,791);
                journal.save(game);
            }
        }
        try (Journal latest=new Journal(bank,path)) {
            require(latest.resume()!=null && latest.resume().route().stop()==PostRoute.Stop.CLOCK,
                    "立即退出仍能恢复取信进度");
            require(latest.x()==830 && latest.y()==791,"应保留最后一次位置，不能由旧存档覆盖");
        }
        System.out.println("SAVE PASS  150 queued snapshots and immediate close");
    }

    /** 旧版种子 2 在钟楼获得了雪人旁的卷轴线索。新开放的雪橇位不能抢走这条线索。 */
    private static void legacyClue(List<Question> bank, Path path) throws IOException {
        try (Journal original = new Journal(bank, path)) { original.startAdventure(2); }
        java.util.Properties sample = new java.util.Properties();
        try (java.io.InputStream in = Files.newInputStream(path)) { sample.load(in); }
        sample.remove("run.legacy");
        // 种子 2 在钟楼抽到第 24 号卷轴，作答指令 A 后接选项 BC。
        String[] log = {"@00", "I", "L0", "@10", "D", "ABC"};
        sample.setProperty("run.size", String.valueOf(log.length));
        for (int i=0; i<log.length; i++) { sample.setProperty("run."+i, log[i]); }
        try (java.io.OutputStream out = Files.newOutputStream(path)) { sample.store(out, "Legacy trip"); }
        try (Journal upgraded = new Journal(bank, path)) {
            GameSession game = upgraded.resume();
            require(game != null && game.phase()==Phase.FEEDBACK && game.total()==27, "旧版反馈页进度");
            require(game.map().visibleEvent(2,0)==RandomEvent.SCROLL, "旧线索应保留在雪人旁");
            game.continueAfterAnswer();
            game.accept(false);
            upgraded.save(game);
        }
        try (Journal again = new Journal(bank, path)) {
            require(again.resume()!=null && again.resume().route().stop()==PostRoute.Stop.SLEIGH
                    && again.resume().map().visibleEvent(2,0)==RandomEvent.SCROLL, "升级后再次读档");
        }
    }

    private static void testDamage(List<Question> bank, Path path) throws IOException {
        try (Journal journal = new Journal(bank, path)) {
            journal.startAdventure(123);
            Files.write(path, "\nrun.size=1\nrun.0=@99\n".getBytes(StandardCharsets.US_ASCII),
                    java.nio.file.StandardOpenOption.APPEND);
            try (Journal reopened = new Journal(bank, path)) {
                require(reopened.resume() == null && !reopened.notice().isEmpty(), "异常坐标应拒绝加载");
                require(reopened.answered() == journal.answered(), "存档异常时保留解谜手记");
                reopened.startAdventure(321);
            }
        }
        try (Journal changed = new Journal(bank.subList(1, bank.size()), path)) {
            require(changed.resume() == null, "更换题库不能套用旧的抽题顺序");
        }
    }

    private static void require(boolean condition, String name) {
        if (!condition) { throw new AssertionError(name); }
    }
}
