package com.vet.billing.infrastructure.adapters.output.persistence.mapper;

import com.vet.billing.domain.model.Payment;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.PaymentEntity;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentEntityMapper {

    Payment toDomain(PaymentEntity entity);

    PaymentEntity toEntity(Payment domain);

    List<Payment> toDomainList(List<PaymentEntity> entities);
}
