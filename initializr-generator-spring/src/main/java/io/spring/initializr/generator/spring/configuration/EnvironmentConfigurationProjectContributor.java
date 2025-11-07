package io.spring.initializr.generator.spring.configuration;

import io.spring.initializr.generator.project.contributor.ProjectContributor;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * {@link ProjectContributor} that generates environment-specific Spring Boot
 * configuration files for Dev, QA, Staging, and Production environments.
 *
 * <p>This contributor automatically creates:
 * <ul>
 *   <li>application.properties (with profile activation placeholder)</li>
 *   <li>application-dev.properties</li>
 *   <li>application-qa.properties</li>
 *   <li>application-staging.properties</li>
 *   <li>application-prod.properties</li>
 * </ul>
 *
 * <p>All files contain placeholder values intended to be replaced by CI/CD pipelines.
 *
 * @author Your Name
 */
public class EnvironmentConfigurationProjectContributor implements ProjectContributor {

    private static final String RESOURCES_DIR = "src/main/resources";

    private static final String[] ENVIRONMENTS = { "dev", "qa", "staging", "prod" };

    @Override
    public void contribute(Path projectRoot) throws IOException {
        Path resourcesPath = projectRoot.resolve(RESOURCES_DIR);
        Files.createDirectories(resourcesPath);

        // Generate main application.properties with profile activation
        generateMainApplicationProperties(resourcesPath);

        // Generate environment-specific configuration files
        for (String env : ENVIRONMENTS) {
            generateEnvironmentProperties(resourcesPath, env);
        }
    }

