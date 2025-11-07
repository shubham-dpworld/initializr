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

import io.spring.initializr.generator.project.contributor.ProjectContributor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A {@link ProjectContributor} that adds a global HelloWorld class to the generated
 * project.
 *
 * <p>
 * This contributor creates a simple Java class at
 * {@code src/main/java/com/dpw/helloworld/HelloWorld.java}.
 * </p>
 *
 * @author Shubham Sharma
 */
public class GlobalHelloWorldContributor implements ProjectContributor {

	/**
	 * Contribute the HelloWorld class to the generated project.
	 * @param projectRoot the root of the generated project
	 * @throws IOException if the directories or file cannot be created
	 */
	@Override
	public void contribute(Path projectRoot) throws IOException {
		Path sourceDir = projectRoot.resolve("src/main/java/com/dpw/helloworld");
		Files.createDirectories(sourceDir);

		Path file = sourceDir.resolve("HelloWorld.java");
		String content = "" + "package com.dpw.helloworld;\n\n" + "/**\n"
				+ " * A simple HelloWorld class for demonstration purposes.\n" + " */\n"
				+ "public class HelloWorld {\n\n" + "    /**\n" + "     * Main method to print a message.\n"
				+ "     *\n" + "     * @param args command-line arguments\n" + "     */\n"
				+ "    public static void main(String[] args) {\n"
				+ "        System.out.println(\"Hello DP World!\");\n" + "    }\n\n" + "}\n";

		Files.writeString(file, content);
	}

}
