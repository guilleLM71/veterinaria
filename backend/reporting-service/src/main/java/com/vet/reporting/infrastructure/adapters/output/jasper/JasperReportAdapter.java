package com.vet.reporting.infrastructure.adapters.output.jasper;

import com.vet.reporting.domain.ports.output.ReportGeneratorPort;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleWriterExporterOutput;
import net.sf.jasperreports.engine.util.JRLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@Component
public class JasperReportAdapter implements ReportGeneratorPort {

    private final ResourceLoader resourceLoader;
    private final DataSource dataSource;

    public JasperReportAdapter(ResourceLoader resourceLoader, DataSource dataSource) {
        this.resourceLoader = resourceLoader;
        this.dataSource = dataSource;
    }

    @Override
    public byte[] generateReport(String reportName, Map<String, Object> parameters, String format) {
        try {
            Resource resource = resourceLoader.getResource("classpath:reports/" + reportName + ".jasper");
            if (!resource.exists()) {
                Resource jrxmlResource = resourceLoader.getResource("classpath:reports/" + reportName + ".jrxml");
                if (jrxmlResource.exists()) {
                    try (InputStream jrxmlStream = jrxmlResource.getInputStream()) {
                        JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);
                        return exportReport(jasperReport, parameters, format);
                    }
                }
                throw new RuntimeException("Report not found: " + reportName);
            }

            try (InputStream jasperStream = resource.getInputStream()) {
                JasperReport jasperReport = (JasperReport) JRLoader.loadObject(jasperStream);
                return exportReport(jasperReport, parameters, format);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error generating report: " + e.getMessage(), e);
        }
    }

    private byte[] exportReport(JasperReport jasperReport, Map<String, Object> parameters, String format) throws Exception {
        Map<String, Object> params = new HashMap<>(parameters != null ? parameters : new HashMap<>());

        try (Connection connection = dataSource.getConnection()) {
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, connection);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            switch (format.toLowerCase()) {
                case "pdf":
                    JRPdfExporter pdfExporter = new JRPdfExporter();
                    pdfExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    pdfExporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
                    pdfExporter.exportReport();
                    break;
                case "xlsx":
                    JRXlsxExporter xlsxExporter = new JRXlsxExporter();
                    xlsxExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    xlsxExporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
                    xlsxExporter.exportReport();
                    break;
                case "csv":
                    JRCsvExporter csvExporter = new JRCsvExporter();
                    csvExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    csvExporter.setExporterOutput(new SimpleWriterExporterOutput(outputStream));
                    csvExporter.exportReport();
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported format: " + format);
            }

            return outputStream.toByteArray();
        }
    }
}
