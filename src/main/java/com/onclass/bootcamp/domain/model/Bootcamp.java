package com.onclass.bootcamp.domain.model;

import com.onclass.bootcamp.domain.exception.ValidationException;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.*;

@ToString
@Getter
public class Bootcamp {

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

        return name.trim();
    }

    private static String validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Bootcamp description is required");
        }

        return description.trim();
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
        if (values.isEmpty()) {
            throw new ValidationException("Bootcamp must have at least 1 capability");
        }
        if (values.size() > MAX_CAPABILITIES) {
            throw new ValidationException("Bootcamp supports at most 4 capabilities");
        }
        if (values.stream().anyMatch(id -> id == null || id <= 0)) { // Convierte `values` en `stream()`, evalua cada elemento con la lambda `id -> ...` y retorna `true` si algun id es nulo o menor o igual a cero.
            throw new ValidationException("Bootcamp capabilityIds contain invalid ids");
        }

        Set<Long> unique = new LinkedHashSet<>(values); // Crea un `LinkedHashSet` a partir de la lista para eliminar repetidos conservando el orden de insercion.
        if (unique.size() != values.size()) { // Compara el tamaño del set con el tamaño de la lista original para detectar elementos repetidos.
            throw new ValidationException("Bootcamp capabilityIds cannot be repeated");
        }

        return List.copyOf(values); // Retorna una copia inmodificable de la lista validada usando `List.copyOf(...)`.
    }

    public String normalizedName() {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
