package com.vet.pet.infrastructure.adapters.output.persistence.adapter;

import com.vet.pet.domain.model.Pet;
import com.vet.pet.domain.ports.output.PetRepositoryPort;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.PetEntity;
import com.vet.pet.infrastructure.adapters.output.persistence.mapper.PetEntityMapper;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaPetRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class PetRepositoryAdapter implements PetRepositoryPort {
    private final JpaPetRepository jpaPetRepository;
    private final PetEntityMapper mapper;

    public PetRepositoryAdapter(JpaPetRepository jpaPetRepository, PetEntityMapper mapper) {
        this.jpaPetRepository = jpaPetRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Pet> findAll() {
        return jpaPetRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Pet> findById(Long id) {
        return jpaPetRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Pet> findByOwnerId(Long ownerId) {
        return jpaPetRepository.findByOwnerId(ownerId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Pet save(Pet pet) {
        PetEntity entity = mapper.toEntity(pet);
        PetEntity saved = jpaPetRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        jpaPetRepository.deleteById(id);
    }

    @Override
    public long count() {
        return jpaPetRepository.count();
    }
}
