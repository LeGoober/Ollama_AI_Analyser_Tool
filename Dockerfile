# Multi-stage Docker build for AI Code Analyzer

# Stage 1: Build the application
FROM openjdk:17-jdk-slim AS builder

WORKDIR /app

# Install Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Copy pom.xml and download dependencies (for better caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests -Pproduction

# Stage 2: Runtime image
FROM openjdk:17-jre-slim

LABEL maintainer="Rorisang <rorisang@example.com>"
LABEL description="AI Code Analyzer with Ollama integration"

# Install system dependencies
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Create application user
RUN groupadd -r aianalyzer && useradd -r -g aianalyzer aianalyzer

# Create app directory
WORKDIR /app

# Copy the built application
COPY --from=builder /app/target/ai-code-analyzer-*.jar app.jar

# Create data directories
RUN mkdir -p /app/data /app/logs /app/uploads && \
    chown -R aianalyzer:aianalyzer /app

# Copy configuration files
COPY docker/application-docker.yml /app/config/application.yml

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Switch to non-root user
USER aianalyzer

# Expose port
EXPOSE 8080

# Environment variables with defaults
ENV JAVA_OPTS="-Xmx1g -Xms512m" \
    SPRING_PROFILES_ACTIVE="docker" \
    OLLAMA_BASE_URL="http://ollama:11434" \
    SERVER_PORT="8080"

# Start the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar app.jar"]
