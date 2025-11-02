package com.rorisang.aianalyzer.model;

import lombok.Data;

import java.time.Instant;

@Data
public class FileInfo {
    private String name;
    private String path;
    private String extension;
    private long size;
    private Instant lastModified;
    private String content;
    private int lineCount;
    private String aiSummary;
    private FileType type;
    
    public enum FileType {
        CODE, DOCUMENT, CONFIG, TEST, RESOURCE, UNKNOWN
    }
    
    public FileType getType() {
        if (type != null) {
            return type;
        }
        
        // Auto-detect file type based on extension
        String ext = extension != null ? extension.toLowerCase() : "";
        
        if (isCodeExtension(ext)) {
            return FileType.CODE;
        } else if (isDocumentExtension(ext)) {
            return FileType.DOCUMENT;
        } else if (isConfigExtension(ext)) {
            return FileType.CONFIG;
        } else if (isTestFile(name)) {
            return FileType.TEST;
        } else if (isResourceExtension(ext)) {
            return FileType.RESOURCE;
        }
        
        return FileType.UNKNOWN;
    }
    
    private boolean isCodeExtension(String ext) {
        return switch (ext) {
            case "java", "js", "ts", "py", "cpp", "c", "h", "cs", "go", "rs", 
                 "php", "rb", "scala", "kt", "swift", "dart", "vue", "jsx", "tsx" -> true;
            default -> false;
        };
    }
    
    private boolean isDocumentExtension(String ext) {
        return switch (ext) {
            case "md", "txt", "pdf", "doc", "docx", "rtf", "adoc" -> true;
            default -> false;
        };
    }
    
    private boolean isConfigExtension(String ext) {
        return switch (ext) {
            case "json", "xml", "yml", "yaml", "properties", "conf", 
                 "config", "toml", "ini", "env" -> true;
            default -> false;
        };
    }
    
    private boolean isResourceExtension(String ext) {
        return switch (ext) {
            case "png", "jpg", "jpeg", "gif", "svg", "css", "scss", "less",
                 "html", "htm", "sql" -> true;
            default -> false;
        };
    }
    
    private boolean isTestFile(String fileName) {
        if (fileName == null) return false;
        String lower = fileName.toLowerCase();
        return lower.contains("test") || lower.contains("spec") || 
               lower.endsWith("tests.java") || lower.endsWith("test.js");
    }
    
    public String getSizeFormatted() {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }
    }
}
