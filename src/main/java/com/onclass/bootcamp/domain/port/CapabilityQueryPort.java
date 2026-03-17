package com.onclass.bootcamp.domain.port;

import com.onclass.bootcamp.domain.model.CapabilityItem;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CapabilityQueryPort {

    // Consulta capacidades con sus tecnologias a partir de una lista de ids.  Hu8 report
    Mono<List<CapabilityItem>> findByIds(List<Long> ids);
}
