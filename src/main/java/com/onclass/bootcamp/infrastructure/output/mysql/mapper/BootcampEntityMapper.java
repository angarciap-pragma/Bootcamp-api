package com.onclass.bootcamp.infrastructure.output.mysql.mapper;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// Convierte entre el modelo de dominio y la entidad de infraestructura.
@Mapper(componentModel = "spring")
public interface BootcampEntityMapper {

    @Mapping(target = "name", expression = "java(bootcamp.getName())")
    @Mapping(target = "description", expression = "java(bootcamp.getDescription())")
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

    // Normaliza el nombre para validaciones de unicidad. sino mapStructure lo toma como string automatico para todos los strings
    @Named("normalizeName")
    default String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    // Convierte lista de ids a CSV para almacenar en una sola columna.
    default String serializeCapabilityIds(List<Long> capabilityIds) {
        //stream para recorrer ids
        return capabilityIds.stream()
                //convierte cada long a string
                .map(String::valueOf)
                //une todos los string con comas, convierte
                .collect(Collectors.joining(","));
    }

    // Reconstruye lista de ids desde la columna CSV.
    default List<Long> deserializeCapabilityIds(String capabilityIds) {
        if (capabilityIds == null || capabilityIds.isBlank()) {//valida si viene null o vacio
            return List.of();// si no hay datos devuelve lista vacia
        }
        //parte el texto usando una coma y crea stream
        return Arrays.stream(capabilityIds.split(","))
                .map(String::trim)//elimina espacios en blanco
                .filter(value -> !value.isEmpty())//descarta elementos vacios
                //convierte a long
                .map(Long::parseLong)
                .toList();//arma la lista final
    }
}
