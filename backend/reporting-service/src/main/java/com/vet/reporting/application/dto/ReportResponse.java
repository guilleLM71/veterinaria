package com.vet.reporting.application.dto;

public record ReportResponse(
        String reportName,
        String format,
        long size
) {}
