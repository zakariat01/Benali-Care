package com.benali.clinic.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient clinicRestClient(RestClient.Builder builder,
                                       @Value("${app.api-base-url:http://localhost:8080/api}") String apiBaseUrl) {
        return builder.baseUrl(apiBaseUrl).build();
    }
}
