package com.onclass.bootcamp.domain.port;

import reactor.core.publisher.Mono;

import java.util.List;

public interface CapabilityCommandPort {

    Mono<Void> deleteByIds(List<Long> capabilityIds);
}
