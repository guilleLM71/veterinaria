package com.vet.billing.infrastructure.adapters.output.persistence.repository;

import com.vet.billing.infrastructure.adapters.output.persistence.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface JpaInvoiceRepository extends JpaRepository<InvoiceEntity, Long> {

    List<InvoiceEntity> findByClientId(Long clientId);

    List<InvoiceEntity> findByStatus(String status);

    List<InvoiceEntity> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COALESCE(SUM(i.total), 0) FROM InvoiceEntity i WHERE i.createdAt BETWEEN :start AND :end")
    BigDecimal sumTotalByDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
