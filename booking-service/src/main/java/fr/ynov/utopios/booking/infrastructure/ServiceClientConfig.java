package fr.ynov.utopios.booking.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ServiceClientConfig {

    @Value("${services.event-service.url}")
    private String eventServiceUrl;

    @Value("${services.ticket-service.url}")
    private String ticketServiceUrl;

    @Bean
    public RestClient eventRestClient() {
        return RestClient.builder()
                .baseUrl(eventServiceUrl)
                .build();
    }

    @Bean
    public RestClient ticketRestClient() {
        return RestClient.builder()
                .baseUrl(ticketServiceUrl)
                .build();
    }
}
