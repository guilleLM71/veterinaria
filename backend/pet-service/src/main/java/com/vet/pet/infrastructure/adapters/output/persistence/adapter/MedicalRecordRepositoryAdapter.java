package com.vet.pet.infrastructure.adapters.output.persistence.adapter;

import com.vet.pet.domain.model.MedicalRecord;
import com.vet.pet.domain.ports.output.MedicalRecordRepositoryPort;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.MedicalRecordEntity;
import com.vet.pet.infrastructure.adapters.output.persistence.mapper.MedicalRecordEntityMapper;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaMedicalRecordRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class MedicalRecordRepositoryAdapter implements MedicalRecordRepositoryPort {
    private final JpaMedicalRecordRepository jpaMedicalRecordRepository;
    private final MedicalRecordEntityMapper mapper;

    public MedicalRecordRepositoryAdapter(JpaMedicalRecordRepository jpaMedicalRecordRepository, MedicalRecordEntityMapper mapper) {
        this.jpaMedicalRecordRepository = jpaMedicalRecordRepository;
        this.mapper = mapper;
    }

    @Override
    public List<MedicalRecord> findByPetId(Long petId) {
        return jpaMedicalRecordRepository.findByPetId(petId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<MedicalRecord> findById(Long id) {
        return jpaMedicalRecordRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public MedicalRecord save(MedicalRecord record) {
        MedicalRecordEntity entity = mapper.toEntity(record);
        MedicalRecordEntity saved = jpaMedicalRecordRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
