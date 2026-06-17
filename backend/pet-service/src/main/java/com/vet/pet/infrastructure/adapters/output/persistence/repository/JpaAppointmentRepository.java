package com.vet.pet.infrastructure.adapters.output.persistence.repository;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.AppointmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface JpaAppointmentRepository extends JpaRepository<AppointmentEntity, Long> {
    List<AppointmentEntity> findByPetId(Long petId);
    List<AppointmentEntity> findByVeterinarianId(Long veterinarianId);
    List<AppointmentEntity> findByAppointmentDate(LocalDate appointmentDate);
    List<AppointmentEntity> findByAppointmentDateBetween(LocalDate start, LocalDate end);
    long countByAppointmentDate(LocalDate appointmentDate);
}
