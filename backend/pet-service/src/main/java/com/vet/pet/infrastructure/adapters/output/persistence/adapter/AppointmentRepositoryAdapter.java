package com.vet.pet.infrastructure.adapters.output.persistence.adapter;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import com.vet.pet.infrastructure.adapters.output.persistence.entity.AppointmentEntity;
import com.vet.pet.infrastructure.adapters.output.persistence.mapper.AppointmentEntityMapper;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaAppointmentRepository;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class AppointmentRepositoryAdapter implements AppointmentRepositoryPort {
    private final JpaAppointmentRepository jpaAppointmentRepository;
    private final AppointmentEntityMapper mapper;

    public AppointmentRepositoryAdapter(JpaAppointmentRepository jpaAppointmentRepository, AppointmentEntityMapper mapper) {
        this.jpaAppointmentRepository = jpaAppointmentRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Appointment> findAll() {
        return jpaAppointmentRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Appointment> findById(Long id) {
        return jpaAppointmentRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Appointment> findByPetId(Long petId) {
        return jpaAppointmentRepository.findByPetId(petId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Appointment> findByVeterinarianId(Long veterinarianId) {
        return jpaAppointmentRepository.findByVeterinarianId(veterinarianId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Appointment> findByDate(LocalDate date) {
        return jpaAppointmentRepository.findByAppointmentDate(date).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Appointment> findByDateBetween(LocalDate start, LocalDate end) {
        return jpaAppointmentRepository.findByAppointmentDateBetween(start, end).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Appointment save(Appointment appointment) {
        AppointmentEntity entity = mapper.toEntity(appointment);
        AppointmentEntity saved = jpaAppointmentRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        jpaAppointmentRepository.deleteById(id);
    }

    @Override
    public long countByDate(LocalDate date) {
        return jpaAppointmentRepository.countByAppointmentDate(date);
    }

    @Override
    public long count() {
        return jpaAppointmentRepository.count();
    }
}
