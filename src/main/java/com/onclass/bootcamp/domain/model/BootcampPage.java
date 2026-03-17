package com.onclass.bootcamp.domain.model;

import java.util.List;

/**
 * Estructura de respuesta paginada para el listado de bootcamps.
 */
public record BootcampPage(
        List<BootcampListItem> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        String sortBy,
        String direction
) {
}
