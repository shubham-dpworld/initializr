package sample.service.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.context.refresh.ContextRefresher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Watches external configuration file for changes and triggers automatic refresh. This
 * enables zero-downtime configuration updates.
 */
@Component
public class ConfigurationFileWatcher {

	private static final Logger log = LoggerFactory.getLogger(ConfigurationFileWatcher.class);

	private final ContextRefresher contextRefresher;

	private final String configLocation;

	private ExecutorService executor;

	public ConfigurationFileWatcher(ContextRefresher contextRefresher,
			@Value("${spring.config.additional-location:}") String configLocation) {
		this.contextRefresher = contextRefresher;
		this.configLocation = configLocation;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void startWatching() {
		if (configLocation == null || configLocation.isEmpty()) {
			log.info("No external config location specified. File watching disabled.");
			return;
		}

		// Extract file path from Spring's location format
		String filePath = configLocation.replace("file:", "").replace("optional:", "").trim();

		try {
			Path path = Paths.get(filePath);
			Path directory = path.getParent();

			if (directory == null || !Files.exists(directory)) {
				log.warn("Configuration directory does not exist: {}. File watching disabled.", directory);
				return;
			}

			log.info("Starting configuration file watcher for: {}", path);

			executor = Executors.newSingleThreadExecutor(r -> {
				Thread t = new Thread(r, "config-file-watcher");
				t.setDaemon(true);
				return t;
			});

			executor.submit(() -> watchConfigFile(directory, path.getFileName()));

		}
		catch (Exception e) {
			log.error("Failed to start configuration file watcher", e);
		}
	}

	private void watchConfigFile(Path directory, Path fileName) {
		try (WatchService watchService = FileSystems.getDefault().newWatchService()) {

			directory.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY,
					StandardWatchEventKinds.ENTRY_CREATE);

			log.info("Configuration file watcher started successfully");

			while (true) {
				WatchKey key = watchService.take();

				for (WatchEvent<?> event : key.pollEvents()) {
					WatchEvent.Kind<?> kind = event.kind();

					if (kind == StandardWatchEventKinds.OVERFLOW) {
						continue;
					}

					@SuppressWarnings("unchecked")
					WatchEvent<Path> ev = (WatchEvent<Path>) event;
					Path changedFile = ev.context();

					// Check if it's our config file
					if (changedFile.equals(fileName)) {
						log.info("Configuration file changed: {}. Triggering refresh...", changedFile);

						// Small delay to ensure file write is complete
						Thread.sleep(500);

						try {
							contextRefresher.refresh();
							log.info("Configuration refreshed successfully");
						}
						catch (Exception e) {
							log.error("Failed to refresh configuration", e);
						}
					}
				}

				boolean valid = key.reset();
				if (!valid) {
					log.warn("Watch key no longer valid. Stopping file watcher.");
					break;
				}
			}

		}
		catch (InterruptedException e) {
			log.info("Configuration file watcher interrupted");
			Thread.currentThread().interrupt();
		}
		catch (IOException e) {
			log.error("Error watching configuration file", e);
		}
	}

	public void stop() {
		if (executor != null) {
			executor.shutdownNow();
			log.info("Configuration file watcher stopped");
		}
	}

}