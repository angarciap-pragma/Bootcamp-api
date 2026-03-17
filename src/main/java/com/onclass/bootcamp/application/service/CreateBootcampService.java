package com.onclass.bootcamp.application.service;

import com.onclass.bootcamp.domain.exception.ConflictException;
import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.port.BootcampReportCommandPort;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import com.onclass.bootcamp.domain.usecase.CreateBootcampUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Implementa el caso de uso encargado de registrar bootcamps.
 */
@Slf4j
@RequiredArgsConstructor
public class CreateBootcampService implements CreateBootcampUseCase {

    private final BootcampRepositoryPort bootcampRepositoryPort;
    private final CapabilityQueryPort capabilityQueryPort;
    private final BootcampReportCommandPort bootcampReportCommandPort;

    // Ejecuta el registro de bootcamp aplicando validaciones y unicidad.
    @Override
    public Mono<Bootcamp> createBootcamp(Bootcamp bootcamp) {
        if (bootcamp == null) {
            return Mono.error(new ValidationException("Bootcamp payload is required"));
        }
        if (bootcamp.getId() != null) {
            return Mono.error(new ValidationException("Bootcamp id must be null for creation"));
        }

        return bootcampRepositoryPort.existsByNormalizedName(bootcamp.normalizedName())
                .filter(Boolean.TRUE::equals)
                .doOnNext(exists -> log.warn("Duplicated bootcamp name '{}'", bootcamp.getName()))
                .flatMap(exists -> Mono.<Bootcamp>error(new ConflictException("Bootcamp name already exists")))
                .switchIfEmpty(Mono.defer(() -> capabilityQueryPort.findByIds(bootcamp.getCapabilityIds())
                        .flatMap(capabilities -> {
                            if (capabilities.size() != bootcamp.getCapabilityIds().size()
                                    || capabilities.stream().anyMatch(capability -> "Unknown".equals(capability.name()))) {
                                return Mono.error(new ValidationException("All capability ids must exist"));
                            }
                            return bootcampRepositoryPort.save(bootcamp)
                                    .doOnSuccess(this::publishReportAsync)
                                    .doOnSuccess(saved -> log.info("Bootcamp persisted successfully with name={}", saved.getName()));
                        })));
    }

    // Publica el snapshot de reporte sin bloquear la respuesta principal del endpoint.
    private void publishReportAsync(Bootcamp savedBootcamp) {
        capabilityQueryPort.findByIds(savedBootcamp.getCapabilityIds())
                .flatMap(capabilities -> bootcampReportCommandPort.publishBootcampCreated(savedBootcamp, capabilities))
                .doOnSuccess(unused -> log.info("HU8 report publication completed for bootcampId={}", savedBootcamp.getId()))
                .doOnError(error -> log.warn(
                        "HU8 report publication failed for bootcampId={}: {}",
                        savedBootcamp.getId(),
                        error.getMessage()
                ))
                .onErrorResume(error -> Mono.empty())
                .subscribe();
    }
}
