package com.rorisang.aianalyzer.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Route("admin")
@PageTitle("Admin Dashboard - AI Code Analyzer")
public class AdminView extends VerticalLayout {
    
    private final Grid<SessionInfo> sessionsGrid;
    private final Grid<AnalysisMetric> metricsGrid;
    private final Span totalSessionsSpan;
    private final Span activeSessionsSpan;
    private final Span totalAnalysesSpan;
    
    public AdminView() {
        this.sessionsGrid = new Grid<>(SessionInfo.class);
        this.metricsGrid = new Grid<>(AnalysisMetric.class);
        this.totalSessionsSpan = new Span();
        this.activeSessionsSpan = new Span();
        this.totalAnalysesSpan = new Span();
        
        setupLayout();
        loadDashboardData();
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
    }
    
    private void setupLayout() {
        // Header
        H2 title = new H2("🛠️ Admin Dashboard");
        
        // Navigation tabs
        Tab overviewTab = new Tab("Overview");
        Tab sessionsTab = new Tab("Sessions");
        Tab metricsTab = new Tab("Metrics");
        Tab settingsTab = new Tab("Settings");
        
        Tabs tabs = new Tabs(overviewTab, sessionsTab, metricsTab, settingsTab);
        
        // Overview section
        VerticalLayout overviewSection = createOverviewSection();
        
        // Sessions section
        VerticalLayout sessionsSection = createSessionsSection();
        
        // Metrics section
        VerticalLayout metricsSection = createMetricsSection();
        
        // Settings section
        VerticalLayout settingsSection = createSettingsSection();
        
        // Tab content switching
        VerticalLayout content = new VerticalLayout(overviewSection);
        content.setSizeFull();
        
        tabs.addSelectedChangeListener(event -> {
            content.removeAll();
            Tab selectedTab = event.getSelectedTab();
            
            if (selectedTab == overviewTab) {
                content.add(overviewSection);
            } else if (selectedTab == sessionsTab) {
                content.add(sessionsSection);
            } else if (selectedTab == metricsTab) {
                content.add(metricsSection);
            } else if (selectedTab == settingsTab) {
                content.add(settingsSection);
            }
        });
        
        add(title, tabs, content);
        setFlexGrow(1, content);
    }
    
    private VerticalLayout createOverviewSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        
        H3 sectionTitle = new H3("📊 System Overview");
        
        // Stats cards
        HorizontalLayout statsLayout = new HorizontalLayout();
        statsLayout.setSpacing(true);
        
        VerticalLayout totalSessionsCard = createStatCard("Total Sessions", totalSessionsSpan);
        VerticalLayout activeSessionsCard = createStatCard("Active Sessions", activeSessionsSpan);
        VerticalLayout totalAnalysesCard = createStatCard("Total Analyses", totalAnalysesSpan);
        
        statsLayout.add(totalSessionsCard, activeSessionsCard, totalAnalysesCard);
        
        // System status
        H3 statusTitle = new H3("🔧 System Status");
        
        HorizontalLayout statusLayout = new HorizontalLayout();
        statusLayout.add(
            createStatusIndicator("Ollama Service", true),
            createStatusIndicator("Database", true),
            createStatusIndicator("File System", true)
        );
        
