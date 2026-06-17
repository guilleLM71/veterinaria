package com.vet.billing.infrastructure.adapters.output.persistence.adapter;

import com.vet.billing.domain.model.Payment;
import com.vet.billing.domain.port.PaymentRepositoryPort;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.PaymentEntity;
import com.vet.billing.infrastructure.adapters.output.persistence.mapper.PaymentEntityMapper;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaPaymentRepository;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class PaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final JpaPaymentRepository jpaRepository;
    private final PaymentEntityMapper mapper;

    public PaymentRepositoryAdapter(JpaPaymentRepository jpaRepository, PaymentEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Payment> findByInvoiceId(Long invoiceId) {
        return mapper.toDomainList(jpaRepository.findByInvoiceId(invoiceId));
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity entity = mapper.toEntity(payment);
        PaymentEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public BigDecimal sumByDateBetween(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.sumByDateBetween(start, end);
    }
}
