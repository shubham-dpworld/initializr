package io.spring.initializr.apigen.service;

import io.spring.initializr.apigen.generator.ConfigGenerator;
import io.spring.initializr.apigen.generator.PojoGenerator;
import io.spring.initializr.apigen.generator.ReadmeGenerator;
import io.spring.initializr.apigen.generator.ServiceGenerator;
import io.spring.initializr.apigen.model.CurlRequest;
import io.spring.initializr.apigen.model.GeneratedIntegration;
import io.spring.initializr.apigen.model.ParsedCurl;
import io.spring.initializr.apigen.parser.CurlParser;
import io.spring.initializr.apigen.parser.CurlStringUtils;
import io.spring.initializr.apigen.storage.IntegrationStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApiGenerationService {

    private final CurlParser curlParser;
    private final CurlStringUtils curlStringUtils;
    private final PojoGenerator pojoGenerator;
    private final ServiceGenerator serviceGenerator;
    private final ConfigGenerator configGenerator;
    private final IntegrationStorageService storageService;
    private final ReadmeGenerator readmeGenerator;
    public GeneratedIntegration generateIntegration(CurlRequest request) {
        log.info("Starting integration generation for: {}", request.getIntegrationName());

        // create Base Package

        String basePackage = "{{packageName}}.integration." + request.getIntegrationName() + "." + request.getApiName();
        log.info("base Package : {}", basePackage);


        // Normalize cURL command from UI
        String normalizedCurl = curlStringUtils.normalizeCurlFromUI(request.getCurlCommand());
        log.debug("Normalized cURL: {}", normalizedCurl);

        // 1. Parse cURL
        ParsedCurl parsedCurl = curlParser.parse(normalizedCurl);
        log.debug("Parsed cURL: {}", parsedCurl);

        // 2. Generate POJOs
        Map<String, String> generatedFiles = new HashMap<>();

        // Response POJO (always generated)
        String responseClassName = capitalize(request.getIntegrationName()) + "Response";
        Map<String, String> responsePojos = pojoGenerator.generatePojos(
                request.getExpectedResponse(),
                basePackage,
                responseClassName
        );
        generatedFiles.putAll(responsePojos);

        // Request POJO (if method has body: POST/PUT/PATCH)
        String requestClassName = null;
        if (hasRequestBody(parsedCurl)) {
            requestClassName = capitalize(request.getIntegrationName()) + "Request";

            // Use cURL body if present, otherwise create empty request object
            String requestJson = parsedCurl.getBody() != null && !parsedCurl.getBody().isEmpty()
                    ? parsedCurl.getBody()
                    : "{}"; // Empty object for methods that expect body but none provided

            Map<String, String> requestPojos = pojoGenerator.generatePojos(
                    requestJson,
                    basePackage,
                    requestClassName
            );
            generatedFiles.putAll(requestPojos);
        }

        // 3. Generate Service Class
        String serviceClass = serviceGenerator.generateServiceClass(
                request.getIntegrationName(),
                parsedCurl,
                basePackage,
                responseClassName,
                requestClassName  // Pass request class name (can be null)
        );
        String serviceName = capitalize(request.getIntegrationName()) + "IntegrationService.java";
        generatedFiles.put(serviceName, serviceClass);

        // 4. Generate RestTemplate Config
        String restTemplateConfig = configGenerator.generateRestTemplateConfig(
                request.getIntegrationName(),
                basePackage
        );
        String configName = capitalize(request.getIntegrationName()) + "RestTemplateConfig.java";
        generatedFiles.put(configName, restTemplateConfig);

        // 5. Generate Config Properties
        List<String> configProperties = configGenerator.generateConfigProperties(
                request.getIntegrationName(),
                parsedCurl
        );

        // generate Readme file
        String readmeContent = readmeGenerator.generateReadme(
                request.getIntegrationName(),
                parsedCurl,
                requestClassName,
                responseClassName,
                basePackage
        );

        generatedFiles.put("README.md", readmeContent);

        // 6. Create GeneratedIntegration object
        String integrationId = UUID.randomUUID().toString();
        GeneratedIntegration integration = GeneratedIntegration.builder()
                .integrationId(integrationId)
                .integrationName(request.getIntegrationName())
                .description(request.getDescription())
                .basePackage(basePackage)
                .generatedFiles(generatedFiles)
                .configProperties(configProperties)
                .parsedCurl(parsedCurl)
                .createdAt(System.currentTimeMillis())
                .build();

        // 7. Store integration
        String storagePath = storageService.storeIntegration(integration);
        integration.setStoragePath(storagePath);

        log.info("Integration generated successfully: {}", integrationId);
        return integration;
    }

    public GeneratedIntegration getIntegration(String integrationId) {
        return storageService.loadIntegration(integrationId);
    }

    public List<GeneratedIntegration> listAllIntegrations() {
        return storageService.listAllIntegrations();
    }

    public void deleteIntegration(String integrationId) {
        storageService.deleteIntegration(integrationId);
    }

    private String capitalize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    private boolean hasRequestBody(ParsedCurl parsedCurl) {
        String method = parsedCurl.getMethod();
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method);
    }
}