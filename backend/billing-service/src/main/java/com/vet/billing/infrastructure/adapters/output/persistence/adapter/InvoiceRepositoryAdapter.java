package com.vet.billing.infrastructure.adapters.output.persistence.adapter;

import com.vet.billing.domain.model.Invoice;
import com.vet.billing.domain.port.InvoiceRepositoryPort;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.InvoiceEntity;
import com.vet.billing.infrastructure.adapters.output.persistence.mapper.InvoiceEntityMapper;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaInvoiceRepository;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class InvoiceRepositoryAdapter implements InvoiceRepositoryPort {

    private final JpaInvoiceRepository jpaRepository;
    private final InvoiceEntityMapper mapper;

    public InvoiceRepositoryAdapter(JpaInvoiceRepository jpaRepository, InvoiceEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Invoice> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }

    @Override
    public Optional<Invoice> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Invoice> findByClientId(Long clientId) {
        return mapper.toDomainList(jpaRepository.findByClientId(clientId));
    }

    @Override
    public List<Invoice> findByStatus(String status) {
        return mapper.toDomainList(jpaRepository.findByStatus(status));
    }

    @Override
    public List<Invoice> findByDateBetween(LocalDateTime start, LocalDateTime end) {
        return mapper.toDomainList(jpaRepository.findByCreatedAtBetween(start, end));
    }

    @Override
    public Invoice save(Invoice invoice) {
        InvoiceEntity entity = mapper.toEntity(invoice);
        InvoiceEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public BigDecimal sumTotalByDateBetween(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.sumTotalByDateBetween(start, end);
    }
}
