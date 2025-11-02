package com.rorisang.aianalyzer.service;

import com.rorisang.aianalyzer.model.DirectoryAnalysis;
import com.rorisang.aianalyzer.model.FileInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class DirectoryAnalysisService {
    
    private final OllamaService ollamaService;
    private final PdfAnalysisService pdfAnalysisService;
    
    private static final List<String> IGNORED_DIRS = Arrays.asList(
        ".git", ".idea", ".vscode", "node_modules", "target", "build", 
        ".gradle", "dist", "out", "bin", ".mvn", ".settings"
    );
    
    private static final List<String> CODE_EXTENSIONS = Arrays.asList(
        "java", "js", "ts", "py", "cpp", "c", "h", "cs", "go", "rs", 
        "php", "rb", "scala", "kt", "swift", "dart", "vue", "jsx", "tsx"
    );
    
    public Mono<DirectoryAnalysis> analyzeDirectory(String directoryPath, boolean includeContent) {
        return Mono.fromCallable(() -> {
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path) || !Files.isDirectory(path)) {
                throw new IllegalArgumentException("Directory does not exist: " + directoryPath);
            }
            
            DirectoryAnalysis analysis = new DirectoryAnalysis();
            analysis.setPath(directoryPath);
            analysis.setFiles(scanDirectory(path, includeContent));
            analysis.setStructure(generateDirectoryStructure(path));
            
            return analysis;
        }).flatMap(analysis -> {
            if (includeContent) {
                return enhanceWithAiAnalysis(analysis);
            }
            return Mono.just(analysis);
        });
    }
    
    public String generateDirectoryTree(String directoryPath) {
        try {
            Path path = Paths.get(directoryPath);
            StringBuilder tree = new StringBuilder();
            buildDirectoryTree(path, tree, "", true);
            return tree.toString();
        } catch (Exception e) {
            log.error("Error generating directory tree for: {}", directoryPath, e);
            return "Error generating directory tree: " + e.getMessage();
        }
    }
    
    private List<FileInfo> scanDirectory(Path directory, boolean includeContent) {
        List<FileInfo> files = new ArrayList<>();
        
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.filter(Files::isRegularFile)
                 .filter(this::shouldIncludeFile)
                 .forEach(path -> {
                     FileInfo fileInfo = createFileInfo(path, includeContent);
                     files.add(fileInfo);
                 });
        } catch (IOException e) {
            log.error("Error scanning directory: {}", directory, e);
        }
        
        return files;
    }
    
    private FileInfo createFileInfo(Path path, boolean includeContent) {
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(path.getFileName().toString());
        fileInfo.setPath(path.toString());
        fileInfo.setExtension(FilenameUtils.getExtension(path.toString()));
        
        try {
            fileInfo.setSize(Files.size(path));
            fileInfo.setLastModified(Files.getLastModifiedTime(path).toInstant());
            
            if (includeContent && shouldReadContent(fileInfo.getExtension())) {
                if ("pdf".equalsIgnoreCase(fileInfo.getExtension())) {
                    fileInfo.setContent(pdfAnalysisService.extractText(path.toFile()));
                } else {
                    fileInfo.setContent(Files.readString(path));
                }
                fileInfo.setLineCount(countLines(fileInfo.getContent()));
            }
        } catch (IOException e) {
            log.warn("Error reading file info for: {}", path, e);
        }
        
        return fileInfo;
    }
    
    private String generateDirectoryStructure(Path directory) {
        StringBuilder structure = new StringBuilder();
        buildDirectoryTree(directory, structure, "", true);
        return structure.toString();
    }
    
    private void buildDirectoryTree(Path directory, StringBuilder tree, String prefix, boolean isLast) {
        String name = directory.getFileName() == null ? directory.toString() : directory.getFileName().toString();
        tree.append(prefix)
            .append(isLast ? "└── " : "├── ")
            .append(name)
            .append("\n");
        
        try (Stream<Path> children = Files.list(directory)) {
            List<Path> childList = children
                .filter(path -> !shouldIgnoreDirectory(path))
                .sorted((a, b) -> {
                    boolean aIsDir = Files.isDirectory(a);
                    boolean bIsDir = Files.isDirectory(b);
                    if (aIsDir == bIsDir) {
                        return a.getFileName().toString().compareTo(b.getFileName().toString());
                    }
                    return aIsDir ? -1 : 1;
                })
                .limit(50)  // Limit to avoid too large trees
                .toList();
            
            for (int i = 0; i < childList.size(); i++) {
                Path child = childList.get(i);
                boolean isLastChild = i == childList.size() - 1;
                String childPrefix = prefix + (isLast ? "    " : "│   ");
                
                if (Files.isDirectory(child)) {
                    buildDirectoryTree(child, tree, childPrefix, isLastChild);
                } else {
                    tree.append(childPrefix)
                        .append(isLastChild ? "└── " : "├── ")
                        .append(child.getFileName().toString())
                        .append("\n");
                }
            }
        } catch (IOException e) {
            tree.append(prefix).append("    [Error reading directory]\n");
        }
    }
    
    private boolean shouldIncludeFile(Path path) {
        String fileName = path.getFileName().toString();
        return !fileName.startsWith(".") && 
               Files.isRegularFile(path) && 
               !shouldIgnoreDirectory(path.getParent());
    }
    
    private boolean shouldIgnoreDirectory(Path path) {
        if (path == null) return false;
        String dirName = path.getFileName().toString();
        return IGNORED_DIRS.stream().anyMatch(ignored -> 
            dirName.equals(ignored) || dirName.startsWith("."));
    }
    
    private boolean shouldReadContent(String extension) {
        return CODE_EXTENSIONS.contains(extension.toLowerCase()) ||
               Arrays.asList("txt", "md", "json", "xml", "yaml", "yml", "properties", "pdf")
                     .contains(extension.toLowerCase());
    }
    
    private int countLines(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        return (int) content.lines().count();
    }
    
    private Mono<DirectoryAnalysis> enhanceWithAiAnalysis(DirectoryAnalysis analysis) {
        return ollamaService.analyzeDirectory(analysis.getStructure(), "General code analysis")
                .map(aiInsights -> {
                    analysis.setAiInsights(aiInsights);
                    return analysis;
                })
                .onErrorReturn(analysis);
    }
}
