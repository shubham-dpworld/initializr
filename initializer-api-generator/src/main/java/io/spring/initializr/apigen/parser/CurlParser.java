package io.spring.initializr.apigen.parser;

import io.spring.initializr.apigen.model.AuthType;
import io.spring.initializr.apigen.model.ParsedCurl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class CurlParser {

	public ParsedCurl parse(String curlCommand) {
		log.debug("Parsing cURL command: {}", curlCommand);

		// Remove 'curl' prefix and clean up
		String cleaned = curlCommand.trim()
			.replaceFirst("^curl\\s+", "")
			.replaceAll("\\\\\\s*\\n\\s*", " ") // Handle line breaks
			.trim();

		ParsedCurl.ParsedCurlBuilder builder = ParsedCurl.builder();

		// Extract HTTP method
		String method = extractMethod(cleaned);
		builder.method(method);

		// Extract URL
		String url = extractUrl(cleaned);
		builder.url(url);

		// Parse URL components
		URI uri = URI.create(url);
		String baseUrl = uri.getScheme() + "://" + uri.getHost() + (uri.getPort() > 0 ? ":" + uri.getPort() : "");
		builder.baseUrl(baseUrl);
		builder.path(uri.getPath());

		// Extract query params
		Map<String, String> queryParams = extractQueryParams(uri.getQuery());
		builder.queryParams(queryParams);

		// Extract headers
		Map<String, String> headers = extractHeaders(cleaned);
		builder.headers(headers);

		// Extract body
		String body = extractBody(cleaned);
		builder.body(body);

		// Detect authentication
		AuthType authType = detectAuthType(headers);
		builder.authType(authType);

		String authValue = extractAuthValue(headers, authType);
		builder.authValue(authValue);
        builder.originalCurl(curlCommand);
		return builder.build();
	}

	private String extractMethod(String curl) {
		Pattern pattern = Pattern.compile("-X\\s+(GET|POST|PUT|DELETE|PATCH)");
		Matcher matcher = pattern.matcher(curl);
		if (matcher.find()) {
			return matcher.group(1);
		}

		// Default to POST if body is present, else GET
		if (curl.contains("-d ") || curl.contains("--data")) {
			return "POST";
		}
		return "GET";
	}

	private String extractUrl(String curl) {
		// Match URL (quoted or unquoted)
		Pattern pattern = Pattern.compile("'([^']*)'|\"([^\"]*)\"|(https?://[^\\s]+)");
		Matcher matcher = pattern.matcher(curl);

		while (matcher.find()) {
			String url = matcher.group(1) != null ? matcher.group(1)
					: matcher.group(2) != null ? matcher.group(2) : matcher.group(3);

			if (url != null && url.startsWith("http")) {
				return url;
			}
		}

		throw new IllegalArgumentException("Could not extract URL from cURL command");
	}

	private Map<String, String> extractQueryParams(String query) {
		Map<String, String> params = new HashMap<>();
		if (query == null || query.isEmpty()) {
			return params;
		}

		String[] pairs = query.split("&");
		for (String pair : pairs) {
			String[] kv = pair.split("=", 2);
			if (kv.length == 2) {
				params.put(kv[0], kv[1]);
			}
		}
		return params;
	}

	private Map<String, String> extractHeaders(String curl) {
		Map<String, String> headers = new HashMap<>();

		Pattern pattern = Pattern.compile("-H\\s+['\"]([^:]+):\\s*([^'\"]+)['\"]");
		Matcher matcher = pattern.matcher(curl);

		while (matcher.find()) {
			String key = matcher.group(1).trim();
			String value = matcher.group(2).trim();
			headers.put(key, value);
		}

		return headers;
	}

    private String extractBody(String curl) {
        Pattern pattern = Pattern.compile("(?:-d|--data|--data-raw|--data-binary)\\s+(['\"])(.*?)\\1", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(curl);

        if (matcher.find()) {
            String body = matcher.group(2).trim();
            log.debug("Extracted body raw: {}", body);
            return body;
        }

        return null;
    }



    private AuthType detectAuthType(Map<String, String> headers) {
		for (Map.Entry<String, String> entry : headers.entrySet()) {
			String key = entry.getKey().toLowerCase();
			String value = entry.getValue();

			if (key.equals("authorization")) {
				if (value.toLowerCase().startsWith("bearer")) {
					return AuthType.BEARER_TOKEN;
				}
				else if (value.toLowerCase().startsWith("basic")) {
					return AuthType.BASIC_AUTH;
				}
				return AuthType.CUSTOM_HEADER;
			}

			if (key.contains("api") && key.contains("key")) {
				return AuthType.API_KEY;
			}
		}

		return AuthType.NONE;
	}

	private String extractAuthValue(Map<String, String> headers, AuthType authType) {
		if (authType == AuthType.NONE) {
			return null;
		}

		for (Map.Entry<String, String> entry : headers.entrySet()) {
			String key = entry.getKey().toLowerCase();
			String value = entry.getValue();

			if (key.equals("authorization")) {
				return value.replaceFirst("^(Bearer|Basic)\\s+", "");
			}

			if (authType == AuthType.API_KEY && key.contains("api") && key.contains("key")) {
				return value;
			}
		}

		return null;
	}

}
