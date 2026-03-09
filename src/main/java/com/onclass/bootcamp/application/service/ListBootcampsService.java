package com.onclass.bootcamp.application.service;

import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.model.BootcampListItem;
import com.onclass.bootcamp.domain.model.BootcampPage;
import com.onclass.bootcamp.domain.model.CapabilityItem;
import com.onclass.bootcamp.domain.model.TechnologyItem;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import com.onclass.bootcamp.domain.usecase.ListBootcampsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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

        // findAll() devuelve un Flux<Bootcamp> (flujo de varios elementos reactivos).
        return bootcampRepositoryPort.findAll()
                // collectList() acumula el Flux completo en una lista y retorna Mono<List<Bootcamp>>.
                .collectList()
                // flatMap permite encadenar otra operacion reactiva que tambien retorna Mono.
                .flatMap(allBootcamps -> {
                    log.debug("Bootcamps recuperados desde BD: {}", allBootcamps.size());
                    // Ordenamos en memoria segun el criterio solicitado.
                    List<Bootcamp> ordered = sortBootcamps(allBootcamps, normalizedSortBy, normalizedDirection);
                    // Calculamos inicio de la pagina con proteccion de limites.
                    int fromIndex = Math.min(page * size, ordered.size());
                    // Calculamos fin de la pagina con proteccion de limites.
                    int toIndex = Math.min(fromIndex + size, ordered.size());
                    // Obtenemos solo el tramo que corresponde a la pagina pedida.
                    List<Bootcamp> pageContent = ordered.subList(fromIndex, toIndex);

                    // Extraemos todos los ids de capacidades de la pagina.
                    List<Long> capabilityIds = pageContent.stream()
                            // flatMap aplana listas: de List<List<Long>> a Stream<Long>.
                            .flatMap(bootcamp -> bootcamp.getCapabilityIds().stream())
                            // distinct evita consultar dos veces la misma capacidad.
                            .distinct()
                            .toList();
                    log.debug("Capability ids to resolve from capability-api: {}", capabilityIds);

                    // Consultamos capability-api para resolver nombre de capacidad y tecnologias.
                    return capabilityQueryPort.findByIds(capabilityIds)
                            // Si no llega nada, usamos lista vacia para no romper la respuesta.
                            .defaultIfEmpty(List.of())
                            // map transforma el resultado a la estructura final BootcampPage.
                            .map(capabilities -> toPage(
                                    pageContent,
                                    page,
                                    size,
                                    ordered.size(),
                                    normalizedSortBy,
                                    normalizedDirection,
                                    capabilities
                            ))
                            .doOnSuccess(pageResponse -> log.info(
                                    "HU5 completada: totalElements={}, totalPages={}, pageSize={}",
                                    pageResponse.totalElements(), pageResponse.totalPages(), pageResponse.content().size()));
                });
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

    private List<Bootcamp> sortBootcamps(List<Bootcamp> bootcamps, String sortBy, String direction) {
        // Definimos el comparador base segun criterio solicitado.
        Comparator<Bootcamp> comparator;
        if (SORT_BY_CAPABILITY_COUNT.equals(sortBy)) {
            // Primero por cantidad de capacidades.
            comparator = Comparator.comparingInt((Bootcamp bootcamp) -> bootcamp.getCapabilityIds().size())
                    // Empate: ordenar por nombre para estabilidad.
                    .thenComparing(Bootcamp::getName, String.CASE_INSENSITIVE_ORDER);
        } else {
            // Orden por nombre, ignorando mayusculas/minusculas.
            comparator = Comparator.comparing(Bootcamp::getName, String.CASE_INSENSITIVE_ORDER);
        }

        // Si direction es desc invertimos el comparador.
        if (SORT_DESC.equals(direction)) {
            comparator = comparator.reversed();
        }

        // Devolvemos nueva lista ordenada.
        return bootcamps.stream()
                .sorted(comparator)
                .toList();
    }
}
