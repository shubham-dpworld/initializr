package io.spring.initializr.generator.spring.build.gradle;

import io.spring.initializr.generator.buildsystem.gradle.GradleBuildSystem;
import io.spring.initializr.generator.condition.ConditionalOnBuildSystem;
import io.spring.initializr.generator.project.contributor.ProjectContributor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * {@link ProjectContributor} that adds processResources configuration to
 * Gradle build files for property expansion support.
 *
 * <p>This enables @property@ placeholder replacement in application.properties files,
 * allowing dynamic profile activation similar to Maven's resource filtering.
 *
 * @author Your Name
 */
@ConditionalOnBuildSystem(id = GradleBuildSystem.ID)
public class GradleProcessResourcesCustomizer implements ProjectContributor {

    @Override
    public void contribute(Path projectRoot) throws IOException {
        Path buildGradle = projectRoot.resolve("build.gradle");

        if (Files.exists(buildGradle)) {
            String processResourcesConfig = buildProcessResourcesConfiguration();
            Files.writeString(buildGradle, processResourcesConfig, StandardOpenOption.APPEND);
        }

        // For Gradle Kotlin DSL
        Path buildGradleKts = projectRoot.resolve("build.gradle.kts");
        if (Files.exists(buildGradleKts)) {
            String processResourcesConfig = buildProcessResourcesConfigurationKotlin();
            Files.writeString(buildGradleKts, processResourcesConfig, StandardOpenOption.APPEND);
        }
    }

    private String buildProcessResourcesConfiguration() {
        return """
			
			// Environment-specific profile activation support
			processResources {
			    filesMatching('application*.properties') {
			        expand(project.properties)
			    }
			}
			
			// Define default profile property (can be overridden via -PactivatedProperties=qa)
			if (!project.hasProperty('activatedProperties')) {
			    ext.activatedProperties = 'dev'
			}
			
			""";
    }

    private String buildProcessResourcesConfigurationKotlin() {
        return """
			
			// Environment-specific profile activation support
			tasks.withType<ProcessResources> {
			    filesMatching("application*.properties") {
			        expand(project.properties)
			    }
			}
			
			// Define default profile property (can be overridden via -PactivatedProperties=qa)
			if (!project.hasProperty("activatedProperties")) {
			    ext["activatedProperties"] = "dev"
			}
			
			""";
    }

    @Override
    public int getOrder() {
        return 100; // Run after main build file is generated
    }
}
