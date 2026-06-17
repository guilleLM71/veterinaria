package com.vet.billing.infrastructure.adapters.input.rest;

import com.vet.billing.application.dto.CashMovementRequest;
import com.vet.billing.application.dto.CashMovementResponse;
import com.vet.billing.application.dto.CashRegisterRequest;
import com.vet.billing.application.dto.CashRegisterResponse;
import com.vet.billing.application.usecase.CashRegisterUseCases;
import com.vet.billing.domain.model.CashRegister;
import com.vet.billing.infrastructure.adapters.output.persistence.entity.CashMovementEntity;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaCashMovementRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/cash-register")
public class CashRegisterController {

    private final CashRegisterUseCases cashRegisterUseCases;
    private final JpaCashMovementRepository cashMovementRepository;

    public CashRegisterController(CashRegisterUseCases cashRegisterUseCases,
                                  JpaCashMovementRepository cashMovementRepository) {
        this.cashRegisterUseCases = cashRegisterUseCases;
        this.cashMovementRepository = cashMovementRepository;
    }

    @GetMapping
    public ResponseEntity<List<CashRegisterResponse>> getAll() {
        List<CashRegister> registers = cashRegisterUseCases.getAll();
        return ResponseEntity.ok(toResponseList(registers));
    }

    @GetMapping("/current")
    public ResponseEntity<CashRegisterResponse> getCurrent() {
        return cashRegisterUseCases.getCurrentRegister()
                .map(register -> ResponseEntity.ok(toResponse(register)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/movements")
    public ResponseEntity<List<CashMovementResponse>> getMovements() {
        return cashRegisterUseCases.getCurrentRegister()
                .map(register -> {
                    List<CashMovementResponse> movements = cashMovementRepository
                            .findByCashRegisterIdOrderByCreatedAtDesc(register.getId())
                            .stream()
                            .map(this::toMovementResponse)
                            .collect(Collectors.toList());
                    return ResponseEntity.ok(movements);
                })
                .orElse(ResponseEntity.ok(List.of()));
    }

    @PostMapping("/open")
    public ResponseEntity<CashRegisterResponse> open(@Valid @RequestBody CashRegisterRequest request) {
        CashRegister register = cashRegisterUseCases.openRegister(
                request.getInitialAmount(),
                request.getCreatedBy(),
                request.getObservations());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(register));
    }

    @PostMapping("/movement")
    public ResponseEntity<CashMovementResponse> createMovement(@Valid @RequestBody CashMovementRequest request) {
        CashMovementEntity entity = new CashMovementEntity();
        entity.setCashRegisterId(request.getCashRegisterId());
        entity.setType(request.getType());
        entity.setAmount(request.getAmount());
        entity.setPaymentMethod(request.getPaymentMethod());
        entity.setDescription(request.getDescription());
        entity.setReference(request.getReference());
        entity.setCreatedBy(request.getCreatedBy());
        entity.setCreatedAt(java.time.LocalDateTime.now());
        CashMovementEntity saved = cashMovementRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(toMovementResponse(saved));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<CashRegisterResponse> close(
            @PathVariable Long id,
            @RequestBody(required = false) String observations) {
        if (observations != null && observations.startsWith("\"") && observations.endsWith("\"")) {
            observations = observations.substring(1, observations.length() - 1);
        }
        CashRegister register = cashRegisterUseCases.closeRegister(id, observations);
        return ResponseEntity.ok(toResponse(register));
    }

    private CashRegisterResponse toResponse(CashRegister register) {
        CashRegisterResponse response = new CashRegisterResponse();
        response.setId(register.getId());
        response.setOpeningDate(register.getOpeningDate());
        response.setClosingDate(register.getClosingDate());
        response.setInitialAmount(register.getInitialAmount());
        response.setFinalAmount(register.getFinalAmount());
        response.setStatus(register.getStatus());
        response.setCreatedBy(register.getCreatedBy());
        response.setObservations(register.getObservations());
        return response;
    }

    private List<CashRegisterResponse> toResponseList(List<CashRegister> registers) {
        return registers.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private CashMovementResponse toMovementResponse(CashMovementEntity entity) {
        CashMovementResponse response = new CashMovementResponse();
        response.setId(entity.getId());
        response.setType(entity.getType());
        response.setAmount(entity.getAmount());
        response.setPaymentMethod(entity.getPaymentMethod());
        response.setDescription(entity.getDescription());
        response.setReference(entity.getReference());
        response.setCreatedBy(entity.getCreatedBy());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}
