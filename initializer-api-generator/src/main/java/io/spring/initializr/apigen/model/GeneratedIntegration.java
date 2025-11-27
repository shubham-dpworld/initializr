package io.spring.initializr.apigen.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class GeneratedIntegration {

	private String integrationId; // Unique identifier

	private String integrationName;

	private String description;

	private String basePackage;

	private Map<String, String> generatedFiles; // filename -> content

	private List<String> configProperties; // Properties to add to application.properties

	private String storagePath; // Where this integration is stored

	private ParsedCurl parsedCurl;

	private long createdAt;

}