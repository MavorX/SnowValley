package snowvalley.console;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import snowvalley.core.GameMap;
import snowvalley.core.GameSession;
import snowvalley.core.GameSession.Mode;
import snowvalley.core.GameSession.Phase;
import snowvalley.core.Player;
import snowvalley.core.PostRoute;
import snowvalley.core.PostRoute.Stop;
import snowvalley.core.Question;
import snowvalley.core.QuestionBank;
import snowvalley.core.Quiz;
import snowvalley.core.RandomEvent;
import snowvalley.core.Score;
import snowvalley.world.Region;

/** 纯文本入口。所有输入按行读取，EOF 也可以正常离开游戏。 */
public final class ConsoleGame {
    private final BufferedReader in;
    private final PrintWriter out;
    private final QuestionBank bank;
    private final Random random;
    private GameSession game;
    private boolean running = true;

    public ConsoleGame(BufferedReader in, PrintWriter out, QuestionBank bank, Random random) {
        this.in = in;
        this.out = out;
        this.bank = bank;
        this.random = random;
    }

    public static void main(String[] args) {
        Charset charset = Charset.defaultCharset();
        ConsoleGame console = new ConsoleGame(new BufferedReader(new InputStreamReader(System.in, charset)),
                new PrintWriter(System.out, true), QuestionBank.load(), new Random());
        console.run();
    }

    public void run() {
        out.println("   *   雪谷寻星   *   平安夜的最后一封信");
        for (String warning : bank.warnings()) {
            out.println("题库提示：" + warning);
        }
        while (running) {
            if (game == null) {
                menu();
            } else if (game.phase() == Phase.EXPLORE) {
                explore();
            } else if (game.phase() == Phase.QUESTION) {
                answer();
            } else if (game.phase() == Phase.FEEDBACK) {
                feedback();
            } else if (game.phase() == Phase.LETTER) {
                readLetter();
            } else if (game.phase() == Phase.RELAY) {
                signalLamps();
            } else if (game.phase() == Phase.LOCK) {
                lightTower();
            } else {
                settlement();
            }
        }
        out.println("雪橇已停好，下次再见！");
        out.flush();
    }

