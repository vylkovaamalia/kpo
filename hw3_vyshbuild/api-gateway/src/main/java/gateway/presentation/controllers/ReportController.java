package gateway.presentation.controllers;

import gateway.application.dto.ReportDto;
import gateway.application.dto.ReportSummaryDto;
import gateway.application.ports.AnalysisClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
public class ReportController {
    public record Request(UUID submissionId) {}

    private final AnalysisClient analysis;

    public ReportController(AnalysisClient analysis) {
        this.analysis = analysis;
    }

    @PostMapping("/reports")
    public ReportDto create(@RequestBody Request request) {
        if (request.submissionId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "submissionId is required");
        }
        return analysis.createReport(request.submissionId());
    }

    @GetMapping("/reports/{id}")
    public ReportDto get(@PathVariable("id") UUID id) {
        return analysis.getReport(id);
    }

    @GetMapping("/assignments/{id}/reports")
    public ReportSummaryDto list(@PathVariable("id") String id) {
        return analysis.getSummary(id);
    }
}
