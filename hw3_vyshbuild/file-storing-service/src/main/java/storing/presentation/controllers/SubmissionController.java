package storing.presentation.controllers;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import storing.application.dto.CreateSubmissionRequest;
import storing.application.dto.SubmissionDto;
import storing.application.services.CreateSubmissionService;
import storing.application.services.GetSubmissionService;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/submissions")
public class SubmissionController {

    private final CreateSubmissionService createSubmissionService;
    private final GetSubmissionService getSubmissionService;

    public SubmissionController(
            CreateSubmissionService createSubmissionService,
            GetSubmissionService getSubmissionService) {
        this.createSubmissionService = createSubmissionService;
        this.getSubmissionService = getSubmissionService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissionDto> create(
            @RequestParam("studentId") String studentId,
            @RequestParam("assignmentId") String assignmentId,
            @RequestParam("file") MultipartFile file) throws IOException {

        CreateSubmissionRequest request = new CreateSubmissionRequest(
                studentId,
                assignmentId,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getBytes()
        );

        SubmissionDto result = createSubmissionService.execute(request);

        return ResponseEntity
                .created(URI.create("/submissions/" + result.id()))
                .body(result);
    }

    @GetMapping("/{id}")
    public SubmissionDto getById(@PathVariable("id") UUID id) {
        return getSubmissionService.execute(id);
    }
}
