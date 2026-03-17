package com.onclass.bootcamp.domain.usecase;

import com.onclass.bootcamp.application.service.DeleteBootcampService;
import com.onclass.bootcamp.domain.exception.NotFoundException;
import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.CapabilityCommandPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteBootcampServiceTest {

    @Mock
    private BootcampRepositoryPort bootcampRepositoryPort;

    @Mock
    private CapabilityCommandPort capabilityCommandPort;

    @Mock
    private TransactionalOperator transactionalOperator;

    private DeleteBootcampService deleteBootcampService;

    @BeforeEach
    void setUp() {
        lenient().when(transactionalOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        deleteBootcampService = new DeleteBootcampService(bootcampRepositoryPort, capabilityCommandPort, transactionalOperator);
    }

    @Test
    void deleteByIdShouldDeleteBootcampAndOrphanCapabilities() {
        Bootcamp target = Bootcamp.rehydrate(1L, "A", "A", LocalDate.of(2026, 4, 1), 8, List.of(10L, 20L));
        Bootcamp other = Bootcamp.rehydrate(2L, "B", "B", LocalDate.of(2026, 5, 1), 8, List.of(20L, 30L));

        when(bootcampRepositoryPort.findById(eq(1L))).thenReturn(Mono.just(target));
        when(bootcampRepositoryPort.findAll()).thenReturn(Flux.just(target, other));
        when(bootcampRepositoryPort.deleteById(eq(1L))).thenReturn(Mono.empty());
        when(capabilityCommandPort.deleteByIds(eq(List.of(10L)))).thenReturn(Mono.empty());

        StepVerifier.create(deleteBootcampService.deleteById(1L))
                .verifyComplete();

        verify(bootcampRepositoryPort).deleteById(1L);
        verify(capabilityCommandPort).deleteByIds(List.of(10L));
    }

    @Test
    void deleteByIdShouldFailWhenBootcampNotFound() {
        when(bootcampRepositoryPort.findById(eq(999L))).thenReturn(Mono.empty());

        StepVerifier.create(deleteBootcampService.deleteById(999L))
                .expectErrorMatches(error ->
                        error instanceof NotFoundException
                                && error.getMessage().equals("Bootcamp not found"))
                .verify();
    }

    @Test
    void deleteByIdShouldFailWhenIdIsInvalid() {
        StepVerifier.create(deleteBootcampService.deleteById(0L))
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Bootcamp id must be greater than 0"))
                .verify();
    }
}
