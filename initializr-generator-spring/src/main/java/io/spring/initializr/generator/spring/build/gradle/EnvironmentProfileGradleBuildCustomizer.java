package io.spring.initializr.generator.spring.build.gradle;

import io.spring.initializr.generator.buildsystem.gradle.GradleBuild;
import io.spring.initializr.generator.spring.build.BuildCustomizer;

/**
 * {@link BuildCustomizer} for Gradle builds that adds environment-specific
 * configuration for Spring Boot profile activation.
 *
 * <p>This customizer automatically configures the processResources task to
 * enable property expansion for @property@ placeholders in application.properties.
 *
 * <p>Users can activate profiles via:
 * <pre>
 * # Gradle property
 * ./gradlew bootRun -PactivatedProperties=qa
 *
 * # Or via command-line args
 * ./gradlew bootRun --args='--spring.profiles.active=qa'
 *
 * # Or via environment variable
 * SPRING_PROFILES_ACTIVE=qa ./gradlew bootRun
 * </pre>
 *
 * @author Your Name
 */
public class EnvironmentProfileGradleBuildCustomizer implements BuildCustomizer<GradleBuild> {

    @Override
    public void customize(GradleBuild build) {
        // Gradle doesn't need explicit profile configuration like Maven
        // Property expansion is handled via the processResources task
        // which we'll configure in the build.gradle file via a separate contributor

        // Add a custom property for default profile
        build.properties().property("activatedProperties", "dev");
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
