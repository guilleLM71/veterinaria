package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.MedicalRecord;
import com.vet.pet.domain.ports.output.MedicalRecordRepositoryPort;

public class CreateMedicalRecordUseCase {
    private final MedicalRecordRepositoryPort medicalRecordRepository;
    public CreateMedicalRecordUseCase(MedicalRecordRepositoryPort medicalRecordRepository) { this.medicalRecordRepository = medicalRecordRepository; }
    public MedicalRecord execute(MedicalRecord record) { return medicalRecordRepository.save(record); }
}
