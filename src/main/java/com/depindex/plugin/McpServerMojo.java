package com.depindex.plugin;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Mojo that starts an MCP (Model Context Protocol) server to expose depindex
 * functionality to AI agents.
 */
@Mojo(name = "mcp", defaultPhase = LifecyclePhase.NONE)
@SpringBootApplication(scanBasePackages = "com.depindex.plugin.mcp")
public class McpServerMojo extends AbstractMojo {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(McpServerMojo.class);
		app.run(args);
	}

	@Override
	public void execute() throws MojoExecutionException {

		SpringApplication.run(McpServerMojo.class);

		try {
			// Block indefinitely to prevent Maven from finishing and printing
			// build success messages to stdout, which corrupts MCP JSON-RPC
			// This keeps the plugin running so the MCP server can process STDIO.
			new java.util.concurrent.CountDownLatch(1).await();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}