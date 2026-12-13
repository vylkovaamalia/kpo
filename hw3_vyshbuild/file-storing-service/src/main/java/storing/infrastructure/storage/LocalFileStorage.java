package storing.infrastructure.storage;

import storing.application.port.FileStorage;
import storing.domain.models.submission.ArtifactId;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class LocalFileStorage implements FileStorage {

    private final Path directory;

    public LocalFileStorage(Path directory) {
        try {
            this.directory = Files.createDirectories(directory);
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot initialize artifact storage", exception);
        }
    }

    @Override
    public void save(ArtifactId id, byte[] content) {
        java.util.Objects.requireNonNull(content, "File content cannot be null");
        Path file = pathFor(id);
        try {
            java.io.OutputStream stream = Files.newOutputStream(file, StandardOpenOption.CREATE_NEW);
            try (stream) {
                stream.write(content);
            } catch (IOException exception) {
                removeIncompleteFile(file, exception);
                throw exception;
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot save artifact " + id.value(), exception);
        }
    }

    @Override
    public byte[] load(ArtifactId id) {
        try {
            return Files.readAllBytes(pathFor(id));
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot read artifact " + id.value(), exception);
        }
    }

    @Override
    public void delete(ArtifactId id) {
        try {
            Files.deleteIfExists(pathFor(id));
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot delete artifact " + id.value(), exception);
        }
    }

    private Path pathFor(ArtifactId id) {
        return directory.resolve(id.value().toString());
    }

    private void removeIncompleteFile(Path file, IOException original) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException exception) {
            original.addSuppressed(exception);
        }
    }
}
