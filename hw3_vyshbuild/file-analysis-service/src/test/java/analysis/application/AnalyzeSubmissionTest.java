package analysis.application;

import analysis.application.exceptions.StoreException;
import analysis.application.port.ArtifactProvider;
import analysis.application.services.AnalyzeSubmissionService;
import analysis.config.AnalysisConfig;
import analysis.domain.models.report.BuildStatus;
import analysis.infrastructure.repositories.InMemoryBuildReportRepository;
import analysis.presentation.controllers.ReportController;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AnalyzeSubmissionTest {
    private final UUID id = UUID.randomUUID();
    private final UUID artifact = UUID.randomUUID();
    private final AnalysisConfig config = new AnalysisConfig();
    private final InMemoryBuildReportRepository reports = new InMemoryBuildReportRepository();
    private HttpServer server;
    private String url;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
        url = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private ReportController controller(int readTimeout) {
        ArtifactProvider provider = config.artifactProvider(url, 1000, readTimeout);
        AnalyzeSubmissionService service = config.analyzeSubmissionService(
                provider, config.buildAnalyzer(), reports);
        return new ReportController(service, config.reportQueryService(reports));
    }

    private void serve(String source, long size) {
        String metadata = """
                {"id":"%s","artifactId":"%s","studentId":"s","assignmentId":"hw-3",
                "originalName":"Main.java","size":%d,"contentType":"text/plain"}
                """.formatted(id, artifact, size);
        reply("/submissions/" + id, "application/json", metadata);
        reply("/artifacts/" + artifact, "application/octet-stream", source);
    }

    private void reply(String path, String type, String value) {
        server.createContext(path, exchange -> {
            try (exchange) {
                byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", type);
                exchange.sendResponseHeaders(200, bytes.length == 0 ? -1 : bytes.length);
                if (bytes.length > 0) {
                    exchange.getResponseBody().write(bytes);
                }
            }
        });
    }

    @Test
    void reusesReportEvenIfStoreStops() {
        String code = "class Main { public static void main(String[] args) {} }";
        serve(code, code.length());
        ReportController api = controller(2000);
        var request = new ReportController.Request(id);
        var first = api.create(request);
        assertEquals(201, first.getStatusCode().value());
        server.stop(0);
        server = null;
        var second = api.create(request);
        assertEquals(200, second.getStatusCode().value());
        assertEquals(first.getBody(), second.getBody());
        assertEquals(1, api.list("hw-3").successful());
        assertEquals(1, api.list("hw-3").total());
    }

    @Test
    void emptyFileCreatesFailedReport() {
        serve("", 0);
        ReportController api = controller(2000);
        assertEquals(201, api.create(new ReportController.Request(id)).getStatusCode().value());
        assertEquals(BuildStatus.FAILED, api.list("hw-3").reports().getFirst().status());
    }

    private void verifyFailure(int expected, int timeout) {
        ReportController api = controller(timeout);
        StoreException error = assertThrows(StoreException.class,
                () -> api.create(new ReportController.Request(id)));
        assertEquals(expected, api.handleStoreException(error).getStatusCode().value());
        assertEquals(0, api.list("hw-3").total());
    }

    @Test
    void missingSubmission() {
        verifyFailure(404, 2000);
    }

    @Test
    void missingBytes() {
        serve("", 13);
        verifyFailure(502, 2000);
    }

    @Test
    void unavailableStore() {
        server.stop(0);
        server = null;
        verifyFailure(503, 2000);
    }

    @Test
    void slowStore() {
        server.createContext("/submissions/", exchange -> {
            try (exchange) {
                Thread.sleep(800);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
        verifyFailure(504, 150);
    }
}
