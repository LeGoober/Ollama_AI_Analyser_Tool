# 🤖 AI Code Analyzer

A powerful full-stack Java application that provides AI-powered code analysis using local LLM inference through Ollama. Built with Spring Boot, Vaadin, and designed to analyze directory structures, provide code insights, and offer both GUI and CLI interfaces.

![Java](https://img.shields.io/badge/Java-17+-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2+-green)
![Vaadin](https://img.shields.io/badge/Vaadin-24+-orange)
![Maven](https://img.shields.io/badge/Maven-3.6+-red)
![Docker](https://img.shields.io/badge/Docker-Ready-blue)

## 🚀 Features

### Core Capabilities
- **🔍 Directory Analysis**: Scan and analyze entire directory structures
- **🤖 AI-Powered Insights**: Local LLM inference using Ollama and DeepSeek R1
- **📊 Interactive Web UI**: Modern Vaadin-based interface with admin dashboard
- **💻 Command Line Interface**: Comprehensive CLI using Spring Shell
- **📄 PDF Document Analysis**: Extract and analyze PDF content
- **🐳 Docker Support**: Full containerization with Docker Compose
- **📈 Metrics & Monitoring**: Built-in analytics and session tracking

### Technical Features
- **Reactive Programming**: WebFlux for non-blocking operations
- **File System Analysis**: Smart directory traversal with configurable filters
- **Caching**: Efficient result caching for improved performance  
- **Health Checks**: Comprehensive system health monitoring
- **Security**: Basic authentication and authorization ready
- **Extensible**: Plugin-ready architecture for custom analyzers

## 🛠️ Technology Stack

| Component | Technology | Version |
|-----------|------------|---------|
| **Backend** | Spring Boot | 3.2.1 |
| **Frontend** | Vaadin | 24.3.0 |
| **CLI** | Spring Shell | 3.2.0 |
| **AI/LLM** | Ollama + DeepSeek R1 | Latest |
| **Database** | H2 (dev) / PostgreSQL (prod) | - |
| **Build Tool** | Maven | 3.6+ |
| **Runtime** | Java | 17+ |
| **Containerization** | Docker & Docker Compose | - |

## 📋 Prerequisites

### Required
- **Java 17+** - Download from [OpenJDK](https://adoptium.net/)
- **Maven 3.6+** - Download from [Apache Maven](https://maven.apache.org/)
- **Ollama** - Install from [ollama.com](https://ollama.com/)

### Optional (for containerized deployment)
- **Docker** - Download from [docker.com](https://www.docker.com/)
- **Docker Compose** - Usually included with Docker Desktop

## 🚀 Quick Start

### 1. Install Ollama and DeepSeek R1 Model

```bash
# Install Ollama (Linux/macOS)
curl -fsSL https://ollama.com/install.sh | sh

# For Windows, download from https://ollama.com/download

# Start Ollama service
ollama serve

# Pull the DeepSeek R1 model
ollama pull deepseek-r1:latest
```

### 2. Clone and Build the Application

```bash
# Clone the repository
git clone <repository-url>
cd ai-code-analyzer

# Build the application
mvn clean compile

# Run with development profile
mvn spring-boot:run
```

### 3. Access the Application

- **Web Interface**: http://localhost:8080
- **Admin Dashboard**: http://localhost:8080/admin
- **H2 Database Console**: http://localhost:8080/h2-console (dev only)
- **Health Check**: http://localhost:8080/actuator/health

## 💻 CLI Usage Guide

### Understanding CLI Applications

Command Line Interfaces (CLIs) are text-based programs that allow users to interact with software through commands typed in a terminal. This application provides a powerful CLI alongside its web interface.

### Starting the CLI

```bash
# Method 1: Run CLI-only mode
mvn spring-boot:run -Dspring-boot.run.profiles=cli

# Method 2: Use the interactive shell in web mode
java -jar target/ai-code-analyzer-*.jar
# Then access CLI via web terminal or direct shell

# Method 3: Docker CLI mode
docker-compose --profile cli up ai-code-analyzer-cli
```

### CLI Commands Reference

#### 🔍 Analysis Commands

```bash
# Analyze a directory structure
analyze /path/to/project
analyze /path/to/project --include-content --ai

# Generate directory tree
tree /path/to/project

# Ask AI questions about code
ask "How can I improve this code structure?"
ask "Explain this function" --context /path/to/file.java
ask "What are the main components?" --context /path/to/project
```

#### 🔧 System Commands

```bash
# Check system health
status
health

# Get help information
help
h

# Exit the CLI
exit
quit
```

### CLI Examples

```bash
# Example 1: Basic directory analysis
shell:> analyze /home/user/my-project
📊 Directory Analysis Results
==================================================
📁 Path: /home/user/my-project
📈 Total Files: 45
🌳 Directory Structure:
├── src/
│   ├── main/java/
│   └── test/java/
├── pom.xml
└── README.md

# Example 2: AI-powered code analysis
shell:> analyze /home/user/my-project --include-content --ai
🔍 Analyzing directory: /home/user/my-project
🤖 AI Insights:
Your project follows a standard Maven structure...

# Example 3: Interactive Q&A
shell:> ask "What design patterns are used?" --context /path/to/src
🤖 AI Response:
Based on the code analysis, I can identify several design patterns...
```

## 🐳 Docker Deployment

### Quick Docker Start

```bash
# Start all services (Ollama + Application)
docker-compose up -d

# View logs
docker-compose logs -f ai-code-analyzer

# Scale for high availability
docker-compose up -d --scale ai-code-analyzer=3
```

### Docker Compose Profiles

```bash
# Development mode (default)
docker-compose up -d

# Production mode with PostgreSQL and Redis
docker-compose --profile production up -d

# CLI-only mode
docker-compose --profile cli up -d ai-code-analyzer-cli
```

### Environment Configuration

Create a `.env` file in the project root:

```env
# Database
DB_PASSWORD=your_secure_password

# Ollama Configuration
OLLAMA_MODEL=deepseek-r1:latest
OLLAMA_TIMEOUT=300

# Application
JAVA_OPTS=-Xmx2g -Xms1g
SPRING_PROFILES_ACTIVE=docker
```

## ⚙️ Configuration

### Application Properties

Key configuration options in `application.yml`:

```yaml
# Ollama Configuration
ollama:
  base-url: http://localhost:11434
  model: deepseek-r1:latest
  timeout: 300

# Analysis Settings
app:
  analysis:
    max-file-size: 10485760  # 10MB
    max-files-per-analysis: 1000
    ignored-extensions:
      - class
      - jar
      - exe
    ignored-directories:
      - .git
      - node_modules
      - target
```

### Web Interface Configuration

```yaml
# Vaadin Settings
spring:
  vaadin:
    servlet:
      production-mode: false  # Set to true for production

# Server Settings
server:
  port: 8080
```

## 🎯 Usage Examples

### Web Interface

1. **Directory Analysis**
   - Enter a directory path in the main interface
   - Click "Analyze Directory" 
   - View AI-generated insights and directory structure

2. **Admin Dashboard**
   - Navigate to `/admin`
   - Monitor active sessions
   - View analysis metrics
   - Configure system settings

### CLI Interface

```bash
# Comprehensive project analysis
analyze /workspace/my-java-project --include-content

# Quick directory overview  
tree /workspace/docs

# AI-powered code review
ask "Review this code for potential improvements" --context /workspace/src/main/java/App.java

# System health check
status
```

### API Integration

The application exposes REST endpoints for programmatic access:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Basic analysis endpoint (if REST controller is added)
curl -X POST http://localhost:8080/api/analyze \
  -H "Content-Type: application/json" \
  -d '{"path": "/path/to/analyze"}'
```

## 🔧 Development

### Building from Source

```bash
# Clean build
mvn clean compile

# Run tests
mvn test

# Package for distribution
mvn package

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=development
```

### Creating Executable JAR

```bash
# Build production JAR
mvn clean package -Pproduction

# Run the JAR
java -jar target/ai-code-analyzer-*.jar

# Run in CLI mode
java -jar target/ai-code-analyzer-*.jar --spring.profiles.active=cli
```

### Creating Native Executable (Optional)

For faster startup and lower memory usage:

```bash
# Build native image (requires GraalVM)
mvn -Pnative native:compile

# Run native executable
./target/ai-code-analyzer
```

## 📊 Architecture Overview

### System Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Web Browser   │    │   CLI Terminal   │    │   Docker Client │
└─────────┬───────┘    └─────────┬────────┘    └─────────┬───────┘
          │                      │                       │
          └──────────────────────┼───────────────────────┘
                                 │
        ┌────────────────────────▼─────────────────────────┐
        │           Spring Boot Application              │
        │  ┌─────────────┐  ┌──────────────┐  ┌─────────┐ │
        │  │   Vaadin    │  │ Spring Shell │  │   REST  │ │
        │  │     UI      │  │     CLI      │  │   API   │ │
        │  └─────────────┘  └──────────────┘  └─────────┘ │
        │                                                  │
        │  ┌─────────────────────────────────────────────┐ │
        │  │           Business Services                 │ │
        │  │  • DirectoryAnalysisService                │ │
        │  │  • OllamaService                          │ │
        │  │  • PdfAnalysisService                     │ │
        │  └─────────────────────────────────────────────┘ │
        └──────────────────────┬───────────────────────────┘
                               │
        ┌──────────────────────▼───────────────────────────┐
        │              External Services                   │
        │  ┌─────────────┐  ┌──────────────┐  ┌─────────┐ │
        │  │   Ollama    │  │   Database   │  │   File  │ │
        │  │  (DeepSeek  │  │     (H2/     │  │  System │ │
        │  │     R1)     │  │ PostgreSQL)  │  │         │ │
        │  └─────────────┘  └──────────────┘  └─────────┘ │
        └──────────────────────────────────────────────────┘
```

### Key Components

- **Web Layer**: Vaadin UI components for interactive web interface
- **CLI Layer**: Spring Shell commands for terminal interaction  
- **Service Layer**: Business logic for analysis and AI integration
- **Data Layer**: File system access and database operations
- **AI Integration**: Ollama client for local LLM inference

## 🔐 Security Considerations

### Current Security Features
- Basic input validation and sanitization
- File path traversal protection
- Resource usage limits (file size, analysis limits)
- Docker container isolation

### Production Security Recommendations

```yaml
# Enable HTTPS
server:
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: changeit

# Enable security features
spring:
  security:
    basic:
      enabled: true
    user:
      name: admin
      password: secure_password
```

## 📈 Performance Tuning

### JVM Options

```bash
# Production JVM settings
export JAVA_OPTS="-Xmx4g -Xms2g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# Development settings
export JAVA_OPTS="-Xmx2g -Xms1g"
```

### Application Tuning

```yaml
# Increase analysis limits for large projects
app:
  analysis:
    max-file-size: 52428800  # 50MB
    max-files-per-analysis: 5000

# Ollama timeout for complex analyses
ollama:
  timeout: 600  # 10 minutes
```

## 🐛 Troubleshooting

### Common Issues

#### 1. Ollama Connection Failed
```bash
# Check if Ollama is running
ollama list

# Start Ollama if not running
ollama serve

# Test connection
curl http://localhost:11434/api/tags
```

#### 2. Out of Memory Errors
```bash
# Increase heap size
export JAVA_OPTS="-Xmx4g -Xms2g"

# Or modify Docker compose
services:
  ai-code-analyzer:
    environment:
      - JAVA_OPTS=-Xmx4g -Xms2g
```

#### 3. Port Already in Use
```bash
# Change port in application.yml
server:
  port: 8081

# Or set environment variable
export SERVER_PORT=8081
```

#### 4. CLI Commands Not Working
```bash
# Make sure you're in the right profile
mvn spring-boot:run -Dspring-boot.run.profiles=cli

# Or check application logs
tail -f logs/ai-code-analyzer.log
```

### Debugging

```bash
# Enable debug logging
export LOGGING_LEVEL_COM_RORISANG_AIANALYZER=DEBUG

# Run with debug profile
mvn spring-boot:run -Dspring-boot.run.profiles=debug

# View all available endpoints
curl http://localhost:8080/actuator/mappings
```

## 🤝 Contributing

### Development Setup

```bash
# Fork and clone the repository
git clone https://github.com/your-username/ai-code-analyzer.git
cd ai-code-analyzer

# Create feature branch
git checkout -b feature/your-feature-name

# Make changes and test
mvn clean test

# Submit pull request
```

### Code Style

This project follows standard Java conventions:
- Use 4 spaces for indentation
- Maximum line length: 120 characters  
- Use meaningful variable and method names
- Add JavaDoc for public methods
- Write unit tests for new features

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙋‍♂️ Support

### Documentation
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Vaadin Documentation](https://vaadin.com/docs)
- [Ollama Documentation](https://ollama.com/docs)
- [Spring Shell Documentation](https://docs.spring.io/spring-shell/docs/current/reference/htmlsingle/)

### Getting Help
- Create an issue on GitHub for bugs
- Start a discussion for feature requests
- Check existing documentation and examples

### Community
- Follow updates on social media
- Join our Discord server (link coming soon)
- Contribute to documentation and examples

---

**Made with ❤️ by Rorisang**

*AI Code Analyzer - Bringing local AI-powered insights to your codebase*
