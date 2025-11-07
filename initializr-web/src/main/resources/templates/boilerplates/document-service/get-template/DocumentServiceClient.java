package {{packageName}}.integration.documentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Document Service Client Template
 *
 * This class demonstrates integration with an external Document Service.
 * Replace placeholders with actual configuration values in your environment.
 */
@Service
public class DocumentServiceClient {

    private static final Logger log = LoggerFactory.getLogger(DocumentServiceClient.class);

    private final RestTemplate restTemplate;

    // Base URL of the Document Service API (can come from application properties or DB)
    @Value("${document.service.base-url}")
    private String documentServiceBaseUrl; // ← Example fallback for demo; override via config

    // Endpoint to fetch templates (configurable per service)
    @Value("${document.service.templates-endpoint}")
    private String templatesEndpoint; // ← Typically stored in config or environment variable

    public DocumentServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Fetches document templates from the configured Document Service API.
     *
     * Replace placeholder values with real API details.
     */
    public String getTemplates() {
        try {
            // Build the complete URL dynamically using placeholders
            String url = documentServiceBaseUrl + templatesEndpoint;

            log.info("Calling Document Service API: {}", url);

            String response = restTemplate.getForObject(url, String.class);

            log.info("Response received from Document Service");
            log.info("Response: {}", response);

            return response;

        } catch (Exception e) {
            log.error("Error calling Document Service API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch templates", e);
        }
    }
}