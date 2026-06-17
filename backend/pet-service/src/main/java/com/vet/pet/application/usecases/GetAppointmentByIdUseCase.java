package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import java.util.NoSuchElementException;

public class GetAppointmentByIdUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public GetAppointmentByIdUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public Appointment execute(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found with id: " + id));
    }
}
