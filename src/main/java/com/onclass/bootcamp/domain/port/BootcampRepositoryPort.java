package com.onclass.bootcamp.domain.port;

import com.onclass.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Define el contrato de persistencia reactiva para el agregado de bootcamps.
 */
public interface BootcampRepositoryPort {

    Mono<Bootcamp> save(Bootcamp bootcamp);

    Mono<Boolean> existsByNormalizedName(String normalizedName);

    /**
     * Recupera una pagina de bootcamps ordenada segun los criterios solicitados.
     *
     * @param page indice de pagina solicitado.
     * @param size cantidad maxima de registros por pagina.
     * @param sortBy criterio funcional de ordenamiento.
     * @param direction direccion del ordenamiento.
     * @return flujo con los bootcamps que pertenecen a la pagina.
     */
    Flux<Bootcamp> findPage(int page, int size, String sortBy, String direction);

    /**
     * Cuenta el total de bootcamps persistidos.
     *
     * @return total de registros existentes.
     */
    Mono<Long> count();

    Flux<Bootcamp> findAll();

    Mono<Bootcamp> findById(Long id);

    Mono<Void> deleteById(Long id);

}
