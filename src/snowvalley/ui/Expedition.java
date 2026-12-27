package snowvalley.ui;

import java.awt.Point;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import snowvalley.core.GameMap;
import snowvalley.core.GameSession;
import snowvalley.core.GameSession.Phase;
import snowvalley.core.Journal;
import snowvalley.core.PostRoute.Stop;
import snowvalley.core.RandomEvent;
import snowvalley.world.Explorer;
import snowvalley.world.Region;

/** 把连续坐标与邮路的地点编号关联。切换区域、手动移动都会取消旧目的地。 */
final class Expedition {
    private static final Pattern COORDINATE = Pattern.compile("([A-F])([1-6])");
    final GameSession game;
    final Explorer player;
    final Journal journal;
    final GameAudio audio;
    WorldView view;
    private int destination = -1;
    private long nextSave;

    Expedition(GameSession game, Journal journal, GameAudio audio, long time) {
        this.game = game;
        this.journal = journal;
        this.audio = audio;
        player = new Explorer(game.area(), journal.x(), journal.y());
        player.bind(game.area(), game.route(), journal.area() != game.area());
        view = new WorldView(player);
        player.lookAround(game);
    }

    void save() {
        Point pos = player.position();
        journal.position(player.region().index, pos.x, pos.y);
        journal.save(game);
        nextSave = 0;
    }

    void stop() {
        player.stop();
        destination = -1;
        view.aim(-1);
    }

    void tick(long now, double seconds, int dx, int dy, boolean fast) {
        if (dx != 0 || dy != 0) { destination = -1; view.aim(-1); }
        boolean moving = dx != 0 || dy != 0 || player.moving();
        player.update(seconds, dx, dy, fast || destination>=0);
        view.updateCamera(1 - Math.exp(-seconds * 8.5));
        if (moving) {
            player.lookAround(game);
            nextSave = now + 540;
        }
        else if (nextSave != 0 && now > nextSave) { save(); }
        if (!player.moving() && destination >= 0) {
            // 到达的一帧只消费一次意图。手动走路、打开菜单和改点均可中断。
            int local=destination;
            destination=-1;
            view.aim(-1);
            dig(local,now);
        }
    }

    boolean travel(int area, long now) {
        stop();
        if (!game.travel(area)) {
            view.message(game.message(), now);
            return false;
        }
        player.bind(game.area(), game.route(), true);
        view = new WorldView(player);
        player.lookAround(game);
        save();
        return true;
    }

    void accept(boolean alternative, long now) {
        stop();
        Stop before = game.route().stop();
        int oldArea = game.area();
        boolean earned = game.route().sealAward() >= 0;
        game.accept(alternative);
        player.bind(game.area(), game.route(), oldArea != game.area());
        player.lookAround(game);
        if (oldArea!=game.area()) { view = new WorldView(player); }
        if (before == Stop.FIRE || before == Stop.TIMBER || before == Stop.BOATHOUSE) {
            view.repair(now);
        }

        if (earned || before == Stop.REPLY) {
            audio.play("star");
        }
        save();
    }

    /** 不需要再做决定的动作直接在雪地上完成，留在原镜头看桥和引灯的变化。 */
    boolean completeAction(long now) {
        if (game.phase()!=Phase.LETTER) { return false; }
        String headline;
        switch (game.route().stop()) {
            case FIRE:
                headline = game.trail().hasResin() ? "松脂燃起，石桥解冻" : "石桥解冻，宝石 −1";
                break;
            case TIMBER:
                int spent = Math.min(game.trail().woodCost(), game.player().wood());
                headline = spent == 0 ? "两块桥板，正好补齐" : "木桥修好，木材 −" + spent;
                break;
            case BOATHOUSE: headline="引灯亮了，沿光去栈桥"; break;
            case FLAG_ONE: case FLAG_TWO: case FLAG_THREE:
                if (game.route().lastFlag()) { return false; }
                headline = "绳结系好了  " + (game.route().knots() + 1) + "/3";
                break;
            default: return false;
        }
        String reward=game.find();
        accept(false,now);
        String tip=game.objective();
        if (!game.route().onIce() && !reward.isEmpty() && !"找到了一张题目卷轴。".equals(reward)) { tip=reward; }
        if (game.route().onIce()) { tip=game.route().stop().hint; }
        view.message(headline,tip,now);
        return true;
    }

