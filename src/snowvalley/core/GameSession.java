package snowvalley.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import snowvalley.core.PostRoute.Stop;

/** 一局游戏的唯一规则入口，控制台和图形界面都不能绕过邮路条件。 */
public final class GameSession {
    public static final int SCOUT_COST = 12;
    public enum Mode { ADVENTURE, PRACTICE, REVIEW }
    public enum Phase { EXPLORE, QUESTION, FEEDBACK, LETTER, RELAY, LOCK, END }

    private final Mode mode;
    private final Random random;
    private final Player player = new Player();
    private final GameMap map;
    private final PostRoute route;
    private final TreasureTrail trail;
    private final SignalLamps lamps;
    private boolean replayingOriginal;
    private final Score score = new Score();
    private final List<Question> deck;
    private final List<String> history = new ArrayList<>();
    private int next;
    private int area;
    private Phase phase;
    private Question current;
    private Quiz.Result lastAnswer;
    private String message = "";
    private String find = "";
    private RandomEvent lastEvent;
    private boolean onRoute;
    private boolean needsPass;

    public GameSession(Mode mode, List<Question> questions, Random random) {
        this.mode = mode;
        this.random = random;
        map = new GameMap(random);
        Random layout = map.layoutRandom();
        trail = new TreasureTrail(map, layout);
        lamps = new SignalLamps(trail.lampStart());
        route = new PostRoute(random, layout);
        deck = new ArrayList<>(questions);
        if (mode == Mode.ADVENTURE) {
            Collections.shuffle(deck, random);
            phase = Phase.EXPLORE;
            message = deck.isEmpty() ? "题库不可用，使用纸质路单，普通卷轴改为补给。" : objective();
        } else {
            nextQuestion();
        }
    }

    public TreasureTrail trail() { return trail; }
    public SignalLamps lamps() { return lamps; }

    public String heading() {
        if (route.stop() == Stop.CLOCK && trail.tickets() < 2 && !map.isDug(1, 0)) {
            return "风吹散的车票  " + trail.tickets() + "/2";
        }
        if (route.stop() == Stop.TIMBER) {
            return "修桥备料  " + Math.min(2, player.wood() + trail.boards()) + "/2";
        }
        if (route.stop() == Stop.FIRE && !trail.hasResin() && player.gems() == 0) { return "寻找引火的松脂"; }
        return route.heading();
    }

    public String objective() {
        Stop stop = route.stop();
        if (stop.buried && map.isDug(stop.id % 6, stop.id / 6) && phase == Phase.EXPLORE) {
            return "回到原地按 E 补答，不会再次消耗体力。";
        }
        if (stop == Stop.CLOCK) { return trail.ticketHint(); }
        if (stop == Stop.FIRE) {
            if (!trail.hasResin() && player.gems() < 1) { return trail.resinHint(); }
            return "带" + (trail.hasResin() ? "松脂" : "一颗宝石") + "去石桥左边的火盆答题引火。";
        }
        if (stop == Stop.TIMBER && player.wood() < trail.woodCost()) { return trail.boardHint(); }
        if (route.onIce()) { return route.flagHint(); }
        return stop.hint;
    }

    public String obstruction(int id) {
        if (replayingOriginal) { return ""; }
        if (route.onIce() && PostRoute.flagSite(id) && !route.at(id)) {
            return route.knotted(id) ? "这面旗已系好。" : "绳子接不上，听听绳结给的提示。";
        }
        if (id < 0 || id >= GameMap.TOTAL || !route.at(id) || map.isDug(id % 6, id / 6)) { return ""; }
        if (route.stop() == Stop.CLOCK && trail.tickets() < 2) {
            return "缺 " + (2 - trail.tickets()) + " 片车票，按 M 读找票线索。";
        }
        if (route.stop() == Stop.FIRE && !trail.hasResin() && player.gems() == 0) {
            return "还缺一块松脂或一颗宝石，按 M 看线索。";
        }
        if (route.stop() == Stop.TIMBER && player.wood() < trail.woodCost()) {
            return "还缺 " + (trail.woodCost() - player.wood()) + " 块板，按 M 看西岸线索。";
        }
        return "";
    }

