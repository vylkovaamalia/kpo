package storing.application.exceptions;

import java.util.UUID;

public class ArtifactNotFoundException extends RuntimeException {

    public ArtifactNotFoundException(UUID id) {
        super("Artifact not found: " + id);
    }
}
