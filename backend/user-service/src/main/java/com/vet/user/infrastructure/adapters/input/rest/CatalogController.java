package com.vet.user.infrastructure.adapters.input.rest;

import com.vet.user.infrastructure.adapters.output.persistence.entity.CatalogEntity;
import com.vet.user.infrastructure.adapters.output.persistence.repository.CatalogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalogs")
public class CatalogController {

    private final CatalogRepository catalogRepository;

    public CatalogController(CatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    @GetMapping
    public ResponseEntity<List<CatalogEntity>> getAll() {
        return ResponseEntity.ok(catalogRepository.findAll());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<CatalogEntity>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(catalogRepository.findByTypeAndActiveTrue(type));
    }

    @PostMapping
    public ResponseEntity<CatalogEntity> create(@RequestBody CatalogEntity catalog) {
        return ResponseEntity.ok(catalogRepository.save(catalog));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CatalogEntity> update(@PathVariable Long id, @RequestBody CatalogEntity catalogDetails) {
        return catalogRepository.findById(id).map(catalog -> {
            catalog.setType(catalogDetails.getType());
            catalog.setCode(catalogDetails.getCode());
            catalog.setLabel(catalogDetails.getLabel());
            catalog.setActive(catalogDetails.getActive());
            return ResponseEntity.ok(catalogRepository.save(catalog));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return catalogRepository.findById(id).map(catalog -> {
            catalogRepository.delete(catalog);
            return ResponseEntity.ok().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
