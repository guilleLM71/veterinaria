package com.vet.billing.infrastructure.adapters.output.persistence.adapter;

import com.vet.billing.domain.model.CashRegister;
import com.vet.billing.domain.port.CashRegisterRepositoryPort;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.CashRegisterEntity;
import com.vet.billing.infrastructure.adapters.output.persistence.mapper.CashRegisterEntityMapper;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaCashRegisterRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class CashRegisterRepositoryAdapter implements CashRegisterRepositoryPort {

    private final JpaCashRegisterRepository jpaRepository;
    private final CashRegisterEntityMapper mapper;

    public CashRegisterRepositoryAdapter(JpaCashRegisterRepository jpaRepository, CashRegisterEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<CashRegister> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }

    @Override
    public Optional<CashRegister> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<CashRegister> findOpenRegister() {
        return jpaRepository.findByStatus("OPEN").map(mapper::toDomain);
    }

    @Override
    public CashRegister save(CashRegister cashRegister) {
        CashRegisterEntity entity = mapper.toEntity(cashRegister);
        CashRegisterEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
