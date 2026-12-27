package snowvalley.core;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import snowvalley.console.ConsoleGame;
import snowvalley.core.GameSession.Mode;
import snowvalley.core.GameSession.Phase;

/** 不依赖第三方库的回归测试。使用固定种子，失败时直接报告检查项。 */
public final class RegressionTest {
    private static int checks;

    private static void check(boolean condition, String name) {
        checks++;
        if (!condition) {
            throw new AssertionError(name);
        }
    }

    public static void main(String[] args) {
        QuestionBank bank = QuestionBank.load();
        List<Question> questions = bank.questions();
        check(bank.warnings().isEmpty(), "题库诊断 " + bank.warnings());
        check(questions.size() == 40, "40 道雪谷谜题");
        testQuestions(questions);
        testInvalidBank();
        testDistribution();
        testScouting(questions);
        testSupplies(questions);
        testSession(questions);
        testConsole(bank);
        System.out.println("PASS  " + checks + " checks");
    }

    private static void testSupplies(List<Question> questions) {
        GameSession g=new GameSession(Mode.ADVENTURE,questions,new Random(80));
        Player p=g.player();
        g.move(1,1);
        check(p.position().equals("B2"),"对角移动");
        g.rest();
        check(p.position().equals("B2") && p.energyGain()==0,"满体力时不传送");
        p.hurt(2);
        p.addCoins(11);
        g.heal();
        check(!p.canBrew() && p.life()==6 && p.coins()==11,"无材料不应扣费或改变生命");
        p.addWood(2);
        p.addGem();
        check(p.canBrew() && p.lifeGain()==2 && p.cocoaCost().contains("木材"),"补给预览");
        g.heal();
        check(p.life()==8 && p.wood()==0 && p.gems()==1,"扣除预览中的材料");
        g.heal();
        check(p.gems()==1 && !p.canBrew(),"满生命不浪费宝石");
        p.hurt(1);
        check(p.lifeGain()==1 && p.cocoaCost().contains("宝石"),"少一点只补一点");
        g.heal();
        p.spendEnergy(4);
        check(p.life()==8 && p.gems()==0 && p.energyGain()==4,"宝石和体力预览");
        g.rest();
        check(p.energy()==12 && p.position().equals("A1") && p.coins()==11,"回营补满且免费");
    }

    private static void testQuestions(List<Question> questions) {
        int[] counts = new int[3];
        int[] points = new int[3];
        int blanks = 0;
        for (Question q : questions) {
            counts[q.type.ordinal()]++;
            points[Integer.parseInt(q.chapter.substring(1, 2)) - 1] += q.maxPoints();
            blanks += q.blanks();
            check(Quiz.grade(q, q.answer).correct(), "标准答案 " + q.id);
            check(!Quiz.grade(q, " ").valid(), "空输入 " + q.id);
            check(Quiz.grade(q, "?").points == 0, "不会 " + q.id);
        }
        check(Arrays.equals(counts, new int[] {20, 10, 10}), "题型数量");
        check(Arrays.equals(points, new int[] {31, 35, 34}), "各站分数");
        check(blanks == 15, "填空数量");
        Question single = questions.get(0);
        check(Quiz.grade(single, "ｄ").correct(), "全角小写字母");
        check(!Quiz.grade(single, "AD").valid(), "单选输入多项");
        Question multiple = questions.get(20);
        check(Quiz.grade(multiple, "d, b，a").points == 3, "多选乱序");
        check(Quiz.grade(multiple, "AD").points == 1, "少选且无错选");
        check(Quiz.grade(multiple, "ABC").points == 0, "含错选");
        check(!Quiz.grade(multiple, "AABD").valid(), "重复选项");
        check(!Quiz.grade(multiple, "E").valid(), "选项越界");
        check(Quiz.grade(questions.get(30), "三；?").points == 2, "单空给分");
        check(!Quiz.grade(questions.get(30), "3").valid(), "空数不符");
        check(Quiz.grade(questions.get(34), "西边；东边").correct(), "方位的替代写法");
        check(Quiz.grade(questions.get(39), "ｃ|ａ").correct(), "全角字母不区分大小写");
        System.out.println("BANK  20 single, 10 multiple, 15 blanks / 10 fill, 31+35+34 = 100");
    }

