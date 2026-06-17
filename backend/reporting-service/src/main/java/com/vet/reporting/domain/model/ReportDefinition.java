package com.vet.reporting.domain.model;

public class ReportDefinition {
    private String name;
    private String description;
    private String jasperFile;
    private String outputFormat;
    private String[] supportedFormats;

    public ReportDefinition() {}

    public ReportDefinition(String name, String description, String jasperFile, String... supportedFormats) {
        this.name = name;
        this.description = description;
        this.jasperFile = jasperFile;
        this.supportedFormats = supportedFormats;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getJasperFile() { return jasperFile; }
    public void setJasperFile(String jasperFile) { this.jasperFile = jasperFile; }
    public String getOutputFormat() { return outputFormat; }
    public void setOutputFormat(String outputFormat) { this.outputFormat = outputFormat; }
    public String[] getSupportedFormats() { return supportedFormats; }
    public void setSupportedFormats(String[] supportedFormats) { this.supportedFormats = supportedFormats; }
}
