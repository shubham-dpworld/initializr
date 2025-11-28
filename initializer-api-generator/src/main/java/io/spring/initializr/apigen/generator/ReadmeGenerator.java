package io.spring.initializr.apigen.generator;

import io.spring.initializr.apigen.model.ParsedCurl;
import org.springframework.stereotype.Component;

@Component
public class ReadmeGenerator {

    public String generateReadme(String integrationName,
                                 ParsedCurl parsedCurl,
                                 String requestClassName,
                                 String responseClassName,
                                 String basePackage) {

        StringBuilder sb = new StringBuilder();

        sb.append("# ").append(capitalize(integrationName)).append(" Integration\n\n");

        sb.append("## Overview\n");
        sb.append("This integration was generated from the provided cURL command.\n\n");

        sb.append("### Original cURL\n```\n");
        sb.append(parsedCurl.getOriginalCurl()).append("\n```\n\n");

        sb.append("## Configuration Required\n");
        sb.append("Before running the application, ensure these properties are set:\n\n");

        sb.append("```\n");
        sb.append(integrationName.toLowerCase()).append(".base.url=<API Base URL>\n");

        if (parsedCurl.getAuthType().isTokenBased()) {
            sb.append(integrationName.toLowerCase()).append(".api.key=<API Key or Token>\n");
        }
        sb.append("```\n\n");

        if (parsedCurl.getHeaders() != null && !parsedCurl.getHeaders().isEmpty()) {
            sb.append("### Additional Headers Used\n");
            sb.append("```\n");
            parsedCurl.getHeaders().forEach((k, v) -> sb.append(k).append(": ").append(v).append("\n"));
            sb.append("```\n\n");
        }

        sb.append("## Generated Files\n");
        sb.append("- **Service Class:** ").append(basePackage).append(".")
                .append(capitalize(integrationName)).append("IntegrationService\n");
        sb.append("- **Response Model:** ").append(basePackage).append(".")
                .append(responseClassName).append("\n");

        if (requestClassName != null) {
            sb.append("- **Request Model:** ").append(basePackage).append(".")
                    .append(requestClassName).append("\n");
        }

        sb.append("\n## Usage\n");
        sb.append("Autowire the service and call the generated method:\n\n");

        sb.append("```java\n");
        sb.append("@Autowired\n");
        sb.append(capitalize(integrationName)).append("IntegrationService service;\n\n");
        sb.append("var response = service.call").append(responseClassName.replace("Response", "")).append("(");

        if (requestClassName != null) sb.append("new ").append(requestClassName).append("()");
        sb.append(");\n");
        sb.append("```\n");

        return sb.toString();
    }

    private String capitalize(String input) {
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }
}
