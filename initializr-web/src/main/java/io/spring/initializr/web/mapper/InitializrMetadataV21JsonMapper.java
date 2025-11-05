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

package io.spring.initializr.web.mapper;

import java.util.List;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.spring.initializr.generator.version.Version.Format;
import io.spring.initializr.generator.version.VersionRange;
import io.spring.initializr.metadata.Dependency;
import io.spring.initializr.metadata.InitializrMetadata;
import io.spring.initializr.metadata.Type;

import org.springframework.hateoas.TemplateVariable;
import org.springframework.hateoas.TemplateVariables;
import org.springframework.hateoas.UriTemplate;

/**
 * A {@link InitializrMetadataJsonMapper} handling the metadata format for v2.1
 * <p>
 * Version 2.1 brings the "compatibilityRange" attribute for a dependency to restrict the
 * Spring Boot versions that can be used against it. That version also adds an additional
 * `dependencies` endpoint.
 *
 * @author Stephane Nicoll
 */
public class InitializrMetadataV21JsonMapper extends InitializrMetadataV2JsonMapper {

	private final TemplateVariables dependenciesVariables;

	/**
	 * Create a new instance.
	 */
	public InitializrMetadataV21JsonMapper() {
		this.dependenciesVariables = new TemplateVariables(
				new TemplateVariable("bootVersion", TemplateVariable.VariableType.REQUEST_PARAM));
	}

    @Override
    protected void customizeParent(ObjectNode parent, InitializrMetadata metadata) {
        super.customizeParent(parent, metadata);

        // Add boilerplate codes if available
        if (!metadata.getBoilerplateCodes().getContent().isEmpty()) {
            ArrayNode boilerplateCodesNode = nodeFactory().arrayNode();
            metadata.getBoilerplateCodes().getContent().forEach(bc -> {
                ObjectNode node = nodeFactory().objectNode();
                node.put("id", bc.getId());
                node.put("name", bc.getName());
                if (bc.getType() != null) {
                    node.put("type", bc.getType());
                }
                if (bc.getDescription() != null) {
                    node.put("description", bc.getDescription());
                }
                boilerplateCodesNode.add(node);
            });
            parent.set("boilerplateCodeOptions", boilerplateCodesNode);
        }
        singleSelect(parent, metadata.getConfigurationFileFormats());
    }

	@Override
	protected ObjectNode links(ObjectNode parent, List<Type> types, String appUrl) {
		ObjectNode links = super.links(parent, types, appUrl);
		links.set("dependencies", dependenciesLink(appUrl));
		parent.set("_links", links);
		return links;
	}

	@Override
	protected ObjectNode mapDependency(Dependency dependency) {
		ObjectNode content = mapValue(dependency);
		if (dependency.getRange() != null) {
			content.put("versionRange", formatVersionRange(dependency.getRange()));
		}
		if (dependency.getLinks() != null && !dependency.getLinks().isEmpty()) {
			content.set("_links", LinkMapper.mapLinks(dependency.getLinks()));
		}
		// Add available versions if present
		if (dependency.getAvailableVersions() != null && !dependency.getAvailableVersions().isEmpty()) {
			ArrayNode versionsArray = nodeFactory().arrayNode();
			for (Dependency.DependencyVersion version : dependency.getAvailableVersions()) {
				ObjectNode versionNode = nodeFactory().objectNode();
				versionNode.put("id", version.getId());
				versionNode.put("name", version.getName());
				versionNode.put("default", version.isDefault());
				versionsArray.add(versionNode);
			}
			content.set("versions", versionsArray);

			// Add default version as a direct field for convenience
			if (dependency.getDefaultVersion() != null) {
				content.put("defaultVersion", dependency.getDefaultVersion());
			}
		}
		return content;
	}

	protected String formatVersionRange(VersionRange versionRange) {
		return versionRange.format(Format.V1).toRangeString();
	}

	protected ObjectNode dependenciesLink(String appUrl) {
		String uri = (appUrl != null) ? appUrl + "/dependencies" : "/dependencies";
		UriTemplate uriTemplate = UriTemplate.of(uri, getDependenciesVariables());
		ObjectNode result = nodeFactory().objectNode();
		result.put("href", uriTemplate.toString());
		result.put("templated", true);
		return result;
	}

	protected TemplateVariables getDependenciesVariables() {
		return this.dependenciesVariables;
	}

}
