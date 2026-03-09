package com.onclass.bootcamp.application.service;

import com.onclass.bootcamp.domain.usecase.CreateBootcampUseCase;
import com.onclass.bootcamp.domain.exception.ConflictException;
import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.BootcampReportCommandPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.util.Locale;

@Slf4j
@RequiredArgsConstructor
public class CreateBootcampService implements CreateBootcampUseCase {

    private final BootcampRepositoryPort bootcampRepositoryPort;
    private final CapabilityQueryPort capabilityQueryPort;
    private final BootcampReportCommandPort bootcampReportCommandPort;

    // Ejecuta el registro de bootcamp aplicando validaciones y unicidad.
    @Override
    public Mono<Bootcamp> createBootcamp(Bootcamp bootcamp) {
        // Envuelve la logica para que errores de validacion sean reactivos.
        return Mono.defer(() -> {
            log.debug("Starting createBootcamp in application layer");
            if (bootcamp == null) {
                throw new ValidationException("Bootcamp payload is required");
            }
            // Calcula nombre normalizado para validar unicidad sin mayusculas.
            String normalizedName = normalizeName(bootcamp.getName());
            // Verifica que en creacion no se reciba id.
            if (bootcamp.getId() != null) {
                throw new ValidationException("Bootcamp id must be null for creation");
            }

            // Valida que no exista el nombre y persiste si esta disponible.
            return bootcampRepositoryPort.existsByNormalizedName(normalizedName)
                    .doOnNext(exists -> log.debug("Uniqueness check for normalizedName='{}': exists={}", normalizedName, exists))
                    // Evalua el resultado de existencia para decidir flujo.
                    .flatMap(exists -> {
                        // Si ya existe, retorna error de nombre duplicado.
                        if (exists) {
                            log.warn("Business conflict: duplicated bootcamp name '{}'", bootcamp.getName());
                            return Mono.error(new ConflictException("Bootcamp name already exists"));
                        }
                        // Si no existe, guarda el nuevo bootcamp.
                        return bootcampRepositoryPort.save(bootcamp)
                                // Dispara HU8 en segundo plano sin bloquear el alta del bootcamp.
                                .doOnSuccess(this::publishReportAsync)
                                .doOnSuccess(saved -> log.info("Bootcamp persisted from application layer with id={}", saved.getId()));
                    });
        });
    }

    // Normaliza el nombre para aplicar unicidad sin depender de formato.
    private String normalizeName(String name) {
        // Convierte el nombre a minusculas usando locale estable.
        return name.toLowerCase(Locale.ROOT);
    }

    // Publica reporte HU8 en modo fire-and-forget para no impactar la latencia de creacion.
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
