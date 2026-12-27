package snowvalley.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 解谜得分与探险积分分开计算。部分得分不算作整题答对。 */
public final class Score {
    private final List<Question> mistakes = new ArrayList<>();
    private int answered;
    private int points;
    private int possible;

    void record(Quiz.Result result) {
        answered++;
        points += result.points;
        possible += result.question.maxPoints();
        if (!result.correct()) {
            mistakes.add(result.question);
        }
    }

    public int answered() { return answered; }
    public int correct() { return answered - mistakes.size(); }
    public int points() { return points; }
    public int possible() { return possible; }

    public double accuracy() {
        return answered == 0 ? 0.0 : 100.0 * correct() / answered;
    }

    public int adventureTotal(Player player, GameMap map) {
        return player.coins() + 2 * map.explored() + 25 * map.stars()
                + 30 * player.gifts() + 5 * points;
    }

    public List<Question> mistakes() {
        return Collections.unmodifiableList(mistakes);
    }
}
