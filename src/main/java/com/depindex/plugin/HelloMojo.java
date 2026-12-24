package com.depindex.plugin;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * Sample goal. Replace it with your own.
 */
@Mojo(name = "hello", requiresProject = false, threadSafe = true)
public class HelloMojo extends AbstractMojo {

    /** Name to greet. */
    @Parameter(property = "depindex.name", defaultValue = "World")
    private String name;

    @Override
    public void execute() {
        getLog().info("Hello, " + name + "!");
    }
}
