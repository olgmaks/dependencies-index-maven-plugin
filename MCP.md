# depindex-maven-plugin MCP Server Specification

This MCP server empowers AI agents with deep understanding and control over Java Maven projects. It provides tools for searching dependencies, analyzing code, and executing build tasks.

## Targeted AI Agent Capabilities

An AI agent connected to this server should be able to:
1. **Execute Builds**: Trigger Maven goals and handle build outputs.
2. **Handle Dependencies**: Visualize the dependency tree to understand project structure.
3. **Verify Fixes**: Run tests and verify builds after code changes.

## Available Tools

### 1. `maven_invoke`
Execute arbitrary Maven goals on the project.
- **Parameters**: 
    - `goals` (array of strings, required): List of goals to execute (e.g., `["clean", "compile"]`).
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties (e.g., `{"skipTests": "true"}`).
    - `projectPath` (string, optional): Absolute path to the project POM file.
- **Agent Use Case**: Use this for complex Maven commands not covered by specific tools.

### 2. `maven_test`
Run unit tests and fetch results from Surefire reports.
- **Parameters**: 
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties.
    - `projectPath` (string, optional): Absolute path to the project POM file.
- **Agent Use Case**: Run tests and automatically see summary results (Tests run, Failures, Errors).

### 3. `maven_test_single`
Run a single test class or a single test method.
- **Parameters**: 
    - `test` (string, required): The test pattern to run.
        - To run a single class: use `ClassName`.
        - To run a single method: use `ClassName#methodName`.
        - To run multiple patterns: use `Class1,Class2`.
        - Patterns support wildcards: `Test*`.
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties.
    - `projectPath` (string, optional): Absolute path to the project POM file.
- **Agent Use Case**: Use this when you want to verify a specific test case without running the entire test suite, which is much faster.

### 4. `maven_compile`
Compile the main source code.
- **Parameters**: 
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties.
    - `projectPath` (string, optional): Absolute path to the project POM file.

### 5. `maven_test_compile`
Compile the test source code.
- **Parameters**: 
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties.
    - `projectPath` (string, optional): Absolute path to the project POM file.

### 6. `maven_install`
Install the project to the local Maven repository.
- **Parameters**: 
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties.
    - `projectPath` (string, optional): Absolute path to the project POM file.

### 7. `maven_package`
Package the project (create JAR/WAR).
- **Parameters**: 
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties.
    - `projectPath` (string, optional): Absolute path to the project POM file.

### 8. `maven_dependency_tree`
Show the project's dependency tree.
- **Parameters**: 
    - `profiles` (array of strings, optional): List of profiles to activate.
    - `properties` (object, optional): Maven properties/system properties.
    - `projectPath` (string, optional): Absolute path to the project POM file.

## Operational Modes
- **STDIO**: Communication over standard I/O (default).
- **Result-Driven**: Agents should consistently check the output of `maven_test` after build attempts to ensure code quality.
