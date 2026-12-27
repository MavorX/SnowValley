package snowvalley.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** 投递路线。每个站点同时绑定地点、情节、动作和下一步需要的物件。 */
public final class PostRoute {
    public enum Way { UNDECIDED, LENS, SPIKES }

    public enum Stop {
        BOX(0, false, "取信", "到雪人旁的红邮筒，按 E 取信。"),
        CLOCK(1, true, "找钟楼钥匙", "带着整张雪橇票，去钟楼石阶挖钥匙。"),
        SLEIGH(10, false, "乘雪橇", "用钥匙打开圣诞树旁的雪橇，前往旧林。"),
        RANGER(15, false, "拜访巡林人", "敲木屋的红门，请巡林人帮忙选桥。"),
        FIRE(16, true, "点燃火盆", "去石桥左边的火盆答题引火。"),
        TIMBER(14, true, "备木修桥", "去木屋左边的木料堆修桥。"),
        ARCH(19, true, "取聚光镜", "过北边石桥，取下拱门铜铃内的镜片。"),
        MIRROR(23, true, "取冰爪", "沿南边的木桥过河，凿开冰镜。"),
        BOATHOUSE(27, true, "校准引灯", "去西岸红门船库，装好镜片再调亮三盏灯。"),
        PIER(31, true, "接通灯路", "沿光路去东岸木栈桥，接通第二盏灯。"),
        FLAG_ONE(34, true, "系上冰索", "我离湖面下方的雪岸最近。"),
        FLAG_TWO(30, true, "系上冰索", "我的两头各有一面旗。"),
        FLAG_THREE(28, true, "系上冰索", "我的旗尖离远山最近。"),
        BEACON(32, false, "送信点灯", "到东岸灯塔，按三站邮印的顺序点灯。"),
        REPLY(9, false, "交还回信", "带着回信，去驿站的圣诞树下找小禾。"),
        ROAM(-1, false, "踏遍雪谷", "信已送达。可以继续挖宝，或在行囊中结算。");

        public final int id;
        public final boolean buried;
        public final String action;
        public final String hint;

        Stop(int id, boolean buried, String action, String hint) {
            this.id = id;
            this.buried = buried;
            this.action = action;
            this.hint = hint;
        }
    }

    public static final String[] SYMBOLS = {"松枝", "铜铃", "雪花"};
    private final List<Integer> marks = new ArrayList<>();
    private Stop stop = Stop.BOX;
    private Way way = Way.UNDECIDED;
    private int unlocked;
    private int count;
    private boolean beaconLit, originalAreas;
    private final List<Stop> flags = new ArrayList<>();
    private int knots;

    PostRoute(Random random, Random layout) {
        Collections.addAll(marks, 0, 1, 2);
        Collections.shuffle(marks, random);
        originalFlagOrder();
        Collections.shuffle(flags, layout);
    }

    void replayOriginal(boolean enabled) { originalAreas = enabled; }

    private void originalFlagOrder() {
        flags.clear();
        Collections.addAll(flags, Stop.FLAG_ONE, Stop.FLAG_TWO, Stop.FLAG_THREE);
    }

    public static boolean flagSite(int id) { return id == 34 || id == 30 || id == 28; }
    public boolean onIce() { return flagSite(stop.id); }
    public int knots() { return knots; }
    public boolean lastFlag() { return onIce() && knots == 2; }
    public String flagHint() { return "已系 " + knots + "/3  ·  " + stop.hint; }

    public boolean knotted(int id) {
        for (int i = 0; i < knots; i++) {
            if (flags.get(i).id == id) { return true; }
        }
        return false;
    }

    public Stop stop() { return stop; }
    public Way way() { return way; }
    public int unlocked() { return unlocked; }
    public int acquired() { return count; }
    public boolean lit() { return beaconLit; }
    public boolean delivered() { return stop == Stop.ROAM; }
    public boolean visited(int area) { return area >= 0 && area <= unlocked; }
    public int mark(int index) { return index >= 0 && index < count ? marks.get(index) : -1; }
    public String markName(int index) { return mark(index) < 0 ? "未盖印" : SYMBOLS[mark(index)]; }
    public int objectiveArea() { return delivered() ? -1 : stop.id / 12; }
    public boolean at(int id) { return !delivered() && stop.id == id; }

    /** 南线用实际材料修桥，最后一面旗才验卷。 */
    boolean needsQuiz() {
        return stop == Stop.CLOCK || stop == Stop.FIRE || stop == Stop.PIER || lastFlag();
    }

    public boolean stoneOpen() { return stop == Stop.ARCH || unlocked == 2; }
    public boolean woodOpen() { return stop == Stop.MIRROR || unlocked == 2; }
    public boolean pierOpen() { return stop == Stop.PIER || count == 3; }
    public boolean towerOpen() { return count == 3; }

