package storing.application.services;

import storing.application.dto.SubmissionDto;
import storing.application.exceptions.SubmissionNotFoundException;
import storing.domain.models.submission.Submission;
import storing.domain.models.submission.SubmissionId;
import storing.domain.repositories.SubmissionRepository;

import java.util.UUID;

public class GetSubmissionService {

    private final SubmissionRepository repository;

    public GetSubmissionService(SubmissionRepository repository) {
        this.repository = repository;
    }

    public SubmissionDto execute(UUID id) {
        Submission submission = repository.findById(new SubmissionId(id))
                .orElseThrow(() -> new SubmissionNotFoundException(id));

        return SubmissionDto.from(submission);
    }
}
