package com.onclass.bootcamp.domain.model;

import com.onclass.bootcamp.domain.exception.ValidationException;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
public class Bootcamp {

    private static final int MIN_CAPABILITIES = 1;
    private static final int MAX_CAPABILITIES = 4;

    private final Long id;
    private final String name;
    private final String description;
    private final LocalDate launchDate;
    private final Integer durationWeeks;
    private final List<Long> capabilityIds;

    private Bootcamp(
            Long id,
            String name,
            String description,
            LocalDate launchDate,
            Integer durationWeeks,
            List<Long> capabilityIds
    ) {
        this.id = id;
        this.name = validateName(name);
        this.description = validateDescription(description);
        this.launchDate = validateLaunchDate(launchDate);
        this.durationWeeks = validateDurationWeeks(durationWeeks);
        this.capabilityIds = validateCapabilityIds(capabilityIds);
    }

    // Factory para crear un nuevo bootcamp en el flujo de HU4.
    public static Bootcamp create(
            String name,
            String description,
            LocalDate launchDate,
            Integer durationWeeks,
            List<Long> capabilityIds
    ) {
        return new Bootcamp(null, name, description, launchDate, durationWeeks, capabilityIds);
    }

    // Factory para reconstruir un bootcamp desde persistencia.
    public static Bootcamp rehydrate(
            Long id,
            String name,
            String description,
            LocalDate launchDate,
            Integer durationWeeks,
            List<Long> capabilityIds
    ) {
        if (id == null) {
            throw new ValidationException("Bootcamp id is required");
        }
        return new Bootcamp(id, name, description, launchDate, durationWeeks, capabilityIds);
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Bootcamp name is required");
        }

        String value = name.trim();

        return value;
    }

    private static String validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Bootcamp description is required");
        }

        String value = description.trim();

        return value;
    }

    private static LocalDate validateLaunchDate(LocalDate launchDate) {
        if (launchDate == null) {
            throw new ValidationException("Bootcamp launchDate is required");
        }
        return launchDate;
    }

    private static Integer validateDurationWeeks(Integer durationWeeks) {
        if (durationWeeks == null || durationWeeks <= 0) {
            throw new ValidationException("Bootcamp durationWeeks must be greater than 0");
        }
        return durationWeeks;
    }

    private static List<Long> validateCapabilityIds(List<Long> capabilityIds) {
        if (capabilityIds == null) {
            throw new ValidationException("Bootcamp capabilityIds are required");
        }

        List<Long> values = new ArrayList<>(capabilityIds);
        if (values.size() < MIN_CAPABILITIES) {
            throw new ValidationException("Bootcamp must have at least 1 capability");
        }
        if (values.size() > MAX_CAPABILITIES) {
            throw new ValidationException("Bootcamp supports at most 4 capabilities");
        }
        if (values.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ValidationException("Bootcamp capabilityIds contain invalid ids");
        }

        Set<Long> unique = new LinkedHashSet<>(values);
        if (unique.size() != values.size()) {
            throw new ValidationException("Bootcamp capabilityIds cannot be repeated");
        }

        return List.copyOf(values);
    }
}
