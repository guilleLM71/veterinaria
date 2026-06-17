package com.vet.billing.domain.port;

import com.vet.billing.domain.model.Payment;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepositoryPort {
    List<Payment> findByInvoiceId(Long invoiceId);
    Payment save(Payment payment);
    BigDecimal sumByDateBetween(LocalDateTime start, LocalDateTime end);
}
