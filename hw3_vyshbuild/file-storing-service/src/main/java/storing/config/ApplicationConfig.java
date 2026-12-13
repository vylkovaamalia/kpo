package storing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import storing.application.port.FileStorage;
import storing.application.services.CreateSubmissionService;
import storing.application.services.GetArtifactService;
import storing.application.services.GetAssignmentSubmissionsService;
import storing.application.services.GetSubmissionService;
import storing.domain.repositories.SubmissionRepository;
import storing.infrastructure.storage.LocalFileStorage;

import java.nio.file.Path;

@Configuration
public class ApplicationConfig {

    @Bean
    public FileStorage fileStorage(
            @Value("${storage.directory}") String directory) {
        return new LocalFileStorage(Path.of(directory));
    }

    @Bean
    public CreateSubmissionService createSubmissionService(
            SubmissionRepository repository,
            FileStorage fileStorage) {
        return new CreateSubmissionService(repository, fileStorage);
    }

    @Bean
    public GetSubmissionService getSubmissionService(
            SubmissionRepository repository) {
        return new GetSubmissionService(repository);
    }

    @Bean
    public GetArtifactService getArtifactService(
            SubmissionRepository repository,
            FileStorage fileStorage) {
        return new GetArtifactService(repository, fileStorage);
    }

    @Bean
    public GetAssignmentSubmissionsService getAssignmentSubmissionsService(
            SubmissionRepository repository) {
        return new GetAssignmentSubmissionsService(repository);
    }
}
