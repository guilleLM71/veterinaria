package com.vet.inventory.infrastructure.adapters.input.rest;

import com.vet.inventory.application.dto.ProductRequest;
import com.vet.inventory.application.dto.ProductResponse;
import com.vet.inventory.application.usecase.ProductUseCase;
import com.vet.inventory.domain.model.Product;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductUseCase productUseCase;
    private final com.vet.inventory.infrastructure.adapters.output.persistence.ProductReferenceService productReferenceService;

    public ProductController(ProductUseCase productUseCase,
                           com.vet.inventory.infrastructure.adapters.output.persistence.ProductReferenceService productReferenceService) {
        this.productUseCase = productUseCase;
        this.productReferenceService = productReferenceService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAll() {
        List<ProductResponse> response = productUseCase.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(productUseCase.findById(id)));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductResponse>> getByCategory(@PathVariable Long categoryId) {
        List<ProductResponse> response = productUseCase.findByCategoryId(categoryId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<ProductResponse>> getBySupplier(@PathVariable Long supplierId) {
        List<ProductResponse> response = productUseCase.findBySupplierId(supplierId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> getLowStock() {
        List<ProductResponse> response = productUseCase.findLowStock().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expired")
    public ResponseEntity<List<ProductResponse>> getExpired() {
        List<ProductResponse> response = productUseCase.findExpired().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> search(@RequestParam("q") String query) {
        List<ProductResponse> response = productUseCase.searchByName(query).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        Product product = toDomain(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(productUseCase.create(product)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product product = toDomain(request);
        return ResponseEntity.ok(toResponse(productUseCase.update(id, product)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ProductResponse toResponse(Product product) {
        productReferenceService.enrichProduct(product);
        ProductResponse r = new ProductResponse();
        r.setId(product.getId());
        r.setName(product.getName());
        r.setDescription(product.getDescription());
        r.setCategoryId(product.getCategoryId());
        r.setCategoryName(product.getCategoryName());
        r.setSupplierId(product.getSupplierId());
        r.setSupplierName(product.getSupplierName());
        r.setPrice(product.getPrice());
        r.setCost(product.getCost());
        r.setStock(product.getStock());
        r.setMinStock(product.getMinStock());
        r.setUnit(product.getUnit());
        r.setBarcode(product.getBarcode());
        r.setExpirationDate(product.getExpirationDate());
        r.setLotNumber(product.getLotNumber());
        r.setActive(product.isActive());
        r.setCreatedAt(product.getCreatedAt());
        r.setUpdatedAt(product.getUpdatedAt());
        return r;
    }

    private Product toDomain(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setSupplierId(request.getSupplierId());
        product.setPrice(request.getPrice());
        product.setCost(request.getCost());
        product.setStock(request.getStock());
        product.setMinStock(request.getMinStock());
        product.setUnit(request.getUnit());
        product.setBarcode(request.getBarcode());
        product.setExpirationDate(request.getExpirationDate());
        product.setLotNumber(request.getLotNumber());
        return product;
    }
}
