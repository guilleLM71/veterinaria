package com.vet.pet.application.usecases;

import com.vet.pet.application.dto.DashboardStats;
import com.vet.pet.domain.ports.output.AppointmentRepositoryPort;
import com.vet.pet.domain.ports.output.PetRepositoryPort;
import com.vet.pet.domain.ports.output.VaccineRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GetDashboardStatsUseCase {
    private final PetRepositoryPort petRepository;
    private final AppointmentRepositoryPort appointmentRepository;
    private final VaccineRepositoryPort vaccineRepository;
    private final JdbcTemplate jdbcTemplate;

    public GetDashboardStatsUseCase(PetRepositoryPort petRepository,
                                    AppointmentRepositoryPort appointmentRepository,
                                    VaccineRepositoryPort vaccineRepository,
                                    JdbcTemplate jdbcTemplate) {
        this.petRepository = petRepository;
        this.appointmentRepository = appointmentRepository;
        this.vaccineRepository = vaccineRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public DashboardStats execute() {
        long totalProducts = countOrZero("SELECT COUNT(*) FROM products WHERE active = true");
        long lowStock = countOrZero(
                "SELECT COUNT(*) FROM products WHERE active = true AND stock < min_stock");
        BigDecimal monthlyIncome = sumOrZero(
                "SELECT COALESCE(SUM(total), 0) FROM invoices WHERE status = 'PAID' " +
                "AND MONTH(created_at) = MONTH(CURRENT_DATE()) AND YEAR(created_at) = YEAR(CURRENT_DATE())");
        long totalInvoices = countOrZero("SELECT COUNT(*) FROM invoices");

        return new DashboardStats(
                petRepository.count(),
                appointmentRepository.count(),
                appointmentRepository.countByDate(LocalDate.now()),
                vaccineRepository.count(),
                totalProducts,
                lowStock,
                monthlyIncome,
                totalInvoices,
                buildMonthlyChart(),
                buildSpeciesChart()
        );
    }

    private List<DashboardStats.MonthlyChartPoint> buildMonthlyChart() {
        List<DashboardStats.MonthlyChartPoint> points = new ArrayList<>();
        try {
            List<Map<String, Object>> revenueRows = jdbcTemplate.queryForList(
                    "SELECT DATE_FORMAT(created_at, '%b') AS month, COALESCE(SUM(total), 0) AS ingresos " +
                    "FROM invoices WHERE status = 'PAID' AND created_at >= DATE_SUB(CURRENT_DATE(), INTERVAL 6 MONTH) " +
                    "GROUP BY YEAR(created_at), MONTH(created_at) ORDER BY YEAR(created_at), MONTH(created_at)");
            List<Map<String, Object>> appointmentRows = jdbcTemplate.queryForList(
                    "SELECT DATE_FORMAT(appointment_date, '%b') AS month, COUNT(*) AS citas " +
                    "FROM appointments WHERE appointment_date >= DATE_SUB(CURRENT_DATE(), INTERVAL 6 MONTH) " +
                    "GROUP BY YEAR(appointment_date), MONTH(appointment_date) " +
                    "ORDER BY YEAR(appointment_date), MONTH(appointment_date)");

            int size = Math.max(revenueRows.size(), appointmentRows.size());
            for (int i = 0; i < size; i++) {
                String month = i < revenueRows.size()
                        ? String.valueOf(revenueRows.get(i).get("month"))
                        : String.valueOf(appointmentRows.get(i).get("month"));
                BigDecimal ingresos = i < revenueRows.size()
                        ? new BigDecimal(revenueRows.get(i).get("ingresos").toString())
                        : BigDecimal.ZERO;
                long citas = i < appointmentRows.size()
                        ? Long.parseLong(appointmentRows.get(i).get("citas").toString())
                        : 0L;
                points.add(new DashboardStats.MonthlyChartPoint(month, ingresos, citas));
            }
        } catch (Exception ignored) {
            // tables may not exist yet
        }
        return points;
    }

    private List<DashboardStats.SpeciesChartPoint> buildSpeciesChart() {
        List<DashboardStats.SpeciesChartPoint> points = new ArrayList<>();
        try {
            jdbcTemplate.query(
                    "SELECT s.name, COUNT(p.id) AS value FROM pets p " +
                    "JOIN species s ON p.species_id = s.id GROUP BY s.id, s.name",
                    rs -> {
                        points.add(new DashboardStats.SpeciesChartPoint(
                                rs.getString("name"), rs.getLong("value")));
                    }
            );
        } catch (Exception ignored) {
            // species table may not be populated yet
        }
        return points;
    }

    private long countOrZero(String sql) {
        try {
            Long count = jdbcTemplate.queryForObject(sql, Long.class);
            return count != null ? count : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    private BigDecimal sumOrZero(String sql) {
        try {
            BigDecimal sum = jdbcTemplate.queryForObject(sql, BigDecimal.class);
            return sum != null ? sum : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
