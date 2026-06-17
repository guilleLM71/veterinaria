package com.vet.pet.infrastructure.adapters.output.persistence;

import com.vet.pet.domain.model.Appointment;
import com.vet.pet.domain.model.Pet;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaBreedRepository;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaPetRepository;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaSpeciesRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ReferenceDataService {

    private final JpaSpeciesRepository speciesRepository;
    private final JpaBreedRepository breedRepository;
    private final JpaPetRepository petRepository;
    private final JdbcTemplate jdbcTemplate;

    public ReferenceDataService(JpaSpeciesRepository speciesRepository,
                                JpaBreedRepository breedRepository,
                                JpaPetRepository petRepository,
                                JdbcTemplate jdbcTemplate) {
        this.speciesRepository = speciesRepository;
        this.breedRepository = breedRepository;
        this.petRepository = petRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void enrichPet(Pet pet) {
        if (pet == null) return;
        if (pet.getSpeciesId() != null) {
            speciesRepository.findById(pet.getSpeciesId())
                    .ifPresent(s -> pet.setSpeciesName(s.getName()));
        }
        if (pet.getBreedId() != null) {
            breedRepository.findById(pet.getBreedId())
                    .ifPresent(b -> pet.setBreedName(b.getName()));
        }
        if (pet.getOwnerId() != null) {
            pet.setOwnerName(findUserFullName(pet.getOwnerId()));
        }
    }

    public void enrichAppointment(Appointment appointment) {
        if (appointment == null) return;
        if (appointment.getPetId() != null) {
            petRepository.findById(appointment.getPetId())
                    .ifPresent(p -> appointment.setPetName(p.getName()));
        }
        if (appointment.getVeterinarianId() != null) {
            appointment.setVeterinarianName(findUserFullName(appointment.getVeterinarianId()));
        }
    }

    private String findUserFullName(Long userId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT CONCAT(COALESCE(first_name,''), ' ', COALESCE(last_name,'')) FROM users WHERE id = ?",
                    String.class,
                    userId
            ).trim();
        } catch (Exception e) {
            return "";
        }
    }
}
