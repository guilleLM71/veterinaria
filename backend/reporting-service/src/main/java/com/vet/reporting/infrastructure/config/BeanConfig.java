package com.vet.reporting.infrastructure.config;

import com.vet.reporting.application.usecases.GenerateReportUseCase;
import com.vet.reporting.domain.ports.output.ReportGeneratorPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public GenerateReportUseCase generateReportUseCase(ReportGeneratorPort reportGeneratorPort) {
        return new GenerateReportUseCase(reportGeneratorPort);
    }
}
