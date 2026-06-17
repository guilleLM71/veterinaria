package com.vet.user.infrastructure.adapters.output.persistence;

import com.vet.user.infrastructure.adapters.output.persistence.entity.CatalogEntity;
import com.vet.user.infrastructure.adapters.output.persistence.repository.CatalogRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class CatalogInitializer implements CommandLineRunner {

    private final CatalogRepository catalogRepository;

    public CatalogInitializer(CatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (catalogRepository.count() == 0) {
            List<CatalogEntity> defaults = Arrays.asList(
                createCatalog("SEX", "M", "Macho"),
                createCatalog("SEX", "F", "Hembra"),
                createCatalog("REPORT_TYPE", "revenue", "Reporte de Ingresos"),
                createCatalog("REPORT_TYPE", "appointments", "Reporte de Citas"),
                createCatalog("REPORT_TYPE", "inventory", "Reporte de Inventario"),
                createCatalog("REPORT_TYPE", "services", "Reporte de Servicios"),
                createCatalog("MOVEMENT_TYPE", "IN", "Entrada"),
                createCatalog("MOVEMENT_TYPE", "OUT", "Salida"),
                createCatalog("MOVEMENT_TYPE", "ADJUSTMENT", "Ajuste"),
                createCatalog("INVOICE_STATUS", "PAID", "Pagada"),
                createCatalog("INVOICE_STATUS", "PENDING", "Pendiente"),
                createCatalog("INVOICE_STATUS", "CANCELLED", "Cancelada"),
                createCatalog("PAYMENT_METHOD", "CASH", "Efectivo"),
                createCatalog("PAYMENT_METHOD", "CREDIT_CARD", "Tarjeta de Crédito"),
                createCatalog("PAYMENT_METHOD", "DEBIT_CARD", "Tarjeta de Débito"),
                createCatalog("PAYMENT_METHOD", "TRANSFER", "Transferencia Bancaria"),
                createCatalog("APPOINTMENT_STATUS", "SCHEDULED", "Programada"),
                createCatalog("APPOINTMENT_STATUS", "COMPLETED", "Completada"),
                createCatalog("APPOINTMENT_STATUS", "CANCELLED", "Cancelada"),
                createCatalog("APPOINTMENT_STATUS", "NO_SHOW", "No Asistió"),
                createCatalog("UNIT", "un", "Unidad (un)"),
                createCatalog("UNIT", "kg", "Kilogramo (kg)"),
                createCatalog("UNIT", "g", "Gramo (g)"),
                createCatalog("UNIT", "l", "Litro (l)"),
                createCatalog("UNIT", "ml", "Mililitro (ml)"),
                createCatalog("UNIT", "paq", "Paquete (paq)"),
                createCatalog("UNIT", "caja", "Caja (caja)"),
                createCatalog("SERVICE", "CONSULTA_GENERAL", "Consulta General"),
                createCatalog("SERVICE", "VACUNACION", "Vacunación"),
                createCatalog("SERVICE", "DESPARASITACION", "Desparasitación"),
                createCatalog("SERVICE", "CIRUGIA", "Cirugía"),
                createCatalog("SERVICE", "ESTETICA", "Estética / Baño"),
                createCatalog("SERVICE", "RADIOGRAFIA", "Radiografía"),
                createCatalog("SERVICE", "LABORATORIO", "Análisis de Laboratorio")
            );
            catalogRepository.saveAll(defaults);
        }
    }

    private CatalogEntity createCatalog(String type, String code, String label) {
        CatalogEntity catalog = new CatalogEntity();
        catalog.setType(type);
        catalog.setCode(code);
        catalog.setLabel(label);
        catalog.setActive(true);
        return catalog;
    }
}
