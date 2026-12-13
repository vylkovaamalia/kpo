package analysis.domain.services;

import analysis.domain.models.report.CheckResult;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class ZipAnalysisStrategy implements AnalysisStrategy {
    private static final int MAX_ENTRIES = 500;
    private static final int MAX_BYTES = 20 * 1024 * 1024;

    @Override
    public boolean supports(String fileName) {
        return fileName.endsWith(".zip");
    }

    @Override
    public List<CheckResult> analyze(byte[] content) {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(content))) {
            return scan(zip);
        } catch (IOException | IllegalArgumentException exception) {
            return failure("Cannot read ZIP archive");
        }
    }

    private List<CheckResult> scan(ZipInputStream zip) throws IOException {
        int remaining = MAX_BYTES;
        int entries = 0;
        int sources = 0;
        boolean main = false;
        ZipEntry entry;
        while ((entry = zip.getNextEntry()) != null) {
            if (++entries > MAX_ENTRIES) {
                return failure("Too many entries");
            }
            byte[] data = zip.readNBytes(remaining + 1);
            remaining -= data.length;
            if (remaining < 0) {
                return failure("Expanded size exceeds 20 MiB");
            }
            if (!entry.isDirectory() && entry.getName().toLowerCase(Locale.ROOT).endsWith(".java")) {
                sources++;
                main = main || JavaFileAnalysisStrategy.hasMain(data);
            }
        }
        return results(entries, sources, main);
    }

    private List<CheckResult> results(int entries, int sources, boolean main) {
        if (entries == 0) {
            return failure("Archive is empty or unreadable");
        }
        return List.of(new CheckResult("Java sources", sources > 0, "Files: " + sources),
                JavaFileAnalysisStrategy.entryPoint(main));
    }

    private List<CheckResult> failure(String message) {
        return List.of(new CheckResult("ZIP", false, message));
    }
}
