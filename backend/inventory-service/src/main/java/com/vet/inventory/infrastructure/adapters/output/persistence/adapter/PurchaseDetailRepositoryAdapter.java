package com.vet.inventory.infrastructure.adapters.output.persistence.adapter;

import com.vet.inventory.domain.model.PurchaseDetail;
import com.vet.inventory.domain.port.PurchaseDetailRepositoryPort;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.PurchaseDetailEntity;
import com.vet.inventory.infrastructure.adapters.output.persistence.mapper.PurchaseDetailPersistenceMapper;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.PurchaseDetailJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PurchaseDetailRepositoryAdapter implements PurchaseDetailRepositoryPort {
    private final PurchaseDetailJpaRepository jpaRepository;
    private final PurchaseDetailPersistenceMapper mapper;

    public PurchaseDetailRepositoryAdapter(PurchaseDetailJpaRepository jpaRepository,
                                            PurchaseDetailPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<PurchaseDetail> findByPurchaseId(Long purchaseId) {
        return mapper.toDomainList(jpaRepository.findByPurchaseId(purchaseId));
    }

    @Override
    public PurchaseDetail save(PurchaseDetail detail) {
        PurchaseDetailEntity entity = mapper.toEntity(detail);
        return mapper.toDomain(jpaRepository.save(entity));
    }
}
