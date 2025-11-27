package io.spring.initializr.web.controller;

import io.spring.initializr.apigen.model.CurlRequest;
import io.spring.initializr.apigen.model.GeneratedIntegration;
import io.spring.initializr.apigen.service.ApiGenerationService;
import io.spring.initializr.apigen.service.IntegrationPackagingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/integrations")
@Slf4j
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ApiGenerationController {

    private final ApiGenerationService generationService;
    private final IntegrationPackagingService packagingService;

    /**
     * Generate a new API integration from cURL
     */
    @PostMapping("/generate")
    public ResponseEntity<GeneratedIntegration> generateIntegration(
            @Valid @RequestBody CurlRequest request) {

        log.info("Received integration generation request: {}", request.getIntegrationName());

        try {
            GeneratedIntegration integration = generationService.generateIntegration(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(integration);
        } catch (IllegalArgumentException e) {
            log.error("Validation error", e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Failed to generate integration", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * List all available integrations
     */
    @GetMapping
    public ResponseEntity<List<GeneratedIntegration>> listIntegrations() {
        List<GeneratedIntegration> integrations = generationService.listAllIntegrations();
        return ResponseEntity.ok(integrations);
    }

    /**
     * Get specific integration details
     */
    @GetMapping("/{integrationId}")
    public ResponseEntity<GeneratedIntegration> getIntegration(
            @PathVariable String integrationId) {

        try {
            GeneratedIntegration integration = generationService.getIntegration(integrationId);
            return ResponseEntity.ok(integration);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Download integration as ZIP (for testing)
     */
    @GetMapping("/{integrationId}/download")
    public ResponseEntity<byte[]> downloadIntegration(
            @PathVariable String integrationId) {

        try {
            byte[] zipBytes = packagingService.createIntegrationZip(integrationId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", integrationId + ".zip");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(zipBytes);

        } catch (IOException e) {
            log.error("Failed to create ZIP", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete an integration
     */
    @DeleteMapping("/{integrationId}")
    public ResponseEntity<Void> deleteIntegration(@PathVariable String integrationId) {
        try {
            generationService.deleteIntegration(integrationId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Failed to delete integration", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get integration files (for project generation)
     */
    @PostMapping("/files")
    public ResponseEntity<Map<String, Object>> getIntegrationFiles(
            @RequestBody Map<String, Object> request) {

        @SuppressWarnings("unchecked")
        List<String> integrationIds = (List<String>) request.get("integrationIds");
        String targetPackage = (String) request.getOrDefault("targetPackage", "com.example");

        Map<String, String> files = packagingService.prepareIntegrationFiles(integrationIds, targetPackage);
        List<String> configProps = packagingService.getConfigProperties(integrationIds);

        Map<String, Object> response = new HashMap<>();
        response.put("files", files);
        response.put("configProperties", configProps);

        return ResponseEntity.ok(response);
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "api-generator");
        return ResponseEntity.ok(status);
    }
}
