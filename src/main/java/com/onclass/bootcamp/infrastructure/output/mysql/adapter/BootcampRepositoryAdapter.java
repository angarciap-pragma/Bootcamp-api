package com.onclass.bootcamp.infrastructure.output.mysql.adapter;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.infrastructure.output.mysql.mapper.BootcampEntityMapper;
import com.onclass.bootcamp.infrastructure.output.mysql.repository.BootcampReactiveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Locale;

// Implementa el puerto de persistencia del dominio usando MySQL reactivo.
@Component
@Slf4j
@RequiredArgsConstructor
public class BootcampRepositoryAdapter implements BootcampRepositoryPort {

    private final BootcampReactiveRepository bootcampReactiveRepository;
    private final BootcampEntityMapper bootcampEntityMapper;

    // Consulta si existe un bootcamp con ese nombre normalizado.
    @Override
    public Mono<Boolean> existsByNormalizedName(String normalizedName) {
        log.debug("Checking bootcamp existence by normalizedName='{}'", normalizedName);
        // Ejecuta consulta reactiva asegurando formato normalizado.
        return bootcampReactiveRepository.existsByNormalizedName(normalizedName.toLowerCase(Locale.ROOT));
    }

    // Persiste un bootcamp en la base de datos.
    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        log.debug("Persisting bootcamp with name='{}'", bootcamp.getName());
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
    public Mono<Bootcamp> findById(Long id) {
        return bootcampReactiveRepository.findById(id)
                .map(bootcampEntityMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return bootcampReactiveRepository.deleteById(id);
    }

}
