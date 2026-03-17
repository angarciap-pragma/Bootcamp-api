package com.onclass.bootcamp.domain.model;

import java.util.List;

/**
 * Representa una capacidad resumida dentro del listado de bootcamps.
 */
public record CapabilityItem(Long id, String name, List<TechnologyItem> technologies) {
}
