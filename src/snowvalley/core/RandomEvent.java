package snowvalley.core;

import java.util.Random;

/** 普通物资共 40%，卷轴 35%，陷阱 15%，礼盒 10%。 */
public enum RandomEvent {
    COINS("金币", 18), WOOD("木材", 12), GEM("宝石", 10),
    SCROLL("题目卷轴", 35), TRAP("薄冰陷阱", 15), GIFT("稀有礼盒", 10);

    public final String label;
    public final int probability;

    RandomEvent(String label, int probability) {
        this.label = label;
        this.probability = probability;
    }

    static RandomEvent draw(Random random) {
        return fromRoll(random.nextInt(100));
    }

    static RandomEvent fromRoll(int roll) {
        if (roll < 0 || roll >= 100) {
            throw new IllegalArgumentException("随机数应在 0 到 99 之间");
        }
        int upper = 0;
        for (RandomEvent event : values()) {
            upper += event.probability;
            if (roll < upper) {
                return event;
            }
        }
        throw new IllegalStateException("事件概率之和应为 100");
    }
}
