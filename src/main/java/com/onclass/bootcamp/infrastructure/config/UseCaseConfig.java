package com.onclass.bootcamp.infrastructure.config;

import com.onclass.bootcamp.domain.usecase.CreateBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.DeleteBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.ListBootcampsUseCase;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.BootcampReportCommandPort;
import com.onclass.bootcamp.domain.port.CapabilityCommandPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import com.onclass.bootcamp.application.service.CreateBootcampService;
import com.onclass.bootcamp.application.service.DeleteBootcampService;
import com.onclass.bootcamp.application.service.ListBootcampsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Declara beans necesarios para armar el caso de uso en tiempo de ejecucion.
@Configuration
public class UseCaseConfig {

    // Expone el servicio de dominio con su puerto de persistencia conectado.
    @Bean
    public CreateBootcampUseCase bootcampServicePort(
            BootcampRepositoryPort bootcampRepositoryPort,
            CapabilityQueryPort capabilityQueryPort,
            BootcampReportCommandPort bootcampReportCommandPort
    ) {
        // Retorna una instancia del caso de uso principal.
        return new CreateBootcampService(bootcampRepositoryPort, capabilityQueryPort, bootcampReportCommandPort);
    }

    // Expone el caso de uso de listado HU5.
    @Bean
    public ListBootcampsUseCase listBootcampsUseCase(
            BootcampRepositoryPort bootcampRepositoryPort,
            CapabilityQueryPort capabilityQueryPort
    ) {
        // Inyecta puerto de persistencia + puerto de consulta remota de capacidades.
        return new ListBootcampsService(bootcampRepositoryPort, capabilityQueryPort);
    }

    @Bean
    public DeleteBootcampUseCase deleteBootcampUseCase(
            BootcampRepositoryPort bootcampRepositoryPort,
            CapabilityCommandPort capabilityCommandPort
    ) {
        return new DeleteBootcampService(bootcampRepositoryPort, capabilityCommandPort);
    }
}
