package io.spring.initializr.generator.spring.configuration.dpw;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.spring.initializr.generator.project.ProjectDescription;

import io.spring.initializr.generator.project.contributor.ProjectContributor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.util.StreamUtils;

public class BoilerplateCodeContributor implements ProjectContributor {

    private final PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
    private final String templateLocation;
    private final String targetPath;
    private final ProjectDescription projectDescription;

    public BoilerplateCodeContributor(String templateLocation, String targetPath,
                                      ProjectDescription projectDescription) {
        this.templateLocation = templateLocation;
        this.targetPath = targetPath;
        this.projectDescription = projectDescription;
    }

    @Override
    public void contribute(Path projectRoot) throws IOException {
        String packagePath = this.projectDescription.getPackageName().replace('.', '/');
        String resolvedPath = this.targetPath.replace("#{packageName}", packagePath);
        Path targetDirectory = projectRoot.resolve(resolvedPath);

        Files.createDirectories(targetDirectory);

        Resource[] resources = this.resolver.getResources(this.templateLocation + "/**/*.java");

        for (Resource resource : resources) {
            if (resource.isReadable()) {
                String filename = resource.getFilename();
                Path outputPath = targetDirectory.resolve(filename);

                // Read content and replace {{packageName}} placeholder
                String content = StreamUtils.copyToString(resource.getInputStream(),
                        java.nio.charset.StandardCharsets.UTF_8);
                content = content.replace("{{packageName}}", this.projectDescription.getPackageName());

                Files.writeString(outputPath, content);
            }
        }
    }
}