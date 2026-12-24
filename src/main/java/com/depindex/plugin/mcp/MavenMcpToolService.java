package com.depindex.plugin.mcp;

import org.apache.maven.shared.invoker.DefaultInvocationRequest;
import org.apache.maven.shared.invoker.DefaultInvoker;
import org.apache.maven.shared.invoker.InvocationOutputHandler;
import org.apache.maven.shared.invoker.InvocationRequest;
import org.apache.maven.shared.invoker.InvocationResult;
import org.apache.maven.shared.invoker.Invoker;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Service providing Maven tools via Spring AI MCP.
 */
@Service
public class MavenMcpToolService {

    public MavenMcpToolService() {
    }

    @McpTool(description = "Execute arbitrary Maven goals on the current project")
    public String maven_invoke(
            @McpToolParam(description = "List of goals to execute (e.g. clean, compile)") List<String> goals,
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {

        return executeMaven(goals, profiles, properties, projectPath);
    }

    @McpTool(description = "Run unit tests and fetch results")
    public String maven_test(
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {
        return executeMaven(List.of("clean", "test"), profiles, properties, projectPath);
    }

    @McpTool(description = "Run a single test class or a single test method. " +
            "To run a single class: use 'ClassName'. " +
            "To run a single method: use 'ClassName#methodName'. " +
            "To run multiple patterns: use 'Class1,Class2'. " +
            "Patterns support wildcards: 'Test*'.")
    public String maven_test_single(
            @McpToolParam(description = "The test pattern to run (e.g., 'SomeTest', 'SomeTest#testMethod')") String test,
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {

        java.util.Map<String, String> allProperties = properties != null ? new java.util.HashMap<>(properties)
                : new java.util.HashMap<>();
        allProperties.put("test", test);

        return executeMaven(List.of("clean", "test"), profiles, allProperties, projectPath);
    }

    @McpTool(description = "Compile the project")
    public String maven_compile(
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {
        return executeMaven(List.of("clean", "compile"), profiles, properties, projectPath);
    }

    @McpTool(description = "Compile the test sources")
    public String maven_test_compile(
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {
        return executeMaven(List.of("clean", "test-compile"), profiles, properties, projectPath);
    }

    @McpTool(description = "Install the project to local repository")
    public String maven_install(
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {
        return executeMaven(List.of("clean", "install"), profiles, properties, projectPath);
    }

    @McpTool(description = "Package the project (create JAR/WAR)")
    public String maven_package(
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {
        return executeMaven(List.of("clean", "package"), profiles, properties, projectPath);
    }

    @McpTool(description = "Show the dependency tree of the project")
    public String maven_dependency_tree(
            @McpToolParam(description = "List of profiles to activate", required = false) List<String> profiles,
            @McpToolParam(description = "Maven properties (-D key=value)", required = false) Map<String, String> properties,
            @McpToolParam(description = "Path to the project POM file", required = false) String projectPath) {
        return executeMaven(List.of("dependency:tree"), profiles, properties, projectPath);
    }

    private String executeMaven(
            final List<String> goals,
            final List<String> profiles,
            final Map<String, String> properties,
            final String projectPath) {

        InvocationRequest invocationRequest = new DefaultInvocationRequest();
        invocationRequest.setQuiet(true);

        resolvePomFile(invocationRequest, projectPath);

        invocationRequest.addArgs(goals);
        invocationRequest.setBatchMode(true);

        if (profiles != null && !profiles.isEmpty()) {
            invocationRequest.setProfiles(profiles);
        }

        if (properties != null && !properties.isEmpty()) {
            Properties props = new Properties();
            props.putAll(properties);
            invocationRequest.setProperties(props);
        }

        // Capture output
        List<String> outputLines = new ArrayList<>();
        invocationRequest.setOutputHandler(new OutputHandler(outputLines));
        invocationRequest.setErrorHandler(new ErrorHandler(outputLines));

        Invoker invoker = new DefaultInvoker();
        Path mavenHomeDir = findMavenHome();
        if (mavenHomeDir != null && Files.exists(mavenHomeDir)) {
            invoker.setMavenHome(mavenHomeDir.toFile());
        }

        final StringBuilder resultMessage = new StringBuilder();
        try {
            InvocationResult result = invoker.execute(invocationRequest);
            boolean success = result.getExitCode() == 0;
            if (success) {
                resultMessage.append("BUILD SUCCESS");
            } else {
                resultMessage.append("BUILD FAILED (Exit Code: " + result.getExitCode() + ")");
            }
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            resultMessage.append("Error invoking Maven: " + e.getMessage() + "\n" + sw.toString());
        }

        if (!outputLines.isEmpty()) {
            resultMessage.append("\n\n--- Maven Output ---\n");
            for (String line : outputLines) {
                resultMessage.append(line).append("\n");
            }
        }

        return resultMessage.toString();

    }

    private Path resolvePomFile(
            final InvocationRequest invocationRequest,
            final String projectPath) {
        Path baseDir;
        if (projectPath != null) {
            Path pomFile = Paths.get(projectPath);
            if (Files.isDirectory(pomFile)) {
                baseDir = pomFile;
                pomFile = pomFile.resolve("pom.xml");
            } else {
                baseDir = pomFile.getParent();
            }
            invocationRequest.setPomFile(pomFile.toFile());
        } else {
            // Default to current working directory
            baseDir = Paths.get(System.getProperty("user.dir"));
            Path pomFile = baseDir.resolve("pom.xml");
            if (!Files.exists(pomFile)) {
                throw new IllegalArgumentException(
                        "Error: pom.xml not found in current directory. Please provide projectPath.");
            }
            invocationRequest.setPomFile(pomFile.toFile());
        }
        return baseDir;
    }

    private Path findMavenHome() {
        Path mavenHomeDir = null;

        String mavenHome = System.getProperty("maven.home");
        if (mavenHome == null)
            mavenHome = System.getenv("MAVEN_HOME");
        if (mavenHome == null)
            mavenHome = System.getenv("M2_HOME");

        if (mavenHome != null) {
            mavenHomeDir = Paths.get(mavenHome);
            if (!Files.exists(mavenHomeDir.resolve("bin"))
                    && Files.exists(mavenHomeDir.resolve("libexec/bin"))) {
                mavenHomeDir = mavenHomeDir.resolve("libexec");
            }
        }

        if (mavenHomeDir == null
                || !Files.exists(mavenHomeDir)) {
            Path homebrewMaven = Paths.get("/opt/homebrew/opt/maven/libexec");
            if (Files.exists(homebrewMaven))
                mavenHomeDir = homebrewMaven;
        }
        return mavenHomeDir;
    }

    private static class OutputHandler implements InvocationOutputHandler {

        private final List<String> outputLines;

        public OutputHandler(final List<String> outputLines) {
            this.outputLines = outputLines;
        }

        @Override
        public void consumeLine(final String line) {
            outputLines.add(line);
        }
    }

    private static class ErrorHandler implements InvocationOutputHandler {

        private final List<String> outputLines;

        public ErrorHandler(final List<String> outputLines) {
            this.outputLines = outputLines;
        }

        @Override
        public void consumeLine(final String line) {
            outputLines.add("[SYSTEM ERROR] " + line);
        }
    }
}
