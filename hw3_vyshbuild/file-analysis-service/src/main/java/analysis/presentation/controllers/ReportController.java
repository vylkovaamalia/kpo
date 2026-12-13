package analysis.presentation.controllers;

import analysis.application.exceptions.StoreException;
import analysis.application.services.AnalyzeSubmissionService;
import analysis.application.services.ReportQueryService;
import analysis.domain.models.report.BuildReport;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class ReportController {
    public record Request(UUID submissionId) {}
    public record Summary(int total, long successful, List<BuildReport> reports) {}

    private final AnalyzeSubmissionService analyze;
    private final ReportQueryService query;

    public ReportController(AnalyzeSubmissionService analyze, ReportQueryService query) {
        this.analyze = analyze;
        this.query = query;
    }

    @PostMapping("/reports")
    public ResponseEntity<?> create(@RequestBody Request request) {
        if (request.submissionId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "submissionId is required"));
        }
        AnalyzeSubmissionService.Result result = analyze.execute(request.submissionId());
        if (!result.created()) {
            return ResponseEntity.ok(result.report());
        }
        return ResponseEntity.created(URI.create("/reports/" + result.report().id()))
                .body(result.report());
    }

    @GetMapping("/reports/{id}")
    public ResponseEntity<BuildReport> get(@PathVariable("id") UUID id) {
        return ResponseEntity.of(query.findById(id));
    }

    @GetMapping("/assignments/{id}/reports")
    public Summary list(@PathVariable("id") String id) {
        List<BuildReport> reports = query.findByAssignmentId(id);
        long passed = reports.stream().filter(BuildReport::isSuccessful).count();
        return new Summary(reports.size(), passed, reports);
    }

    @ExceptionHandler(StoreException.class)
    public ResponseEntity<?> handleStoreException(StoreException ex) {
        HttpStatus status = switch (ex.reason()) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;
            case INVALID_RESPONSE -> HttpStatus.BAD_GATEWAY;
        };
        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(), "message", ex.getMessage()));
    }
}
