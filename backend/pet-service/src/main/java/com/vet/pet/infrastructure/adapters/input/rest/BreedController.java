package com.vet.pet.infrastructure.adapters.input.rest;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.BreedEntity;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaBreedRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/breeds")
public class BreedController {

    private final JpaBreedRepository breedRepository;

    public BreedController(JpaBreedRepository breedRepository) {
        this.breedRepository = breedRepository;
    }

    @GetMapping
    public ResponseEntity<List<BreedEntity>> findAll() {
        return ResponseEntity.ok(breedRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BreedEntity> findById(@PathVariable Long id) {
        return breedRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/species/{speciesId}")
    public ResponseEntity<List<BreedEntity>> findBySpecies(@PathVariable Long speciesId) {
        return ResponseEntity.ok(breedRepository.findBySpeciesId(speciesId));
    }

    @PostMapping
    public ResponseEntity<BreedEntity> create(@RequestBody Map<String, Object> body) {
        BreedEntity entity = new BreedEntity();
        entity.setName((String) body.get("name"));
        entity.setSpeciesId(Long.valueOf(body.get("speciesId").toString()));
        BreedEntity saved = breedRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BreedEntity> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return breedRepository.findById(id)
                .map(existing -> {
                    existing.setName((String) body.get("name"));
                    existing.setSpeciesId(Long.valueOf(body.get("speciesId").toString()));
                    return ResponseEntity.ok(breedRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (breedRepository.existsById(id)) {
            breedRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
