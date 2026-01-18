# DBoat AI Agent

An intelligent agent system based on Spring Boot and Spring AI, integrating multiple AI tools and large model capabilities, providing autonomous planning and task execution functions.

## Overview

DBoat AI Agent is a full-featured AI agent framework designed to solve various complex tasks presented by users. The system integrates multiple tools and large model capabilities, enabling efficient completion of complex requests through autonomous planning and decision-making. The project adopts a modular design, supporting multiple AI agent types, including basic agents, reactive agents, and tool-based agents.

## Core Features

### Intelligent Agent System
- **BaseAgent**: Provides the basic agent framework with state management, step execution, and conversation history
- **ReactAgent**: Implements reactive agents with think-act pattern
- **ToolAgent**: Intelligent agent integrating multiple tools, supporting tool invocation and result processing
- **DManus**: Super intelligent agent with autonomous planning capabilities, capable of combining multiple tools to solve complex problems

### Tool Integration
- File Operation Tool (FileOperationTool)
- Web Search Tool (WebSearchTool)
- Web Scraping Tool (WebScrapingTool)
- Resource Download Tool (ResourceDownloadTool)
- Terminal Operation Tool (TerminalOperationTool)
- PDF Generation Tool (PdfGenerationTool)
- Task Termination Tool (TerminateTool)

### Large Model Integration
- Alibaba Cloud DashScope large model integration
- Spring AI framework support
- Custom chat client implementation
- Conversation memory management (FileBasedChatMemory)

### Vector Storage & RAG
- PostgreSQL vector storage support
- Document loading and processing
- Vectorized retrieval functionality
- Knowledge base construction

## Tech Stack

- **Backend Framework**: Spring Boot 3.4.10
- **AI Framework**: Spring AI 1.0.0
- **Large Model**: Alibaba Cloud DashScope
- **Database**: PostgreSQL (for vector storage)
- **Vector Library**: PGVector
- **Document Processing**: iText PDF, Markdown parsing
- **Utility Libraries**: Hutool, Jsoup
- **API Documentation**: Knife4j (Swagger)
- **Serialization**: Kryo, FastJSON
- **Build Tool**: Maven
- **Java Version**: 21

## Project Structure

```
dboat-ai-agent/
├── src/main/java/com/dboat/dboataiagent/
│   ├── agent/                 # Intelligent agent implementations
│   ├── advisor/               # Advisor pattern implementations
│   ├── chatmermory/           # Conversation memory management
│   ├── client/                # Client implementations
│   ├── config/                # Configuration classes
│   ├── controller/            # Controllers
│   ├── demo/                  # Example code
│   ├── entity/                # Entity classes
│   ├── rag/                   # RAG related implementations
│   └── tool/                  # Tool implementations
├── src/main/resources/
│   ├── docs/                  # Document resources
│   ├── prompts/               # Prompt templates
│   └── application.yml        # Application configuration
└── dboat-ai-agent-mcp-server/ # MCP server module
```

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.6+
- PostgreSQL (optional, for vector storage)

### Installation

1. Clone the project
```bash
git clone https://github.com/your-username/dboat-ai-agent.git
cd dboat-ai-agent
```

2. Configure the application
- Copy `application.yml` and modify configurations as needed
- Configure DashScope API key
- If using vector storage, configure PostgreSQL connection

3. Build the project
```bash
mvn clean install
```

4. Run the application
```bash
mvn spring-boot:run
```

5. Access the application
- API Documentation: http://localhost:8090/api/swagger-ui.html
- Application Port: 8090

## Usage Examples

### Basic Agent Usage
```java
@Autowired
private DManus dManus;

// Execute task
String result = dManus.run("Help me search for the latest AI technology development trends");
```

### Custom Tool
```java
@Component
public class CustomTool implements ToolCallback {
    // Implement tool logic
}
```

## Configuration

### Application Configuration
- Server Port: 8090
- Context Path: /api
- Default Configuration File: application.yml

### AI Configuration
- Large Model: DashScope
- Vector Storage: PGVector (optional)
- MCP Server: Supports multiple connection methods

## API Documentation

The project integrates Knife4j, providing complete API documentation:
- Access URL: http://localhost:8090/api/swagger-ui.html
- Supports online API testing

## Development Guide

### Adding New Tools
1. Implement the `ToolCallback` interface
2. Register the tool in `ToolRegistration`
3. Restart the application

### Extending Agent Types
1. Inherit from `BaseAgent` or its subclasses
2. Implement necessary abstract methods
3. Define agent behavior and logic

## License

This project is licensed under the [MIT License](LICENSE).

## Contributing

Issues and Pull Requests are welcome to help improve the project.

## Contact

For questions or suggestions, please contact us through:
- Submit Issues: [GitHub Issues](https://github.com/your-username/dboat-ai-agent/issues)
- Email: your-email@example.com

---

**Note**: Please ensure API keys and related services are properly configured before use.