package com.onclass.bootcamp.domain.model;

import com.onclass.bootcamp.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Prueba invariantes del modelo de dominio Bootcamp.
class BootcampTest {

    @Test
    void createShouldTrimValues() {
        Bootcamp bootcamp = Bootcamp.create(
                "  Bootcamp Java  ",
                "  Entrenamiento backend  ",
                LocalDate.of(2026, 4, 1),
                12,
                List.of(1L, 2L)
        );

        assertEquals("Bootcamp Java", bootcamp.getName());
        assertEquals("Entrenamiento backend", bootcamp.getDescription());
        assertEquals(LocalDate.of(2026, 4, 1), bootcamp.getLaunchDate());
        assertEquals(12, bootcamp.getDurationWeeks());
        assertEquals(List.of(1L, 2L), bootcamp.getCapabilityIds());
        assertEquals(null, bootcamp.getId());
    }

    @Test
    void createShouldFailWhenNameIsBlank() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Bootcamp.create("   ", "Valid description", LocalDate.now(), 8, List.of(1L))
        );

        assertEquals("Bootcamp name is required", exception.getMessage());
    }

    @Test
    void createShouldFailWhenDescriptionIsBlank() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Bootcamp.create("Java", "   ", LocalDate.now(), 8, List.of(1L))
        );

        assertEquals("Bootcamp description is required", exception.getMessage());
    }

    @Test
    void createShouldFailWhenLaunchDateIsNull() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Bootcamp.create("Java", "Valid description", null, 8, List.of(1L))
        );

        assertEquals("Bootcamp launchDate is required", exception.getMessage());
    }

    @Test
    void createShouldFailWhenDurationIsInvalid() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Bootcamp.create("Java", "Valid description", LocalDate.now(), 0, List.of(1L))
        );

        assertEquals("Bootcamp durationWeeks must be greater than 0", exception.getMessage());
    }

    @Test
    void createShouldFailWhenCapabilitiesAreEmpty() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Bootcamp.create("Java", "Valid description", LocalDate.now(), 8, List.of())
        );

        assertEquals("Bootcamp must have at least 1 capability", exception.getMessage());
    }

    @Test
    void createShouldFailWhenCapabilitiesAreMoreThanFour() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Bootcamp.create("Java", "Valid description", LocalDate.now(), 8, List.of(1L, 2L, 3L, 4L, 5L))
        );

        assertEquals("Bootcamp supports at most 4 capabilities", exception.getMessage());
    }

    @Test
    void createShouldFailWhenCapabilitiesAreRepeated() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Bootcamp.create("Java", "Valid description", LocalDate.now(), 8, List.of(1L, 1L))
        );

        assertEquals("Bootcamp capabilityIds cannot be repeated", exception.getMessage());
    }
}
