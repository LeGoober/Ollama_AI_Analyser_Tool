package com.rorisang.aianalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Service
@Slf4j
public class OllamaService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;
    
    @Value("${ollama.model:deepseek-r1:latest}")
    private String defaultModel;
    
    @Value("${ollama.timeout:300}")
    private int timeoutSeconds;
    
    public OllamaService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder
            .baseUrl(ollamaBaseUrl)
            .build();
        this.objectMapper = objectMapper;
    }
    
    public Mono<String> chat(String prompt) {
        return chat(prompt, defaultModel);
    }
    
    public Mono<String> chat(String prompt, String model) {
        Map<String, Object> request = Map.of(
            "model", model,
            "prompt", prompt,
            "stream", false
        );
        
        return webClient.post()
            .uri("/api/generate")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .retrieve()
            .bodyToMono(String.class)
            .timeout(Duration.ofSeconds(timeoutSeconds))
            .map(this::extractResponse)
            .doOnError(error -> log.error("Error calling Ollama API: {}", error.getMessage()))
            .onErrorReturn("Error: Unable to get response from Ollama");
    }
    
    public Mono<String> analyzeCode(String code, String language, String analysisType) {
        String prompt = buildCodeAnalysisPrompt(code, language, analysisType);
        return chat(prompt);
    }
    
    public Mono<String> analyzeDirectory(String directoryStructure, String analysisRequest) {
        String prompt = String.format("""
            You are an expert code architect and analyzer. Please analyze the following directory structure:
            
            %s
            
            Analysis Request: %s
            
            Please provide:
            1. Overview of the project structure
            2. Key patterns and architectural decisions
            3. Potential improvements or issues
            4. Recommendations for better organization
            
            Format your response as structured markdown.
            """, directoryStructure, analysisRequest);
            
        return chat(prompt);
    }
    
    public Mono<String> summarizeFile(String fileContent, String fileName) {
        String prompt = String.format("""
            Please provide a concise summary of this file: %s
            
            Content:
            %s
            
            Include:
            - Purpose and main functionality
            - Key methods/functions
            - Dependencies and relationships
            - Any notable patterns or concerns
            """, fileName, fileContent);
            
        return chat(prompt);
    }
    
    public Mono<Boolean> isHealthy() {
        return webClient.get()
            .uri("/api/tags")
            .retrieve()
            .bodyToMono(String.class)
            .map(response -> true)
            .timeout(Duration.ofSeconds(5))
            .onErrorReturn(false);
    }
    
    private String buildCodeAnalysisPrompt(String code, String language, String analysisType) {
        return String.format("""
            Please analyze the following %s code for %s:
            
            ```%s
            %s
            ```
            
            Provide detailed insights and suggestions for improvement.
            """, language, analysisType, language, code);
    }
    
    private String extractResponse(String jsonResponse) {
        try {
            JsonNode node = objectMapper.readTree(jsonResponse);
            return node.get("response").asText();
        } catch (Exception e) {
            log.error("Error parsing Ollama response: {}", e.getMessage());
            return "Error parsing response";
        }
    }
}
