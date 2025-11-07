package io.spring.initializr.generator.spring.configuration;

import io.spring.initializr.generator.condition.ConditionalOnBuildSystem;
import io.spring.initializr.generator.project.ProjectGenerationConfiguration;
import io.spring.initializr.generator.spring.build.maven.MavenEnvironmentProfileContributor;
import io.spring.initializr.generator.spring.build.gradle.EnvironmentProfileGradleBuildCustomizer;
import io.spring.initializr.generator.spring.build.gradle.GradleProcessResourcesCustomizer;
import io.spring.initializr.generator.spring.documentation.EnvironmentConfigurationReadmeContributor;

import org.springframework.context.annotation.Bean;

/**
 * {@link ProjectGenerationConfiguration} for environment-specific configuration files.
 *
 * <p>This configuration automatically registers a contributor that generates
 * Spring Boot profile-specific properties files for Dev, QA, Staging, and Production
 * environments.
 *
 * <p>The generated files are placed in src/main/resources/ and include:
 * <ul>
 *   <li>application.properties - Main config with profile activation</li>
 *   <li>application-dev.properties - Development environment</li>
 *   <li>application-qa.properties - QA environment</li>
 *   <li>application-staging.properties - Staging environment</li>
 *   <li>application-prod.properties - Production environment</li>
 * </ul>
 *
 * @author Your Name
 */
@ProjectGenerationConfiguration
public class EnvironmentConfigurationProjectGenerationConfiguration {

    /**
     * Registers the {@link EnvironmentConfigurationProjectContributor} to ensure
     * environment-specific configuration files are included in every generated project.
     *
     * @return the environment configuration contributor
     */
    @Bean
    public EnvironmentConfigurationProjectContributor environmentConfigurationProjectContributor() {
        return new EnvironmentConfigurationProjectContributor();
    }

    /**
     * Registers the README documentation contributor for environment configuration guide.
     *
     * @return the environment configuration README contributor
     */
    @Bean
    public EnvironmentConfigurationReadmeContributor environmentConfigurationReadmeContributor() {
        return new EnvironmentConfigurationReadmeContributor();
    }

    /**
     * Registers the Maven profile contributor for environment-specific builds.
     * Only active when the project uses Maven as the build system.
     *
     * @return the Maven profile contributor
     */
    @Bean
    @ConditionalOnBuildSystem("maven")
    public MavenEnvironmentProfileContributor mavenEnvironmentProfileContributor() {
        return new MavenEnvironmentProfileContributor();
    }

    /**
     * Registers the Gradle build customizer for environment profiles.
     * Only active when the project uses Gradle as the build system.
     *
     * @return the Gradle build customizer
     */
    @Bean
    @ConditionalOnBuildSystem("gradle")
    public EnvironmentProfileGradleBuildCustomizer environmentProfileGradleBuildCustomizer() {
        return new EnvironmentProfileGradleBuildCustomizer();
    }

    /**
     * Registers the Gradle processResources customizer for property expansion.
     * Only active when the project uses Gradle as the build system.
     *
     * @return the Gradle processResources customizer
     */
    @Bean
    @ConditionalOnBuildSystem("gradle")
    public GradleProcessResourcesCustomizer gradleProcessResourcesCustomizer() {
        return new GradleProcessResourcesCustomizer();
    }
}