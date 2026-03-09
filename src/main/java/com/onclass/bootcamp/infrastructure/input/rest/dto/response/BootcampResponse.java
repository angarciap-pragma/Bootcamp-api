package com.onclass.bootcamp.infrastructure.input.rest.dto.response;

import java.time.LocalDate;
import java.util.List;

public record BootcampResponse(
        Long id,
        String name,
        String description,
        LocalDate launchDate,
        Integer durationWeeks,
        List<Long> capabilityIds
) {

}
