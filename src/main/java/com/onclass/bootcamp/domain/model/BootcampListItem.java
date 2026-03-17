package com.onclass.bootcamp.domain.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Representa un bootcamp dentro de la respuesta paginada del listado.
 */
public record BootcampListItem(
        Long id,
        String name,
        String description,
        LocalDate launchDate,
        Integer durationWeeks,
        List<CapabilityItem> capabilities
) {
}
