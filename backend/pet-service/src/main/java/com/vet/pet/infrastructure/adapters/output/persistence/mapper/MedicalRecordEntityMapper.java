package com.vet.pet.infrastructure.adapters.output.persistence.mapper;

import com.vet.pet.domain.model.MedicalRecord;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.MedicalRecordEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MedicalRecordEntityMapper {
    MedicalRecord toDomain(MedicalRecordEntity entity);
    MedicalRecordEntity toEntity(MedicalRecord domain);
}
