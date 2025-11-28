package io.spring.initializr.apigen.generator;

import com.squareup.javapoet.*;
import io.spring.initializr.apigen.model.ParsedCurl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.lang.model.element.Modifier;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ServiceGenerator {

    public String generateServiceClass(String integrationName, ParsedCurl parsedCurl, String basePackage,
                                       String responseClassName, String requestClassName) {

        String serviceName = capitalize(integrationName) + "IntegrationService";
        String configPrefix = toSnakeCase(integrationName).replace("_", ".");

        TypeSpec.Builder serviceClassBuilder = TypeSpec.classBuilder(serviceName)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(Service.class)
                .addAnnotation(Slf4j.class)
                .addAnnotation(RequiredArgsConstructor.class)
                .addField(createRestTemplateField())
                .addField(createBaseUrlField(configPrefix));

        // Only add auth field if not null
        FieldSpec authField = createAuthField(configPrefix, parsedCurl);
        if (authField != null) {
            serviceClassBuilder.addField(authField);
        }

        // Add service method
        serviceClassBuilder.addMethod(createServiceMethod(parsedCurl, responseClassName, requestClassName, basePackage));

        JavaFile javaFile = JavaFile.builder(basePackage, serviceClassBuilder.build())
                .indent("    ")
                .build();

        return javaFile.toString();
    }

	private FieldSpec createRestTemplateField() {
		return FieldSpec.builder(RestTemplate.class, "restTemplate")
			.addModifiers(Modifier.PRIVATE, Modifier.FINAL)
			.build();
	}

	private FieldSpec createBaseUrlField(String configPrefix) {
		return FieldSpec.builder(String.class, "baseUrl")
			.addModifiers(Modifier.PRIVATE)
			.addAnnotation(AnnotationSpec.builder(Value.class)
				.addMember("value", "$S", "${" + configPrefix + ".base.url}")
				.build())
			.build();
	}

	private FieldSpec createAuthField(String configPrefix, ParsedCurl parsedCurl) {
		switch (parsedCurl.getAuthType()) {
			case BEARER_TOKEN:
			case API_KEY:
				return FieldSpec.builder(String.class, "apiKey")
					.addModifiers(Modifier.PRIVATE)
					.addAnnotation(AnnotationSpec.builder(Value.class)
						.addMember("value", "$S", "${" + configPrefix + ".api.key}")
						.build())
					.build();
			default:
				return null;
		}
	}

	private MethodSpec createServiceMethod(ParsedCurl parsedCurl, String responseClassName, String requestClassName,
			String basePackage) {
		String methodName = "call" + capitalize(responseClassName.replace("Response", ""));

		ClassName responseClass = ClassName.get(basePackage, responseClassName);

		MethodSpec.Builder methodBuilder = MethodSpec.methodBuilder(methodName)
			.addModifiers(Modifier.PUBLIC)
			.returns(responseClass);

		// Add request parameter if POST/PUT/PATCH and requestClassName is provided
		boolean hasRequestBody = "POST".equals(parsedCurl.getMethod()) || "PUT".equals(parsedCurl.getMethod())
				|| "PATCH".equals(parsedCurl.getMethod());

		if (hasRequestBody && requestClassName != null) {
			ClassName requestClass = ClassName.get(basePackage, requestClassName);
			methodBuilder.addParameter(requestClass, "request");
		}

		// Build URL
		methodBuilder.addStatement("String url = baseUrl + $S", parsedCurl.getPath());

		// Add query params if present
		if (parsedCurl.getQueryParams() != null && !parsedCurl.getQueryParams().isEmpty()) {
			methodBuilder.addStatement("// TODO: Add query parameters dynamically");
		}

		// Create headers
		methodBuilder.addStatement("$T headers = new $T<>()", ClassName.get(HttpHeaders.class),
				ClassName.get(HttpHeaders.class));

		// Add content type
		methodBuilder.addStatement("headers.setContentType($T.APPLICATION_JSON)", MediaType.class);

		// Add authentication
		addAuthenticationCode(methodBuilder, parsedCurl);


        // Add ALL non-auth headers
        if (parsedCurl.getHeaders() != null && !parsedCurl.getHeaders().isEmpty()) {
            for (Map.Entry<String, String> entry : parsedCurl.getHeaders().entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();

                // Skip Authorization header (handled earlier)
                if (!key.equalsIgnoreCase("authorization")) {
                    methodBuilder.addStatement("headers.set($S, $S)", key, value);
                }
            }
        }

		// Create request entity
		if (hasRequestBody && requestClassName != null) {
			ClassName requestClass = ClassName.get(basePackage, requestClassName);
			methodBuilder.addStatement("$T<$T> requestEntity = new $T<>(request, headers, $T.$L)", HttpEntity.class,
					requestClass, HttpEntity.class, HttpMethod.class, parsedCurl.getMethod());
		}
		else {
			methodBuilder.addStatement("$T<?> requestEntity = new $T<>(headers)", HttpEntity.class, HttpEntity.class);
		}

		// Make REST call
		methodBuilder.addStatement("$T<$T> response = restTemplate.exchange(url, $T.$L, requestEntity, $T.class)",
				ResponseEntity.class, responseClass, HttpMethod.class, parsedCurl.getMethod(), responseClass);

		methodBuilder.addStatement("log.info($S, response.getStatusCode())", "API call completed with status: {}");
		methodBuilder.addStatement("return response.getBody()");

		return methodBuilder.build();
	}

	private void addAuthenticationCode(MethodSpec.Builder methodBuilder, ParsedCurl parsedCurl) {
		switch (parsedCurl.getAuthType()) {
			case BEARER_TOKEN:
				methodBuilder.addStatement("headers.setBearerAuth(apiKey)");
				break;
			case API_KEY:
				// Find the header name from parsed headers
				String headerName = findApiKeyHeaderName(parsedCurl);
				methodBuilder.addStatement("headers.set($S, apiKey)", headerName);
				break;
			case BASIC_AUTH:
				methodBuilder.addStatement("// TODO: Implement Basic Auth");
				break;
			case NONE:
			default:
				// No authentication
				break;
		}
	}

	private String findApiKeyHeaderName(ParsedCurl parsedCurl) {
		if (parsedCurl.getHeaders() != null) {
			for (String key : parsedCurl.getHeaders().keySet()) {
				if (key.toLowerCase().contains("api") && key.toLowerCase().contains("key")) {
					return key;
				}
			}
		}
		return "X-API-Key"; // Default
	}

	private String capitalize(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}
		return input.substring(0, 1).toUpperCase() + input.substring(1);
	}

	private String toSnakeCase(String input) {
		return input.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
	}

}