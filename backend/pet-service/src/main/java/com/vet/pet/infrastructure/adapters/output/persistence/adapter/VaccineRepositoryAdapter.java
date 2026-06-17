package com.vet.pet.infrastructure.adapters.output.persistence.adapter;

import com.vet.pet.domain.model.Vaccine;
import com.vet.pet.domain.ports.output.VaccineRepositoryPort;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.VaccineEntity;
import com.vet.pet.infrastructure.adapters.output.persistence.mapper.VaccineEntityMapper;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaVaccineRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class VaccineRepositoryAdapter implements VaccineRepositoryPort {
    private final JpaVaccineRepository jpaVaccineRepository;
    private final VaccineEntityMapper mapper;

    public VaccineRepositoryAdapter(JpaVaccineRepository jpaVaccineRepository, VaccineEntityMapper mapper) {
        this.jpaVaccineRepository = jpaVaccineRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Vaccine> findAll() {
        return jpaVaccineRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Vaccine> findByPetId(Long petId) {
        return jpaVaccineRepository.findByPetId(petId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Vaccine> findById(Long id) {
        return jpaVaccineRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Vaccine save(Vaccine vaccine) {
        VaccineEntity entity = mapper.toEntity(vaccine);
        VaccineEntity saved = jpaVaccineRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<Vaccine> findPendingNextDose() {
        return jpaVaccineRepository.findPendingNextDose().stream().map(mapper::toDomain).toList();
    }

    @Override
    public long count() {
        return jpaVaccineRepository.count();
    }
}
