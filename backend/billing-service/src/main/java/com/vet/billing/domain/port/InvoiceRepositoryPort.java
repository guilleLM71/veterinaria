package com.vet.billing.domain.port;

import com.vet.billing.domain.model.Invoice;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepositoryPort {
    List<Invoice> findAll();
    Optional<Invoice> findById(Long id);
    List<Invoice> findByClientId(Long clientId);
    List<Invoice> findByStatus(String status);
    List<Invoice> findByDateBetween(LocalDateTime start, LocalDateTime end);
    Invoice save(Invoice invoice);
    long count();
    BigDecimal sumTotalByDateBetween(LocalDateTime start, LocalDateTime end);
}
