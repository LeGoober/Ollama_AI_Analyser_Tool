package com.rorisang.aianalyzer.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DirectoryAnalysis {
    private String path;
    private String structure;
    private List<FileInfo> files;
    private String aiInsights;
    private LocalDateTime analyzedAt;
    private AnalysisMetrics metrics;
    
    public DirectoryAnalysis() {
        this.analyzedAt = LocalDateTime.now();
        this.metrics = new AnalysisMetrics();
    }
    
    @Data
    public static class AnalysisMetrics {
        private int totalFiles;
        private int totalDirectories;
        private long totalSize;
        private int codeFiles;
        private int documentFiles;
        private int configFiles;
        private int testFiles;
        
        public void incrementFileCount(String extension) {
            totalFiles++;
            
            if (isCodeFile(extension)) {
                codeFiles++;
            } else if (isDocumentFile(extension)) {
                documentFiles++;
            } else if (isConfigFile(extension)) {
                configFiles++;
            } else if (isTestFile(extension)) {
                testFiles++;
            }
        }
        
        private boolean isCodeFile(String extension) {
            return List.of("java", "js", "ts", "py", "cpp", "c", "h", "cs", "go", "rs", "php", "rb")
                      .contains(extension.toLowerCase());
        }
        
        private boolean isDocumentFile(String extension) {
            return List.of("md", "txt", "pdf", "doc", "docx", "rtf")
                      .contains(extension.toLowerCase());
        }
        
        private boolean isConfigFile(String extension) {
            return List.of("json", "xml", "yml", "yaml", "properties", "conf", "config")
                      .contains(extension.toLowerCase());
        }
        
        private boolean isTestFile(String extension) {
            return extension.toLowerCase().contains("test") ||
                   extension.toLowerCase().contains("spec");
        }
    }
}
