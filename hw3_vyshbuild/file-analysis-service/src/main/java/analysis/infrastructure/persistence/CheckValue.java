package analysis.infrastructure.persistence;

import analysis.domain.models.report.CheckResult;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class CheckValue {
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private boolean passed;
    @Column(nullable = false, columnDefinition = "text")
    private String message;

    protected CheckValue() {}

    CheckValue(CheckResult check) {
        name = check.name();
        passed = check.passed();
        message = check.message();
    }

    CheckResult toDomain() {
        return new CheckResult(name, passed, message);
    }
}
