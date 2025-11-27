package io.spring.initializr.apigen.generator;

import io.spring.initializr.apigen.model.AuthType;
import io.spring.initializr.apigen.model.ParsedCurl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConfigGenerator {

	public List<String> generateConfigProperties(String integrationName, ParsedCurl parsedCurl) {
		List<String> properties = new ArrayList<>();

		String prefix = toKebabCase(integrationName);

		// Add header comment
		properties.add("# " + capitalize(integrationName) + " Integration Configuration");

		// Base URL
		properties.add(prefix + ".base.url=" + parsedCurl.getBaseUrl());

		// Authentication
		if (parsedCurl.getAuthType() != AuthType.NONE) {
			switch (parsedCurl.getAuthType()) {
				case BEARER_TOKEN:
					properties.add(prefix + ".api.key=YOUR_BEARER_TOKEN_HERE");
					break;
				case API_KEY:
					properties.add(prefix + ".api.key=YOUR_API_KEY_HERE");
					break;
				case BASIC_AUTH:
					properties.add(prefix + ".username=YOUR_USERNAME_HERE");
					properties.add(prefix + ".password=YOUR_PASSWORD_HERE");
					break;
				default:
					break;
			}
		}

		// Timeout configurations (optional but good practice)
		properties.add(prefix + ".timeout.connect=5000");
		properties.add(prefix + ".timeout.read=10000");

		properties.add(""); // Empty line separator

		return properties;
	}

	public String generateRestTemplateConfig(String integrationName, String basePackage) {
		String className = capitalize(integrationName) + "RestTemplateConfig";
		String configPrefix = toKebabCase(integrationName);

		StringBuilder config = new StringBuilder();
		config.append("package ").append(basePackage).append(";\n\n");

		config.append("import org.springframework.beans.factory.annotation.Value;\n");
		config.append("import org.springframework.boot.web.client.RestTemplateBuilder;\n");
		config.append("import org.springframework.context.annotation.Bean;\n");
		config.append("import org.springframework.context.annotation.Configuration;\n");
		config.append("import org.springframework.web.client.RestTemplate;\n\n");
		config.append("import java.time.Duration;\n\n");

		config.append("@Configuration\n");
		config.append("public class ").append(className).append(" {\n\n");

		config.append("    @Value(\"${").append(configPrefix).append(".timeout.connect:5000}\")\n");
		config.append("    private int connectTimeout;\n\n");

		config.append("    @Value(\"${").append(configPrefix).append(".timeout.read:10000}\")\n");
		config.append("    private int readTimeout;\n\n");

		config.append("    @Bean\n");
		config.append("    public RestTemplate ")
			.append(toSnakeCase(integrationName))
			.append("RestTemplate(RestTemplateBuilder builder) {\n");
		config.append("        return builder\n");
		config.append("            .setConnectTimeout(Duration.ofMillis(connectTimeout))\n");
		config.append("            .setReadTimeout(Duration.ofMillis(readTimeout))\n");
		config.append("            .build();\n");
		config.append("    }\n");
		config.append("}\n");

		return config.toString();
	}

	private String capitalize(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}
		return input.substring(0, 1).toUpperCase() + input.substring(1);
	}

	private String toKebabCase(String input) {
		return input.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();
	}

	private String toSnakeCase(String input) {
		return input.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
	}

}