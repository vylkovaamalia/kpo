package analysis.domain.services;

import analysis.domain.models.report.CheckResult;
import java.util.List;

public interface AnalysisStrategy {
    boolean supports(String fileName);
    List<CheckResult> analyze(byte[] content);
}
