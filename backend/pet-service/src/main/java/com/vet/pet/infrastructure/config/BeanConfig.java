package com.vet.pet.infrastructure.config;

import com.vet.pet.application.usecases.*;
import com.vet.pet.domain.ports.output.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class BeanConfig {

    @Bean
    public GetAllPetsUseCase getAllPetsUseCase(PetRepositoryPort petRepository) {
        return new GetAllPetsUseCase(petRepository);
    }

    @Bean
    public GetPetByIdUseCase getPetByIdUseCase(PetRepositoryPort petRepository) {
        return new GetPetByIdUseCase(petRepository);
    }

    @Bean
    public CreatePetUseCase createPetUseCase(PetRepositoryPort petRepository) {
        return new CreatePetUseCase(petRepository);
    }

    @Bean
    public UpdatePetUseCase updatePetUseCase(PetRepositoryPort petRepository) {
        return new UpdatePetUseCase(petRepository);
    }

    @Bean
    public DeletePetUseCase deletePetUseCase(PetRepositoryPort petRepository) {
        return new DeletePetUseCase(petRepository);
    }

    @Bean
    public GetPetsByOwnerUseCase getPetsByOwnerUseCase(PetRepositoryPort petRepository) {
        return new GetPetsByOwnerUseCase(petRepository);
    }

    @Bean
    public GetAllAppointmentsUseCase getAllAppointmentsUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new GetAllAppointmentsUseCase(appointmentRepository);
    }

    @Bean
    public GetAppointmentByIdUseCase getAppointmentByIdUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new GetAppointmentByIdUseCase(appointmentRepository);
    }

    @Bean
    public CreateAppointmentUseCase createAppointmentUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new CreateAppointmentUseCase(appointmentRepository);
    }

    @Bean
    public UpdateAppointmentUseCase updateAppointmentUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new UpdateAppointmentUseCase(appointmentRepository);
    }

    @Bean
    public UpdateAppointmentStatusUseCase updateAppointmentStatusUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new UpdateAppointmentStatusUseCase(appointmentRepository);
    }

    @Bean
    public DeleteAppointmentUseCase deleteAppointmentUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new DeleteAppointmentUseCase(appointmentRepository);
    }

    @Bean
    public GetAppointmentsByDateUseCase getAppointmentsByDateUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new GetAppointmentsByDateUseCase(appointmentRepository);
    }

    @Bean
    public GetAppointmentsByVeterinarianUseCase getAppointmentsByVeterinarianUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new GetAppointmentsByVeterinarianUseCase(appointmentRepository);
    }

    @Bean
    public GetAppointmentsByPetUseCase getAppointmentsByPetUseCase(AppointmentRepositoryPort appointmentRepository) {
        return new GetAppointmentsByPetUseCase(appointmentRepository);
    }

    @Bean
    public GetDashboardStatsUseCase getDashboardStatsUseCase(
            PetRepositoryPort petRepository,
            AppointmentRepositoryPort appointmentRepository,
            VaccineRepositoryPort vaccineRepository,
            JdbcTemplate jdbcTemplate) {
        return new GetDashboardStatsUseCase(petRepository, appointmentRepository, vaccineRepository, jdbcTemplate);
    }

    @Bean
    public CreateMedicalRecordUseCase createMedicalRecordUseCase(MedicalRecordRepositoryPort medicalRecordRepository) {
        return new CreateMedicalRecordUseCase(medicalRecordRepository);
    }

    @Bean
    public GetMedicalRecordsByPetUseCase getMedicalRecordsByPetUseCase(MedicalRecordRepositoryPort medicalRecordRepository) {
        return new GetMedicalRecordsByPetUseCase(medicalRecordRepository);
    }

    @Bean
    public CreateVaccineUseCase createVaccineUseCase(VaccineRepositoryPort vaccineRepository) {
        return new CreateVaccineUseCase(vaccineRepository);
    }

    @Bean
    public GetVaccinesByPetUseCase getVaccinesByPetUseCase(VaccineRepositoryPort vaccineRepository) {
        return new GetVaccinesByPetUseCase(vaccineRepository);
    }

    @Bean
    public GetAllVaccinesUseCase getAllVaccinesUseCase(VaccineRepositoryPort vaccineRepository) {
        return new GetAllVaccinesUseCase(vaccineRepository);
    }
}
