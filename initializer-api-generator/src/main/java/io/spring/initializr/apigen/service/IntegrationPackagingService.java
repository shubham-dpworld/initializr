package io.spring.initializr.apigen.service;

import io.spring.initializr.apigen.model.GeneratedIntegration;
import io.spring.initializr.apigen.storage.IntegrationStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class IntegrationPackagingService {

	private final IntegrationStorageService storageService;

	/**
	 * Prepares integration files for inclusion in project ZIP
	 */
	public Map<String, String> prepareIntegrationFiles(List<String> integrationIds, String targetPackage) {
		Map<String, String> allFiles = new HashMap<>();

		for (String integrationId : integrationIds) {
			GeneratedIntegration integration = storageService.loadIntegration(integrationId);

			// Adjust package structure
			String basePackage = integration.getBasePackage();
			Map<String, String> adjustedFiles = adjustPackageStructure(integration.getGeneratedFiles(), basePackage,
					targetPackage);

			allFiles.putAll(adjustedFiles);
		}

		return allFiles;
	}

	/**
	 * Gets config properties for selected integrations
	 */
	public List<String> getConfigProperties(List<String> integrationIds) {
		return integrationIds.stream()
			.map(storageService::loadIntegration)
			.flatMap(integration -> integration.getConfigProperties().stream())
			.toList();
	}

	/**
	 * Creates a standalone ZIP for an integration (for testing)
	 */
	public byte[] createIntegrationZip(String integrationId) throws IOException {
		GeneratedIntegration integration = storageService.loadIntegration(integrationId);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try (ZipOutputStream zos = new ZipOutputStream(baos)) {

			// Add source files
			for (Map.Entry<String, String> entry : integration.getGeneratedFiles().entrySet()) {
				String fileName = "src/main/java/" + integration.getBasePackage().replace(".", "/") + "/"
						+ entry.getKey();

				ZipEntry zipEntry = new ZipEntry(fileName);
				zos.putNextEntry(zipEntry);
				zos.write(entry.getValue().getBytes());
				zos.closeEntry();
			}

			// Add config file
			if (integration.getConfigProperties() != null && !integration.getConfigProperties().isEmpty()) {
				ZipEntry configEntry = new ZipEntry("src/main/resources/application.properties");
				zos.putNextEntry(configEntry);
				zos.write(String.join("\n", integration.getConfigProperties()).getBytes());
				zos.closeEntry();
			}

			// Add README
			ZipEntry readmeEntry = new ZipEntry("README.md");
			zos.putNextEntry(readmeEntry);
			zos.write(generateReadme(integration).getBytes());
			zos.closeEntry();
		}

		return baos.toByteArray();
	}

	private Map<String, String> adjustPackageStructure(Map<String, String> files, String sourcePackage,
			String targetPackage) {
		Map<String, String> adjusted = new HashMap<>();

		for (Map.Entry<String, String> entry : files.entrySet()) {
			String content = entry.getValue().replace("package " + sourcePackage, "package " + targetPackage);

			adjusted.put(entry.getKey(), content);
		}

		return adjusted;
	}

	private String generateReadme(GeneratedIntegration integration) {
		StringBuilder readme = new StringBuilder();

		readme.append("# ").append(integration.getIntegrationName()).append(" Integration\n\n");

		if (integration.getDescription() != null) {
			readme.append(integration.getDescription()).append("\n\n");
		}

		readme.append("## Configuration\n\n");
		readme.append("Add the following to your `application.properties`:\n\n");
		readme.append("```properties\n");
		integration.getConfigProperties().forEach(prop -> readme.append(prop).append("\n"));
		readme.append("```\n\n");

		readme.append("## Usage\n\n");
		readme.append("```java\n");
		readme.append("@Autowired\n");
		readme.append("private ")
			.append(capitalize(integration.getIntegrationName()))
			.append("IntegrationService service;\n\n");
		readme.append("// Call the service method\n");
		readme.append("var response = service.call")
			.append(capitalize(integration.getIntegrationName()))
			.append("();\n");
		readme.append("```\n");

		return readme.toString();
	}

	private String capitalize(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}
		return input.substring(0, 1).toUpperCase() + input.substring(1);
	}

}
