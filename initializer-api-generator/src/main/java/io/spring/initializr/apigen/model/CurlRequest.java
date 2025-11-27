package io.spring.initializr.apigen.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CurlRequest {

	@NotBlank(message = "cURL command is required")
	private String curlCommand;

	@NotBlank(message = "Expected response is required")
	private String expectedResponse;

	@NotBlank(message = "Integration name is required")
	private String integrationName; // e.g., "payment-gateway", "user-service"

	private String description;

	private String apiName; // Default package

}
