package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import java.util.List;

public class GetAppointmentsByVeterinarianUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public GetAppointmentsByVeterinarianUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public List<Appointment> execute(Long veterinarianId) { return appointmentRepository.findByVeterinarianId(veterinarianId); }
}
