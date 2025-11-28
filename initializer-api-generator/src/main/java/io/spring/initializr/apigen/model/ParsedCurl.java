package io.spring.initializr.apigen.model;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ParsedCurl {

	private String method; // GET, POST, PUT, DELETE

	private String url;

	private String baseUrl; // Extracted base URL

	private String path; // Path after base URL

	private Map<String, String> queryParams;

	private Map<String, String> headers;

	private String body; // Request body for POST/PUT

	private AuthType authType;

	private String authValue; // API key, token, etc.

    private String originalCurl;

}