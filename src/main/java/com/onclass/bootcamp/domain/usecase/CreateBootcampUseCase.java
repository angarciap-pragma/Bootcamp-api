package com.onclass.bootcamp.domain.usecase;

import com.onclass.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

public interface CreateBootcampUseCase {

    Mono<Bootcamp> createBootcamp(Bootcamp bootcamp);
}

