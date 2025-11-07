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

import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.project.contributor.ProjectContributor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A {@link ProjectContributor} that adds a DPW Core-specific class to the generated
 * project when the "dpw-core" dependency is selected.
 *
 * @author Shubham Sharma
 */
public class DpwCoreContributor implements ProjectContributor {

	private final ProjectDescription description;

	public DpwCoreContributor(ProjectDescription description) {
		this.description = description;
	}

	@Override
	public void contribute(Path projectRoot) throws IOException {
		// No need to check for dpw-core here - @ConditionalOnRequestedDependency handles
		// it!
		// This method only executes if dpw-core dependency is selected

		String packagePath = description.getPackageName().replace('.', '/');
		Path sourceDir = projectRoot.resolve("src/main/java/" + packagePath + "/config");
		Files.createDirectories(sourceDir);

		Path file = sourceDir.resolve("DpwCoreConfig.java");
		String content = String.format("""
				package %s.config;

				import org.springframework.context.annotation.Configuration;

				@Configuration
				public class DpwCoreConfig {
				    public DpwCoreConfig() {
				        System.out.println("DPW Core dependency detected — initializing custom setup...");
				    }
				}
				""", description.getPackageName());
		Files.writeString(file, content);
	}

}
