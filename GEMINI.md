# General Project Rules

Maven plugin to help with executing maven goals
---
## Tech Stack
- Java (Maven)
- MCP (Model Context Protocol)

## Comands
- `mvn clean install` - install the plugin
- `mvn com.depindex:depindex-maven-plugin:1.0-SNAPSHOT:mcp` - start the MCP server
- run python `mcp_test_flow.py` to test the plugin

## Coding Standards
- Follow standard Java naming conventions.
- Keep methods short and focused on a single responsibility.

## MCP Server Development
- When adding new tools, update the `McpServerMojo` class.
- Ensure all tool handlers are well-documented.
- When implemnet new feature always update `mcp_test_flow.py` script to extend it with new test case to test the new feature.

## Documentation
- Keep the `README.md` updated with setup and usage instructions.
- Document any new CLI arguments or configuration properties in `GEMINI.md` or as code comments.
- Configuration properties:
    - `-Ddepindex.port=8080` - Port for the MCP SSE server (default: 8080).
