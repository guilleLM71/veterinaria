package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;

public class CreateAppointmentUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public CreateAppointmentUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public Appointment execute(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }
}
