package analysis.domain;

import analysis.domain.models.report.BuildReport;
import analysis.domain.models.report.BuildStatus;
import analysis.domain.services.BuildAnalyzer;
import analysis.domain.services.JavaFileAnalysisStrategy;
import analysis.domain.services.ZipAnalysisStrategy;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class BuildAnalyzerTest {
    private final BuildAnalyzer analyzer = new BuildAnalyzer(List.of(
            new JavaFileAnalysisStrategy(), new ZipAnalysisStrategy()));
    private final byte[] source = "class Main { public static void main(String[] args) {} }"
            .getBytes(StandardCharsets.UTF_8);

    private BuildReport report(String name, byte[] bytes) {
        return BuildReport.completed(UUID.randomUUID(), "student-42", "hw-3",
                analyzer.analyze(name, bytes));
    }

    @Test
    void acceptsMain() {
        assertTrue(report("Main.java", source).isSuccessful());
    }

    @Test
    void rejectsEmptyFile() {
        assertEquals(BuildStatus.FAILED, report("Main.java", new byte[0]).status());
    }

    @Test
    void rejectsUnknownType() {
        assertFalse(report("Main.txt", source).isSuccessful());
    }

    @Test
    void rejectsMissingMain() {
        assertFalse(report("Main.java", "class Main {}".getBytes()).isSuccessful());
    }

    @Test
    void acceptsNestedSource() throws IOException {
        assertTrue(report("project.zip", archive("src/Main.java", source)).isSuccessful());
    }

    @Test
    void rejectsReadmeOnly() throws IOException {
        assertFalse(report("project.zip", archive("README.md", source)).isSuccessful());
    }

    @Test
    void rejectsFakeZip() {
        assertFalse(report("project.zip", source).isSuccessful());
    }

    @Test
    void limitsExpandedBytes() throws IOException {
        byte[] zip = archive("Main.java", new byte[20 * 1024 * 1024 + 1]);
        assertEquals("ZIP", report("large.zip", zip).checks().getFirst().name());
    }

    private byte[] archive(String name, byte[] content) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(buffer)) {
            zip.putNextEntry(new ZipEntry(name));
            zip.write(content);
            zip.closeEntry();
        }
        return buffer.toByteArray();
    }
}
