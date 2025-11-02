package com.rorisang.aianalyzer.ui;

import com.rorisang.aianalyzer.model.DirectoryAnalysis;
import com.rorisang.aianalyzer.service.DirectoryAnalysisService;
import com.rorisang.aianalyzer.service.OllamaService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import lombok.extern.slf4j.Slf4j;

@Route("")
@PageTitle("AI Code Analyzer")
@Slf4j
public class MainView extends VerticalLayout {
    
    private final DirectoryAnalysisService directoryAnalysisService;
    private final OllamaService ollamaService;
    
    private final TextField directoryField;
    private final Button analyzeButton;
    private final Button healthCheckButton;
    private final Div resultsArea;
    private final Pre analysisResults;
    
    public MainView(DirectoryAnalysisService directoryAnalysisService, OllamaService ollamaService) {
        this.directoryAnalysisService = directoryAnalysisService;
        this.ollamaService = ollamaService;
        
        // Initialize components
        this.directoryField = new TextField("Directory Path");
        this.analyzeButton = new Button("Analyze Directory");
        this.healthCheckButton = new Button("Check Ollama Status");
        this.resultsArea = new Div();
        this.analysisResults = new Pre();
        
        setupLayout();
        setupEventHandlers();
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
    }
    
    private void setupLayout() {
        // Header
        H1 title = new H1("🤖 AI Code Analyzer");
        title.getStyle().set("margin-bottom", "1rem");
        
        // Input section
        directoryField.setWidth("400px");
        directoryField.setPlaceholder("Enter directory path to analyze...");
        directoryField.setValue(System.getProperty("user.home"));
        
        analyzeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        healthCheckButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        HorizontalLayout inputSection = new HorizontalLayout(directoryField, analyzeButton, healthCheckButton);
        inputSection.setDefaultVerticalComponentAlignment(Alignment.END);
        inputSection.setSpacing(true);
        
        // Results section
        H3 resultsTitle = new H3("📊 Analysis Results");
        
        analysisResults.getStyle()
            .set("background-color", "#f5f5f5")
            .set("border", "1px solid #ddd")
            .set("border-radius", "4px")
            .set("padding", "1rem")
            .set("overflow", "auto")
            .set("max-height", "500px")
            .set("white-space", "pre-wrap");
        
        analysisResults.setText("Click 'Analyze Directory' to start analysis...");
        
        resultsArea.add(resultsTitle, analysisResults);
        resultsArea.setSizeFull();
        
        // Add all components
        add(title, inputSection, resultsArea);
        
        // Make results area expand
        setFlexGrow(1, resultsArea);
    }
    
    private void setupEventHandlers() {
        analyzeButton.addClickListener(event -> {
            String directoryPath = directoryField.getValue();
            if (directoryPath == null || directoryPath.trim().isEmpty()) {
                Notification.show("Please enter a directory path", 3000, Notification.Position.MIDDLE);
                return;
            }
            
            analyzeDirectory(directoryPath.trim());
        });
        
        healthCheckButton.addClickListener(event -> checkOllamaHealth());
        
        // Allow Enter key to trigger analysis
        directoryField.addKeyPressListener(event -> {
            if ("Enter".equals(event.getKey().getKeys().get(0))) {
                analyzeButton.click();
            }
        });
    }
    
    private void analyzeDirectory(String directoryPath) {
        analyzeButton.setEnabled(false);
        analyzeButton.setText("Analyzing...");
        analysisResults.setText("🔍 Starting directory analysis...\nThis may take a few moments...");
        
        // Run analysis asynchronously
        directoryAnalysisService.analyzeDirectory(directoryPath, true)
            .subscribe(
                this::displayAnalysisResults,
                error -> {
                    log.error("Analysis failed", error);
                    getUI().ifPresent(ui -> ui.access(() -> {
                        analysisResults.setText("❌ Analysis failed: " + error.getMessage());
                        resetButton();
                    }));
                }
            );
    }
    
    private void displayAnalysisResults(DirectoryAnalysis analysis) {
        getUI().ifPresent(ui -> ui.access(() -> {
            StringBuilder result = new StringBuilder();
            
            result.append("📊 Directory Analysis Results\n");
            result.append("=".repeat(50)).append("\n\n");
            result.append("📁 Path: ").append(analysis.getPath()).append("\n");
            result.append("📈 Files Analyzed: ").append(analysis.getFiles().size()).append("\n");
            result.append("⏰ Analysis Time: ").append(analysis.getAnalyzedAt()).append("\n\n");
            
            result.append("🌳 Directory Structure:\n");
            result.append("-".repeat(30)).append("\n");
            result.append(analysis.getStructure()).append("\n\n");
            
            if (analysis.getAiInsights() != null && !analysis.getAiInsights().isEmpty()) {
                result.append("🤖 AI Insights:\n");
                result.append("-".repeat(30)).append("\n");
                result.append(analysis.getAiInsights()).append("\n\n");
            }
            
            // File summary
            result.append("📋 File Summary:\n");
            result.append("-".repeat(30)).append("\n");
            analysis.getFiles().stream()
                .limit(10) // Show first 10 files
                .forEach(file -> {
                    result.append("• ").append(file.getName())
                        .append(" (").append(file.getSizeFormatted()).append(")")
                        .append(" - ").append(file.getType())
                        .append("\n");
                });
            
            if (analysis.getFiles().size() > 10) {
                result.append("... and ").append(analysis.getFiles().size() - 10).append(" more files\n");
            }
            
            analysisResults.setText(result.toString());
            resetButton();
            
            Notification.show("✅ Analysis completed successfully!", 3000, Notification.Position.BOTTOM_END);
        }));
    }
    
    private void checkOllamaHealth() {
        healthCheckButton.setEnabled(false);
        healthCheckButton.setText("Checking...");
        
        ollamaService.isHealthy()
            .subscribe(
                isHealthy -> getUI().ifPresent(ui -> ui.access(() -> {
                    if (isHealthy) {
                        Notification.show("✅ Ollama service is running!", 3000, Notification.Position.MIDDLE);
                    } else {
                        Notification.show("❌ Ollama service is not responding. Please start Ollama.", 5000, Notification.Position.MIDDLE);
                    }
                    healthCheckButton.setEnabled(true);
                    healthCheckButton.setText("Check Ollama Status");
                })),
                error -> getUI().ifPresent(ui -> ui.access(() -> {
                    Notification.show("❌ Error checking Ollama: " + error.getMessage(), 5000, Notification.Position.MIDDLE);
                    healthCheckButton.setEnabled(true);
                    healthCheckButton.setText("Check Ollama Status");
                }))
            );
    }
    
    private void resetButton() {
        analyzeButton.setEnabled(true);
        analyzeButton.setText("Analyze Directory");
    }
}
