package analysis.application.port;

import analysis.application.dto.SourceFile;
import java.util.UUID;

public interface ArtifactProvider {
    SourceFile fetch(UUID submissionId);
}
