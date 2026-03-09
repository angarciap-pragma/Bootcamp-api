package com.onclass.bootcamp.domain.model;

import java.util.List;

// Estructura de respuesta paginada para HU5.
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
