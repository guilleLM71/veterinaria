package com.vet.pet.infrastructure.adapters.output.persistence.mapper;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.AppointmentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AppointmentEntityMapper {
    @Mapping(target = "petName", ignore = true)
    @Mapping(target = "veterinarianName", ignore = true)
    Appointment toDomain(AppointmentEntity entity);
    AppointmentEntity toEntity(Appointment domain);
}