    public boolean searching() {
        return route.onIce() || (!route.delivered() && !obstruction(route.stop().id).isEmpty());
    }

    /** 仅用于重放升级前已经发生的操作，随后立刻恢复本版规则。 */
    void replayOriginal(boolean enabled) {
        replayingOriginal = enabled;
        route.replayOriginal(enabled);
    }

    private boolean quizRequired() {
        return route.needsQuiz() || (replayingOriginal && route.stop() == Stop.TIMBER && player.wood() < 2);
    }

    public void move(int dx, int dy) {
        if (phase != Phase.EXPLORE) { return; }
        int y = player.y() + dy;
        if (y < 0 || y / 2 != area || !player.move(dx, dy)) {
            message = "这里是本区边缘。先完成邮路，再前往下一区。";
            return;
        }
        rememberPosition();
        int x = player.x();
        int id = y * GameMap.SIZE + x;
        if (!obstruction(id).isEmpty()) {
            message = obstruction(id);
        } else if (route.at(id)) {
            message = "邮路地点 · " + route.stop().action;
        } else if (!route.accessible(id)) {
            message = route.barrier(area);
        } else if (map.isDug(x, y)) {
            message = "这里已经挖过了。";
        } else {
            RandomEvent hint = map.visibleEvent(x, y);
            message = hint == null ? "脚下是新雪。" : "已发现" + hint.label + "。";
        }
    }

    private void rememberPosition() {
        if (!history.isEmpty() && history.get(history.size() - 1).startsWith("@")) {
            history.remove(history.size() - 1);
        }
        history.add("@" + player.x() + player.y());
    }

    public boolean travel(int target) {
        if (phase != Phase.EXPLORE) { return false; }
        if (!route.visited(target)) {
            message = route.barrier(target);
            return false;
        }
        if (target != area) {
            history.add("V" + target);
            changeArea(target);
        }
        return true;
    }

    private void changeArea(int destination) {
        area = destination;
        player.camp(area);
        message = objective();
    }

    /** 只有图形角色真正到达地标后才由 Expedition 调用。 */
    public void digAt(int id) {
        if (phase != Phase.EXPLORE) { return; }
        lastEvent = null;
        if (id < 0 || id >= GameMap.TOTAL || id / 12 != area || !route.accessible(id)) {
            message = route.barrier(area);
            return;
        }
        int x = id % GameMap.SIZE, y = id / GameMap.SIZE;
        while (player.x() != x) { player.move(Integer.signum(x - player.x()), 0); }
        while (player.y() != y) { player.move(0, Integer.signum(y - player.y())); }
        rememberPosition();
        dig();
    }

    public void dig() {
        if (phase != Phase.EXPLORE) { return; }
        int x = player.x(), y = player.y(), id = y * GameMap.SIZE + x;
        onRoute = route.at(id);
        needsPass = false;
        lastEvent = null;
        find = "";
        if (id / 12 != area || !route.accessible(id)) {
            message = route.barrier(area);
            return;
        }
        String blocked = obstruction(id);
        if (!blocked.isEmpty()) {
            message = blocked;
            return;
        }
        if (onRoute && !route.stop().buried) {
            history.add("I");
            phase = route.stop() == Stop.BEACON ? Phase.LOCK : Phase.LETTER;
            message = "";
            return;
        }
        // 未通过的关卡可以再验卷，不会再掷事件、重复扣体力或发放战利品。
        if (onRoute && map.isDug(x, y)) {
            history.add("T");
            needsPass = quizRequired();
            if (needsPass && !deck.isEmpty()) { nextQuestion(); }
            else { phase = Phase.LETTER; }
            return;
        }
        Digging.Outcome outcome = Digging.dig(map, player, random);
        lastEvent = outcome.event;
        message = outcome.message;
        if (lastEvent == null) { return; }
        history.add("D");
        if (!replayingOriginal && player.life() > 0 && !trail.pickup(id).isEmpty()) {
            if (trail.isPhoto(id)) { player.addBell(); }
            message = trail.discovery(id) + "。 " + message;
        }
        find = message;
        if (player.life() == 0) { phase = Phase.END; return; }
        needsPass = onRoute && quizRequired();
        if ((lastEvent == RandomEvent.SCROLL || needsPass) && (next < deck.size() || (needsPass && !deck.isEmpty()))) {
            nextQuestion();
            return;
        }
        if (lastEvent == RandomEvent.SCROLL) {
            player.addCoins(5);
            find = message = message.replace("找到了一张题目卷轴。", "暂无新题，卷轴换得 5 枚金币。");
        }
        if (needsPass && deck.isEmpty()) { find += "无可核对题目，按纸质路单放行。"; }
        finishLocation();
    }