    public String barrier(int area) {
        if (!visited(area)) {
            if (area==1) {
                if (stop==Stop.BOX) { return "先取出红邮筒里的信，再去钟楼挖雪橇钥匙。"; }
                return stop==Stop.CLOCK ? "拼好两半雪橇票，再到钟楼挖钥匙并答题。" : "已拿到钥匙，到圣诞树旁乘雪橇就能进旧林。";
            }
            if (unlocked==0) { return "先乘雪橇到白桦旧林，再渡河寻找过湖工具。"; }
            if (way==Way.LENS) { return "打通北边的石桥，到铜铃拱门取聚光镜。"; }
            if (way==Way.SPIKES) { return "修好南边的木桥，到对岸的冰镜取冰爪。"; }
            return "到旧林的红门木屋找巡林人，选一条过河的路。";
        }
        if (area == 1) {
            if (stop == Stop.RANGER) { return "两座桥都封了，先去见巡林人。"; }
            if (!stoneOpen() && !woodOpen()) { return stop.hint; }
            if (!stoneOpen()) { return "北桥封闭。南边的木桥已经修好。"; }
            if (!woodOpen()) { return "南桥损毁。点亮的北桥可以通行。"; }
        }
        if (area == 2 && !towerOpen()) { return onIce() ? flagHint() : stop.hint; }
        return "先按邮戳线索找到下一处地点。";
    }

    /** 除了地图碰撞，核心层也检查地点先后顺序，鼠标、控制台、存档重放都一样。 */
    public boolean accessible(int id) {
        if (id < 0 || id >= GameMap.TOTAL || !visited(id / 12)) { return false; }
        if (at(id) || delivered()) { return true; }
        if (id == 0) { return stop != Stop.BOX; }
        if (id == 1) { return count >= 1; }
        if (id == 9 || id == 10) {
            if (originalAreas) { return id == 10 && unlocked >= 1; }
            return stop != Stop.BOX;
        }
        if (id == 14 || id == 16) { return unlocked == 2 || stoneOpen() || woodOpen(); }
        if (id == 17 || id == 18 || id == 19) { return stoneOpen(); }
        if (id == 22 || id == 23) { return woodOpen(); }
        // 铺好冰道前，非任务地点只开放船库一侧。已踏过的旗位可原路返回。
        if (id >= 28 && !towerOpen()) {
            if (originalAreas) {
                if (id == 34) { return stop == Stop.FLAG_TWO || stop == Stop.FLAG_THREE; }
                return id == 30 && stop == Stop.FLAG_THREE;
            }
            return onIce() && flagSite(id);
        }
        return true;
    }

    public String heading() {
        switch (stop) {
            case BOX: return "一封没有地址的信";
            case CLOCK: return "钟下的铜钥匙";
            case SLEIGH: return "开往旧林的雪橇";
            case RANGER: return "今夜只能修一座桥";
            case FIRE: return "北桥的火种";
            case TIMBER: return "南桥的两块板";
            case ARCH: return "铃心藏着一片光";
            case MIRROR: return "冰下的旧邮包";
            case BOATHOUSE: return "把光借给对岸";
            case PIER: return "第二盏引灯";
            case FLAG_ONE: case FLAG_TWO: case FLAG_THREE:
                return "冰索的第" + "一二三".charAt(knots) + "个结";
            case BEACON: return "灯塔回信";
            case REPLY: return "星树下的约定";
            default: return "今夜的信都送到了";
        }
    }

