package com.onclass.bootcamp.domain.port;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.model.CapabilityItem;
import reactor.core.publisher.Mono;

import java.util.List;

public interface BootcampReportCommandPort {

    // Publica un snapshot HU8 en report-api luego de registrar un bootcamp.
    Mono<Void> publishBootcampCreated(Bootcamp bootcamp, List<CapabilityItem> capabilities);
}

