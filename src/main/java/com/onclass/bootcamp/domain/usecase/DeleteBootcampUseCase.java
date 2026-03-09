package com.onclass.bootcamp.domain.usecase;

import reactor.core.publisher.Mono;

public interface DeleteBootcampUseCase {

    Mono<Void> deleteById(Long id);
}
