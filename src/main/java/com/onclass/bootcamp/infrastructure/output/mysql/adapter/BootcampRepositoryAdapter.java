package com.onclass.bootcamp.infrastructure.output.mysql.adapter;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import com.onclass.bootcamp.infrastructure.output.mysql.mapper.BootcampEntityMapper;
import com.onclass.bootcamp.infrastructure.output.mysql.repository.BootcampReactiveRepository;
import io.r2dbc.spi.Row;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Locale;

// Implementa el puerto de persistencia del dominio usando MySQL reactivo.
@Component
@Slf4j
@RequiredArgsConstructor
public class BootcampRepositoryAdapter implements BootcampRepositoryPort {

    private static final String ORDER_BY_NAME = "name";
    private static final String ORDER_BY_CAPABILITY_COUNT = """
            CASE
                WHEN capability_ids IS NULL OR capability_ids = '' THEN 0
                ELSE LENGTH(capability_ids) - LENGTH(REPLACE(capability_ids, ',', '')) + 1
            END
            """;

    private final BootcampReactiveRepository bootcampReactiveRepository;
    private final BootcampEntityMapper bootcampEntityMapper;
    private final DatabaseClient databaseClient;

    @Override
    public Mono<Boolean> existsByNormalizedName(String normalizedName) {
        log.debug("Checking bootcamp existence by normalizedName='{}'", normalizedName);
        return bootcampReactiveRepository.existsByNormalizedName(normalizedName.toLowerCase(Locale.ROOT));// Ejecuta consulta reactiva asegurando formato normalizado.
    }

    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        log.debug("Persisting bootcamp with name='{}'", bootcamp);
        // Convierte el dominio a entidad para repositorio.
        return bootcampReactiveRepository.save(bootcampEntityMapper.toEntity(bootcamp))
                // Convierte la entidad guardada de vuelta al dominio.
                .map(bootcampEntityMapper::toDomain)
                .doOnSuccess(saved -> log.info("Bootcamp persisted with id={}", saved.getId()));
    }

    @Override
    public Flux<Bootcamp> findAll() {
        return bootcampReactiveRepository.findAll()
                .map(bootcampEntityMapper::toDomain);
    }

    @Override
    public Flux<Bootcamp> findPage(int page, int size, String sortBy, String direction) {
        String orderByClause = resolveOrderBy(sortBy);
        String directionClause = resolveDirection(direction);
        long offset = (long) page * size;

        String sql = """
                SELECT id, name, normalized_name, description, launch_date, duration_weeks, capability_ids
                FROM bootcamps
                ORDER BY %s %s, name ASC
                LIMIT :limit OFFSET :offset
                """.formatted(orderByClause, directionClause);

        log.debug(
                "Fetching bootcamp page page={}, size={}, sortBy='{}', direction='{}'",
                page, size, sortBy, direction
        );

        return databaseClient.sql(sql)
                .bind("limit", size)
                .bind("offset", offset)
                .map((row, metadata) -> bootcampEntityMapper.toDomain(toEntity(row)))
                .all();
    }

    @Override
    public Mono<Long> count() {
        return bootcampReactiveRepository.count();
    }

    @Override
    public Mono<Bootcamp> findById(Long id) {
        return bootcampReactiveRepository.findById(id)
                .map(bootcampEntityMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return bootcampReactiveRepository.deleteById(id);
    }

    private String resolveOrderBy(String sortBy) {
        return switch (sortBy) {
            case "capabilityCount" -> ORDER_BY_CAPABILITY_COUNT;
            case "name" -> ORDER_BY_NAME;
            default -> throw new IllegalArgumentException("Unsupported sortBy: " + sortBy);
        };
    }

    private String resolveDirection(String direction) {
        return switch (direction.toLowerCase(Locale.ROOT)) {
            case "asc" -> "ASC";
            case "desc" -> "DESC";
            default -> throw new IllegalArgumentException("Unsupported direction: " + direction);
        };
    }

    private BootcampEntity toEntity(Row row) {
        BootcampEntity entity = new BootcampEntity();
        entity.setId(row.get("id", Long.class));
        entity.setName(row.get("name", String.class));
        entity.setNormalizedName(row.get("normalized_name", String.class));
        entity.setDescription(row.get("description", String.class));
        entity.setLaunchDate(row.get("launch_date", java.time.LocalDate.class));
        entity.setDurationWeeks(row.get("duration_weeks", Integer.class));
        entity.setCapabilityIds(row.get("capability_ids", String.class));
        return entity;
    }
}
