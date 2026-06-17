package com.vet.billing.domain.port;

import com.vet.billing.domain.model.CashRegister;
import java.util.List;
import java.util.Optional;

public interface CashRegisterRepositoryPort {
    List<CashRegister> findAll();
    Optional<CashRegister> findById(Long id);
    Optional<CashRegister> findOpenRegister();
    CashRegister save(CashRegister cashRegister);
}
