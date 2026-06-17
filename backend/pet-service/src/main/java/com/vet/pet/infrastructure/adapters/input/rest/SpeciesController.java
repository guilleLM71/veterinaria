package com.vet.pet.infrastructure.adapters.input.rest;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.SpeciesEntity;
import com.vet.pet.infrastructure.adapters.output.persistence.repository.JpaSpeciesRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/species")
public class SpeciesController {

    private final JpaSpeciesRepository speciesRepository;

    public SpeciesController(JpaSpeciesRepository speciesRepository) {
        this.speciesRepository = speciesRepository;
    }

    @GetMapping
    public ResponseEntity<List<SpeciesEntity>> findAll() {
        return ResponseEntity.ok(speciesRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpeciesEntity> findById(@PathVariable Long id) {
        return speciesRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<SpeciesEntity> create(@RequestBody Map<String, String> body) {
        SpeciesEntity entity = new SpeciesEntity();
        entity.setName(body.get("name"));
        entity.setDescription(body.get("description"));
        SpeciesEntity saved = speciesRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SpeciesEntity> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return speciesRepository.findById(id)
                .map(existing -> {
                    existing.setName(body.get("name"));
                    existing.setDescription(body.get("description"));
                    return ResponseEntity.ok(speciesRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (speciesRepository.existsById(id)) {
            speciesRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
