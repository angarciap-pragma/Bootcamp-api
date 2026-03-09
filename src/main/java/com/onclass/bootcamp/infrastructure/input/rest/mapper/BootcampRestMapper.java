package com.onclass.bootcamp.infrastructure.input.rest.mapper;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.infrastructure.input.rest.dto.request.CreateBootcampRequest;
import com.onclass.bootcamp.infrastructure.input.rest.dto.response.BootcampResponse;
import org.mapstruct.Mapper;

// Convierte entre DTOs HTTP y el modelo de dominio.
@Mapper(componentModel = "spring")
public interface BootcampRestMapper {

    // Construye el agregado aplicando invariantes del dominio.
    default Bootcamp toDomain(CreateBootcampRequest request) {
        return Bootcamp.create(
                request.name(),
                request.description(),
                request.launchDate(),
                request.durationWeeks(),
                request.capabilityIds()
        );
    }

    BootcampResponse toResponse(Bootcamp bootcamp);
}
