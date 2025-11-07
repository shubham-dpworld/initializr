package io.spring.initializr.generator.spring.build.maven;

import io.spring.initializr.generator.project.contributor.ProjectContributor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * {@link ProjectContributor} that adds Maven profiles and resource filtering
 * configuration to the generated pom.xml for environment-specific builds.
 *
 * <p>This contributor modifies the pom.xml after it's generated to inject:
 * <ul>
 *   <li>Maven profiles for dev, qa, staging, prod</li>
 *   <li>Resource filtering configuration</li>
 *   <li>Default profile activation</li>
 * </ul>
 *
 * @author Your Name
 */
public class MavenEnvironmentProfileContributor implements ProjectContributor {

    private static final String[] ENVIRONMENTS = { "dev", "qa", "staging", "prod" };

    @Override
    public void contribute(Path projectRoot) throws IOException {
        Path pomFile = projectRoot.resolve("pom.xml");

        if (!Files.exists(pomFile)) {
            return; // Not a Maven project
        }

        String pomContent = Files.readString(pomFile);
        String modifiedPom = injectProfilesAndResourceFiltering(pomContent);
        Files.writeString(pomFile, modifiedPom);
    }

    /**
     * Injects profiles and resource filtering into the POM XML.
     */
    private String injectProfilesAndResourceFiltering(String pomContent) {
        // Find the closing </project> tag
        int projectCloseIndex = pomContent.lastIndexOf("</project>");

        if (projectCloseIndex == -1) {
            throw new IllegalStateException("Invalid pom.xml: missing </project> tag");
        }

        // Build the profiles XML
        StringBuilder profilesXml = new StringBuilder();
        profilesXml.append("\n\t<profiles>\n");

        for (int i = 0; i < ENVIRONMENTS.length; i++) {
            String env = ENVIRONMENTS[i];
            boolean isDefault = (i == 0); // dev is default

            profilesXml.append("\t\t<profile>\n");
            profilesXml.append("\t\t\t<id>").append(env).append("</id>\n");

            if (isDefault) {
                profilesXml.append("\t\t\t<activation>\n");
                profilesXml.append("\t\t\t\t<activeByDefault>true</activeByDefault>\n");
                profilesXml.append("\t\t\t</activation>\n");
            }

            profilesXml.append("\t\t\t<properties>\n");
            profilesXml.append("\t\t\t\t<activatedProperties>").append(env).append("</activatedProperties>\n");
            profilesXml.append("\t\t\t</properties>\n");
            profilesXml.append("\t\t</profile>\n");
        }

        profilesXml.append("\t</profiles>\n");

        // Check if <build> section exists
        String buildSection = findOrCreateBuildSection(pomContent);
        String modifiedBuild = injectResourceFiltering(buildSection);

        // Replace old build section with modified one
        if (pomContent.contains("<build>")) {
            pomContent = pomContent.replace(buildSection, modifiedBuild);
        } else {
            // Insert build section before </project>
            pomContent = pomContent.substring(0, projectCloseIndex)
                    + modifiedBuild
                    + pomContent.substring(projectCloseIndex);
        }

        // Insert profiles before </project>
        projectCloseIndex = pomContent.lastIndexOf("</project>");
        String result = pomContent.substring(0, projectCloseIndex)
                + profilesXml.toString()
                + pomContent.substring(projectCloseIndex);

        return result;
    }

    /**
     * Finds existing <build> section or creates a new one.
     */
    private String findOrCreateBuildSection(String pomContent) {
        int buildStart = pomContent.indexOf("<build>");

        if (buildStart == -1) {
            return "\n\t<build>\n\t</build>\n";
        }

        int buildEnd = pomContent.indexOf("</build>", buildStart);
        if (buildEnd == -1) {
            throw new IllegalStateException("Invalid pom.xml: <build> tag not closed");
        }

        return pomContent.substring(buildStart, buildEnd + 8); // 8 = length of "</build>"
    }

    /**
     * Injects resource filtering configuration into the <build> section.
     */
    private String injectResourceFiltering(String buildSection) {
        // Check if <resources> already exists
        if (buildSection.contains("<resources>")) {
            // Modify existing resources section
            return buildSection; // Skip if already present
        }

        // Find the closing </build> tag
        int buildCloseIndex = buildSection.lastIndexOf("</build>");

        StringBuilder resourcesXml = new StringBuilder();
        resourcesXml.append("\t\t<resources>\n");
        resourcesXml.append("\t\t\t<resource>\n");
        resourcesXml.append("\t\t\t\t<directory>src/main/resources</directory>\n");
        resourcesXml.append("\t\t\t\t<filtering>true</filtering>\n");
        resourcesXml.append("\t\t\t</resource>\n");
        resourcesXml.append("\t\t</resources>\n");

        String result = buildSection.substring(0, buildCloseIndex)
                + resourcesXml.toString()
                + buildSection.substring(buildCloseIndex);

        return result;
    }

    @Override
    public int getOrder() {
        return 100; // Run after pom.xml is generated
    }
}
