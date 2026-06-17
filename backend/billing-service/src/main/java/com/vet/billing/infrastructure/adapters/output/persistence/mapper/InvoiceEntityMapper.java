package com.vet.billing.infrastructure.adapters.output.persistence.mapper;

import com.vet.billing.domain.model.Invoice;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.InvoiceEntity;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring", uses = {InvoiceDetailEntityMapper.class})
public interface InvoiceEntityMapper {

    @Mapping(target = "details", source = "details")
    Invoice toDomain(InvoiceEntity entity);

    @Mapping(target = "details", source = "details")
    InvoiceEntity toEntity(Invoice domain);

    List<Invoice> toDomainList(List<InvoiceEntity> entities);

    @AfterMapping
    default void linkDetails(@MappingTarget InvoiceEntity entity) {
        if (entity.getDetails() != null) {
            entity.getDetails().forEach(d -> d.setInvoice(entity));
        }
    }
}
