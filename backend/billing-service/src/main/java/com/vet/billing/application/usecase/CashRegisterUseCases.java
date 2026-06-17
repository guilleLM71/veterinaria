package com.vet.billing.application.usecase;

import com.vet.billing.domain.model.CashRegister;
import com.vet.billing.domain.port.CashRegisterRepositoryPort;
import com.vet.billing.domain.port.PaymentRepositoryPort;
import com.vet.billing.infrastructure.adapters.output.persistence.repository.JpaCashMovementRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CashRegisterUseCases {

    private final CashRegisterRepositoryPort cashRegisterRepository;
    private final PaymentRepositoryPort paymentRepository;
    private final JpaCashMovementRepository cashMovementRepository;

    public CashRegisterUseCases(CashRegisterRepositoryPort cashRegisterRepository,
                                PaymentRepositoryPort paymentRepository,
                                JpaCashMovementRepository cashMovementRepository) {
        this.cashRegisterRepository = cashRegisterRepository;
        this.paymentRepository = paymentRepository;
        this.cashMovementRepository = cashMovementRepository;
    }

    public List<CashRegister> getAll() {
        return cashRegisterRepository.findAll();
    }

    public Optional<CashRegister> getCurrentRegister() {
        return cashRegisterRepository.findOpenRegister();
    }

    public CashRegister openRegister(BigDecimal initialAmount, String createdBy, String observations) {
        Optional<CashRegister> openRegister = cashRegisterRepository.findOpenRegister();
        if (openRegister.isPresent()) {
            throw new RuntimeException("There is already an open cash register. Close it before opening a new one.");
        }

        CashRegister register = new CashRegister();
        register.setInitialAmount(initialAmount);
        register.setCreatedBy(createdBy);
        register.setObservations(observations);
        register.setOpeningDate(LocalDateTime.now());
        register.setStatus("OPEN");
        return cashRegisterRepository.save(register);
    }

    public CashRegister closeRegister(Long id, String observations) {
        CashRegister register = cashRegisterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cash register not found with id: " + id));

        LocalDateTime now = LocalDateTime.now();
        BigDecimal paymentsTotal = paymentRepository.sumByDateBetween(
                register.getOpeningDate(), now);

        BigDecimal expenses = cashMovementRepository.sumByCashRegisterIdAndTypeAndDateBetween(
                id, "EXPENSE", register.getOpeningDate(), now);
        BigDecimal withdrawals = cashMovementRepository.sumByCashRegisterIdAndTypeAndDateBetween(
                id, "WITHDRAWAL", register.getOpeningDate(), now);
        BigDecimal deposits = cashMovementRepository.sumByCashRegisterIdAndTypeAndDateBetween(
                id, "DEPOSIT", register.getOpeningDate(), now);

        BigDecimal finalAmount = register.getInitialAmount()
                .add(paymentsTotal != null ? paymentsTotal : BigDecimal.ZERO)
                .add(deposits != null ? deposits : BigDecimal.ZERO)
                .subtract(expenses != null ? expenses : BigDecimal.ZERO)
                .subtract(withdrawals != null ? withdrawals : BigDecimal.ZERO);

        register.setClosingDate(now);
        register.setFinalAmount(finalAmount);
        register.setStatus("CLOSED");
        register.setObservations(observations);
        return cashRegisterRepository.save(register);
    }
}
