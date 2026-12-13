package storing.infrastructure.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import storing.domain.models.submission.ArtifactId;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileStorageTest {

    @TempDir
    Path directory;

    private LocalFileStorage storage;
    private final ArtifactId id = ArtifactId.generate();
    private final byte[] content = {0, 1, -1, 42};

    @BeforeEach
    void setUp() {
        storage = new LocalFileStorage(directory.resolve("artifacts"));
    }

    @Test
    void shouldReadFileAfterReopeningStorage() {
        storage.save(id, content);
        LocalFileStorage reopened = new LocalFileStorage(directory.resolve("artifacts"));

        assertArrayEquals(content, reopened.load(id));
    }

    @Test
    void shouldAllowEmptyFile() {
        storage.save(id, new byte[0]);

        assertEquals(0, storage.load(id).length);
    }

    @Test
    void shouldPreserveOriginalFileOnDuplicateId() {
        storage.save(id, content);

        assertThrows(UncheckedIOException.class, () -> storage.save(id, new byte[0]));
        assertArrayEquals(content, storage.load(id));
    }

    @Test
    void shouldDeleteOnlyRequestedFile() {
        ArtifactId other = ArtifactId.generate();
        storage.save(id, content);
        storage.save(other, content);

        storage.delete(id);

        assertThrows(UncheckedIOException.class, () -> storage.load(id));
        assertArrayEquals(content, storage.load(other));
    }

    @Test
    void shouldAllowRepeatedDeletion() {
        storage.save(id, content);
        storage.delete(id);

        assertDoesNotThrow(() -> storage.delete(id));
    }

    @Test
    void shouldRejectRegularFileAsStorageDirectory() throws IOException {
        Path file = Files.createFile(directory.resolve("regular-file"));

        assertThrows(UncheckedIOException.class, () -> new LocalFileStorage(file));
    }
}
