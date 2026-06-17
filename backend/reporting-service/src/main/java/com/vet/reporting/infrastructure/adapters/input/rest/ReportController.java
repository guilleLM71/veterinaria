package com.vet.reporting.infrastructure.adapters.input.rest;

import com.vet.reporting.application.usecases.GenerateReportUseCase;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final GenerateReportUseCase generateReportUseCase;

    public ReportController(GenerateReportUseCase generateReportUseCase) {
        this.generateReportUseCase = generateReportUseCase;
    }

    @GetMapping("/available")
    public ResponseEntity<Map<String, String>> getAvailableReports() {
        return ResponseEntity.ok(Map.of(
                "appointments", "Citas por fecha",
                "monthly-income", "Ingresos mensuales",
                "inventory", "Inventario actual",
                "registered-pets", "Mascotas registradas",
                "clinical-history", "Historial clínico",
                "invoices", "Facturas",
                "pending-vaccines", "Vacunas pendientes",
                "expired-products", "Productos vencidos"
        ));
    }

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generateReport(
            @RequestParam String reportName,
            @RequestParam(required = false) Map<String, Object> parameters,
            @RequestParam(defaultValue = "pdf") String format) {

        byte[] reportBytes = generateReportUseCase.execute(reportName, parameters, format);

        MediaType mediaType;
        String filename;
        switch (format.toLowerCase()) {
            case "pdf":
                mediaType = MediaType.APPLICATION_PDF;
                filename = reportName + ".pdf";
                break;
            case "xlsx":
                mediaType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                filename = reportName + ".xlsx";
                break;
            case "csv":
                mediaType = MediaType.TEXT_PLAIN;
                filename = reportName + ".csv";
                break;
            default:
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
                filename = reportName + "." + format;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(reportBytes);
    }

    @GetMapping("/generate/{reportName}")
    public ResponseEntity<byte[]> generateReportGet(
            @PathVariable String reportName,
            @RequestParam(defaultValue = "pdf") String format) {
        return generateReport(reportName, Map.of(), format);
    }
}