    private static void testInvalidBank() {
        check(QuestionBank.read(null).questions().isEmpty(), "缺失题库");
        String row = "01\t单选\t1\t第1站\t题干\t甲\t乙\t丙\t丁\tA\t\t说明\t已核对\n";
        String data = row + row + row.replace("已核对", "待核对答案") + row.replace("题干", "")
                + row.replace("\tA\t", "\t\t") + row.replace("乙", "待补充") + "残行\n";
        QuestionBank bank = QuestionBank.read(new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)));
        check(bank.questions().size() == 1 && bank.warnings().size() == 6, "只保留已核对且不重复的完整题");
        boolean fallback = false;
        for (int seed = 0; seed < 100 && !fallback; seed++) {
            GameSession game = new GameSession(Mode.ADVENTURE, Collections.<Question>emptyList(), new Random(seed));
            game.digAt(2);
            if (game.lastEvent() == RandomEvent.SCROLL) {
                fallback = game.player().coins() == 5 && game.score().answered() == 0
                        && game.phase() == Phase.EXPLORE;
            }
        }
        check(fallback, "空题库的卷轴转为补给");
    }

    private static void testDistribution() {
        int[] counts = new int[RandomEvent.values().length];
        for (int i = 0; i < 100; i++) {
            counts[RandomEvent.fromRoll(i).ordinal()]++;
        }
        check(Arrays.equals(counts, new int[] {18, 12, 10, 35, 15, 10}), "精确概率区间");
        System.out.println("ROLL  [0,100) = " + Arrays.toString(counts));
        Player player = new Player();
        player.openGift();
        player.hurt(2);
        check(player.bells() == 0 && player.life() == Player.MAX_LIFE, "铃铛抵伤");
        player.hurt(2);
        player.addWood(2);
        player.heal();
        check(player.wood() == 0 && player.life() == Player.MAX_LIFE, "木材换可可");
        player.hurt(1);
        player.addGem();
        player.heal();
        check(player.gems() == 0 && player.life() == Player.MAX_LIFE, "宝石换可可且不溢出");
        player.takeCoins(200);
        player.spendEnergy(200);
        player.hurt(200);
        check(player.coins() == 0 && player.energy() == 0 && player.life() == 0, "数值下界");
    }

    private static void testScouting(List<Question> questions) {
        int traps = 0;
        for (int seed = 0; seed < 80; seed++) {
            GameSession game = new GameSession(Mode.ADVENTURE, questions, new Random(seed));
            check(game.energyCost(0)==0 && game.energyCost(2)==1 && game.energyCost(15)==-1,
                    "取信不耗体力，未知积雪耗一点，未开通地点不可操作");
            check(!game.scout(2, 0), "金币不足不能揭示地点");
            game.player().addCoins(12);
            check(game.scout(2, 0) && !game.scout(2, 0), "侦查一次");
            check(game.player().coins() == 0 && game.map().explored() == 0, "侦查不提前结算");
            if (game.map().visibleEvent(2, 0) == RandomEvent.TRAP) {
                traps++;
                check(game.energyCost(2)==2,"安全除冰预告体力消耗");
                game.player().spendEnergy(11);
                game.digAt(2);
                check(!game.map().isDug(2, 0), "体力不足不能拆除");
                game.rest();
                game.digAt(2);
                check(game.player().energy() == 10 && game.player().life() == 8, "已知薄冰安全拆除");
                check(!game.canVisit(2),"邮图隐藏已挖位置");
            }
        }
        check(traps > 0, "覆盖薄冰分支");
    }

    private static void testSession(List<Question> questions) {
        GameSession practice = new GameSession(Mode.PRACTICE, questions, new Random(1));
        practice.submit("X");
        check(practice.phase() == Phase.QUESTION && practice.score().answered() == 0, "非法输入不计分");
        for (Question q : questions) {
            practice.submit(q.answer);
            practice.submit("?");
            check(practice.phase() == Phase.FEEDBACK, "只结算一次");
            practice.continueAfterAnswer();
        }
        check(practice.phase() == Phase.END && practice.score().correct() == 40
                && practice.score().points() == 100 && practice.score().accuracy() == 100, "谜题挑战满分");

        int north = 0, south = 0, deaths = 0, all = 0, finalRolls = 0, seen = 0;
        int blocked = 0, circuits = 0, wrongFlags = 0;
        Set<String> flagOrders = new HashSet<>(), tickets = new HashSet<>();
        Set<String> codes = new HashSet<>();
        for (int seed = 0; seed < 200; seed++) {
            GameSession g = new GameSession(Mode.ADVENTURE, questions, new Random(seed));
            boolean other = seed % 2 == 1;
            String flags = "", pair = "";
            for (int i = 0; i < 12; i++) {
                if (g.trail().pickup(i).equals("雪橇票残角")) { pair += i + "/"; }
            }
            tickets.add(pair);
            boolean fail = seed >= 160;
            boolean explore = seed < 80;
            Set<String> ids = new HashSet<>();
            check(g.score().accuracy() == 0 && g.player().coins() == 0, "开局清空");
            g.move(0, -1);
            check(g.player().position().equals("A1"), "地图边界");
            check(!g.travel(2) && !g.travel(1) && g.area() == 0, "不能跳过驿站");
            g.digAt(10);
            g.digAt(32);
            check(g.map().explored() == 0 && g.phase() == Phase.EXPLORE, "提前碰雪橇或灯塔均无效");
            boolean tried = false;
            for (int step = 0; step < 260 && g.phase() != Phase.END; step++) {
                PostRoute route = g.route();
                if (g.phase() == Phase.EXPLORE) {
                    int id = route.stop().id;
                    if (route.delivered()) {
                        id = 0;
                        while (id < 36 && g.map().isDug(id % 6, id / 6)) { id++; }
                        check(id < 36, "36处应自动结算");
                        g.travel(id / 12);
                    }
                    if (g.player().energy() < 2) { g.rest(); }
                    if (!fail && g.player().life() <= 6) { g.heal(); }
                    if (route.stop() == PostRoute.Stop.FIRE || route.stop() == PostRoute.Stop.TIMBER) {
                        check(!g.travel(2), "未取得过湖工具");
                        check(!route.stoneOpen() && !route.woodOpen(), "没有开桥之前河道阻断");
                    }
                    if (route.stop() == PostRoute.Stop.ARCH) {
                        check(route.stoneOpen() && !route.woodOpen(), "北线只开石桥");
                    }
                    if (route.stop() == PostRoute.Stop.MIRROR) {
                        check(!route.stoneOpen() && route.woodOpen(), "南线只开木桥");
                    }
                    if (g.area() == 2 && !route.towerOpen()) {
                        int old = g.map().explored();
                        g.digAt(32);
                        check(g.phase() == Phase.EXPLORE && g.map().explored() == old, "不能提前送信");
                    }
                    if (route.stop() == PostRoute.Stop.TIMBER && seed % 4 == 1) {
                        g.player().addWood(2);
                    }
                    if (!route.delivered()) {
                        if (route.onIce()) {
                            for (int otherFlag : new int[]{28,30,34}) {
                                if (otherFlag!=id) { TravelChecks.checkBlocked(g, otherFlag); wrongFlags++; }
                            }
                        }
                        if (!g.obstruction(id).isEmpty()) {
                            TravelChecks.checkBlocked(g, id);
                            blocked++;
                        }
                        id = TravelChecks.nextSite(g);
                    }
                    boolean done = g.map().isDug(id % 6, id / 6);
                    int energy = g.player().energy();
                    int money = g.player().coins();
                    RandomEvent hint = g.map().visibleEvent(id % 6, id / 6);
                    g.digAt(id);
                    if (done) {
                        check(energy == g.player().energy() && money == g.player().coins(), "重试验卷不重复付费");
                    } else if (hint != null && g.lastEvent() != null) {
                        check(g.lastEvent() == hint, "线索必须兑现");
                        seen++;
                    }
                    if (g.map().explored() == 36 && g.phase() == Phase.QUESTION) { finalRolls++; }
                } else if (g.phase() == Phase.QUESTION) {
                    check(ids.add(g.question().id), "题目不重复");
                    boolean incorrect = fail || (seed % 5 == 0 && !tried);
                    g.submit(incorrect ? "?" : g.question().answer);
                    tried = true;
                } else if (g.phase() == Phase.FEEDBACK) {
                    g.continueAfterAnswer();
                } else if (g.phase() == Phase.LETTER) {
                    if (route.onIce()) { flags += route.stop().id; }
                    if (route.stop() == PostRoute.Stop.CLOCK) { check(g.trail().tickets() == 2, "过钟楼需整票"); }
                    g.accept(route.stop() == PostRoute.Stop.RANGER ? other
                            : route.stop() == PostRoute.Stop.REPLY && explore);
                } else if (g.phase() == Phase.RELAY) {
                    if (g.lamps().moves() == 0) {
                        check(!g.switchLamp(-1) && !g.switchLamp(3), "拒绝无效灯号");
                        check(!g.route().pierOpen(), "调灯完成前不能跨湖");
                        g.switchLamp(0);
                        g.resetLamps();
                        check(g.lamps().moves() == 0, "复位灯组");
                        circuits++;
                    }
                    check(g.switchLamp(TravelChecks.lightSwitch(g)), "拨动引灯");
                } else if (g.phase() == Phase.LOCK) {
                    if (other) { flagOrders.add(flags); }
                    check(!g.lightTower("000") && !route.lit(), "错误邮印不能点灯");
                    String answer = "" + route.mark(0) + route.mark(1) + route.mark(2);
                    codes.add(answer);
                    check(g.lightTower(answer) && route.lit(), "按邮路顺序点灯");
                }
            }
            check(g.phase() == Phase.END, "不能卡在某一阶段");
            if (!g.won()) {
                deaths++;
                check(g.player().life() == 0, "失败结算条件");
            } else {
                if (other) { south++; } else { north++; }
                check(g.map().stars() == 3 && g.route().lit() && g.route().delivered(), "必须送回回信");
                if (explore) {
                    all++;
                    check(g.map().explored() == 36 && g.trail().photos()==3, "全探索收齐合影");
                }
            }
            check(g.score().answered() == ids.size(), "有效提交计数");
        }
        check(flagOrders.size()==6 && tickets.size()==4 && blocked>0 && wrongFlags>0 && circuits>0, "解谜组合覆盖");
        System.out.printf("TRAIL PASS  4 ticket pairs, 6 flag orders, %d missing-material blocks, %d wrong flags, %d circuits%n",
                blocked, wrongFlags, circuits);
        check(codes.size() == 6 && north > 0 && south > 0 && deaths > 0 && seen > 0 && finalRolls > 0, "通路覆盖");
        System.out.printf("STORY  200 games: north=%d south=%d loss=%d all36=%d finalScroll=%d clues=%d seals=%d%n",
                north, south, deaths, all, finalRolls, seen, codes.size());
    }

    private static void testConsole(QuestionBank bank) {
        StringBuilder input = new StringBuilder("非法\n2\nX\n");
        for (Question q : bank.questions()) {
            input.append(q.id.equals("01") ? "A" : q.answer).append('\n');
        }
        input.append("2\nD\n3\n1\nr\nm\ny\n0\n");
        StringWriter log = new StringWriter();
        ConsoleGame console = new ConsoleGame(new BufferedReader(new StringReader(input.toString())),
                new PrintWriter(log), bank, new Random(66));
        console.run();
        String output = log.toString();
        check(output.contains("已答 40 | 答对 39 | 正确率 97.5% | 解谜得分 98/100"), "谜题挑战一次答错");
        check(output.contains("已答 1 | 答对 1 | 正确率 100.0% | 解谜得分 2/2"), "重试谜题独立计分");
        check(output.contains("雪橇已停好") && output.contains("位置 A1"), "开始、返回和退出");
        System.out.println("TEXT  98/100 -> review 2/2 -> menu -> adventure -> quit");
    }
}
