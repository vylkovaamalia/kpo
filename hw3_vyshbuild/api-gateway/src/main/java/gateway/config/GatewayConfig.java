package gateway.config;

import gateway.application.ports.AnalysisClient;
import gateway.application.ports.StoringClient;
import gateway.application.services.SubmitHomeworkService;
import gateway.infrastructure.clients.HttpAnalysisClient;
import gateway.infrastructure.clients.HttpStoringClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class GatewayConfig {
    @Bean
    HttpClient gatewayHttpClient(@Value("${gateway.connect-timeout}") Duration timeout) {
        return HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Bean
    StoringClient storingClient(RestClient.Builder builder, HttpClient http,
                                @Value("${gateway.store-url}") String url,
                                @Value("${gateway.store-timeout}") Duration timeout) {
        return new HttpStoringClient(client(builder, http, url, timeout));
    }

    @Bean
    AnalysisClient analysisClient(RestClient.Builder builder, HttpClient http,
                                  @Value("${gateway.analysis-url}") String url,
                                  @Value("${gateway.analysis-timeout}") Duration timeout) {
        return new HttpAnalysisClient(client(builder, http, url, timeout));
    }

    private RestClient client(RestClient.Builder builder, HttpClient http,
                              String url, Duration timeout) {
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(timeout);
        return builder.clone().baseUrl(url).requestFactory(factory).build();
    }

    @Bean
    SubmitHomeworkService submitHomeworkService(StoringClient store, AnalysisClient analysis) {
        return new SubmitHomeworkService(store, analysis);
    }
}
