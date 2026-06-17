package com.vet.reporting.domain.ports.output;

import java.util.Map;

public interface ReportGeneratorPort {
    byte[] generateReport(String reportName, Map<String, Object> parameters, String format);
}
