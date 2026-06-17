package com.vet.pet.application.usecases;

import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;

public class DeleteAppointmentUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public DeleteAppointmentUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public void execute(Long id) { appointmentRepository.deleteById(id); }
}
