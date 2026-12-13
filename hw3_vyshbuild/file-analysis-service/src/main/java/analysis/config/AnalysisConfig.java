package analysis.config;

import analysis.application.port.ArtifactProvider;
import analysis.application.services.AnalyzeSubmissionService;
import analysis.application.services.ReportQueryService;
import analysis.domain.repositories.BuildReportRepository;
import analysis.domain.services.*;
import analysis.infrastructure.clients.HttpArtifactProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import java.util.List;

@Configuration
public class AnalysisConfig {
    @Bean
    public ArtifactProvider artifactProvider(
            @Value("${STORE_URL:http://localhost:8081}") String storeUrl,
            @Value("${STORE_CONNECT_TIMEOUT_MS:2000}") int connectTimeout,
            @Value("${STORE_READ_TIMEOUT_MS:5000}") int readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        RestClient client = RestClient.builder().baseUrl(storeUrl).requestFactory(factory).build();
        return new HttpArtifactProvider(client);
    }

    @Bean
    public BuildAnalyzer buildAnalyzer() {
        return new BuildAnalyzer(List.of(new JavaFileAnalysisStrategy(), new ZipAnalysisStrategy()));
    }

    @Bean
    public AnalyzeSubmissionService analyzeSubmissionService(
            ArtifactProvider provider, BuildAnalyzer analyzer, BuildReportRepository reports) {
        return new AnalyzeSubmissionService(provider, analyzer, reports);
    }

    @Bean
    public ReportQueryService reportQueryService(BuildReportRepository reports) {
        return new ReportQueryService(reports);
    }
}