    private String read(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line != null) {
                return line.trim();
            }
        } catch (IOException ex) {
            out.println("输入中断，已安全退出。");
        }
        running = false;
        return "";
    }

    private void menu() {
        out.println("\n平安夜，塔灯熄了。去红邮筒取出小禾写给爸爸的信，循着邮印去冰湖。");
        out.println("1 雪谷探险    2 谜题挑战（" + bank.questions().size() + " 题）    3 玩法    0 退出");
        String choice = read("请选择 > ");
        if (!running) {
            return;
        }
        switch (choice) {
            case "1": start(Mode.ADVENTURE, bank.questions()); break;
            case "2": start(Mode.PRACTICE, bank.questions()); break;
            case "3": help(); break;
            case "0": running = false; break;
            default: out.println("请输入 0、1、2 或 3。");
        }
    }

    private void start(Mode mode, List<Question> questions) {
        if (mode != Mode.ADVENTURE && questions.isEmpty()) {
            out.println("暂无可用题目。");
            return;
        }
        game = new GameSession(mode, questions, random);
    }

    private void help() {
        out.println("W/A/S/D 移动，两键可斜走（如 WD）。E 交互，R 回营补体力，H 用 2 木材或 1 宝石恢复至多 2 生命。");
        out.println("车票藏在两处积雪里。旧林找松脂或桥板。冰湖北线调灯，南线按谜语系雪旗。");
        out.println("每区还有一片合影，挖到可获护身铃。找齐三片并送达回信可看隐藏结局。");
        out.println("物资 40%，卷轴 35%，薄冰 15%，礼盒 10%。每格只可挖一次，移动免费。");
        out.println("F 侦查脚下，或输入 F B3 侦查指定地块，费用 12 金币。已知薄冰可用 2 体力安全拆除。");
        out.println("全对获得 10 金币和线索，零分损失 1 生命。礼盒铃铛可抵挡一次伤害。");
        out.println("单选 2 分，多选全对 3 分、少选无错 1 分，填空每空 2 分。仅全对计为答对。");
        out.println("1/2/3 只能前往已开放的驿站、旧林、冰湖。交回回信后可先结算，也可补齐36处。");
        out.println("积分 = 金币 + 2×探索地点数 + 25×星片 + 30×礼盒 + 5×解谜分。");
    }

    private void printStats() {
        Score score = game.score();
        if (game.mode() == Mode.ADVENTURE) {
            Player p = game.player();
            GameMap map = game.map();
            out.printf("位置 %s | 生命 %d/8 | 体力 %d/12 | 金币 %d | 木材 %d | 宝石 %d | 铃铛 %d%n",
                    p.position(), p.life(), p.energy(), p.coins(), p.wood(), p.gems(), p.bells());
            out.printf("探索 %d/36 | 星片 %d/3 | 礼盒 %d | 探险积分 %d%n",
                    map.explored(), map.stars(), p.gifts(), game.total());
        }
        out.printf(Locale.ROOT, "已答 %d | 答对 %d | 正确率 %.1f%% | 解谜得分 %d/%d%n",
                score.answered(), score.correct(), score.accuracy(), score.points(), score.possible());
    }

    private char symbol(int x, int y) {
        Player p = game.player();
        GameMap map = game.map();
        if (p.x() == x && p.y() == y) { return '@'; }
        if (!game.searching() && game.route().at(y * 6 + x)) { return '*'; }
        if (!game.route().accessible(y * 6 + x)) { return '#'; }
        if (map.isDug(x, y)) { return '.'; }
        if (map.hasVisibleStar(x, y)) { return '*'; }
        RandomEvent event = map.visibleEvent(x, y);
        return event == null ? '_' : event == RandomEvent.TRAP ? '!' : '+';
    }

    private void explore() {
        out.println("\n       A  B  C  D  E  F       圣诞雪谷");
        for (int y = 0; y < GameMap.SIZE; y++) {
            out.print("    " + (y + 1) + " ");
            for (int x = 0; x < GameMap.SIZE; x++) {
                out.print(" " + symbol(x, y) + " ");
            }
            out.println();
        }
        out.println("@ 玩家   _ 新雪   . 已挖   * 邮路目标   # 封闭   + 物资或卷轴   ! 薄冰");
        out.println("所在区域：" + Region.ALL[game.area()].name + "    1/2/3 可回到已到访的区域");
        PostRoute route = game.route();
        if (!route.delivered()) {
            int id = route.stop().id;
            String objective = game.searching() ? game.heading() : GameMap.position(id % 6, id / 6) + " " + Region.location(id);
            out.println("接下来：" + objective + " · " + game.objective());
        } else {
            out.println("回信已经送达。按 Z 结算或补齐其余地点。");
        }
        Region zone = Region.ALL[game.area()];
        for (int i = 0; i < Region.SITES; i++) {
            int id = zone.id(i);
            out.print(GameMap.position(id % 6, id / 6) + " " + zone.names[i] + (i % 4 == 3 ? "\n" : "    "));
        }
        out.println("遗失的合影 " + game.trail().photos() + "/3 · " + game.trail().photoHint(game.area()));
        printStats();
        out.println(game.message());
        Player player = game.player();
        String cocoa = player.lifeGain()==0 ? "生命已满" : player.canBrew() ?
                "消耗 "+player.cocoaCost()+"，生命 +"+player.lifeGain() : player.missingFuel();
        String camp = player.energyGain()==0 ? "体力已满" : "免费回到营地，体力 +"+player.energyGain();
        out.println("H 热可可 · "+cocoa+"   R 回营 · "+camp);
        String cmd = read("WASD 移动或斜走 / E 交互 / F 侦查 / ? 帮助 / M 菜单 / Q 退出 > ");
        if (!running) { return; }
        String target = cmd.toUpperCase(Locale.ROOT).replace(" ", "");
        if (target.matches("F[A-F][1-6]")) {
            game.scout(target.charAt(1) - 'A', target.charAt(2) - '1');
            return;
        }
        switch (cmd.toLowerCase(Locale.ROOT)) {
            case "w": game.move(0, -1); break;
            case "a": game.move(-1, 0); break;
            case "s": game.move(0, 1); break;
            case "d": game.move(1, 0); break;
            case "wa": case "aw": game.move(-1,-1); break;
            case "wd": case "dw": game.move(1,-1); break;
            case "sa": case "as": game.move(-1,1); break;
            case "sd": case "ds": game.move(1,1); break;
            case "e": game.dig(); break;
            case "f": game.scout(game.player().x(), game.player().y()); break;
            case "r": game.rest(); break;
            case "h": game.heal(); break;
            case "1": case "2": case "3": game.travel(cmd.charAt(0) - '1'); break;
            case "z": game.finishTrip(); break;
            case "?": help(); break;
            case "m":
                if ("y".equalsIgnoreCase(read("放弃本局返回菜单？输入 Y 确认 > "))) {
                    game = null;
                }
                break;
            case "q": running = false; break;
            default: out.println("无法识别该操作，请按提示输入。");
        }
    }

    private void readLetter() {
        PostRoute route = game.route();
        out.println("\n—— " + route.heading() + " ——");
        out.println(route.letter());
        if (route.stop() == Stop.BOX) { out.println("第一条线索 · " + game.trail().ticketHint()); }
        if (!game.find().isEmpty()) { out.println(game.find()); }
        if (route.sealAward() >= 0) {
            out.println("取得星片 · 邮印为 " + PostRoute.SYMBOLS[route.sealAward()]);
        }
        if (route.stop() == Stop.RANGER || route.stop() == Stop.REPLY) {
            String prompt = route.stop() == Stop.RANGER ? "1 北线石桥 / 2 南线木桥 > " : "1 完成投递并结算 / 2 继续探索 > ";
            String choice = read(prompt);
            if ("1".equals(choice) || "2".equals(choice)) { game.accept("2".equals(choice)); }
            else if (running) { out.println("请输入 1 或 2。"); }
        } else {
            read("回车 · " + route.forward() + " > ");
            if (running) { game.accept(false); }
        }
    }

    private void signalLamps() {
        out.println("船库引灯 · 每次切换选中的灯和相邻的灯，让三盏灯全部亮起。");
        for (int i = 0; i < 3; i++) { out.print((i+1) + (game.lamps().lit(i) ? " 亮    " : " 灭    ")); }
        String value = read("拨灯 1/2/3，R 复位，Q 退出 > ");
        if (!running) { return; }
        if (value.matches("[123]")) { game.switchLamp(value.charAt(0) - '1'); }
        else if ("r".equalsIgnoreCase(value)) { game.resetLamps(); }
        else if ("q".equalsIgnoreCase(value)) { running = false; }
        else { out.println("请选择 1、2 或 3。"); }
    }

    private void lightTower() {
        out.println("塔门有三个空槽。按驿站、旧林、冰湖的次序放入邮印。");
        for (int i = 0; i < 3; i++) {
            out.println(Region.ALL[i].name + " · " + game.route().markName(i));
        }
        String input = read("1 松枝，2 铜铃，3 雪花。输入三个数字，Q 退出 > ");
        if (!running) { return; }
        if ("q".equalsIgnoreCase(input)) { running = false; return; }
        if (!input.matches("[123]{3}")) { out.println("需输入三位数字。"); return; }
        StringBuilder order = new StringBuilder();
        for (char c : input.toCharArray()) { order.append(c - '1'); }
        if (!game.lightTower(order.toString())) { out.println(game.message()); }
    }

    private void answer() {
        Question q = game.question();
        out.printf("%n[卷轴 %s · %s · %s · %d 分]%n", q.id, q.chapter, q.sourceNumber(), q.maxPoints());
        out.println(q.text);
        for (int i = 0; i < q.options.size(); i++) {
            out.println((char) ('A' + i) + ". " + q.options.get(i));
        }
        if (!game.message().isEmpty()) {
            out.println(game.message());
        }
        String hint = q.type == Question.Type.FILL ? "多空用分号隔开"
                : q.type == Question.Type.SINGLE ? "单选 A-D" : "多选如 ACD";
        String value = read(hint + "，? 表示不会，/menu 回菜单 > ");
        if (!running) { return; }
        if ("/menu".equalsIgnoreCase(value)) {
            if ("y".equalsIgnoreCase(read("放弃本轮？输入 Y 确认 > "))) {
                game = null;
            }
        } else {
            game.submit(value);
        }
    }

    private void feedback() {
        Quiz.Result result = game.lastAnswer();
        out.printf("%s，得分 %d/%d。你的答案：%s。标准答案：%s%n", result.verdict(),
                result.points, result.question.maxPoints(), result.input, result.question.displayAnswer());
        out.println("解析：" + result.question.explanation);
        out.println(game.message());
        printStats();
        game.continueAfterAnswer();
    }

    private void settlement() {
        boolean adventure = game.mode() == Mode.ADVENTURE;
        out.println("\n=========== 本轮结算 ===========");
        out.println(adventure ? (game.won() ? "塔灯亮了两下，回信已送达！" : "生命耗尽，雪橇送你回家。") : "挑战结束");
        out.println(game.message());
        if (game.won() && game.trail().photos() == 3) {
            out.println("遗失的合影 · 去年的栗子，一人一半。今年也要一起过圣诞。");
        }
        printStats();
        List<Question> mistakes = game.score().mistakes();
        if (!mistakes.isEmpty()) {
            out.print("待巩固题号：");
            for (Question q : mistakes) { out.print(q.id + " "); }
            out.println();
        }
        String choice = read("1 重新开始 / 2 重试谜题 / 3 主菜单 / 0 退出 > ");
        if (!running) { return; }
        switch (choice) {
            case "1": start(adventure ? Mode.ADVENTURE : Mode.PRACTICE, bank.questions()); break;
            case "2": start(Mode.REVIEW, mistakes); break;
            case "3": game = null; break;
            case "0": running = false; break;
            default: out.println("请选择有效的菜单序号。");
        }
    }
}
