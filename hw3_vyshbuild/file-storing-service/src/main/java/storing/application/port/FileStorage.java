package storing.application.port;

import storing.domain.models.submission.ArtifactId;

public interface FileStorage {

    void save(ArtifactId id, byte[] content);

    byte[] load(ArtifactId id);

    void delete(ArtifactId id);
}
