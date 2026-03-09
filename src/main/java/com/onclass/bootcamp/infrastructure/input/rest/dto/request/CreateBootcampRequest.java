package com.onclass.bootcamp.infrastructure.input.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateBootcampRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotNull LocalDate launchDate,
        @NotNull @Positive Integer durationWeeks,
        @NotEmpty @Size(min = 1, max = 4) List<@NotNull Long> capabilityIds
) {}
