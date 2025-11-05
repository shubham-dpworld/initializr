package {{packageName}}.integration.documentservice;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for Document Service integration.
 * Simple setup for demo/POC.
 */
@Configuration
public class DocumentServiceConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}