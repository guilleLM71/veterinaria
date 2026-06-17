package com.vet.billing.application.usecase;

import com.vet.billing.domain.model.Payment;
import com.vet.billing.domain.port.InvoiceRepositoryPort;
import com.vet.billing.domain.port.PaymentRepositoryPort;
import com.vet.billing.domain.model.Invoice;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class PaymentUseCases {

    private final PaymentRepositoryPort paymentRepository;
    private final InvoiceRepositoryPort invoiceRepository;

    public PaymentUseCases(PaymentRepositoryPort paymentRepository, InvoiceRepositoryPort invoiceRepository) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public List<Payment> getPaymentsByInvoice(Long invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId);
    }

    public Payment createPayment(Payment payment) {
        payment.setPaymentDate(LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);

        Invoice invoice = invoiceRepository.findById(payment.getInvoiceId())
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + payment.getInvoiceId()));

        BigDecimal totalPaid = paymentRepository.findByInvoiceId(payment.getInvoiceId()).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalPaid.compareTo(invoice.getTotal()) >= 0) {
            invoice.setStatus("PAID");
        } else {
            invoice.setStatus("PARTIALLY_PAID");
        }
        invoiceRepository.save(invoice);

        return saved;
    }

    public BigDecimal getDailySummary(LocalDate date) {
        LocalDateTime start = LocalDateTime.of(date, LocalTime.MIDNIGHT);
        LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
        return paymentRepository.sumByDateBetween(start, end);
    }
}
