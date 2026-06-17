package com.vet.pet.infrastructure.adapters.output.persistence.mapper;

import com.vet.pet.domain.model.Vaccine;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.VaccineEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VaccineEntityMapper {
    Vaccine toDomain(VaccineEntity entity);
    VaccineEntity toEntity(Vaccine domain);
}