    void goTo(Point point, long now) {
        stop();
        if (!player.go(point)) { view.message(game.route().barrier(game.area()), now); }
    }

    void walkToSite(int site, long now) {
        if (site<0 || site>=Region.SITES || game.phase()!=Phase.EXPLORE) { return; }
        stop();
        if (view.showPlaces()) { view.togglePlaces(); }
        int id = player.region().id(site);
        if (!game.canVisit(id) || !game.obstruction(id).isEmpty()) {
            boolean done=SceneSites.finished(game,id);
            String reason=SceneSites.reason(game,id);
            view.reply(site,reason,done?Art.CHECK:-2,now);
            view.message(done ? "换一处找找吧" : PictureClues.nudge(game), now);
            return;
        }
        if (game.energyCost(id)>game.player().energy()) {
            view.reply(site,"先补充体力",Art.ENERGY,now);
            view.message("点行囊或按 R 免费回营补满体力",now);
            return;
        }
        Point target = player.region().sites[site];
        if (player.position().distance(target) < 81 && player.region().visible(player.position(),target)) {
            dig(site,now);
        } else if (player.go(target)) {
            destination=site;
            view.aim(site);
        } else {
            view.reply(site,"这里还走不到", -2, now);
            view.message(game.route().barrier(game.area()),now);
        }
    }

    void interact(long now) {
        int site = player.closestSite(game, 81);
        if (site >= 0) { dig(site, now); }
        else {
            String tip = game.route().stop() == Stop.BOX ? "直接点红邮筒就能取信。" : "靠近按 E，或直接点击景物。";
            view.message(tip, now);
        }
    }

    void sniff(long now) {
        boolean cancel = player.leading() || player.moving();
        stop();
        if (cancel) { view.message("已停步。", now); return; }
        int site = player.sniff(game);
        if (site < 0) {
            String direction = player.snowDirection(game);
            String tip = direction.isEmpty() ? (game.route().delivered() ? "这一区挖完了，按 M 看看其他地方。" : game.objective())
                    : "气味从" + direction + "边传来。走近些，再按 Q 找找。";
            view.message(tip, now);
            return;
        }
        int id = player.region().id(site);
        String item = game.trail().pickup(id);
        String scent = item.isEmpty() ? "这里有埋藏物" : "有" + item + "的气味";
        String clue = game.energyCost(id)==0 ? "走过去按 E " + (game.route().stop().buried ? "补答" : game.route().stop().action) + "。"
                : scent + "，靠近后按 E 挖掘。";
        view.reply(site,"这里有发现",Art.FOX,now);
        view.message("狐狸停在" + player.region().names[site], clue, now);
        nextSave = now + 540;
    }

    void revisit(int site, long now) {
        stop();
        int id = player.region().id(site);
        if (!game.map().known(id) || !game.route().accessible(id)) {
            view.message("先走近发现这个地点，才能请狐狸带路。", now);
            return;
        }
        Point target = player.region().sites[site];
        if (player.position().distance(target) <= 75 && player.region().visible(player.position(), target)) {
            view.message("已经到达" + player.region().names[site] + "。", now);
        } else if (player.followFox(target)) {
            view.message("跟随狐狸回到" + player.region().names[site] + "。", now);
        } else {
            view.message(game.route().barrier(game.area()), now);
        }
    }

    String scout(int site, long now) {
        if (site < 0) {
            return scoutNotice("走近积雪再按 F，或按 M 右击地点侦查。",now);
        }
        stop();
        int id = player.region().id(site);
        if (game.energyCost(id)<=0) {
            return scoutNotice("这里无需侦查，前往该地点即可交互。",now);
        }
        if (game.scout(id % 6, id / 6)) {
            audio.play("coin");
            save();
        }
        return scoutNotice(named(game.message()),now);
    }

    private String scoutNotice(String info,long now) {
        view.message(info,now);
        return info;
    }

