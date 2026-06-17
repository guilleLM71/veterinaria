package com.vet.pet.domain.ports.output;

import com.vet.pet.domain.model.Appointment;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepositoryPort {
    List<Appointment> findAll();
    Optional<Appointment> findById(Long id);
    List<Appointment> findByPetId(Long petId);
    List<Appointment> findByVeterinarianId(Long veterinarianId);
    List<Appointment> findByDate(LocalDate date);
    List<Appointment> findByDateBetween(LocalDate start, LocalDate end);
    Appointment save(Appointment appointment);
    void deleteById(Long id);
    long countByDate(LocalDate date);
    long count();
}
