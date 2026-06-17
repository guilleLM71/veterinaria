package com.vet.pet.infrastructure.adapters.output.persistence.mapper;

import com.vet.pet.domain.model.Pet;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.PetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PetEntityMapper {
    @Mapping(target = "speciesName", ignore = true)
    @Mapping(target = "breedName", ignore = true)
    @Mapping(target = "ownerName", ignore = true)
    Pet toDomain(PetEntity entity);
    PetEntity toEntity(Pet domain);
}
