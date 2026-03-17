package com.onclass.bootcamp.domain.usecase;

import com.onclass.bootcamp.application.service.ListBootcampsService;
import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.model.CapabilityItem;
import com.onclass.bootcamp.domain.model.TechnologyItem;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListBootcampsServiceTest {

    @Mock
    private BootcampRepositoryPort bootcampRepositoryPort;

    @Mock
    private CapabilityQueryPort capabilityQueryPort;

    private ListBootcampsService listBootcampsService;

    @BeforeEach
    void setUp() {
        listBootcampsService = new ListBootcampsService(bootcampRepositoryPort, capabilityQueryPort);
    }

    @Test
    void listBootcampsShouldReturnPagedAndSortedByNameAsc() {
        Bootcamp alpha = Bootcamp.rehydrate(1L, "Alpha", "A", LocalDate.of(2026, 4, 1), 10, List.of(1L));
        Bootcamp zeta = Bootcamp.rehydrate(2L, "Zeta", "Z", LocalDate.of(2026, 5, 1), 8, List.of(2L, 3L));

        when(bootcampRepositoryPort.findPage(0, 10, "name", "asc")).thenReturn(Flux.just(alpha, zeta));
        when(bootcampRepositoryPort.count()).thenReturn(Mono.just(2L));
        when(capabilityQueryPort.findByIds(anyList())).thenReturn(Mono.just(List.of(
                new CapabilityItem(1L, "Backend", List.of(new TechnologyItem(1L, "Java"))),
                new CapabilityItem(2L, "Frontend", List.of(new TechnologyItem(2L, "Angular"))),
                new CapabilityItem(3L, "DevOps", List.of(new TechnologyItem(3L, "Docker")))
        )));

        StepVerifier.create(listBootcampsService.listBootcamps(0, 10, "name", "asc"))
                .expectNextMatches(page ->
                        page.content().size() == 2
                                && "Alpha".equals(page.content().get(0).name())
                                && "Zeta".equals(page.content().get(1).name()))
                .verifyComplete();
    }

    @Test
    void listBootcampsShouldReturnPagedAndSortedByCapabilityCountDesc() {
        Bootcamp alpha = Bootcamp.rehydrate(1L, "Alpha", "A", LocalDate.of(2026, 4, 1), 10, List.of(1L));
        Bootcamp zeta = Bootcamp.rehydrate(2L, "Zeta", "Z", LocalDate.of(2026, 5, 1), 8, List.of(2L, 3L, 4L));

        when(bootcampRepositoryPort.findPage(0, 10, "capabilityCount", "desc")).thenReturn(Flux.just(zeta, alpha));
        when(bootcampRepositoryPort.count()).thenReturn(Mono.just(2L));
        when(capabilityQueryPort.findByIds(anyList())).thenReturn(Mono.just(List.of(
                new CapabilityItem(1L, "Backend", List.of(new TechnologyItem(1L, "Java"))),
                new CapabilityItem(2L, "Frontend", List.of(new TechnologyItem(2L, "Angular"))),
                new CapabilityItem(3L, "DevOps", List.of(new TechnologyItem(3L, "Docker"))),
                new CapabilityItem(4L, "Cloud", List.of(new TechnologyItem(4L, "AWS")))
        )));

        StepVerifier.create(listBootcampsService.listBootcamps(0, 10, "capabilityCount", "desc"))
                .expectNextMatches(page ->
                        page.content().size() == 2
                                && "capabilityCount".equals(page.sortBy())
                                && "desc".equals(page.direction())
                                && "Zeta".equals(page.content().get(0).name())
                                && page.content().get(0).capabilities().size() == 3)
                .verifyComplete();
    }

    @Test
    void listBootcampsShouldReturnEmptyPageWithoutResolvingCapabilities() {
        when(bootcampRepositoryPort.findPage(3, 5, "name", "asc")).thenReturn(Flux.empty());
        when(bootcampRepositoryPort.count()).thenReturn(Mono.just(2L));

        StepVerifier.create(listBootcampsService.listBootcamps(3, 5, "name", "asc"))
                .expectNextMatches(page ->
                        page.content().isEmpty()
                                && page.totalElements() == 2
                                && page.totalPages() == 1)
                .verifyComplete();
    }

    @Test
    void listBootcampsShouldFailWhenSortByIsInvalid() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> listBootcampsService.listBootcamps(0, 10, "invalid", "asc")
        );
        assertEquals("SortBy must be 'name' or 'capabilityCount'", exception.getMessage());
    }

    @Test
    void listBootcampsShouldFailWhenDirectionIsInvalid() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> listBootcampsService.listBootcamps(0, 10, "name", "sideways")
        );
        assertEquals("Direction must be 'asc' or 'desc'", exception.getMessage());
    }
}
