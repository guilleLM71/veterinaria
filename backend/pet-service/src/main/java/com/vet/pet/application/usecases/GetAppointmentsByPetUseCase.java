package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import java.util.List;

public class GetAppointmentsByPetUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public GetAppointmentsByPetUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public List<Appointment> execute(Long petId) { return appointmentRepository.findByPetId(petId); }
}
