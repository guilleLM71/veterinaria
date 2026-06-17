package com.vet.inventory.infrastructure.adapters.output.persistence;

import com.vet.inventory.infrastructure.adapters.output.persistence.entity.*;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.CategoryJpaRepository;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.InventoryMovementJpaRepository;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.ProductJpaRepository;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.SupplierJpaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class InventoryDataInitializer implements CommandLineRunner {

    private final CategoryJpaRepository categoryRepository;
    private final SupplierJpaRepository supplierRepository;
    private final ProductJpaRepository productRepository;
    private final InventoryMovementJpaRepository movementRepository;

    public InventoryDataInitializer(CategoryJpaRepository categoryRepository,
                                    SupplierJpaRepository supplierRepository,
                                    ProductJpaRepository productRepository,
                                    InventoryMovementJpaRepository movementRepository) {
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    @Override
    public void run(String... args) {
        seedCategoriesAndSuppliers();
        seedProducts();
        seedMovements();
    }

    private void seedCategoriesAndSuppliers() {
        if (categoryRepository.count() > 0) return;

        CategoryEntity medicamentos = saveCategory("Medicamentos", "Medicamentos veterinarios");
        saveCategory("Alimentos", "Alimentos para mascotas");
        saveCategory("Higiene", "Productos de higiene");

        SupplierEntity vetPharma = saveSupplier("Vet Pharma", "Contacto Vet", "555-2001", "ventas@vetpharma.com");
        saveSupplier("Pet Food Inc.", "Ventas Pet", "555-2002", "ventas@petfood.com");
        saveSupplier("Grooming Pro", "Grooming", "555-2003", "info@grooming.com");
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        Long medicamentosId = findCategoryId("Medicamentos");
        Long alimentosId = findCategoryId("Alimentos");
        Long higieneId = findCategoryId("Higiene");
        Long vetPharmaId = findSupplierId("Vet Pharma");
        Long petFoodId = findSupplierId("Pet Food Inc.");
        Long groomingId = findSupplierId("Grooming Pro");

        saveProduct("Antiparasitario Oral", "Antiparasitario para perros y gatos",
                medicamentosId, vetPharmaId, "15.99", "8.50", 50, 10, "un",
                "7501234567890", LocalDate.of(2025, 6, 30), "LOT-001");
        saveProduct("Vacuna Rabia", "Vacuna antirrábica para perros",
                medicamentosId, vetPharmaId, "25.00", "12.00", 5, 10, "un",
                "7501234567891", LocalDate.of(2024, 12, 31), "LOT-002");
        saveProduct("Alimento Premium Perro", "Alimento balanceado para perros adultos",
                alimentosId, petFoodId, "45.99", "28.00", 30, 5, "kg",
                "7501234567892", LocalDate.of(2025, 3, 15), "LOT-003");
        saveProduct("Shampoo Antipulgas", "Shampoo para control de pulgas",
                higieneId, groomingId, "12.50", "6.00", 25, 8, "ml",
                "7501234567893", null, "");
    }

    private void seedMovements() {
        if (movementRepository.count() > 0) return;

        Long product1 = findProductId("Antiparasitario Oral");
        Long product2 = findProductId("Vacuna Rabia");
        Long product3 = findProductId("Alimento Premium Perro");
        if (product1 == null) return;

        saveMovement(product1, "IN", 50, 0, 50, "Compra", 1L, "Compra inicial", "Admin",
                LocalDateTime.of(2023, 1, 15, 9, 0));
        if (product2 != null) {
            saveMovement(product2, "IN", 30, 0, 30, "Compra", 1L, "Compra inicial", "Admin",
                    LocalDateTime.of(2023, 1, 15, 9, 30));
            saveMovement(product2, "OUT", 25, 30, 5, "Consumo", null, "Uso en vacunación", "Dr. Pérez",
                    LocalDateTime.of(2023, 3, 5, 11, 0));
            saveMovement(product2, "ADJUSTMENT", -2, 5, 3, "Ajuste", null, "Dañadas por vencimiento", "Admin",
                    LocalDateTime.of(2023, 3, 15, 8, 0));
        }
        saveMovement(product1, "OUT", 5, 50, 45, "Factura", 101L, "Venta a cliente", "Recepcionista",
                LocalDateTime.of(2023, 2, 10, 14, 20));
        if (product3 != null) {
            saveMovement(product3, "IN", 100, 30, 130, "Compra", 2L, "Reorden de inventario", "Inventario",
                    LocalDateTime.of(2023, 4, 1, 10, 0));
        }
    }

    private CategoryEntity saveCategory(String name, String description) {
        CategoryEntity entity = new CategoryEntity();
        entity.setName(name);
        entity.setDescription(description);
        return categoryRepository.save(entity);
    }

    private SupplierEntity saveSupplier(String name, String contact, String phone, String email) {
        SupplierEntity entity = new SupplierEntity();
        entity.setName(name);
        entity.setContactName(contact);
        entity.setPhone(phone);
        entity.setEmail(email);
        return supplierRepository.save(entity);
    }

    private void saveProduct(String name, String description, Long categoryId, Long supplierId,
                             String price, String cost, int stock, int minStock, String unit,
                             String barcode, LocalDate expiration, String lot) {
        ProductEntity entity = new ProductEntity();
        entity.setName(name);
        entity.setDescription(description);
        entity.setCategoryId(categoryId);
        entity.setSupplierId(supplierId);
        entity.setPrice(new BigDecimal(price));
        entity.setCost(new BigDecimal(cost));
        entity.setStock(stock);
        entity.setMinStock(minStock);
        entity.setUnit(unit);
        entity.setBarcode(barcode);
        entity.setExpirationDate(expiration);
        entity.setLotNumber(lot);
        entity.setActive(true);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        productRepository.save(entity);
    }

    private void saveMovement(Long productId, String type, int quantity, int previousStock, int newStock,
                              String refType, Long refId, String notes, String createdBy,
                              LocalDateTime createdAt) {
        InventoryMovementEntity movement = new InventoryMovementEntity();
        movement.setProductId(productId);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setPreviousStock(previousStock);
        movement.setNewStock(newStock);
        movement.setReferenceType(refType);
        movement.setReferenceId(refId);
        movement.setNotes(notes);
        movement.setCreatedBy(createdBy);
        movement.setCreatedAt(createdAt);
        movementRepository.save(movement);
    }

    private Long findCategoryId(String name) {
        return categoryRepository.findAll().stream()
                .filter(c -> name.equals(c.getName()))
                .map(CategoryEntity::getId)
                .findFirst().orElse(null);
    }

    private Long findSupplierId(String name) {
        return supplierRepository.findAll().stream()
                .filter(s -> name.equals(s.getName()))
                .map(SupplierEntity::getId)
                .findFirst().orElse(null);
    }

    private Long findProductId(String name) {
        return productRepository.findAll().stream()
                .filter(p -> name.equals(p.getName()))
                .map(ProductEntity::getId)
                .findFirst().orElse(null);
    }
}
