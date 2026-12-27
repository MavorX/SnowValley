package snowvalley.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 从独立的 UTF-8 题库逐行读题，隔离坏行，保留诊断信息。 */
public final class QuestionBank {
    private final List<Question> questions = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();

    public static QuestionBank load() {
        String custom = System.getProperty("snow.bank");
        try {
            if (custom != null) {
                return read(Files.newInputStream(Paths.get(custom)));
            }
            Path local = Paths.get("resources", "data", "questions.tsv");
            if (Files.isRegularFile(local)) {
                return read(Files.newInputStream(local));
            }
            return read(QuestionBank.class.getResourceAsStream("/data/questions.tsv"));
        } catch (IOException | RuntimeException ex) {
            QuestionBank empty = new QuestionBank();
            empty.warnings.add("无法打开题库，请检查文件路径和权限。");
            return empty;
        }
    }

    public static QuestionBank read(InputStream input) {
        QuestionBank bank = new QuestionBank();
        if (input == null) {
            bank.warnings.add("找不到 questions.tsv。");
            return bank;
        }
        Set<Integer> ids = new HashSet<>();
        Set<String> sourceNumbers = new HashSet<>();
        Set<String> stems = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            int row = 0;
            while ((line = reader.readLine()) != null) {
                row++;
                line = line.replace("\uFEFF", "");
                if (line.trim().isEmpty() || line.startsWith("#") || line.startsWith("编号\t")) {
                    continue;
                }
                try {
                    String[] fields = line.split("\t", -1);
                    for (int i = 0; i < fields.length; i++) {
                        fields[i] = fields[i].trim();
                    }
                    Question q = new Question(fields);
                    int id = Integer.parseInt(q.id);
                    String stem = q.text.replaceAll("[\\s　]+", "");
                    if (ids.contains(id) || sourceNumbers.contains(q.sourceNumber())
                            || stems.contains(stem)) {
                        throw new IllegalArgumentException("题号或题干重复");
                    }
                    ids.add(id);
                    sourceNumbers.add(q.sourceNumber());
                    stems.add(stem);
                    bank.questions.add(q);
                } catch (IllegalArgumentException ex) {
                    bank.warnings.add("第 " + row + " 行已跳过，" + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            bank.warnings.add("题库读取中断，保留已加载的题目。");
        }
        if (bank.questions.isEmpty() && bank.warnings.isEmpty()) {
            bank.warnings.add("题库中没有可用题目。");
        }
        return bank;
    }

    public List<Question> questions() {
        return Collections.unmodifiableList(questions);
    }

    public List<String> warnings() {
        return Collections.unmodifiableList(warnings);
    }
}
