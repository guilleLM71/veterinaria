package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.MedicalRecord;
import com.vet.pet.domain.ports.output.MedicalRecordRepositoryPort;
import java.util.List;

public class GetMedicalRecordsByPetUseCase {
    private final MedicalRecordRepositoryPort medicalRecordRepository;
    public GetMedicalRecordsByPetUseCase(MedicalRecordRepositoryPort medicalRecordRepository) { this.medicalRecordRepository = medicalRecordRepository; }
    public List<MedicalRecord> execute(Long petId) { return medicalRecordRepository.findByPetId(petId); }
}
