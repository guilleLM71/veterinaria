package com.vet.billing.infrastructure.adapters.output.persistence.repository;

import com.vet.billing.infrastructure.adapters.output.persistence.entity.CashMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface JpaCashMovementRepository extends JpaRepository<CashMovementEntity, Long> {
    List<CashMovementEntity> findByCashRegisterIdOrderByCreatedAtDesc(Long cashRegisterId);

    @Query("SELECT COALESCE(SUM(m.amount), 0) FROM CashMovementEntity m WHERE m.cashRegisterId = :registerId AND m.type = :type AND m.createdAt BETWEEN :start AND :end")
    BigDecimal sumByCashRegisterIdAndTypeAndDateBetween(@Param("registerId") Long registerId,
                                                        @Param("type") String type,
                                                        @Param("start") LocalDateTime start,
                                                        @Param("end") LocalDateTime end);
}
