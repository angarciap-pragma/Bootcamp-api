package com.onclass.bootcamp.domain.usecase;

import com.onclass.bootcamp.domain.model.BootcampPage;
import reactor.core.publisher.Mono;

public interface ListBootcampsUseCase {

    // Lista bootcamps de forma paginada y ordenada.
    Mono<BootcampPage> listBootcamps(int page, int size, String sortBy, String direction);
}