    /**
     * Generates the main application.properties file with profile activation placeholder.
     */
    private void generateMainApplicationProperties(Path resourcesPath) throws IOException {
        Path mainPropertiesFile = resourcesPath.resolve("application.properties");

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(mainPropertiesFile))) {
            writeFileHeader(writer, "Main Application Configuration");

            writer.println("# ===================================================================");
            writer.println("# PROFILE ACTIVATION");
            writer.println("# ===================================================================");
            writer.println("# The active profile is managed by CI/CD pipelines via the");
            writer.println("# SPRING_PROFILES_ACTIVE environment variable at runtime.");
            writer.println("# For local development, Maven/Gradle will replace this placeholder.");
            writer.println();
            writer.println("# Maven: Use -DactivatedProperties=dev during build");
            writer.println("# Gradle: Configure processResources task with expand(activatedProperties: 'dev')");
            writer.println("# Runtime: Set SPRING_PROFILES_ACTIVE=dev as environment variable");
            writer.println("spring.profiles.active=@activatedProperties@");
            writer.println();

            writer.println("# ===================================================================");
            writer.println("# COMMON CONFIGURATION (All Environments)");
            writer.println("# ===================================================================");
            writer.println("# Add shared properties here that apply across all environments");
            writer.println();
            writer.println("# Application name");
            writer.println("spring.application.name=@project.artifactId@");
            writer.println();
            writer.println("# Default server configuration (can be overridden by profiles)");
            writer.println("server.port=8080");
            writer.println("server.servlet.context-path=/");
            writer.println();
            writer.println("# JPA configuration");
            writer.println("spring.jpa.show-sql=false");
            writer.println("spring.jpa.properties.hibernate.format_sql=false");
            writer.println();
            writer.println("# Logging configuration");
            writer.println("logging.level.root=INFO");
            writer.println("logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n");
        }
    }

    /**
     * Generates environment-specific properties file with placeholder values.
     */
    private void generateEnvironmentProperties(Path resourcesPath, String environment)
            throws IOException {
        Path envPropertiesFile = resourcesPath.resolve("application-" + environment + ".properties");

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(envPropertiesFile))) {
            writeFileHeader(writer, environment.toUpperCase() + " Environment Configuration");

            writeServerConfiguration(writer, environment);
            writeDatasourceConfiguration(writer, environment);
            writeJpaConfiguration(writer, environment);
            writeLoggingConfiguration(writer, environment);
            writeSecurityConfiguration(writer, environment);
            writeActuatorConfiguration(writer, environment);
        }
    }

    private void writeFileHeader(PrintWriter writer, String title) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        writer.println("# ===================================================================");
        writer.println("# " + title);
        writer.println("# ===================================================================");
        writer.println("# Auto-generated on: " + timestamp);
        writer.println("# WARNING: This file contains PLACEHOLDER values.");
        writer.println("#          Real credentials must be injected via CI/CD pipelines.");
        writer.println("# ===================================================================");
        writer.println();
    }

    private void writeServerConfiguration(PrintWriter writer, String env) {
        writer.println("# ===================================================================");
        writer.println("# SERVER CONFIGURATION");
        writer.println("# ===================================================================");

        int port = switch (env) {
            case "dev" -> 8081;
            case "qa" -> 8082;
            case "staging" -> 8083;
            case "prod" -> 8080;
            default -> 8080;
        };

        writer.println("server.port=" + port);
        writer.println("server.servlet.context-path=/api");
        writer.println("server.compression.enabled=true");
        writer.println("server.http2.enabled=true");
        writer.println();
    }

    private void writeDatasourceConfiguration(PrintWriter writer, String env) {
        writer.println("# ===================================================================");
        writer.println("# DATABASE CONFIGURATION");
        writer.println("# ===================================================================");
        writer.println("# TODO: Replace with actual " + env.toUpperCase() + " database URL");
        writer.println("spring.datasource.url=jdbc:postgresql://db-" + env + ".example.com:5432/myapp_" + env);
        writer.println("spring.datasource.username=app_user_" + env);
        writer.println("spring.datasource.password=PLACEHOLDER_PASSWORD_" + env.toUpperCase());
        writer.println();
        writer.println("# Connection pool settings");
        writer.println("spring.datasource.hikari.maximum-pool-size=" + (env.equals("prod") ? "20" : "10"));
        writer.println("spring.datasource.hikari.minimum-idle=" + (env.equals("prod") ? "5" : "2"));
        writer.println("spring.datasource.hikari.connection-timeout=30000");
        writer.println("spring.datasource.hikari.idle-timeout=600000");
        writer.println();
    }

    private void writeJpaConfiguration(PrintWriter writer, String env) {
        writer.println("# ===================================================================");
        writer.println("# JPA / HIBERNATE CONFIGURATION");
        writer.println("# ===================================================================");

        String ddlAuto = switch (env) {
            case "dev" -> "update";
            case "qa" -> "validate";
            case "staging" -> "validate";
            case "prod" -> "validate";
            default -> "validate";
        };

        boolean showSql = env.equals("dev");

        writer.println("spring.jpa.hibernate.ddl-auto=" + ddlAuto);
        writer.println("spring.jpa.show-sql=" + showSql);
        writer.println("spring.jpa.properties.hibernate.format_sql=" + showSql);
        writer.println("spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect");
        writer.println("spring.jpa.properties.hibernate.jdbc.batch_size=20");
        writer.println("spring.jpa.properties.hibernate.order_inserts=true");
        writer.println();
    }

    private void writeLoggingConfiguration(PrintWriter writer, String env) {
        writer.println("# ===================================================================");
        writer.println("# LOGGING CONFIGURATION");
        writer.println("# ===================================================================");

        String logLevel = switch (env) {
            case "dev" -> "INFO";
            case "qa" -> "INFO";
            case "staging" -> "INFO";
            case "prod" -> "WARN";
            default -> "INFO";
        };

        writer.println("logging.level.root=" + logLevel);
        writer.println("logging.level.com.yourcompany.yourapp=" + (env.equals("dev") ? "DEBUG" : "INFO"));
        writer.println("logging.level.org.springframework.web=" + (env.equals("dev") ? "DEBUG" : "WARN"));
        writer.println("logging.level.org.hibernate.SQL=" + (env.equals("dev") ? "DEBUG" : "WARN"));
        writer.println();
        writer.println("# Log file configuration");
        writer.println("logging.file.name=/var/log/myapp/application-" + env + ".log");
        writer.println("logging.file.max-size=10MB");
        writer.println("logging.file.max-history=30");
        writer.println();
    }

    private void writeSecurityConfiguration(PrintWriter writer, String env) {
        writer.println("# ===================================================================");
        writer.println("# SECURITY CONFIGURATION");
        writer.println("# ===================================================================");
        writer.println("# JWT secret key (must be replaced by CI/CD)");
        writer.println("app.jwt.secret=PLACEHOLDER_JWT_SECRET_KEY_" + env.toUpperCase());
        writer.println("app.jwt.expiration-ms=" + (env.equals("prod") ? "3600000" : "86400000"));
        writer.println();
        writer.println("# CORS configuration");
        writer.println("app.cors.allowed-origins=https://" + env + ".yourapp.com");
        writer.println();
    }

    private void writeActuatorConfiguration(PrintWriter writer, String env) {
        writer.println("# ===================================================================");
        writer.println("# ACTUATOR / MONITORING");
        writer.println("# ===================================================================");

        boolean exposeAll = !env.equals("prod");

        writer.println("management.endpoints.web.exposure.include=" + (exposeAll ? "health,info,metrics" : "health"));
        writer.println("management.endpoint.health.show-details=" + (env.equals("dev") ? "always" : "when-authorized"));
        writer.println("management.metrics.export.prometheus.enabled=" + env.equals("prod"));
        writer.println();
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
