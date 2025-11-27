/*
 * Copyright 2012 - present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.spring.initializr.apigen.generator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.squareup.javapoet.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.lang.model.element.Modifier;
import java.io.IOException;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class PojoGenerator {

	private final ObjectMapper objectMapper;

	public Map<String, String> generatePojos(String jsonString, String basePackage, String baseName) {
		Map<String, String> generatedClasses = new HashMap<>();

		try {
            if (jsonString != null) {
                jsonString = jsonString.replace("\\\"", "\"");
            }
			JsonNode rootNode = objectMapper.readTree(jsonString);

			// Generate main class
			TypeSpec mainClass = generateClassFromJson(baseName, rootNode, basePackage, generatedClasses);

			JavaFile javaFile = JavaFile.builder(basePackage, mainClass).indent("    ").build();

			generatedClasses.put(baseName + ".java", javaFile.toString());

		}
		catch (IOException e) {
			log.error("Failed to parse JSON", e);
			throw new IllegalArgumentException("Invalid JSON format", e);
		}

		return generatedClasses;
	}

	private TypeSpec generateClassFromJson(String className, JsonNode node, String packageName,
			Map<String, String> generatedClasses) {

		TypeSpec.Builder classBuilder = TypeSpec.classBuilder(className)
			.addModifiers(Modifier.PUBLIC)
			.addAnnotation(Data.class);

		Iterator<Map.Entry<String, JsonNode>> fields = node.fields();

		while (fields.hasNext()) {
			Map.Entry<String, JsonNode> field = fields.next();
			String fieldName = toCamelCase(field.getKey());
			JsonNode fieldNode = field.getValue();

			TypeName fieldType = determineFieldType(fieldNode, fieldName, packageName, generatedClasses);

			FieldSpec fieldSpec = FieldSpec.builder(fieldType, fieldName).addModifiers(Modifier.PRIVATE).build();

			classBuilder.addField(fieldSpec);
		}

		return classBuilder.build();
	}

	private TypeName determineFieldType(JsonNode node, String fieldName, String packageName,
			Map<String, String> generatedClasses) {

		if (node.isTextual()) {
			return ClassName.get(String.class);
		}
		else if (node.isInt()) {
			return TypeName.INT;
		}
		else if (node.isLong()) {
			return TypeName.LONG;
		}
		else if (node.isDouble() || node.isFloat()) {
			return TypeName.DOUBLE;
		}
		else if (node.isBoolean()) {
			return TypeName.BOOLEAN;
		}
		else if (node.isArray()) {
			if (node.size() > 0) {
				JsonNode firstElement = node.get(0);
				TypeName elementType = determineFieldType(firstElement, fieldName, packageName, generatedClasses);
                if (elementType.isPrimitive()) {
                    elementType = elementType.box();
                }
				return ParameterizedTypeName.get(ClassName.get(List.class), elementType);
			}
			return ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(Object.class));
		}
		else if (node.isObject()) {
			String nestedClassName = capitalize(fieldName);
			TypeSpec nestedClass = generateClassFromJson(nestedClassName, node, packageName, generatedClasses);

			JavaFile nestedFile = JavaFile.builder(packageName, nestedClass).indent("    ").build();

			generatedClasses.put(nestedClassName + ".java", nestedFile.toString());

			return ClassName.get(packageName, nestedClassName);
		}

		return ClassName.get(Object.class);
	}

	private String toCamelCase(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}

		String[] parts = input.split("[_\\-]");
		StringBuilder result = new StringBuilder(parts[0].toLowerCase());

		for (int i = 1; i < parts.length; i++) {
			result.append(capitalize(parts[i]));
		}

		return result.toString();
	}

	private String capitalize(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}
		return input.substring(0, 1).toUpperCase() + input.substring(1).toLowerCase();
	}

}
