package analysis.domain.services;

import analysis.domain.models.report.CheckResult;
import java.util.List;
import java.util.Locale;

public final class BuildAnalyzer {
    private final List<AnalysisStrategy> strategies;

    public BuildAnalyzer(List<AnalysisStrategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }

    public List<CheckResult> analyze(String fileName, byte[] content) {
        if (content.length == 0) {
            return List.of(new CheckResult("Size", false, "Empty file"));
        }
        for (AnalysisStrategy strategy : strategies) {
            if (strategy.supports(fileName.toLowerCase(Locale.ROOT))) {
                return strategy.analyze(content);
            }
        }
        return List.of(new CheckResult("Format", false, "Unsupported file type"));
    }
}
