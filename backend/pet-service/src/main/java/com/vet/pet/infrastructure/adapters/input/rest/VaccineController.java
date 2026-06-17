package com.vet.pet.infrastructure.adapters.input.rest;

import com.vet.pet.application.dto.VaccineRequest;
import com.vet.pet.application.usecases.CreateVaccineUseCase;
import com.vet.pet.application.usecases.GetAllVaccinesUseCase;
import com.vet.pet.application.usecases.GetVaccinesByPetUseCase;
import com.vet.pet.domain.model.Vaccine;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vaccines")
public class VaccineController {
    private final GetAllVaccinesUseCase getAllVaccinesUseCase;
    private final GetVaccinesByPetUseCase getVaccinesByPetUseCase;
    private final CreateVaccineUseCase createVaccineUseCase;

    public VaccineController(GetAllVaccinesUseCase getAllVaccinesUseCase,
                             GetVaccinesByPetUseCase getVaccinesByPetUseCase,
                             CreateVaccineUseCase createVaccineUseCase) {
        this.getAllVaccinesUseCase = getAllVaccinesUseCase;
        this.getVaccinesByPetUseCase = getVaccinesByPetUseCase;
        this.createVaccineUseCase = createVaccineUseCase;
    }

    @GetMapping
    public ResponseEntity<List<Vaccine>> findAll() {
        return ResponseEntity.ok(getAllVaccinesUseCase.execute());
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<Vaccine>> findByPet(@PathVariable Long petId) {
        return ResponseEntity.ok(getVaccinesByPetUseCase.execute(petId));
    }

    @PostMapping
    public ResponseEntity<Vaccine> create(@Valid @RequestBody VaccineRequest request) {
        Vaccine vaccine = new Vaccine();
        vaccine.setPetId(request.petId());
        vaccine.setName(request.name());
        vaccine.setApplicationDate(request.applicationDate());
        vaccine.setNextDoseDate(request.nextDoseDate());
        vaccine.setLotNumber(request.lotNumber());
        vaccine.setVeterinarianId(request.veterinarianId());
        vaccine.setNotes(request.notes());
        Vaccine created = createVaccineUseCase.execute(vaccine);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