        section.add(sectionTitle, statsLayout, statusTitle, statusLayout);
        return section;
    }
    
    private VerticalLayout createSessionsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSizeFull();
        
        H3 sectionTitle = new H3("👥 User Sessions");
        
        // Session controls
        HorizontalLayout controls = new HorizontalLayout();
        TextField searchField = new TextField("Search sessions");
        Button refreshButton = new Button("Refresh");
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        controls.add(searchField, refreshButton);
        controls.setDefaultVerticalComponentAlignment(Alignment.END);
        
        // Sessions grid
        setupSessionsGrid();
        
        refreshButton.addClickListener(e -> loadSessionsData());
        
        section.add(sectionTitle, controls, sessionsGrid);
        section.setFlexGrow(1, sessionsGrid);
        
        return section;
    }
    
    private VerticalLayout createMetricsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSizeFull();
        
        H3 sectionTitle = new H3("📈 Analysis Metrics");
        
        // Metrics controls
        HorizontalLayout controls = new HorizontalLayout();
        Button exportButton = new Button("Export Data");
        exportButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        controls.add(exportButton);
        
        // Metrics grid
        setupMetricsGrid();
        
        section.add(sectionTitle, controls, metricsGrid);
        section.setFlexGrow(1, metricsGrid);
        
        return section;
    }
    
    private VerticalLayout createSettingsSection() {
        VerticalLayout section = new VerticalLayout();
        
        H3 sectionTitle = new H3("⚙️ System Settings");
        
        // Ollama settings
        TextField ollamaUrlField = new TextField("Ollama Base URL");
        ollamaUrlField.setValue("http://localhost:11434");
        ollamaUrlField.setWidth("300px");
        
        TextField defaultModelField = new TextField("Default Model");
        defaultModelField.setValue("deepseek-r1:latest");
        defaultModelField.setWidth("300px");
        
        TextField timeoutField = new TextField("Timeout (seconds)");
        timeoutField.setValue("300");
        timeoutField.setWidth("150px");
        
        Button saveSettingsButton = new Button("Save Settings");
        saveSettingsButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        // System actions
        H3 actionsTitle = new H3("🔧 System Actions");
        
        Button clearCacheButton = new Button("Clear Cache");
        Button resetMetricsButton = new Button("Reset Metrics");
        Button backupDataButton = new Button("Backup Data");
        
        clearCacheButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        resetMetricsButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        backupDataButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        
        HorizontalLayout actionsLayout = new HorizontalLayout(clearCacheButton, resetMetricsButton, backupDataButton);
        
        section.add(
            sectionTitle,
            ollamaUrlField,
            defaultModelField, 
            timeoutField,
            saveSettingsButton,
            actionsTitle,
            actionsLayout
        );
        
        return section;
    }
    
    private VerticalLayout createStatCard(String title, Span valueSpan) {
        VerticalLayout card = new VerticalLayout();
        card.getStyle()
            .set("border", "1px solid #e1e5e9")
            .set("border-radius", "8px")
            .set("padding", "1rem")
            .set("background", "#f8f9fa")
            .set("min-width", "150px");
        
        H3 cardTitle = new H3(title);
        cardTitle.getStyle().set("margin", "0 0 0.5rem 0");
        
        valueSpan.getStyle()
            .set("font-size", "2rem")
            .set("font-weight", "bold")
            .set("color", "#2563eb");
        
        card.add(cardTitle, valueSpan);
        return card;
    }
    
    private VerticalLayout createStatusIndicator(String service, boolean isHealthy) {
        VerticalLayout indicator = new VerticalLayout();
        indicator.getStyle()
            .set("border", "1px solid " + (isHealthy ? "#22c55e" : "#ef4444"))
            .set("border-radius", "8px")
            .set("padding", "0.5rem")
            .set("background", isHealthy ? "#f0fdf4" : "#fef2f2")
            .set("min-width", "120px")
            .set("text-align", "center");
        
        Span statusIcon = new Span(isHealthy ? "✅" : "❌");
        Span serviceName = new Span(service);
        Span statusText = new Span(isHealthy ? "Healthy" : "Down");
        
        statusText.getStyle().set("font-size", "0.8rem");
        
        indicator.add(statusIcon, serviceName, statusText);
        return indicator;
    }
    
    private void setupSessionsGrid() {
        sessionsGrid.setColumns("sessionId", "userAgent", "startTime", "lastActivity", "analysisCount", "status");
        
        sessionsGrid.getColumnByKey("sessionId").setHeader("Session ID").setWidth("200px");
        sessionsGrid.getColumnByKey("userAgent").setHeader("User Agent").setFlexGrow(1);
        sessionsGrid.getColumnByKey("startTime").setHeader("Started").setWidth("150px");
        sessionsGrid.getColumnByKey("lastActivity").setHeader("Last Activity").setWidth("150px");
        sessionsGrid.getColumnByKey("analysisCount").setHeader("Analyses").setWidth("100px");
        sessionsGrid.getColumnByKey("status").setHeader("Status").setWidth("100px");
        
        sessionsGrid.setHeight("400px");
    }
    
    private void setupMetricsGrid() {
        metricsGrid.setColumns("timestamp", "operation", "directoryPath", "fileCount", "duration", "success");
        
        metricsGrid.getColumnByKey("timestamp").setHeader("Time").setWidth("150px");
        metricsGrid.getColumnByKey("operation").setHeader("Operation").setWidth("120px");
        metricsGrid.getColumnByKey("directoryPath").setHeader("Directory").setFlexGrow(1);
        metricsGrid.getColumnByKey("fileCount").setHeader("Files").setWidth("80px");
        metricsGrid.getColumnByKey("duration").setHeader("Duration (ms)").setWidth("120px");
        metricsGrid.getColumnByKey("success").setHeader("Success").setWidth("80px");
        
        metricsGrid.setHeight("400px");
    }
    
    private void loadDashboardData() {
        // Mock data - replace with actual service calls
        totalSessionsSpan.setText("42");
        activeSessionsSpan.setText("7");
        totalAnalysesSpan.setText("156");
        
        loadSessionsData();
        loadMetricsData();
    }
    
    private void loadSessionsData() {
        // Mock session data
        List<SessionInfo> sessions = new ArrayList<>();
        sessions.add(new SessionInfo("sess-001", "Chrome/Windows", 
            LocalDateTime.now().minusHours(2), LocalDateTime.now().minusMinutes(5), 3, "Active"));
        sessions.add(new SessionInfo("sess-002", "Firefox/Linux", 
            LocalDateTime.now().minusHours(1), LocalDateTime.now().minusMinutes(15), 1, "Active"));
        sessions.add(new SessionInfo("sess-003", "Safari/macOS", 
            LocalDateTime.now().minusDays(1), LocalDateTime.now().minusDays(1), 5, "Inactive"));
        
        sessionsGrid.setItems(sessions);
    }
    
    private void loadMetricsData() {
        // Mock metrics data
        List<AnalysisMetric> metrics = new ArrayList<>();
        metrics.add(new AnalysisMetric(
            LocalDateTime.now().minusMinutes(5).format(DateTimeFormatter.ofPattern("HH:mm:ss")),
            "analyze", "/home/user/project", 45, 2340, true));
        metrics.add(new AnalysisMetric(
            LocalDateTime.now().minusMinutes(15).format(DateTimeFormatter.ofPattern("HH:mm:ss")),
            "tree", "/home/user/docs", 12, 890, true));
        metrics.add(new AnalysisMetric(
            LocalDateTime.now().minusMinutes(30).format(DateTimeFormatter.ofPattern("HH:mm:ss")),
            "ask", "/home/user/src", 0, 5670, false));
        
        metricsGrid.setItems(metrics);
    }
    
    // Data classes for grid display
    public static class SessionInfo {
        private String sessionId;
        private String userAgent;
        private LocalDateTime startTime;
        private LocalDateTime lastActivity;
        private int analysisCount;
        private String status;
        
        public SessionInfo(String sessionId, String userAgent, LocalDateTime startTime, 
                          LocalDateTime lastActivity, int analysisCount, String status) {
            this.sessionId = sessionId;
            this.userAgent = userAgent;
            this.startTime = startTime;
            this.lastActivity = lastActivity;
            this.analysisCount = analysisCount;
            this.status = status;
        }
        
        // Getters for Vaadin Grid
        public String getSessionId() { return sessionId; }
        public String getUserAgent() { return userAgent; }
        public String getStartTime() { return startTime.format(DateTimeFormatter.ofPattern("MM-dd HH:mm")); }
        public String getLastActivity() { return lastActivity.format(DateTimeFormatter.ofPattern("MM-dd HH:mm")); }
        public int getAnalysisCount() { return analysisCount; }
        public String getStatus() { return status; }
    }
    
    public static class AnalysisMetric {
        private String timestamp;
        private String operation;
        private String directoryPath;
        private int fileCount;
        private long duration;
        private boolean success;
        
        public AnalysisMetric(String timestamp, String operation, String directoryPath, 
                             int fileCount, long duration, boolean success) {
            this.timestamp = timestamp;
            this.operation = operation;
            this.directoryPath = directoryPath;
            this.fileCount = fileCount;
            this.duration = duration;
            this.success = success;
        }
        
        // Getters for Vaadin Grid
        public String getTimestamp() { return timestamp; }
        public String getOperation() { return operation; }
        public String getDirectoryPath() { return directoryPath; }
        public int getFileCount() { return fileCount; }
        public long getDuration() { return duration; }
        public String getSuccess() { return success ? "✅" : "❌"; }
    }
}
