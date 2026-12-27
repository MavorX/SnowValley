package snowvalley.core;

import java.text.Normalizer;
import java.util.Locale;

/** 判题只依赖题目和输入，不读键盘，也不直接操作玩家。 */
public final class Quiz {
    private Quiz() {
    }

    public static final class Result {
        public final Question question;
        public final String input;
        public final int points;
        public final String error;

        private Result(Question question, String input, int points, String error) {
            this.question = question;
            this.input = input;
            this.points = points;
            this.error = error;
        }

        public boolean valid() {
            return error.isEmpty();
        }

        public boolean correct() {
            return valid() && points == question.maxPoints();
        }

        public String verdict() {
            return correct() ? "回答正确" : points > 0 ? "部分正确" : "未答对";
        }
    }

    static String sortedChoices(String value) {
        StringBuilder choices = new StringBuilder();
        for (char c = 'A'; c <= 'D'; c++) {
            if (value.indexOf(c) >= 0) {
                choices.append(c);
            }
        }
        return choices.toString();
    }

    public static Result grade(Question q, String raw) {
        String input = raw == null ? "" : Normalizer.normalize(raw,
                Normalizer.Form.NFKC).trim();
        if (input.isEmpty() || input.length() > 300) {
            return new Result(q, "", 0, "请输入有效答案，或选择“暂时不会”。");
        }
        if ("?".equals(input)) {
            return new Result(q, "暂时不会", 0, "");
        }
        if (q.type == Question.Type.FILL) {
            return gradeBlanks(q, input);
        }
        String value = input.toUpperCase(Locale.ROOT).replaceAll("[\\s,、;]+", "");
        boolean single = q.type == Question.Type.SINGLE;
        if (!value.matches(single ? "[A-D]" : "[A-D]{1,4}")
                || sortedChoices(value).length() != value.length()) {
            String error = single ? "单选题请只选 A 到 D 中的一项。" : "请选择 A 到 D 中的选项，不可重复。";
            return new Result(q, input, 0, error);
        }
        String selected = sortedChoices(value);
        int points = 0;
        if (selected.equals(q.answer)) {
            points = q.maxPoints();
        } else if (!single && isSubset(selected, q.answer)) {
            points = 1;
        }
        return new Result(q, selected, points, "");
    }

    private static boolean isSubset(String selected, String answer) {
        for (int i = 0; i < selected.length(); i++) {
            if (answer.indexOf(selected.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }

    private static Result gradeBlanks(Question q, String input) {
        String[] parts = input.split("[|,;、]", -1);
        if (parts.length != q.blanks()) {
            return new Result(q, input, 0, "本题共 " + q.blanks() + " 空，请按顺序分别填写。");
        }
        int points = 0;
        for (int i = 0; i < parts.length; i++) {
            if (Question.normalize(parts[i]).isEmpty()) {
                return new Result(q, input, 0, "第 " + (i + 1) + " 空尚未填写，可用 ? 表示不会。");
            }
            if (q.accepts(i, parts[i])) {
                points += 2;
            }
        }
        return new Result(q, String.join(" / ", parts), points, "");
    }
}