    /** 只有在当前地点完成本段剧情之后，才会交付信物并开放下一段路。 */
    public void accept(boolean alternative) {
        if (phase != Phase.LETTER) { return; }
        Stop previous = route.stop();
        history.add(alternative ? "L1" : "L0");
        if (previous == Stop.TIMBER) { player.repairBridge(replayingOriginal ? 2 : trail.woodCost()); }
        if (previous == Stop.FIRE && !replayingOriginal && !trail.hasResin()) { player.lightBrazier(); }
        if (route.sealAward() >= 0) { map.awardStar(previous.id); }
        route.advance(alternative);
        phase = Phase.EXPLORE;
        if (previous == Stop.SLEIGH) { changeArea(1); }
        if (previous == Stop.ARCH || previous == Stop.MIRROR) { changeArea(2); }
        if (previous == Stop.BEACON) { changeArea(0); }
        onRoute = false;
        needsPass = false;
        message = objective();
        if (previous == Stop.REPLY && !alternative) { finishTrip(); }
    }

    public boolean switchLamp(int index) {
        if (phase != Phase.RELAY || index < 0 || index > 2) { return false; }
        lamps.flip(index);
        history.add("K" + index);
        if (lamps.aligned()) {
            phase = Phase.LETTER;
            message = "三盏灯都亮了，冰上的光路通向木栈桥。";
        }
        return true;
    }

    public void resetLamps() {
        if (phase != Phase.RELAY || lamps.moves() == 0) { return; }
        lamps.reset();
        history.add("J");
    }

    public boolean lightTower(String order) {
        if (phase != Phase.LOCK) { return false; }
        if (!route.light(order)) {
            message = "灯芯没有接通。按驿站、旧林、冰湖的顺序，重看三枚邮印。";
            return false;
        }
        history.add("P" + order);
        phase = Phase.LETTER;
        message = "";
        return true;
    }

    public void finishTrip() {
        if (phase == Phase.EXPLORE && route.delivered()) {
            history.add("Z");
            phase = Phase.END;
            message = "本次投递完成。";
        }
    }

    public boolean canVisit(int id) {
        return id/12==area && route.accessible(id)
                && (route.at(id) || !map.isDug(id%GameMap.SIZE,id/GameMap.SIZE));
    }

    /** 取信、开门与补答不耗体力。侦查过的陷阱可以多花一点体力安全拆除。 */
    public int energyCost(int id) {
        if (!canVisit(id) || !obstruction(id).isEmpty()) { return -1; }
        int x=id%GameMap.SIZE, y=id/GameMap.SIZE;
        if (route.at(id) && (!route.stop().buried || map.isDug(x,y))) { return 0; }
        return Digging.cost(map,x,y);
    }

    public boolean scout(int x, int y) {
        if (phase != Phase.EXPLORE || !GameMap.contains(x, y)) { return false; }
        int id = y * GameMap.SIZE + x;
        if (id / 12 != area || !route.accessible(id) || (route.at(id) && !route.stop().buried)) {
            message = "这里暂时不能侦查，金币未扣除。";
            return false;
        }
        if (map.visibleEvent(x, y) != null) {
            message = "这里的内容已知，不再收取金币。";
            return false;
        }
        if (player.coins() < SCOUT_COST) {
            message = "侦查需要 12 金币，答对卷轴也能取得线索。";
            return false;
        }
        player.takeCoins(SCOUT_COST);
        history.add("F" + x + y);
        message = "金币 −12。" + map.mark(x, y);
        if (!trail.pickup(id).isEmpty()) { message += "还有" + trail.pickup(id) + "。"; }
        return true;
    }

