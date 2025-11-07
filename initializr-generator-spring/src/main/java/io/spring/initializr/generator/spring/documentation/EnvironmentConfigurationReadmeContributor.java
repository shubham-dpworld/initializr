package io.spring.initializr.generator.spring.documentation;

import io.spring.initializr.generator.project.contributor.ProjectContributor;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * {@link ProjectContributor} that adds environment configuration documentation
 * to the project's README.md file.
 *
 * @author Your Name
 */
public class EnvironmentConfigurationReadmeContributor implements ProjectContributor {

    @Override
    public void contribute(Path projectRoot) throws IOException {
        Path readmeFile = projectRoot.resolve("ENVIRONMENT-CONFIG.md");

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(readmeFile))) {
            writeEnvironmentConfigurationGuide(writer);
        }
    }

    private void writeEnvironmentConfigurationGuide(PrintWriter writer) {
        writer.println("# Environment Configuration Guide");
        writer.println();
        writer.println("This project includes pre-configured environment-specific configuration files for:");
        writer.println();
        writer.println("- **Dev** (`application-dev.properties`)");
        writer.println("- **QA** (`application-qa.properties`)");
        writer.println("- **Staging** (`application-staging.properties`)");
        writer.println("- **Production** (`application-prod.properties`)");
        writer.println();
        writer.println("## 🚀 Activating Profiles");
        writer.println();
        writer.println("### Local Development");
        writer.println();
        writer.println("**Option 1: Maven Profile Activation**");
        writer.println("```bash");
        writer.println("mvn spring-boot:run -Dspring-boot.run.profiles=dev");
        writer.println("```");
        writer.println();
        writer.println("**Option 2: Gradle Profile Activation**");
        writer.println("```bash");
        writer.println("./gradlew bootRun --args='--spring.profiles.active=dev'");
        writer.println("```");
        writer.println();
        writer.println("**Option 3: Environment Variable**");
        writer.println("```bash");
        writer.println("export SPRING_PROFILES_ACTIVE=dev");
        writer.println("mvn spring-boot:run");
        writer.println("```");
        writer.println();
        writer.println("### CI/CD Pipeline Configuration");
        writer.println();
        writer.println("#### Jenkins");
        writer.println("```groovy");
        writer.println("environment {");
        writer.println("    SPRING_PROFILES_ACTIVE = \"${env.DEPLOY_ENV}\"  // dev, qa, staging, prod");
        writer.println("}");
        writer.println("```");
        writer.println();
        writer.println("#### GitLab CI");
        writer.println("```yaml");
        writer.println("deploy:dev:");
        writer.println("  variables:");
        writer.println("    SPRING_PROFILES_ACTIVE: \"dev\"");
        writer.println("  script:");
        writer.println("    - java -jar app.jar");
        writer.println("```");
        writer.println();
        writer.println("#### GitHub Actions");
        writer.println("```yaml");
        writer.println("- name: Deploy to Dev");
        writer.println("  run: java -Dspring.profiles.active=dev -jar app.jar");
        writer.println("  env:");
        writer.println("    SPRING_PROFILES_ACTIVE: dev");
        writer.println("```");
        writer.println();
        writer.println("#### Kubernetes Deployment");
        writer.println("```yaml");
        writer.println("apiVersion: v1");
        writer.println("kind: Deployment");
        writer.println("spec:");
        writer.println("  template:");
        writer.println("    spec:");
        writer.println("      containers:");
        writer.println("      - name: app");
        writer.println("        env:");
        writer.println("        - name: SPRING_PROFILES_ACTIVE");
        writer.println("          value: \"prod\"");
        writer.println("```");
        writer.println();
        writer.println("#### Docker Run");
        writer.println("```bash");
        writer.println("docker run -e SPRING_PROFILES_ACTIVE=prod -p 8080:8080 myapp:latest");
        writer.println("```");
        writer.println();
        writer.println("## 🔐 Security Best Practices");
        writer.println();
        writer.println("⚠️ **WARNING**: The generated configuration files contain PLACEHOLDER values.");
        writer.println();
        writer.println("### For Production Deployments:");
        writer.println();
        writer.println("1. **Never commit real credentials** to version control");
        writer.println("2. **Use secrets management tools**:");
        writer.println("   - AWS Secrets Manager");
        writer.println("   - HashiCorp Vault");
        writer.println("   - Kubernetes Secrets");
        writer.println("   - Azure Key Vault");
        writer.println();
        writer.println("3. **Inject secrets at runtime**:");
        writer.println("```bash");
        writer.println("# Environment variables override properties files");
        writer.println("export SPRING_DATASOURCE_URL=\"jdbc:postgresql://prod-db.example.com:5432/myapp\"");
        writer.println("export SPRING_DATASOURCE_USERNAME=\"prod_user\"");
        writer.println("export SPRING_DATASOURCE_PASSWORD=\"${SECRET_DB_PASSWORD}\"");
        writer.println("java -jar app.jar");
        writer.println("```");
        writer.println();
        writer.println("4. **Use externalized configuration**:");
        writer.println("```bash");
        writer.println("# Spring Boot supports loading config from external locations");
        writer.println("java -jar app.jar --spring.config.location=file:/etc/myapp/application.properties");
        writer.println("```");
        writer.println();
        writer.println("## 📋 Environment-Specific Configuration");
        writer.println();
        writer.println("| Environment | Port | Database | Log Level | DDL Auto |");
        writer.println("|-------------|------|----------|-----------|----------|");
        writer.println("| Dev         | 8081 | db-dev   | DEBUG     | update   |");
        writer.println("| QA          | 8082 | db-qa    | INFO      | validate |");
        writer.println("| Staging     | 8083 | db-staging | INFO    | validate |");
        writer.println("| Production  | 8080 | db-prod  | WARN      | validate |");
        writer.println();
        writer.println("## 🧪 Testing Profile Configuration");
        writer.println();
        writer.println("Verify the active profile:");
        writer.println("```bash");
        writer.println("curl http://localhost:8080/actuator/env | jq '.activeProfiles'");
        writer.println("```");
        writer.println();
        writer.println("## 📚 Additional Resources");
        writer.println();
        writer.println("- [Spring Boot Profiles Documentation](https://docs.spring.io/spring-boot/reference/features/profiles.html)");
        writer.println("- [Externalized Configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html)");
        writer.println("- [Spring Boot DevOps Best Practices](https://spring.io/guides/gs/spring-boot-docker)");
    }

    @Override
    public int getOrder() {
        return 1; // After main contributors
    }
}