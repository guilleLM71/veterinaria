package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import java.util.NoSuchElementException;

public class UpdateAppointmentUseCase {
    private final AppointmentRepositoryPort appointmentRepository;
    public UpdateAppointmentUseCase(AppointmentRepositoryPort appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    public Appointment execute(Long id, Appointment appointment) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found with id: " + id));
        existing.setPetId(appointment.getPetId());
        existing.setPetName(appointment.getPetName());
        existing.setVeterinarianId(appointment.getVeterinarianId());
        existing.setVeterinarianName(appointment.getVeterinarianName());
        existing.setAppointmentDate(appointment.getAppointmentDate());
        existing.setAppointmentTime(appointment.getAppointmentTime());
        existing.setReason(appointment.getReason());
        existing.setStatus(appointment.getStatus());
        existing.setNotes(appointment.getNotes());
        return appointmentRepository.save(existing);
    }
}
