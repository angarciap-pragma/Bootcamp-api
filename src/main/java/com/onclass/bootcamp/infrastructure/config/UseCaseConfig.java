package com.onclass.bootcamp.infrastructure.config;

import com.onclass.bootcamp.application.service.CreateBootcampService;
import com.onclass.bootcamp.application.service.DeleteBootcampService;
import com.onclass.bootcamp.application.service.ListBootcampsService;
import com.onclass.bootcamp.domain.port.BootcampReportCommandPort;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.CapabilityCommandPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import com.onclass.bootcamp.domain.usecase.CreateBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.DeleteBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.ListBootcampsUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;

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
        return new CreateBootcampService(bootcampRepositoryPort, capabilityQueryPort, bootcampReportCommandPort);
    }

    // Expone el caso de uso de listado HU5.
    @Bean
    public ListBootcampsUseCase listBootcampsUseCase(
            BootcampRepositoryPort bootcampRepositoryPort,
            CapabilityQueryPort capabilityQueryPort
    ) {
        return new ListBootcampsService(bootcampRepositoryPort, capabilityQueryPort);
    }

    @Bean
    public DeleteBootcampUseCase deleteBootcampUseCase(
            BootcampRepositoryPort bootcampRepositoryPort,
            CapabilityCommandPort capabilityCommandPort,
            TransactionalOperator transactionalOperator
    ) {
        return new DeleteBootcampService(bootcampRepositoryPort, capabilityCommandPort, transactionalOperator);
    }

    @Bean
    public TransactionalOperator transactionalOperator(ReactiveTransactionManager transactionManager) {
        return TransactionalOperator.create(transactionManager);
    }
}
