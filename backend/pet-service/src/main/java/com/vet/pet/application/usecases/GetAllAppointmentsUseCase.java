package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import java.util.List;

public class GetAllAppointmentsUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public GetAllAppointmentsUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public List<Appointment> execute() { return appointmentRepository.findAll(); }
}
