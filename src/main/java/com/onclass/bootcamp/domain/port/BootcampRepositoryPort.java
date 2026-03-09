package com.onclass.bootcamp.domain.port;

import com.onclass.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BootcampRepositoryPort {

    Mono<Bootcamp> save(Bootcamp bootcamp);

    // Consulta si ya existe un bootcamp con el nombre normalizado.
    Mono<Boolean> existsByNormalizedName(String normalizedName);

    // Devuelve todos los bootcamps persistidos.
    Flux<Bootcamp> findAll();

    // Busca un bootcamp por id.
    Mono<Bootcamp> findById(Long id);

    // Elimina un bootcamp por id.
    Mono<Void> deleteById(Long id);

}
