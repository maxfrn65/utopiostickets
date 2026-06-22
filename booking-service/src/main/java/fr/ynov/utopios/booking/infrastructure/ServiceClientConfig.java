package fr.ynov.utopios.booking.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class ServiceClientConfig {

    @Value("${services.event-service.url}")
    private String eventServiceUrl;

    @Value("${services.ticket-service.url}")
    private String ticketServiceUrl;

    @Value("${aws.region:eu-west-3}")
    private String region;

    @Bean
    public RestClient eventRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(5000);
        return RestClient.builder()
                .baseUrl(eventServiceUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public RestClient ticketRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(5000);
        return RestClient.builder()
                .baseUrl(ticketServiceUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }
}