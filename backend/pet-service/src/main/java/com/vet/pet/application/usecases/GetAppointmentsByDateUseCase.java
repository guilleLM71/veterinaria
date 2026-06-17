package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import java.time.LocalDate;
import java.util.List;

public class GetAppointmentsByDateUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public GetAppointmentsByDateUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public List<Appointment> execute(LocalDate date) { return appointmentRepository.findByDate(date); }
}
