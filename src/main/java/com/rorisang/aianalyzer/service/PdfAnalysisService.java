package com.rorisang.aianalyzer.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.IOException;

@Service
@Slf4j
public class PdfAnalysisService {
    
    private final Tika tika;
    
    public PdfAnalysisService() {
        this.tika = new Tika();
    }
    
    public String extractText(File pdfFile) {
        try {
            // First try with PDFBox for better PDF handling
            return extractWithPdfBox(pdfFile);
        } catch (Exception e) {
            log.warn("PDFBox extraction failed, falling back to Tika for: {}", pdfFile.getName());
            try {
                return extractWithTika(pdfFile);
            } catch (Exception tikaException) {
                log.error("Both PDFBox and Tika extraction failed for: {}", pdfFile.getName(), tikaException);
                return "Error: Could not extract text from PDF";
            }
        }
    }
    
    public Mono<String> extractTextAsync(File pdfFile) {
        return Mono.fromCallable(() -> extractText(pdfFile));
    }
    
    public Mono<String> analyzePdfContent(File pdfFile) {
        return extractTextAsync(pdfFile)
            .map(content -> {
                if (content.startsWith("Error:")) {
                    return content;
                }
                
                // Basic content analysis
                int wordCount = content.split("\\s+").length;
                int charCount = content.length();
                int lineCount = content.split("\n").length;
                
                return String.format("""
                    PDF Analysis for: %s
                    
                    Statistics:
                    - Characters: %d
                    - Words: %d  
                    - Lines: %d
                    
                    Content Preview:
                    %s
                    
                    Full Content:
                    %s
                    """, 
                    pdfFile.getName(),
                    charCount,
                    wordCount,
                    lineCount,
                    getContentPreview(content, 300),
                    content
                );
            });
    }
    
    private String extractWithPdfBox(File pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper textStripper = new PDFTextStripper();
            textStripper.setLineSeparator("\n");
            textStripper.setSortByPosition(true);
            
            String text = textStripper.getText(document);
            return text != null ? text.trim() : "";
        }
    }
    
    private String extractWithTika(File pdfFile) throws Exception {
        String text = tika.parseToString(pdfFile);
        return text != null ? text.trim() : "";
    }
    
    private String getContentPreview(String content, int maxLength) {
        if (content == null || content.isEmpty()) {
            return "[Empty content]";
        }
        
        if (content.length() <= maxLength) {
            return content;
        }
        
        return content.substring(0, maxLength) + "...";
    }
    
    public boolean isPdfFile(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }
        
        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".pdf");
    }
    
    public boolean isPdfFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }
        
        return fileName.toLowerCase().endsWith(".pdf");
    }
}
