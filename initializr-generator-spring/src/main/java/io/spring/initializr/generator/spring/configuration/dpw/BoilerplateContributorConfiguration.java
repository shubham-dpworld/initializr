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

package io.spring.initializr.generator.spring.configuration.dpw;

import io.spring.initializr.generator.condition.ConditionalOnBoilerplateCode;
import io.spring.initializr.generator.condition.ConditionalOnRequestedDependency;
import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.project.ProjectGenerationConfiguration;

import org.springframework.context.annotation.Bean;

/**
 * Configuration class to register project contributors.
 * <p>
 * This class registers the {@link GlobalHelloWorldContributor} bean so it will
 * automatically contribute the global HelloWorld class to every generated project.
 * </p>
 *
 * @author Shubham Sharma
 */
@ProjectGenerationConfiguration
public class BoilerplateContributorConfiguration {

	// This bean GlobalHelloWorldContributor
	@Bean
	public GlobalHelloWorldContributor globalHelloWorldContributor() {
		return new GlobalHelloWorldContributor();
	}

	// This bean DpwCoreContributor
	@Bean
	@ConditionalOnRequestedDependency("dpw-core")
	public DpwCoreContributor dpwCoreContributor(ProjectDescription description) {
		return new DpwCoreContributor(description);
	}

    @Bean
    @ConditionalOnBoilerplateCode("get-template")
    public BoilerplateCodeContributor getTemplateBoilerplateContributor(ProjectDescription description) {
        return new BoilerplateCodeContributor(
                "classpath:templates/boilerplates/document-service/get-template",
                "src/main/java/#{packageName}/integration/documentservice",
                description
        );
    }

    // this is for testing
    @Bean
    @ConditionalOnBoilerplateCode("test-json-api")
    public BoilerplateCodeContributor getTestBolierPlateContributor(ProjectDescription description) {
        return new BoilerplateCodeContributor(
                "classpath:templates/boilerplates/integrations/c80a686f-dd97-402b-9057-f98048334976",
                "src/main/java/#{packageName}/integration/infoService/getInfo",
                description
        );
    }

    @Bean
    @ConditionalOnBoilerplateCode("azure-service-bus")
    public BoilerplateCodeContributor mailMergeBoilerplateContributor(ProjectDescription description) {
        return new BoilerplateCodeContributor(
                "classpath:templates/boilerplates/service-bus",
                "src/main/java/#{packageName}/servicebus",
                description
        );
    }

}
