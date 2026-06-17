package com.vet.billing.infrastructure.adapters.output.persistence;

import com.vet.billing.infrastructure.adapters.output.persistence.entity.CashMovementEntity;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.CashRegisterEntity;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.InvoiceEntity;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaCashMovementRepository;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaCashRegisterRepository;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaInvoiceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class BillingDataInitializer implements CommandLineRunner {

    private final JpaInvoiceRepository invoiceRepository;
    private final JpaCashRegisterRepository cashRegisterRepository;
    private final JpaCashMovementRepository cashMovementRepository;
    private final JdbcTemplate jdbcTemplate;

    public BillingDataInitializer(JpaInvoiceRepository invoiceRepository,
                                  JpaCashRegisterRepository cashRegisterRepository,
                                  JpaCashMovementRepository cashMovementRepository,
                                  JdbcTemplate jdbcTemplate) {
        this.invoiceRepository = invoiceRepository;
        this.cashRegisterRepository = cashRegisterRepository;
        this.cashMovementRepository = cashMovementRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        seedInvoices();
        seedCashRegister();
    }

    private void seedInvoices() {
        if (invoiceRepository.count() > 0) return;

        Long mariaId = findUserId("maria.gonzalez");
        Long juanId = findUserId("juan.perez");
        Long anaId = findUserId("ana.lopez");
        if (mariaId == null) return;

        saveInvoice("FAC-2023-0001", mariaId, "María González", 1L,
                "45.00", "7.20", "52.20", "PAID", "CASH",
                LocalDateTime.of(2023, 11, 15, 10, 30));
        if (juanId != null) {
            saveInvoice("FAC-2023-0002", juanId, "Juan Pérez", 2L,
                    "75.50", "12.08", "87.58", "PAID", "CARD",
                    LocalDateTime.of(2023, 11, 16, 14, 0));
        }
        if (anaId != null) {
            saveInvoice("FAC-2023-0003", anaId, "Ana López", null,
                    "120.00", "19.20", "139.20", "PENDING", "",
                    LocalDateTime.of(2023, 11, 17, 9, 15));
        }
        saveInvoice("FAC-2023-0004", mariaId, "María González", null,
                "35.99", "5.76", "41.75", "CANCELLED", "",
                LocalDateTime.of(2023, 11, 14, 16, 45));
    }

    private void seedCashRegister() {
        if (cashRegisterRepository.count() > 0) return;

        CashRegisterEntity register = new CashRegisterEntity();
        register.setOpeningDate(LocalDateTime.of(2023, 11, 17, 8, 0));
        register.setInitialAmount(new BigDecimal("500.00"));
        register.setFinalAmount(new BigDecimal("1847.25"));
        register.setStatus("OPEN");
        register.setCreatedBy("Admin");
        register = cashRegisterRepository.save(register);

        saveMovement(register.getId(), "DEPOSIT", "500.00", "CASH", "Fondo inicial", null,
                "Admin", LocalDateTime.of(2023, 11, 17, 8, 0));
        saveMovement(register.getId(), "SALE", "52.20", "CASH", "FAC-2023-0001 - María González",
                "FAC-2023-0001", "Recepcionista", LocalDateTime.of(2023, 11, 17, 10, 30));
        saveMovement(register.getId(), "SALE", "87.58", "CARD", "FAC-2023-0002 - Juan Pérez",
                "FAC-2023-0002", "Recepcionista", LocalDateTime.of(2023, 11, 17, 14, 0));
        saveMovement(register.getId(), "EXPENSE", "50.00", "CASH", "Gasto de limpieza", null,
                "Admin", LocalDateTime.of(2023, 11, 17, 12, 0));
        saveMovement(register.getId(), "SALE", "139.20", "TRANSFER", "Venta de productos", "FAC-2023-0003",
                "Recepcionista", LocalDateTime.of(2023, 11, 17, 15, 30));
    }

    private void saveInvoice(String number, Long clientId, String clientName, Long appointmentId,
                             String subtotal, String tax, String total, String status, String paymentMethod,
                             LocalDateTime createdAt) {
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setInvoiceNumber(number);
        invoice.setClientId(clientId);
        invoice.setClientName(clientName);
        invoice.setAppointmentId(appointmentId);
        invoice.setSubtotal(new BigDecimal(subtotal));
        invoice.setTax(new BigDecimal(tax));
        invoice.setTotal(new BigDecimal(total));
        invoice.setStatus(status);
        invoice.setPaymentMethod(paymentMethod);
        invoice.setCreatedAt(createdAt);
        invoice.setUpdatedAt(createdAt);
        invoice.setCreatedBy("system");
        invoiceRepository.save(invoice);
    }

    private void saveMovement(Long registerId, String type, String amount, String paymentMethod,
                              String description, String reference, String createdBy,
                              LocalDateTime createdAt) {
        CashMovementEntity movement = new CashMovementEntity();
        movement.setCashRegisterId(registerId);
        movement.setType(type);
        movement.setAmount(new BigDecimal(amount));
        movement.setPaymentMethod(paymentMethod);
        movement.setDescription(description);
        movement.setReference(reference);
        movement.setCreatedBy(createdBy);
        movement.setCreatedAt(createdAt);
        cashMovementRepository.save(movement);
    }

    private Long findUserId(String username) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE username = ?", Long.class, username);
        } catch (Exception e) {
            return null;
        }
    }
}
