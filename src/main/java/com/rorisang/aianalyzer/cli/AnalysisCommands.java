package com.rorisang.aianalyzer.cli;

import com.rorisang.aianalyzer.model.DirectoryAnalysis;
import com.rorisang.aianalyzer.service.DirectoryAnalysisService;
import com.rorisang.aianalyzer.service.OllamaService;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.nio.file.Files;
import java.nio.file.Paths;

@ShellComponent
@RequiredArgsConstructor
public class AnalysisCommands {
    
    private final DirectoryAnalysisService directoryAnalysisService;
    private final OllamaService ollamaService;
    
    @ShellMethod(value = "Analyze a directory structure", key = {"analyze", "analyze-dir"})
    public String analyzeDirectory(
            @ShellOption(help = "Directory path to analyze") String path,
            @ShellOption(value = "--include-content", defaultValue = "false", help = "Include file contents in analysis") boolean includeContent,
            @ShellOption(value = "--ai", defaultValue = "true", help = "Use AI analysis") boolean useAi) {
        
        try {
            if (!Files.exists(Paths.get(path))) {
                return "❌ Error: Directory does not exist: " + path;
            }
            
            System.out.println("🔍 Analyzing directory: " + path);
            
            DirectoryAnalysis analysis = directoryAnalysisService
                .analyzeDirectory(path, includeContent && useAi)
                .block();
            
            if (analysis == null) {
                return "❌ Error: Failed to analyze directory";
            }
            
            StringBuilder result = new StringBuilder();
            result.append("📊 Directory Analysis Results\n");
            result.append("=".repeat(50)).append("\n\n");
            result.append("📁 Path: ").append(analysis.getPath()).append("\n");
            result.append("📈 Total Files: ").append(analysis.getFiles().size()).append("\n\n");
            
            result.append("🌳 Directory Structure:\n");
            result.append(analysis.getStructure()).append("\n");
            
            if (useAi && analysis.getAiInsights() != null) {
                result.append("🤖 AI Insights:\n");
                result.append(analysis.getAiInsights()).append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            return "❌ Error analyzing directory: " + e.getMessage();
        }
    }
    
    @ShellMethod(value = "Generate directory tree", key = {"tree", "dir-tree"})
    public String generateTree(@ShellOption(help = "Directory path") String path) {
        try {
            if (!Files.exists(Paths.get(path))) {
                return "❌ Error: Directory does not exist: " + path;
            }
            
            String tree = directoryAnalysisService.generateDirectoryTree(path);
            return "🌳 Directory Tree for: " + path + "\n\n" + tree;
            
        } catch (Exception e) {
            return "❌ Error generating tree: " + e.getMessage();
        }
    }
    
    @ShellMethod(value = "Ask AI about code or directory", key = {"ask", "ai"})
    public String askAi(
            @ShellOption(help = "Your question") String question,
            @ShellOption(value = "--context", defaultValue = "", help = "Optional context file or directory") String context) {
        
        try {
            System.out.println("🤖 Processing your question...");
            
            String prompt = question;
            if (!context.isEmpty() && Files.exists(Paths.get(context))) {
                if (Files.isDirectory(Paths.get(context))) {
                    String tree = directoryAnalysisService.generateDirectoryTree(context);
                    prompt = String.format("Context (directory structure):\n%s\n\nQuestion: %s", tree, question);
                } else if (Files.isRegularFile(Paths.get(context))) {
                    String content = Files.readString(Paths.get(context));
                    prompt = String.format("Context (file %s):\n%s\n\nQuestion: %s", context, content, question);
                }
            }
            
            String response = ollamaService.chat(prompt).block();
            return "🤖 AI Response:\n\n" + response;
            
        } catch (Exception e) {
            return "❌ Error getting AI response: " + e.getMessage();
        }
    }
    
    @ShellMethod(value = "Check Ollama service status", key = {"status", "health"})
    public String checkStatus() {
        try {
            System.out.println("🔍 Checking Ollama service...");
            
            boolean healthy = ollamaService.isHealthy().block();
            
            if (healthy) {
                return "✅ Ollama service is running and healthy";
            } else {
                return "❌ Ollama service is not responding. Make sure Ollama is installed and running:\n" +
                       "   1. Install Ollama from https://ollama.com\n" +
                       "   2. Run: ollama serve\n" +
                       "   3. Pull model: ollama pull deepseek-r1:latest";
            }
            
        } catch (Exception e) {
            return "❌ Error checking status: " + e.getMessage();
        }
    }
    
    @ShellMethod(value = "Show help information", key = {"help", "h"})
    public String showHelp() {
        return """
                🤖 AI Code Analyzer CLI Commands
                ===============================
                
                📊 Analysis Commands:
                  analyze <path> [--include-content] [--ai]    Analyze directory structure
                  tree <path>                                  Generate directory tree
                  ask <question> [--context <path>]           Ask AI about code
                  
                🔧 System Commands:
                  status                                       Check Ollama service status
                  help                                         Show this help message
                  exit                                         Exit the CLI
                  
                💡 Examples:
                  analyze /path/to/project --include-content
                  tree /path/to/project
                  ask "How can I improve this code structure?" --context /path/to/project
                  ask "Explain this file" --context /path/to/file.java
                  
                📝 Notes:
                  - Make sure Ollama is running with: ollama serve
                  - Install DeepSeek R1 model with: ollama pull deepseek-r1:latest
                  - Use --include-content for detailed AI analysis (slower)
                """;
    }
}
