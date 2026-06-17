package com.vet.billing.infrastructure.adapters.output.persistence.mapper;

import com.vet.billing.domain.model.CashRegister;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.CashRegisterEntity;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface CashRegisterEntityMapper {

    CashRegister toDomain(CashRegisterEntity entity);

    CashRegisterEntity toEntity(CashRegister domain);

    List<CashRegister> toDomainList(List<CashRegisterEntity> entities);
}
