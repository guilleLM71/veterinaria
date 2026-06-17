package com.vet.pet.infrastructure.adapters.input.rest;

import com.vet.pet.application.dto.AppointmentRequest;
import com.vet.pet.application.dto.AppointmentResponse;
import com.vet.pet.application.usecases.*;
import com.vet.pet.domain.model.Appointment;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {
    private final GetAllAppointmentsUseCase getAllAppointmentsUseCase;
    private final GetAppointmentByIdUseCase getAppointmentByIdUseCase;
    private final CreateAppointmentUseCase createAppointmentUseCase;
    private final UpdateAppointmentUseCase updateAppointmentUseCase;
    private final UpdateAppointmentStatusUseCase updateAppointmentStatusUseCase;
    private final DeleteAppointmentUseCase deleteAppointmentUseCase;
    private final GetAppointmentsByDateUseCase getAppointmentsByDateUseCase;
    private final GetAppointmentsByVeterinarianUseCase getAppointmentsByVeterinarianUseCase;
    private final GetAppointmentsByPetUseCase getAppointmentsByPetUseCase;
    private final com.vet.pet.infrastructure.adapters.output.persistence.ReferenceDataService referenceDataService;

    public AppointmentController(GetAllAppointmentsUseCase getAllAppointmentsUseCase,
                                 GetAppointmentByIdUseCase getAppointmentByIdUseCase,
                                 CreateAppointmentUseCase createAppointmentUseCase,
                                 UpdateAppointmentUseCase updateAppointmentUseCase,
                                 UpdateAppointmentStatusUseCase updateAppointmentStatusUseCase,
                                 DeleteAppointmentUseCase deleteAppointmentUseCase,
                                 GetAppointmentsByDateUseCase getAppointmentsByDateUseCase,
                                 GetAppointmentsByVeterinarianUseCase getAppointmentsByVeterinarianUseCase,
                                 GetAppointmentsByPetUseCase getAppointmentsByPetUseCase,
                                 com.vet.pet.infrastructure.adapters.output.persistence.ReferenceDataService referenceDataService) {
        this.getAllAppointmentsUseCase = getAllAppointmentsUseCase;
        this.getAppointmentByIdUseCase = getAppointmentByIdUseCase;
        this.createAppointmentUseCase = createAppointmentUseCase;
        this.updateAppointmentUseCase = updateAppointmentUseCase;
        this.updateAppointmentStatusUseCase = updateAppointmentStatusUseCase;
        this.deleteAppointmentUseCase = deleteAppointmentUseCase;
        this.getAppointmentsByDateUseCase = getAppointmentsByDateUseCase;
        this.getAppointmentsByVeterinarianUseCase = getAppointmentsByVeterinarianUseCase;
        this.getAppointmentsByPetUseCase = getAppointmentsByPetUseCase;
        this.referenceDataService = referenceDataService;
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> findAll() {
        List<Appointment> appointments = getAllAppointmentsUseCase.execute();
        return ResponseEntity.ok(appointments.stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> findById(@PathVariable Long id) {
        Appointment appointment = getAppointmentByIdUseCase.execute(id);
        return ResponseEntity.ok(toResponse(appointment));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<List<AppointmentResponse>> findByDate(@PathVariable String date) {
        List<Appointment> appointments = getAppointmentsByDateUseCase.execute(LocalDate.parse(date));
        return ResponseEntity.ok(appointments.stream().map(this::toResponse).toList());
    }

    @GetMapping("/veterinarian/{vetId}")
    public ResponseEntity<List<AppointmentResponse>> findByVeterinarian(@PathVariable Long vetId) {
        List<Appointment> appointments = getAppointmentsByVeterinarianUseCase.execute(vetId);
        return ResponseEntity.ok(appointments.stream().map(this::toResponse).toList());
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<AppointmentResponse>> findByPet(@PathVariable Long petId) {
        List<Appointment> appointments = getAppointmentsByPetUseCase.execute(petId);
        return ResponseEntity.ok(appointments.stream().map(this::toResponse).toList());
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) {
        Appointment appointment = mapToDomain(request);
        Appointment created = createAppointmentUseCase.execute(appointment);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResponse> update(@PathVariable Long id, @Valid @RequestBody AppointmentRequest request) {
        Appointment appointment = mapToDomain(request);
        Appointment updated = updateAppointmentUseCase.execute(id, appointment);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<AppointmentResponse> updateStatus(@PathVariable Long id, @RequestBody String status) {
        Appointment updated = updateAppointmentStatusUseCase.execute(id, status);
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteAppointmentUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private Appointment mapToDomain(AppointmentRequest request) {
        Appointment appointment = new Appointment();
        appointment.setPetId(request.petId());
        appointment.setPetName(request.petName());
        appointment.setVeterinarianId(request.veterinarianId());
        appointment.setVeterinarianName(request.veterinarianName());
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setAppointmentTime(request.appointmentTime());
        appointment.setReason(request.reason());
        appointment.setStatus(request.status());
        appointment.setNotes(request.notes());
        return appointment;
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        referenceDataService.enrichAppointment(appointment);
        return new AppointmentResponse(appointment.getId(), appointment.getPetId(), appointment.getPetName(),
                appointment.getVeterinarianId(), appointment.getVeterinarianName(),
                appointment.getAppointmentDate(), appointment.getAppointmentTime(),
                appointment.getReason(), appointment.getStatus(), appointment.getNotes(),
                appointment.getCreatedAt(), appointment.getUpdatedAt());
    }
}
