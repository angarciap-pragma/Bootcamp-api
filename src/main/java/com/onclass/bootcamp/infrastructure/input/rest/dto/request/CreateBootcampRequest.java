package com.onclass.bootcamp.infrastructure.input.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Representa el payload HTTP requerido para registrar un bootcamp.
 */
public record CreateBootcampRequest(
        @NotBlank(message = "Bootcamp name is required")
        @Schema(description = "Bootcamp name", example = "Backend Java Bootcamp")
        String name,
        @NotBlank(message = "Bootcamp description is required")
        @Schema(description = "Bootcamp description", example = "Bootcamp focused on backend development")
        String description,
        @NotNull(message = "Bootcamp launchDate is required")
        @Schema(description = "Bootcamp launch date", example = "2026-04-01")
        LocalDate launchDate,
        @NotNull(message = "Bootcamp durationWeeks is required")
        @Schema(description = "Bootcamp duration in weeks", example = "8")
        Integer durationWeeks,
        @NotEmpty(message = "Bootcamp capabilityIds are required")
        @Size(min = 1, max = 4, message = "Bootcamp capabilityIds must contain between 1 and 4 ids")
        @Schema(description = "Capability ids associated with the bootcamp", example = "[1,2]")
        List<Long> capabilityIds
) {}
