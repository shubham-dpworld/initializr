package sample.service.config;

import io.spring.initializr.metadata.InitializrMetadata;
import io.spring.initializr.metadata.InitializrMetadataBuilder;
import io.spring.initializr.metadata.InitializrProperties;
import io.spring.initializr.web.support.DefaultInitializrMetadataProvider;
import io.spring.initializr.web.support.InitializrMetadataUpdateStrategy;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Refreshable InitializrMetadataProvider. Dynamically rebuilds Initializr metadata from
 * externalized properties whenever configuration changes, while keeping Spring Boot
 * versions updated from SpringIoInitializrMetadataUpdateStrategy.
 */
@Component
@Primary
@RefreshScope
@EnableConfigurationProperties(InitializrProperties.class)
public class RefreshableInitializrMetadataProvider extends DefaultInitializrMetadataProvider {

	private final InitializrProperties properties;

	private final InitializrMetadataUpdateStrategy updateStrategy;

	public RefreshableInitializrMetadataProvider(InitializrProperties properties,
			InitializrMetadataUpdateStrategy updateStrategy) {
		super(InitializrMetadataBuilder.fromInitializrProperties(properties).build(), updateStrategy);
		this.properties = properties;
		this.updateStrategy = updateStrategy;
	}

	@Override
	@CacheEvict(value = "initializr.metadata", allEntries = true)
	public InitializrMetadata get() {
		// 1. Build metadata from latest external properties
		InitializrMetadata metadata = InitializrMetadataBuilder.fromInitializrProperties(this.properties).build();

		// 2. Merge Spring Boot versions dynamically from update strategy
		metadata = this.updateStrategy.update(metadata);

		return metadata;
	}

}
