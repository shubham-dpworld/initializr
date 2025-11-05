package {{packageName}}.integration.documentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Simple Document Service Client for demo/POC.
 * Calls a public API to demonstrate integration.
 */
@Service
public class DocumentServiceClient {

    private static final Logger log = LoggerFactory.getLogger(DocumentServiceClient.class);

    private final RestTemplate restTemplate;

    public DocumentServiceClient() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Fetches data from a public API (JSONPlaceholder).
     * This is a demo method - replace with your actual Document Service API.
     */
    public String getTemplates() {
        try {
            String url = "https://jsonplaceholder.typicode.com/posts/1";

            log.info("Calling Document Service API: {}", url);

            String response = restTemplate.getForObject(url, String.class);

            log.info("Response received from Document Service");
            log.debug("Response: {}", response);

            return response;

        } catch (Exception e) {
            log.error("Error calling Document Service API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch templates", e);
        }
    }
}