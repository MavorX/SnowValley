package snowvalley.core;

/** 移动不耗体力。体力为零时仍能回雪橇，金币和生命不会变成负数。 */
public final class Player {
    public static final int MAX_LIFE = 8;
    public static final int MAX_ENERGY = 12;
    private int x;
    private int y;
    private int life = MAX_LIFE;
    private int energy = MAX_ENERGY;
    private int coins;
    private int wood;
    private int gems;
    private int bells;
    private int gifts;

    boolean move(int dx, int dy) {
        if (dx < -1 || dx > 1 || dy < -1 || dy > 1 || (dx == 0 && dy == 0)
                || !GameMap.contains(x + dx, y + dy)) {
            return false;
        }
        x += dx;
        y += dy;
        return true;
    }

    void camp(int area) {
        x = 0;
        y = area * 2;
    }

    void rest(int area) {
        camp(area);
        energy = MAX_ENERGY;
    }

    void repairBridge(int logs) { wood = Math.max(0, wood - logs); }
    void lightBrazier() { gems = Math.max(0, gems - 1); }
    void addBell() { bells++; }

    public int lifeGain() { return Math.min(2, MAX_LIFE-life); }
    public int energyGain() { return MAX_ENERGY-energy; }
    public boolean canBrew() { return lifeGain()>0 && (wood>=2 || gems>=1); }
    public String cocoaCost() { return wood>=2 ? "2 份木材" : gems>=1 ? "1 颗宝石" : ""; }

    public String missingFuel() {
        return "还需 " + (2-wood) + " 份木材或 1 颗宝石";
    }

    String heal() {
        if (lifeGain() == 0) { return "生命已满，没有消耗材料。"; }
        if (!canBrew()) { return missingFuel()+"，可以去雪地挖宝。"; }
        int before = life;
        String spent = cocoaCost();
        if (wood>=2) { wood-=2; } else { gems--; }
        life += lifeGain();
        return "用掉 "+spent+"，生命从 "+before+" 恢复到 "+life+"。";
    }

    String hurt(int damage) {
        if (bells > 0) {
            bells--;
            return "铃铛替你挡下了伤害，铃铛 −1。";
        }
        int actual = Math.min(damage, life);
        life -= actual;
        return "生命 −" + actual + "。";
    }

    int spendEnergy(int amount) {
        int used = Math.min(energy, amount);
        energy -= used;
        return used;
    }

    int takeCoins(int amount) {
        int taken = Math.min(coins, amount);
        coins -= taken;
        return taken;
    }

    void addCoins(int value) {
        coins += value;
    }

    void addWood(int amount) {
        wood += amount;
    }

    void addGem() {
        gems++;
    }

    void openGift() {
        gifts++;
        coins += 20;
        bells++;
    }

    public int x() { return x; }
    public int y() { return y; }
    public int life() { return life; }
    public int energy() { return energy; }
    public int coins() { return coins; }
    public int wood() { return wood; }
    public int gems() { return gems; }
    public int bells() { return bells; }
    public int gifts() { return gifts; }
    public String position() { return GameMap.position(x, y); }
}