    public String letter() {
        switch (stop) {
            case BOX:
                return "给守灯的爸爸\n你说，塔灯亮一下就是平安，亮两下就是要回家。我数到一百，又数了一遍，山那边还是黑的。\n我的雪橇票被风撕成两半了。拼好票，去钟楼取钥匙，能替我看看爸爸吗？\n小禾";
            case CLOCK:
                return "票上的两个缺口正好合在一起，换到了一把钥匙。钥匙环上有一枚铜星片，背面刻着邮印。\n值班簿上写着，塔灯熄灭时，沿途三站各保管一枚星片。按邮路顺序装好，就能重新点灯。\n去圣诞树旁，试试那辆红雪橇。";
            case SLEIGH:
                return "钥匙拧了半圈，车铃响了。车底还挂着一截断绳，像是有人拖着很重的东西上过冰。\n狐狸嗅了嗅绳头，一路跑向旧林。林子深处，红门木屋还亮着灯。";
            case RANGER:
                return "守灯人昨晚救了两个落水的孩子。另一枚星片还在对岸。天快黑了，我只来得及修一座桥。\n北线用松脂或宝石引火，答题融冰。过石桥取镜片，调亮船库三盏引灯。\n南线备齐两块桥板，木材也能补缺。穿上冰爪，按绳结上的谜语找雪旗。";
            case FIRE:
                return "引火绒还压在雪下。火盆烧起来，石阶上的冰开始融化。\n石桥能走了。过桥往东，去听听拱门下那口铜铃。";
            case TIMBER:
                return "两块木板正好补上桥中间的缺口。巡林人系紧缆绳，朝你挥了挥手。\n南桥已经修好。向东渡河，去冻成镜子的池塘找旧邮包。";
            case ARCH:
                return "铜铃响了，一枚星片和一片聚光镜落进手心。镜背刻着一行小字。\n到西岸红门船库，拨动三盏相连的引灯。三盏同时亮起，冰上就会出现去栈桥的光路。";
            case MIRROR:
                return "狐狸从冰面刨出一角背带。旧邮包里有一片星灯铜片，还有一副铁冰爪。\n把绳索系在三面雪旗上。每个绳结都留了一句话，猜到下一面旗，再去旗脚挖雪。第一句是「" + flags.get(0).hint + "」";
            case BOATHOUSE:
                return "聚光镜严丝合缝地嵌进灯座。原来看起来连成一片的冰面，中间竟隔着一条水缝。\n灯光正好落在对岸木栈桥上，那里还能接通第二盏灯。";
            case PIER:
                return "栈桥的引灯亮了。灯座底下是最后一片星灯铜片。\n沿栈桥上石阶，在塔下按驿站、旧林、冰湖的顺序装回三枚邮印。";
            case FLAG_ONE: case FLAG_TWO: case FLAG_THREE:
                if (!lastFlag()) { return "绳索扣紧了。下个绳结上写着「" + flags.get(knots + 1).hint + "」"; }
                return "最后一枚星片就藏在绳结里。小脚印在这里消失了，守灯人背起了两个孩子。\n冰道已接通。去灯塔，按驿站、旧林、冰湖的顺序装好邮印。";
            case BEACON:
                return "你把信交到守灯人手里。他读了两遍，拉动灯绳。一下，又一下。\n「小禾，我平安。等最后一个人过桥，我就回家。帮我在树下留一颗栗子。」\n他把回信叠好，塞进你的邮包。";
            case REPLY:
                return "小禾接过回信，摊开一直攥着的手。手心是一颗暖烘烘的栗子。\n「我看见了。灯亮了两下。」\n" + (way == Way.LENS ? "北桥的火光还在，第二盏引灯一直照到家门口。" : "雪旗连成一线，冰面又多了一行向家的脚印。");
            default: return "回信已经交到小禾手里。";
        }
    }

    public String forward() {
        switch (stop) {
            case BOX: return "收下信件";
            case CLOCK: return "收好钥匙";
            case SLEIGH: return "乘雪橇入林";
            case FIRE: return "点燃火盆";
            case TIMBER: return "穿过木桥";
            case ARCH: case MIRROR: return "前往冰湖";
            case BOATHOUSE: return "循光找栈桥";
            case PIER: return "去灯塔点灯";
            case FLAG_ONE: case FLAG_TWO: case FLAG_THREE: return lastFlag() ? "去灯塔点灯" : "查看绳结";
            case BEACON: return "带回信返镇";
            case REPLY: return "完成投递";
            default: return "继续赶路";
        }
    }

    int stampIndex() {
        if (stop == Stop.CLOCK) { return 0; }
        if (stop == Stop.ARCH || stop == Stop.MIRROR) { return 1; }
        if (stop == Stop.PIER || lastFlag()) { return 2; }
        return -1;
    }

    public int sealAward() {
        int i = stampIndex();
        return i < 0 ? -1 : marks.get(i);
    }

    boolean light(String sequence) {
        if (stop != Stop.BEACON || count != 3 || !sequence.equals("" + marks.get(0) + marks.get(1) + marks.get(2))) {
            return false;
        }
        beaconLit = true;
        return true;
    }

    void advance(boolean alternative) {
        if (stampIndex() == count) { count++; }
        switch (stop) {
            case BOX: stop = Stop.CLOCK; break;
            case CLOCK: stop = Stop.SLEIGH; break;
            case SLEIGH: unlocked = 1; stop = Stop.RANGER; break;
            case RANGER:
                way = alternative ? Way.SPIKES : Way.LENS;
                stop = alternative ? Stop.TIMBER : Stop.FIRE;
                break;
            case FIRE: stop = Stop.ARCH; break;
            case TIMBER: stop = Stop.MIRROR; break;
            case ARCH: unlocked = 2; stop = Stop.BOATHOUSE; break;
            case MIRROR:
                unlocked = 2;
                if (originalAreas) { originalFlagOrder(); }
                stop = flags.get(0);
                break;
            case BOATHOUSE: stop = Stop.PIER; break;
            case FLAG_ONE: case FLAG_TWO: case FLAG_THREE:
                knots++;
                stop = knots < 3 ? flags.get(knots) : Stop.BEACON;
                break;
            case PIER: stop = Stop.BEACON; break;
            case BEACON: stop = Stop.REPLY; break;
            case REPLY: stop = Stop.ROAM; break;
            default: break;
        }
    }
}
