package storing.presentation.controllers;

import org.springframework.web.bind.annotation.*;
import storing.application.dto.SubmissionDto;
import storing.application.services.GetAssignmentSubmissionsService;

import java.util.List;

@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    private final GetAssignmentSubmissionsService service;

    public AssignmentController(
            GetAssignmentSubmissionsService service) {
        this.service = service;
    }

    @GetMapping("/{id}/submissions")
    public List<SubmissionDto> getSubmissions(
            @PathVariable("id") String assignmentId) {

        return service.execute(assignmentId);
    }
}
