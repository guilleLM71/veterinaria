package com.vet.reporting.application.usecases;

import com.vet.reporting.domain.ports.output.ReportGeneratorPort;
import java.util.Map;

public class GenerateReportUseCase {
    private final ReportGeneratorPort reportGenerator;

    public GenerateReportUseCase(ReportGeneratorPort reportGenerator) {
        this.reportGenerator = reportGenerator;
    }

    public byte[] execute(String reportName, Map<String, Object> parameters, String format) {
        String validFormat = (format != null) ? format.toLowerCase() : "pdf";
        if (!validFormat.equals("pdf") && !validFormat.equals("xlsx") && !validFormat.equals("csv")) {
            throw new IllegalArgumentException("Unsupported format: " + format + ". Supported: pdf, xlsx, csv");
        }
        return reportGenerator.generateReport(reportName, parameters, validFormat);
    }
}