    private void dig(int site, long now) {
        stop();
        Point target = player.region().sites[site];
        if (player.position().distance(target) > 81 || !player.region().visible(player.position(),target)) {
            view.message("先走近埋藏点。", now);
            return;
        }
        int id = player.region().id(site);
        int gold=game.player().coins(), logs=game.player().wood();
        game.digAt(id);
        RandomEvent event = game.lastEvent();
        if (event != null) {
            view.dug(now);
            reward(site,id,event,gold,logs,now);
            audio.play(event == RandomEvent.GIFT ? "star" : event == RandomEvent.TRAP
                    ? "ice" : event == RandomEvent.COINS ? "coin" : "dig");
        }
        if (completeAction(now)) { return; }
        save();
        if (game.phase() == Phase.EXPLORE) {
            String title = event == null ? "" : game.trail().discovery(id);
            String result = game.message();
            if (!title.isEmpty() && result.startsWith(title + "。 ")) { result = result.substring(title.length() + 2); }
            if (title.isEmpty() && event!=null) { title=detail(id); }
            view.message(title, result, now);
        }
    }

    /** 在已经挖开的地点留下一点生活痕迹。重要线索和数值始终先显示。 */
    private String detail(int id) {
        switch (id) {
            case 2: return "小禾给雪人系了围巾";
            case 3: return "桥下还听得到流水声";
            case 4: return "小桶里冻着一片松针";
            case 5: return "篮子里有烤栗子的香气";
            case 6: return "蝴蝶结是用旧围巾打的";
            case 7: return "知更鸟也认得送信的路";
            case 8: return "鸟屋里铺着一层软草";
            case 9: return "树上挂着一串小铃铛";
            case 11: return "一只等礼物的红袜子";
            case 12: return "小松鼠在这里藏过冬粮";
            case 13: return "树桩旁还留着木屑";
            case 18: return "围巾的一头冻在雪里";
            case 20: return "红叶夹在桦树皮里";
            case 21: return "干草里藏着一枚松果";
            case 24: return "箱盖上印着一朵雪花";
            case 25: return "船底刻了一颗小星星";
            case 26: return "保温壶里的可可还热着";
            case 29: return "石头垒成了小雪人的模样";
            case 33: return "救生圈的绳结还很结实";
            case 35: return "毛毯里裹着一副小手套";
            default: return "";
        }
    }

    private void reward(int local, int id, RandomEvent event, int gold, int logs, long now) {
        String keepsake=game.trail().pickup(id);
        if (!keepsake.isEmpty() && game.player().life()>0) {
            String item=keepsake.equals("雪橇票残角") ? "车票 "+game.trail().tickets()+" / 2" : keepsake+" +1";
            view.reply(local,item,Art.CHECK,now);
            return;
        }
        switch (event) {
            case COINS: view.reply(local,"金币 +"+(game.player().coins()-gold),Art.COIN,now); break;
            case WOOD: view.reply(local,"木材 +"+(game.player().wood()-logs),Art.WOOD,now); break;
            case GEM: view.reply(local,"宝石 +1",Art.GEM,now); break;
            case GIFT: view.reply(local,"稀有礼盒",Art.GIFT,now); break;
            case TRAP: view.reply(local,"发现薄冰",Art.ICE,now); break;
            default: break;
        }
    }

    String rest(long now) {
        int before = game.player().energy();
        game.rest();
        String message = game.message();
        if (before < game.player().energy()) {
            travel(game.area(),now);
            message = "回到"+player.region().name+"，体力 "+before+" → "+game.player().energy()+"，没有花费金币。";
        }
        view.message(message,now);
        return message;
    }

    String heal(long now) {
        int before = game.player().life();
        game.heal();
        if (game.player().life() > before) {
            audio.play("star");
            save();
        }
        view.message(game.message(), now);
        return game.message();
    }

    static String named(String value) {
        Matcher m = COORDINATE.matcher(value);
        if (!m.find()) { return value; }
        int id = (m.group(2).charAt(0)-'1') * GameMap.SIZE + m.group(1).charAt(0)-'A';
        return m.replaceFirst(Region.location(id));
    }
}
