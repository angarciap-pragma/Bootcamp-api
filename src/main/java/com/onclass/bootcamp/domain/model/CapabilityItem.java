package com.onclass.bootcamp.domain.model;

import java.util.List;

// Representa una capacidad con sus tecnologias resumidas.
public record CapabilityItem(Long id, String name, List<TechnologyItem> technologies) {
}
