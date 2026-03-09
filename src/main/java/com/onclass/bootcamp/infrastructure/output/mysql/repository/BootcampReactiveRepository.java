package com.onclass.bootcamp.infrastructure.output.mysql.repository;

import com.onclass.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface BootcampReactiveRepository extends ReactiveCrudRepository<BootcampEntity, Long> {

    Mono<Boolean> existsByNormalizedName(String normalizedName);
}

