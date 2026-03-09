package com.onclass.bootcamp.infrastructure.output.mysql.mapper;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// Convierte entre el modelo de dominio y la entidad de infraestructura.
@Mapper(componentModel = "spring")
public interface BootcampEntityMapper {

    @Mapping(target = "normalizedName", expression = "java(normalizeName(bootcamp.getName()))")
    @Mapping(target = "capabilityIds", expression = "java(serializeCapabilityIds(bootcamp.getCapabilityIds()))")
    BootcampEntity toEntity(Bootcamp bootcamp);

    default Bootcamp toDomain(BootcampEntity entity) {
        return Bootcamp.rehydrate(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getLaunchDate(),
                entity.getDurationWeeks(),
                deserializeCapabilityIds(entity.getCapabilityIds())
        );
    }

    // Normaliza el nombre para validaciones de unicidad.
    default String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    // Convierte lista de ids a CSV para almacenar en una sola columna.
    default String serializeCapabilityIds(List<Long> capabilityIds) {
        return capabilityIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    // Reconstruye lista de ids desde la columna CSV.
    default List<Long> deserializeCapabilityIds(String capabilityIds) {
        if (capabilityIds == null || capabilityIds.isBlank()) {
            return List.of();
        }
        return Arrays.stream(capabilityIds.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::parseLong)
                .toList();
    }
}
