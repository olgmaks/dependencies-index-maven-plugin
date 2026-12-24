package com.depindex.plugin.mojo.command;

import com.depindex.plugin.mojo.service.ClassInfoService;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.Log;

public class ClassInfoCommand implements Command {

    private static final String OUTPUT_DIRECTORY = ".depindex";
    private static final String OUTPUT_FILE = "dependencies.json";

    private final String className;
    private final Log log;

    public ClassInfoCommand(String className, Log log) {
        this.className = className;
        this.log = log;
    }

    private String lastOutputPath;

    @Override
    public void execute() throws MojoExecutionException {
        ClassInfoService classInfoService = new ClassInfoService(OUTPUT_DIRECTORY, OUTPUT_FILE);

        if (!classInfoService.indexExists()) {
            log.info("Index not found. Running indexing first...");
            throw new MojoExecutionException(
                    "Index not found. Please run search with -Ddepindex.reindex=true first.");
        }

        try {
            String source = classInfoService.getClassSource(className);

            lastOutputPath = classInfoService.saveClassSource(className, source);
            log.info("Class info saved to: " + lastOutputPath);
        } catch (IllegalArgumentException e) {
            log.error(e.getMessage());
            throw new MojoExecutionException(e.getMessage());
        } catch (Exception e) {
            log.error("Failed to get class info: " + e.getMessage());
            throw new MojoExecutionException("Failed to get class info", e);
        }
    }

    public String getOutputPath() {
        return lastOutputPath;
    }
}
