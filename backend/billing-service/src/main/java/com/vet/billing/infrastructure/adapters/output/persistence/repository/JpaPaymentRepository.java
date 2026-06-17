package com.vet.billing.infrastructure.adapters.output.persistence.repository;

import com.vet.billing.infrastructure.adapters.output.persistence.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface JpaPaymentRepository extends JpaRepository<PaymentEntity, Long> {

    List<PaymentEntity> findByInvoiceId(Long invoiceId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentEntity p WHERE p.paymentDate BETWEEN :start AND :end")
    BigDecimal sumByDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
