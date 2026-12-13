package gateway.presentation.controllers;

import gateway.application.dto.*;
import gateway.application.ports.StoringClient;
import gateway.application.services.SubmitHomeworkService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
public class SubmissionController {
    private final SubmitHomeworkService service;
    private final StoringClient store;

    public SubmissionController(SubmitHomeworkService service, StoringClient store) {
        this.service = service;
        this.store = store;
    }

    @PostMapping(value = "/submissions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissionResultDto> create(
            @RequestParam("studentId") String studentId,
            @RequestParam("assignmentId") String assignmentId,
            @RequestParam("file") MultipartFile file) throws IOException {
        String name = file.getOriginalFilename();
        if (studentId.isBlank() || assignmentId.isBlank() || file.isEmpty()
                || name == null || name.isBlank() || name.chars().anyMatch(Character::isISOControl)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Student, assignment and a non-empty named file are required");
        }
        var command = new SubmissionCommand(studentId, assignmentId, name,
                file.getContentType(), file.getBytes());
        var result = service.execute(command);
        return ResponseEntity.created(URI.create("/submissions/" + result.submission().id()))
                .body(result);
    }

    @GetMapping("/submissions/{id}")
    public SubmissionDto get(@PathVariable("id") UUID id) {
        return store.getSubmission(id);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionDto> list(@PathVariable("id") String id) {
        return store.getSubmissions(id);
    }
}
