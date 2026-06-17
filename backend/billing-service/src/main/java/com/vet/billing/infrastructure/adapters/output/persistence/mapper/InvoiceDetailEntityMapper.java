package com.vet.billing.infrastructure.adapters.output.persistence.mapper;

import com.vet.billing.domain.model.InvoiceDetail;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.InvoiceDetailEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InvoiceDetailEntityMapper {

    @Mapping(target = "invoiceId", source = "entity.invoice.id")
    InvoiceDetail toDomain(InvoiceDetailEntity entity);

    @Mapping(target = "invoice", ignore = true)
    InvoiceDetailEntity toEntity(InvoiceDetail domain);
}
