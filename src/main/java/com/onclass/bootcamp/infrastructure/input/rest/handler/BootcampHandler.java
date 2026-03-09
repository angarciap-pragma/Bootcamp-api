package com.onclass.bootcamp.infrastructure.input.rest.handler;

import com.onclass.bootcamp.domain.usecase.CreateBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.DeleteBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.ListBootcampsUseCase;
import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.infrastructure.input.rest.dto.request.CreateBootcampRequest;
import com.onclass.bootcamp.infrastructure.input.rest.mapper.BootcampRestMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class BootcampHandler {

    private final CreateBootcampUseCase createBootcampUseCase;
    private final DeleteBootcampUseCase deleteBootcampUseCase;
    private final ListBootcampsUseCase listBootcampsUseCase;
    private final BootcampRestMapper bootcampRestMapper;
    private final Validator validator;

    // Registra un nuevo bootcamp aplicando validaciones de entrada y dominio.
    public Mono<ServerResponse> createBootcamp(ServerRequest request) {
        log.info("HTTP POST {} - starting bootcamp creation", request.path());
        return request.bodyToMono(CreateBootcampRequest.class)
                .switchIfEmpty(Mono.error(new ValidationException("Bootcamp payload is required")))
                .flatMap(this::validateRequest)
                .doOnNext(validRequest -> log.info("Creating bootcamp with name='{}'", validRequest.name()))
                .map(bootcampRestMapper::toDomain)
                .flatMap(createBootcampUseCase::createBootcamp)
                .map(bootcampRestMapper::toResponse)
                .doOnNext(response -> log.info("Bootcamp created successfully with id={}", response.id()))
                .doOnError(error -> log.error("Error creating bootcamp: {}", error.getMessage()))
                .flatMap(response -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    // Lista bootcamps con paginacion y orden para HU5.
    public Mono<ServerResponse> listBootcamps(ServerRequest request) {
        // Leemos "page" desde query param; si no viene usamos 0.
        int page = parseIntegerQueryParam(request, "page", 0);
        // Leemos "size" desde query param; si no viene usamos 10.
        int size = parseIntegerQueryParam(request, "size", 10);
        // Leemos "sortBy"; por defecto ordenamos por nombre.
        String sortBy = request.queryParam("sortBy").orElse("name");
        // Leemos "direction"; por defecto ascendente.
        String direction = request.queryParam("direction").orElse("asc");
        log.info("HTTP GET {} - listBootcamps page={}, size={}, sortBy={}, direction={}",
                request.path(), page, size, sortBy, direction);

        // Ejecutamos caso de uso reactivo y respondemos 200 con JSON.
        return listBootcampsUseCase.listBootcamps(page, size, sortBy, direction)
                .doOnNext(response -> log.info(
                        "Bootcamp page generated: totalElements={}, totalPages={}, contentSize={}",
                        response.totalElements(), response.totalPages(), response.content().size()))
                .doOnError(error -> log.error("Error listing bootcamps: {}", error.getMessage()))
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    // Elimina un bootcamp por id.
    public Mono<ServerResponse> deleteBootcampById(ServerRequest request) {
        Long bootcampId = parseLongPathVariable(request, "id");
        log.info("HTTP DELETE {} - deleting bootcamp by id={}", request.path(), bootcampId);
        return deleteBootcampUseCase.deleteById(bootcampId)
                .doOnSuccess(unused -> log.info("Bootcamp deletion completed id={}", bootcampId))
                .doOnError(error -> log.error("Error deleting bootcamp by id={}: {}", bootcampId, error.getMessage()))
                .then(ServerResponse.noContent().build());
    }

    // Ejecuta validaciones de bean validation sobre el request.
    private Mono<CreateBootcampRequest> validateRequest(CreateBootcampRequest request) {
        Set<ConstraintViolation<CreateBootcampRequest>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return Mono.just(request);
        }
        String message = violations.iterator().next().getMessage();
        return Mono.error(new ValidationException(message));
    }

    // Convierte query params numericos de texto a int con validacion.
    private int parseIntegerQueryParam(ServerRequest request, String paramName, int defaultValue) {
        // Tomamos valor del query param; si no existe usamos valor por defecto.
        String rawValue = request.queryParam(paramName).orElse(String.valueOf(defaultValue));
        try {
            // Intentamos parsear el texto a numero entero.
            return Integer.parseInt(rawValue);
        } catch (NumberFormatException exception) {
            // Si falla el parseo, devolvemos error de validacion 400.
            throw new ValidationException("Query param '" + paramName + "' must be numeric");
        }
    }

    private Long parseLongPathVariable(ServerRequest request, String paramName) {
        String rawValue = request.pathVariable(paramName);
        try {
            return Long.parseLong(rawValue);
        } catch (NumberFormatException exception) {
            throw new ValidationException("Path variable '" + paramName + "' must be numeric");
        }
    }
}
