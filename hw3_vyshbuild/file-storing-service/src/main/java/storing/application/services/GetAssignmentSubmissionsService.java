package storing.application.services;

import storing.application.dto.SubmissionDto;
import storing.domain.models.shared.AssignmentId;
import storing.domain.repositories.SubmissionRepository;

import java.util.List;

public class GetAssignmentSubmissionsService {

    private final SubmissionRepository repository;

    public GetAssignmentSubmissionsService(
            SubmissionRepository repository) {
        this.repository = repository;
    }

    public List<SubmissionDto> execute(String assignmentId) {
        AssignmentId id = new AssignmentId(assignmentId);

        return repository.findByAssignmentId(id)
                .stream()
                .map(SubmissionDto::from)
                .toList();
    }
}
