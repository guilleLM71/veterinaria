package com.vet.billing.application.usecase;

import com.vet.billing.domain.model.Invoice;
import com.vet.billing.domain.model.InvoiceDetail;
import com.vet.billing.domain.port.InvoiceRepositoryPort;
import com.vet.billing.domain.port.PaymentRepositoryPort;
import com.vet.billing.application.dto.BillingDashboardStats;
import com.vet.billing.infrastructure.adapters.input.rest.client.InventoryServiceClient;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceUseCases {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.16");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final InvoiceRepositoryPort invoiceRepository;
    private final PaymentRepositoryPort paymentRepository;
    private final InventoryServiceClient inventoryClient;

    public InvoiceUseCases(InvoiceRepositoryPort invoiceRepository,
                           PaymentRepositoryPort paymentRepository,
                           InventoryServiceClient inventoryClient) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.inventoryClient = inventoryClient;
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Optional<Invoice> getInvoiceById(Long id) {
        return invoiceRepository.findById(id);
    }

    public List<Invoice> getInvoicesByClient(Long clientId) {
        return invoiceRepository.findByClientId(clientId);
    }

    public List<Invoice> getInvoicesByStatus(String status) {
        return invoiceRepository.findByStatus(status);
    }

    public List<Invoice> getInvoicesByDateRange(LocalDateTime start, LocalDateTime end) {
        return invoiceRepository.findByDateBetween(start, end);
    }

    public Invoice createInvoice(Invoice invoice) {
        invoice.setInvoiceNumber(generateInvoiceNumber());

        BigDecimal subtotal = invoice.getDetails().stream()
                .map(d -> d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax);

        for (InvoiceDetail detail : invoice.getDetails()) {
            detail.setInvoiceId(null);
            detail.setSubtotal(detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getQuantity())).setScale(2, RoundingMode.HALF_UP));
        }

        invoice.setSubtotal(subtotal);
        invoice.setTax(tax);
        invoice.setTotal(total);
        invoice.setStatus("PENDING");
        invoice.setCreatedAt(LocalDateTime.now());
        invoice.setUpdatedAt(LocalDateTime.now());

        Invoice saved = invoiceRepository.save(invoice);

        for (InvoiceDetail detail : saved.getDetails()) {
            if (detail.getProductId() != null) {
                InventoryServiceClient.InventoryMovementRequest req = new InventoryServiceClient.InventoryMovementRequest();
                req.setProductId(detail.getProductId());
                req.setType("OUT");
                req.setQuantity(detail.getQuantity());
                req.setReferenceType("INVOICE");
                req.setReferenceId(saved.getId());
                req.setNotes("Invoice #" + saved.getInvoiceNumber());
                req.setCreatedBy(saved.getCreatedBy());
                try {
                    inventoryClient.createMovement(req);
                } catch (Exception e) {
                    throw new RuntimeException("Error updating stock for product " + detail.getProductId() + ": " + e.getMessage());
                }
            }
        }

        return saved;
    }

    public Invoice updateInvoiceStatus(Long id, String status) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));
        invoice.setStatus(status);
        invoice.setUpdatedAt(LocalDateTime.now());
        return invoiceRepository.save(invoice);
    }

    public BillingDashboardStats getDashboardStats() {
        BillingDashboardStats stats = new BillingDashboardStats();
        stats.setTotalInvoices(invoiceRepository.count());

        List<Invoice> allInvoices = invoiceRepository.findAll();
        BigDecimal totalRevenue = allInvoices.stream()
                .map(Invoice::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.setTotalRevenue(totalRevenue);

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        BigDecimal todayRevenue = invoiceRepository.sumTotalByDateBetween(todayStart, todayEnd);
        stats.setTodayRevenue(todayRevenue);

        long pending = invoiceRepository.findByStatus("PENDING").size();
        stats.setPendingInvoices(pending);

        return stats;
    }

    private String generateInvoiceNumber() {
        long count = invoiceRepository.count();
        return "INV-" + LocalDate.now().format(DATE_FORMAT) + "-" + String.format("%04d", count + 1);
    }
}
