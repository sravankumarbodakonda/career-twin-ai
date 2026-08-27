package com.careertwin.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
public class AiServiceClientConfig {

    @Bean
    public RestClient aiServiceRestClient(
            @Value("${app.ai-service.base-url}") String baseUrl,
            @Value("${app.ai-service.internal-token}") String internalToken) {
        // The JDK HttpClient RestClient defaults to would attempt an HTTP/2 cleartext
        // upgrade, which ai-service's uvicorn server (HTTP/1.1 only) rejects outright.
        // Pinning HTTP/1.1 here keeps every call to ai-service working.
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .defaultHeader("X-Internal-Service-Token", internalToken)
                .build();
    }
}
