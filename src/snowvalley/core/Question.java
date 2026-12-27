package snowvalley.core;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 一张谜题卷轴。连续编号用于查找，序号在同一题型内唯一。 */
public final class Question {
    public enum Type {
        SINGLE("单选"), MULTIPLE("多选"), FILL("填空");

        public final String label;

        Type(String label) {
            this.label = label;
        }

        static Type parse(String value) {
            for (Type type : values()) {
                if (type.label.equals(value)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("题型无法识别");
        }
    }

    public final String id;
    public final Type type;
    public final int number;
    public final String chapter;
    public final String text;
    public final List<String> options;
    public final String answer;
    public final String explanation;
    private final String[][] accepted;

    Question(String[] fields) {
        if (fields.length != 13) {
            throw new IllegalArgumentException("应有 13 列");
        }
        id = fields[0];
        type = Type.parse(fields[1]);
        if (!id.matches("[0-9]{1,6}") || !fields[2].matches("[1-9][0-9]{0,5}")) {
            throw new IllegalArgumentException("题号无效");
        }
        number = Integer.parseInt(fields[2]);
        chapter = fields[3];
        text = fields[4];
        answer = fields[9];
        explanation = fields[11];
        if (text.isEmpty() || "待补充".equals(text) || "待补充".equals(fields[12])) {
            throw new IllegalArgumentException("待补充");
        }
        if (!"已核对".equals(fields[12]) || answer.isEmpty() || answer.contains("待核对")) {
            throw new IllegalArgumentException("待核对答案");
        }

        if (type == Type.FILL) {
            options = Collections.emptyList();
            accepted = parseBlanks(fields[10]);
        } else {
            String[] values = Arrays.copyOfRange(fields, 5, 9);
            for (String value : values) {
                if (value.isEmpty() || "待补充".equals(value)) {
                    throw new IllegalArgumentException("选项待补充");
                }
            }
            options = Collections.unmodifiableList(Arrays.asList(values));
            String format = type == Type.SINGLE ? "[A-D]" : "[A-D]{2,4}";
            if (!answer.matches(format) || !Quiz.sortedChoices(answer).equals(answer)) {
                throw new IllegalArgumentException("答案应按 A 到 D 顺序填写且不重复");
            }
            accepted = new String[0][];
        }
    }

    private String[][] parseBlanks(String variants) {
        int count = 0;
        Matcher matcher = Pattern.compile("_+").matcher(text);
        while (matcher.find()) {
            count++;
        }
        String[] keys = answer.split("\\|", -1);
        String[] groups = (variants.isEmpty() ? answer : variants).split("\\|", -1);
        if (keys.length != count || groups.length != count) {
            throw new IllegalArgumentException("填空数与答案数不符");
        }
        String[][] result = new String[count][];
        for (int i = 0; i < count; i++) {
            result[i] = groups[i].split("/", -1);
            boolean found = false;
            for (String word : result[i]) {
                if (normalize(word).isEmpty()) {
                    throw new IllegalArgumentException("填空答案为空");
                }
                found |= normalize(word).equals(normalize(keys[i]));
            }
            if (!found) {
                throw new IllegalArgumentException("可接受写法中缺少标准答案");
            }
        }
        return result;
    }

    // 匹配谜底时忽略空白、大小写和常见标点。
    static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT).replaceAll("[\\s。.,;()]", "");
    }

    boolean accepts(int index, String value) {
        String actual = normalize(value);
        for (String candidate : accepted[index]) {
            if (normalize(candidate).equals(actual)) {
                return true;
            }
        }
        return false;
    }

    public int blanks() {
        return accepted.length;
    }

    public int maxPoints() {
        if (type == Type.FILL) {
            return 2 * blanks();
        }
        return type == Type.SINGLE ? 2 : 3;
    }

    public String displayAnswer() {
        return answer.replace("|", "  /  ");
    }

    public String sourceNumber() {
        return type.label + "第 " + number + " 题";
    }
}
