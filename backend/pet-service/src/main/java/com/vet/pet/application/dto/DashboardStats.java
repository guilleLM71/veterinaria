package com.vet.pet.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStats(
        long totalPets,
        long totalAppointments,
        long todayAppointments,
        long totalVaccines,
        long totalProducts,
        long lowStockProducts,
        BigDecimal monthlyIncome,
        long totalInvoices,
        List<MonthlyChartPoint> monthlyChart,
        List<SpeciesChartPoint> speciesChart
) {
    public record MonthlyChartPoint(String month, BigDecimal ingresos, long citas) {}
    public record SpeciesChartPoint(String name, long value) {}
}
