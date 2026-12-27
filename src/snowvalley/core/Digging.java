package snowvalley.core;

import java.util.Random;

/** 先检查地块和体力，再一次性结算挖掘；卷轴由游戏流程接手。 */
final class Digging {
    static final class Outcome {
        final RandomEvent event;
        final String message;

        Outcome(RandomEvent event, String message) {
            this.event = event;
            this.message = message;
        }
    }

    private Digging() {
    }

    static int cost(GameMap map, int x, int y) {
        return map.visibleEvent(x,y)==RandomEvent.TRAP ? 2 : 1;
    }

    static Outcome dig(GameMap map, Player player, Random random) {
        int x = player.x();
        int y = player.y();
        if (map.isDug(x, y)) {
            return new Outcome(null, "这格已挖过，换一处雪地吧。");
        }
        if (player.energy() == 0) {
            return new Outcome(null, "体力已用完，按 R 回雪橇休息。");
        }
        int cost = cost(map,x,y);
        if (player.energy() < cost) {
            return new Outcome(null, "安全拆除薄冰需要 2 体力，先回雪橇吧。");
        }
        player.spendEnergy(cost);
        RandomEvent event = map.uncover(x, y);
        String result;
        switch (event) {
            case COINS:
                int gold = 5 + random.nextInt(8);
                player.addCoins(gold);
                result = "找到了 " + gold + " 枚金币。";
                break;
            case WOOD:
                int logs = 1 + random.nextInt(3);
                player.addWood(logs);
                result = "捡到木材 ×" + logs + "，可以煮热可可。";
                break;
            case GEM:
                player.addGem();
                result = "冰晶闪闪，宝石 +1。";
                break;
            case TRAP:
                if (cost == 2) {
                    result = "安全拆除薄冰，共消耗 2 体力。";
                } else {
                    result = "踩到薄冰！" + trap(player, random);
                }
                break;
            case GIFT:
                player.openGift();
                result = "稀有礼盒！金币 +20，护身铃铛 +1。";
                break;
            default:
                result = "找到了一张题目卷轴。";
        }
        return new Outcome(event, result);
    }

    private static String trap(Player player, Random random) {
        int kind = random.nextInt(3);
        if (kind == 1 && player.energy() > 0) {
            return "额外损失 " + player.spendEnergy(3) + " 点体力。";
        }
        if (kind == 2 && player.coins() > 0) {
            return "掉了 " + player.takeCoins(8) + " 枚金币。";
        }
        return player.hurt(2);
    }
}
