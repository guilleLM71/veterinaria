package com.vet.billing.infrastructure.adapters.output.persistence.repository;

import com.vet.billing.infrastructure.adapters.output.persistence.entity.CashRegisterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JpaCashRegisterRepository extends JpaRepository<CashRegisterEntity, Long> {

    Optional<CashRegisterEntity> findByStatus(String status);
}
