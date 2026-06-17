package com.vet.reporting.application.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record ReportRequest(
        @NotBlank String reportName,
        Map<String, Object> parameters,
        @NotBlank String format
) {}
