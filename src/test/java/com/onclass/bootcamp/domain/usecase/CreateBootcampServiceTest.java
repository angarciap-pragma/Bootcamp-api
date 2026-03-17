package com.onclass.bootcamp.domain.usecase;

import com.onclass.bootcamp.application.service.CreateBootcampService;
import com.onclass.bootcamp.domain.exception.ConflictException;
import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.model.CapabilityItem;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.BootcampReportCommandPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba reglas de negocio del caso de uso de bootcamps.
@ExtendWith(MockitoExtension.class)
class CreateBootcampServiceTest {

    // Define el mock del puerto de persistencia.
    @Mock
    private BootcampRepositoryPort bootcampRepositoryPort;

    @Mock
    private CapabilityQueryPort capabilityQueryPort;

    @Mock
    private BootcampReportCommandPort bootcampReportCommandPort;

    // Define la instancia del caso de uso a probar.
    private CreateBootcampService createBootcampService;

    // Inicializa el caso de uso antes de cada test.
    @BeforeEach
    void setUp() {
        // Crea el caso de uso con dependencia mockeada.
        createBootcampService = new CreateBootcampService(
                bootcampRepositoryPort,
                capabilityQueryPort,
                bootcampReportCommandPort
        );
    }

    // Verifica que se registre un bootcamp valido.
    @Test
    void createBootcampShouldSaveWhenNameIsAvailable() {
        // Crea el modelo de entrada con espacios para validar trim.
        Bootcamp request = Bootcamp.create(
                "  Bootcamp Java  ",
                "  Entrenamiento backend  ",
                LocalDate.of(2026, 4, 1),
                12,
                List.of(1L, 2L)
        );
        // Define que el nombre no existe en persistencia.
        when(bootcampRepositoryPort.existsByNormalizedName(eq("bootcamp java"))).thenReturn(Mono.just(false));
        // Define respuesta de guardado simulado.
        when(bootcampRepositoryPort.save(any(Bootcamp.class)))
                .thenReturn(Mono.just(Bootcamp.rehydrate(
                        1L,
                        "Bootcamp Java",
                        "Entrenamiento backend",
                        LocalDate.of(2026, 4, 1),
                        12,
                        List.of(1L, 2L)
                )));
        // Mock de HU8 para no acoplar test a infraestructura externa.
        when(capabilityQueryPort.findByIds(anyList())).thenReturn(Mono.just(List.of(
                new CapabilityItem(1L, "Backend", List.of()),
                new CapabilityItem(2L, "DevOps", List.of())
        )));
        when(bootcampReportCommandPort.publishBootcampCreated(any(Bootcamp.class), anyList())).thenReturn(Mono.empty());

        // Ejecuta el caso de uso y valida el resultado esperado.
        StepVerifier.create(createBootcampService.createBootcamp(request))
                .expectNextMatches(saved ->
                        saved.getId().equals(1L)
                                && saved.getName().equals("Bootcamp Java")
                                && saved.getDescription().equals("Entrenamiento backend")
                                && saved.getCapabilityIds().equals(List.of(1L, 2L)))
                .verifyComplete();

        // Verifica que se consulto existencia por nombre normalizado.
        verify(bootcampRepositoryPort).existsByNormalizedName("bootcamp java");
        // Verifica que se ejecuto el guardado.
        verify(bootcampRepositoryPort).save(any(Bootcamp.class));
        // Verifica que se intento publicar snapshot HU8.
        verify(capabilityQueryPort, atLeastOnce()).findByIds(List.of(1L, 2L));
        verify(bootcampReportCommandPort).publishBootcampCreated(any(Bootcamp.class), anyList());
    }

    // Verifica que no permita registrar nombres repetidos.
    @Test
    void createBootcampShouldFailWhenNameAlreadyExists() {
        // Crea el modelo de entrada.
        Bootcamp request = Bootcamp.create(
                "Bootcamp Java",
                "Entrenamiento backend",
                LocalDate.of(2026, 4, 1),
                12,
                List.of(1L, 2L)
        );
        // Define que el nombre ya existe.
        when(bootcampRepositoryPort.existsByNormalizedName(eq("bootcamp java"))).thenReturn(Mono.just(true));

        // Ejecuta el caso de uso y valida el error esperado.
        StepVerifier.create(createBootcampService.createBootcamp(request))
                .expectErrorMatches(error ->
                        error instanceof ConflictException
                                && error.getMessage().equals("Bootcamp name already exists"))
                .verify();
    }

    @Test
    void createBootcampShouldFailWhenAnyCapabilityDoesNotExist() {
        Bootcamp request = Bootcamp.create(
                "Bootcamp Java",
                "Entrenamiento backend",
                LocalDate.of(2026, 4, 1),
                12,
                List.of(1L, 2L)
        );

        when(bootcampRepositoryPort.existsByNormalizedName(eq("bootcamp java"))).thenReturn(Mono.just(false));
        when(capabilityQueryPort.findByIds(List.of(1L, 2L)))
                .thenReturn(Mono.just(List.of()));

        StepVerifier.create(createBootcampService.createBootcamp(request))
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("All capability ids must exist"))
                .verify();
    }

    // Verifica que no se permita payload nulo.
    @Test
    void createBootcampShouldFailWhenPayloadIsNull() {
        StepVerifier.create(createBootcampService.createBootcamp(null))
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Bootcamp payload is required"))
                .verify();
    }

    // Verifica que el id no se permita en el flujo de creacion.
    @Test
    void createBootcampShouldFailWhenIdIsProvided() {
        Bootcamp request = Bootcamp.rehydrate(
                10L,
                "Bootcamp Java",
                "Entrenamiento backend",
                LocalDate.of(2026, 4, 1),
                12,
                List.of(1L, 2L)
        );

        StepVerifier.create(createBootcampService.createBootcamp(request))
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Bootcamp id must be null for creation"))
                .verify();
    }
}
