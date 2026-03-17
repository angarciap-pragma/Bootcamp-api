package com.onclass.bootcamp.application.service;

import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.model.BootcampListItem;
import com.onclass.bootcamp.domain.model.BootcampPage;
import com.onclass.bootcamp.domain.model.CapabilityItem;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import com.onclass.bootcamp.domain.usecase.ListBootcampsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implementa el caso de uso de listado paginado y enriquecido de bootcamps.
 */
@Slf4j
@RequiredArgsConstructor
public class ListBootcampsService implements ListBootcampsUseCase {

    // Nombre del criterio de orden por nombre del bootcamp.
    private static final String SORT_BY_NAME = "name";
    // Nombre del criterio de orden por cantidad de capacidades.
    private static final String SORT_BY_CAPABILITY_COUNT = "capabilityCount";
    // Valor permitido para direccion ascendente.
    private static final String SORT_ASC = "asc";
    // Valor permitido para direccion descendente.
    private static final String SORT_DESC = "desc";

    // Puerto de salida para acceder a bootcamps persistidos.
    private final BootcampRepositoryPort bootcampRepositoryPort;
    // Puerto de salida para consultar capacidades desde capability-api.
    private final CapabilityQueryPort capabilityQueryPort;

    @Override
    public Mono<BootcampPage> listBootcamps(int page, int size, String sortBy, String direction) {
        // Validamos page y size antes de cualquier consulta.
        validatePageParams(page, size);
        // Normalizamos y validamos el campo de orden.
        String normalizedSortBy = normalizeSortBy(sortBy);
        // Normalizamos y validamos la direccion del orden.
        String normalizedDirection = normalizeDirection(direction);
        log.debug("HU5 listBootcamps normalized params: page={}, size={}, sortBy={}, direction={}",
                page, size, normalizedSortBy, normalizedDirection);

        // La pagina ya llega ordenada desde persistencia para evitar cargar todo en memoria.
        return bootcampRepositoryPort.findPage(page, size, normalizedSortBy, normalizedDirection)
                .collectList()
                .zipWith(bootcampRepositoryPort.count())
                .flatMap(tuple -> buildPage(
                        tuple.getT1(),
                        page,
                        size,
                        tuple.getT2().intValue(),
                        normalizedSortBy,
                        normalizedDirection
                ))
                .doOnSuccess(pageResponse -> log.info(
                        "HU5 completada: totalElements={}, totalPages={}, pageSize={}",
                        pageResponse.totalElements(), pageResponse.totalPages(), pageResponse.content().size()));
    }

    private Mono<BootcampPage> buildPage(
            List<Bootcamp> pageContent,
            int page,
            int size,
            int totalElements,
            String sortBy,
            String direction
    ) {
        log.debug("Bootcamps recuperados para la pagina solicitada: {}", pageContent.size());

        if (pageContent.isEmpty()) {
            return Mono.just(toPage(pageContent, page, size, totalElements, sortBy, direction, List.of()));
        }

        List<Long> capabilityIds = pageContent.stream()
                .flatMap(bootcamp -> bootcamp.getCapabilityIds().stream())
                .distinct()
                .toList();
        log.debug("Capability ids to resolve from capability-api: {}", capabilityIds);

        return capabilityQueryPort.findByIds(capabilityIds)
                .defaultIfEmpty(List.of())
                .map(capabilities -> toPage(
                        pageContent,
                        page,
                        size,
                        totalElements,
                        sortBy,
                        direction,
                        capabilities
                ));
    }

    private BootcampPage toPage(
            List<Bootcamp> pageContent,
            int page,
            int size,
            int totalElements,
            String sortBy,
            String direction,
            List<CapabilityItem> capabilities
    ) {
        // Armamos un mapa id -> capacidad para buscar rapido por id.
        Map<Long, CapabilityItem> capabilitiesById = capabilities.stream()
                .collect(Collectors.toMap(CapabilityItem::id, Function.identity(), (left, right) -> left));

        // Convertimos cada bootcamp en el item de salida HU5.
        List<BootcampListItem> content = pageContent.stream()
                .map(bootcamp -> new BootcampListItem(
                        bootcamp.getId(),
                        bootcamp.getName(),
                        bootcamp.getDescription(),
                        bootcamp.getLaunchDate(),
                        bootcamp.getDurationWeeks(),
                        // Para cada capabilityId buscamos la capacidad completa.
                        bootcamp.getCapabilityIds().stream()
                                .map(capabilityId -> capabilitiesById.getOrDefault(
                                        capabilityId,
                                        // Si capability-api no devolvio ese id, respondemos un fallback.
                                        new CapabilityItem(capabilityId, "Unknown", List.of())
                                ))
                                .toList()
                ))
                .toList();

        // Calculamos total de paginas (redondeo hacia arriba).
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        // Retornamos el objeto de pagina completo.
        return new BootcampPage(content, page, size, totalElements, totalPages, sortBy, direction);
    }

    private void validatePageParams(int page, int size) {
        // page no puede ser negativo.
        if (page < 0) {
            throw new ValidationException("Page must be greater than or equal to 0");
        }
        // size debe ser mayor que cero.
        if (size <= 0) {
            throw new ValidationException("Size must be greater than 0");
        }
    }

    private String normalizeSortBy(String sortBy) {
        // Si no viene sortBy usamos orden por nombre.
        if (sortBy == null || sortBy.isBlank()) {
            return SORT_BY_NAME;
        }
        // Limpiamos espacios alrededor.
        String value = sortBy.trim();
        // Validamos contra los dos criterios permitidos por HU5.
        if (!SORT_BY_NAME.equals(value) && !SORT_BY_CAPABILITY_COUNT.equals(value)) {
            throw new ValidationException("SortBy must be 'name' or 'capabilityCount'");
        }
        return value;
    }

    private String normalizeDirection(String direction) {
        // Si no viene direction usamos ascendente.
        if (direction == null || direction.isBlank()) {
            return SORT_ASC;
        }
        // Normalizamos a minusculas para evitar errores por mayusculas.
        String value = direction.trim().toLowerCase();
        // Validamos contra los dos valores permitidos.
        if (!SORT_ASC.equals(value) && !SORT_DESC.equals(value)) {
            throw new ValidationException("Direction must be 'asc' or 'desc'");
        }
        return value;
    }
}
