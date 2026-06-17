package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import java.util.NoSuchElementException;

public class UpdateAppointmentStatusUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public UpdateAppointmentStatusUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public Appointment execute(Long id, String status) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found with id: " + id));
        existing.setStatus(status);
        return appointmentRepository.save(existing);
    }
}
