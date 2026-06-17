package com.vet.pet.infrastructure.adapters.input.rest;

import com.vet.pet.application.dto.MedicalRecordRequest;
import com.vet.pet.application.usecases.CreateMedicalRecordUseCase;
import com.vet.pet.application.usecases.GetMedicalRecordsByPetUseCase;
import com.vet.pet.domain.model.MedicalRecord;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/medical-records")
public class MedicalRecordController {
    private final GetMedicalRecordsByPetUseCase getMedicalRecordsByPetUseCase;
    private final CreateMedicalRecordUseCase createMedicalRecordUseCase;

    public MedicalRecordController(GetMedicalRecordsByPetUseCase getMedicalRecordsByPetUseCase,
                                   CreateMedicalRecordUseCase createMedicalRecordUseCase) {
        this.getMedicalRecordsByPetUseCase = getMedicalRecordsByPetUseCase;
        this.createMedicalRecordUseCase = createMedicalRecordUseCase;
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<MedicalRecord>> findByPet(@PathVariable Long petId) {
        List<MedicalRecord> records = getMedicalRecordsByPetUseCase.execute(petId);
        return ResponseEntity.ok(records);
    }

    @PostMapping
    public ResponseEntity<MedicalRecord> create(@Valid @RequestBody MedicalRecordRequest request) {
        MedicalRecord record = new MedicalRecord();
        record.setPetId(request.petId());
        record.setVeterinarianId(request.veterinarianId());
        record.setAppointmentId(request.appointmentId());
        record.setDiagnosis(request.diagnosis());
        record.setTreatment(request.treatment());
        record.setObservations(request.observations());
        MedicalRecord created = createMedicalRecordUseCase.execute(record);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
