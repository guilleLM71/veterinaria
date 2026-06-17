package com.vet.inventory.domain.port;

import com.vet.inventory.domain.model.PurchaseDetail;

import java.util.List;

public interface PurchaseDetailRepositoryPort {
    List<PurchaseDetail> findByPurchaseId(Long purchaseId);
    PurchaseDetail save(PurchaseDetail detail);
}
