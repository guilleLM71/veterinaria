package com.vet.billing.infrastructure.adapters.output.persistence.repository;

import com.vet.billing.infrastructure.adapters.output.persistence.entity.InvoiceDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaInvoiceDetailRepository extends JpaRepository<InvoiceDetailEntity, Long> {

    List<InvoiceDetailEntity> findByInvoiceId(Long invoiceId);
}