    public void rest() {
        if (phase == Phase.EXPLORE) {
            if (player.energyGain()==0) {
                message = "体力已满，无需回营。";
                return;
            }
            int before = player.energy();
            player.rest(area);
            history.add("R");
            message = "已回营，体力从 "+before+" 恢复到 "+player.energy()+"。";
        }
    }

    public void heal() {
        if (phase == Phase.EXPLORE) {
            int before = player.life();
            message = player.heal();
            if (before != player.life()) { history.add("H"); }
        }
    }

    private void nextQuestion() {
        if (next == deck.size()) {
            if (mode != Mode.ADVENTURE || deck.isEmpty()) {
                phase = Phase.END;
                message = deck.isEmpty() ? "暂无题目，请检查题库。" : "本轮挑战已完成。";
                return;
            }
            // 所有谜题已用完，仍需解谜过关时才开启下一轮。两轮交界不连续出同一题。
            Collections.shuffle(deck, random);
            if (deck.size() > 1 && deck.get(0) == current) { Collections.swap(deck, 0, 1); }
            next = 0;
        }
        current = deck.get(next++);
        lastAnswer = null;
        phase = Phase.QUESTION;
        message = "";
    }

    /** 非法输入只更新提示。停留在反馈页时，重复提交不会再次计分。 */
    public void submit(String input) {
        if (phase != Phase.QUESTION) { return; }
        Quiz.Result result = Quiz.grade(current, input);
        if (!result.valid()) {
            message = result.error;
            return;
        }
        score.record(result);
        lastAnswer = result;
        phase = Phase.FEEDBACK;
        message = "";
        if (mode == Mode.ADVENTURE) {
            history.add("A" + input);
            if (result.correct()) {
                player.addCoins(10);
                message = "金币 +10。" + map.revealClue(route, area);
            } else if (result.points > 0) {
                message = "保留部分得分，不扣生命。";
            } else {
                message = player.hurt(1);
            }
            if (needsPass && !result.correct() && player.life() > 0) {
                message += "还没过关，重试不再扣挖掘体力。";
            }
        }
    }

    public void continueAfterAnswer() {
        if (phase != Phase.FEEDBACK) { return; }
        if (mode == Mode.ADVENTURE) {
            history.add("C");
            if (needsPass && !lastAnswer.correct()) { onRoute = false; }
            finishLocation();
        } else {
            nextQuestion();
        }
    }

    private void finishLocation() {
        if (player.life() == 0 || (route.delivered() && map.explored() == GameMap.TOTAL)) {
            phase = Phase.END;
        } else {
            if (onRoute && route.stop() == Stop.BOATHOUSE && !replayingOriginal && !lamps.aligned()) {
                phase = Phase.RELAY;
            } else {
                phase = onRoute ? Phase.LETTER : Phase.EXPLORE;
            }
        }
    }

    public boolean won() {
        return phase == Phase.END && mode == Mode.ADVENTURE && route.delivered() && player.life() > 0;
    }

    public int total() {
        return mode == Mode.ADVENTURE ? score.adventureTotal(player, map) : score.points();
    }

    public int questionCount() { return deck.size(); }
    List<String> history() { return Collections.unmodifiableList(history); }
    public Mode mode() { return mode; }
    public Phase phase() { return phase; }
    public Player player() { return player; }
    public GameMap map() { return map; }
    public PostRoute route() { return route; }
    public int area() { return area; }
    public boolean needsPass() { return needsPass; }
    public Score score() { return score; }
    public Question question() { return current; }
    public Quiz.Result lastAnswer() { return lastAnswer; }
    public RandomEvent lastEvent() { return lastEvent; }
    public String message() { return message; }
    public String find() { return find; }
}
