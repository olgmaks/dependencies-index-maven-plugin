package com.depindex.plugin.mojo.command;

import com.depindex.plugin.mojo.service.DependencyIndexService;
import com.depindex.plugin.mojo.service.IndexWriterService;
import com.depindex.plugin.mojo.service.JarReaderService;
import com.depindex.plugin.mojo.service.SearchService;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.apache.maven.shared.dependency.graph.DependencyGraphBuilder;

import java.util.List;
import java.util.Map;

public class SearchCommand implements Command {

    private static final String OUTPUT_DIRECTORY = ".depindex";
    private static final String OUTPUT_FILE = "dependencies.json";

    private final MavenProject project;
    private final MavenSession session;
    private final DependencyGraphBuilder dependencyGraphBuilder;
    private final String className;
    private final int limit;
    private final boolean reindex;
    private final Log log;

    public SearchCommand(
            MavenProject project,
            MavenSession session,
            DependencyGraphBuilder dependencyGraphBuilder,
            String className,
            int limit,
            boolean reindex,
            Log log) {
        this.project = project;
        this.session = session;
        this.dependencyGraphBuilder = dependencyGraphBuilder;
        this.className = className;
        this.limit = limit;
        this.reindex = reindex;
        this.log = log;
    }

    private List<Map<String, Object>> lastResults;

    @Override
    public void execute() throws MojoExecutionException {
        SearchService searchService = new SearchService(OUTPUT_DIRECTORY, OUTPUT_FILE);

        if (!searchService.indexExists() || reindex) {
            if (reindex) {
                log.info("Reindex requested, building index...");
            } else {
                log.info("Index not found, building index...");
            }
            runIndexing();
        }

        try {
            lastResults = searchService.search(className, limit);

            if (lastResults.isEmpty()) {
                log.info("No classes matching '" + className + "' found in index.");
            } else {
                log.info("Found " + lastResults.size() + " match(es):");
                // make json mapper pretty printing
                var mapper = JsonMapper.builder()
                        .enable(SerializationFeature.INDENT_OUTPUT)
                        .build();
                log.info(mapper.writeValueAsString(lastResults));
            }
        } catch (IllegalStateException e) {
            log.error(e.getMessage());
            throw new MojoExecutionException(e.getMessage());
        } catch (Exception e) {
            log.error("Search failed: " + e.getMessage());
            throw new MojoExecutionException("Search failed", e);
        }
    }

    public List<Map<String, Object>> getResults() {
        return lastResults;
    }

    private void runIndexing() throws MojoExecutionException {
        try {
            JarReaderService jarReader = new JarReaderService();
            IndexWriterService writer = new IndexWriterService(OUTPUT_DIRECTORY, OUTPUT_FILE);

            DependencyIndexService service = new DependencyIndexService(
                    project,
                    session,
                    dependencyGraphBuilder,
                    jarReader,
                    writer,
                    log);

            service.execute();
        } catch (Exception e) {
            throw new MojoExecutionException("Indexing failed", e);
        }
    }
}
