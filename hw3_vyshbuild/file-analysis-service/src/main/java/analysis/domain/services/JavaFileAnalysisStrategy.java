package analysis.domain.services;

import analysis.domain.models.report.CheckResult;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

public final class JavaFileAnalysisStrategy implements AnalysisStrategy {
    private static final Pattern MAIN = Pattern.compile(
            "\\b(?:public\\s+static|static\\s+public)\\s+void\\s+main\\s*\\(\\s*"
            + "(?:final\\s+)?(?:java\\.lang\\.)?String\\s*(?:\\[\\s*]|\\.\\.\\.)"
            + "\\s*[\\w$]+\\s*\\)\\s*(?:throws\\s+[\\w.,\\s]+)?\\{");

    @Override
    public boolean supports(String fileName) {
        return fileName.endsWith(".java");
    }

    @Override
    public List<CheckResult> analyze(byte[] content) {
        return List.of(entryPoint(hasMain(content)));
    }

    static boolean hasMain(byte[] content) {
        return MAIN.matcher(new String(content, StandardCharsets.UTF_8)).find();
    }

    static CheckResult entryPoint(boolean found) {
        return new CheckResult("Entry point", found,
                found ? "Found main signature" : "No main signature found");
    }
}
