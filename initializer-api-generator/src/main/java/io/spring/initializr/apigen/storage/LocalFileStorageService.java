package io.spring.initializr.apigen.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.spring.initializr.apigen.model.GeneratedIntegration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocalFileStorageService implements IntegrationStorageService {

	private final ObjectMapper objectMapper;

	@Value("${api.generator.storage.path:./integrations}")
	private String storagePath;

	@PostConstruct
	public void init() {
		try {
			Path path = Paths.get(storagePath);
			if (!Files.exists(path)) {
				Files.createDirectories(path);
				log.info("Created storage directory: {}", storagePath);
			}
		}
		catch (IOException e) {
			log.error("Failed to create storage directory", e);
			throw new RuntimeException("Storage initialization failed", e);
		}
	}

	@Override
	public String storeIntegration(GeneratedIntegration integration) {
		String integrationId = integration.getIntegrationId();
        // String integrationName = integration.getIntegrationName();
		// Path integrationDir = Paths.get(storagePath, integrationName);

		try {

            // Files.createDirectories(integrationDir);

            Path integrationDir = Paths.get(storagePath, integrationId);

			// Create integration directory
			Files.createDirectories(integrationDir);

			// Store metadata
			Path metadataFile = integrationDir.resolve("metadata.json");
			objectMapper.writerWithDefaultPrettyPrinter().writeValue(metadataFile.toFile(), integration);

			// Store generated files
			Path srcDir = integrationDir.resolve("src");
			Files.createDirectories(srcDir);

			for (Map.Entry<String, String> entry : integration.getGeneratedFiles().entrySet()) {
				Path filePath = srcDir.resolve(entry.getKey());
				Files.writeString(filePath, entry.getValue());
			}

			// Store config properties
			if (integration.getConfigProperties() != null && !integration.getConfigProperties().isEmpty()) {
				Path configFile = integrationDir.resolve("application.properties");
				Files.write(configFile, integration.getConfigProperties());
			}

			log.info("Stored integration: {} at {}", integrationId, integrationDir);
            //log.info("Stored integration: {} at {}", integrationName, integrationDir);
			return integrationDir.toString();

		}
		catch (IOException e) {
			log.error("Failed to store integration: {}", integrationId, e);
            //log.error("Failed to store integration: {}", integrationName, e);
			throw new RuntimeException("Failed to store integration", e);
		}
	}

	@Override
	public GeneratedIntegration loadIntegration(String integrationId) {
		Path metadataFile = Paths.get(storagePath, integrationId, "metadata.json");

		if (!Files.exists(metadataFile)) {
			throw new IllegalArgumentException("Integration not found: " + integrationId);
		}

		try {
			return objectMapper.readValue(metadataFile.toFile(), GeneratedIntegration.class);
		}
		catch (IOException e) {
			log.error("Failed to load integration: {}", integrationId, e);
			throw new RuntimeException("Failed to load integration", e);
		}
	}

	@Override
	public List<GeneratedIntegration> listAllIntegrations() {
		List<GeneratedIntegration> integrations = new ArrayList<>();

		try (Stream<Path> paths = Files.list(Paths.get(storagePath))) {
			integrations = paths.filter(Files::isDirectory).map(dir -> {
				try {
					Path metadataFile = dir.resolve("metadata.json");
					if (Files.exists(metadataFile)) {
						return objectMapper.readValue(metadataFile.toFile(), GeneratedIntegration.class);
					}
				}
				catch (IOException e) {
					log.warn("Failed to load integration from: {}", dir, e);
				}
				return null;
			}).filter(integration -> integration != null).collect(Collectors.toList());
		}
		catch (IOException e) {
			log.error("Failed to list integrations", e);
		}

		return integrations;
	}

	@Override
	public void deleteIntegration(String integrationId) {
		Path integrationDir = Paths.get(storagePath, integrationId);

		try {
			if (Files.exists(integrationDir)) {
				deleteDirectory(integrationDir.toFile());
				log.info("Deleted integration: {}", integrationId);
			}
		}
		catch (IOException e) {
			log.error("Failed to delete integration: {}", integrationId, e);
			throw new RuntimeException("Failed to delete integration", e);
		}
	}

	@Override
	public boolean exists(String integrationId) {
		Path metadataFile = Paths.get(storagePath, integrationId, "metadata.json");
		return Files.exists(metadataFile);
	}

	private void deleteDirectory(File directory) throws IOException {
		if (directory.isDirectory()) {
			File[] files = directory.listFiles();
			if (files != null) {
				for (File file : files) {
					deleteDirectory(file);
				}
			}
		}
		if (!directory.delete()) {
			throw new IOException("Failed to delete: " + directory);
		}
	}

}