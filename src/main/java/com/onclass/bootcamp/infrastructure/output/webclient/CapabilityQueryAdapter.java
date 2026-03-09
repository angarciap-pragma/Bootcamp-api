package com.onclass.bootcamp.infrastructure.output.webclient;

import com.onclass.bootcamp.domain.model.CapabilityItem;
import com.onclass.bootcamp.domain.model.TechnologyItem;
import com.onclass.bootcamp.domain.port.CapabilityCommandPort;
import com.onclass.bootcamp.domain.port.CapabilityQueryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class CapabilityQueryAdapter implements CapabilityQueryPort, CapabilityCommandPort {

    // Builder inyectado por Spring para construir clientes HTTP reactivos.
    private final WebClient.Builder webClientBuilder;

    // URL base de capability-api configurable por properties o variable de entorno.
    @Value("${capability.api.base-url:http://localhost:8081}")
    private String capabilityApiBaseUrl;

    @Override
    public Mono<List<CapabilityItem>> findByIds(List<Long> ids) {
        // Si no hay ids, devolvemos lista vacia sin hacer llamadas remotas.
        if (ids == null || ids.isEmpty()) {
            log.debug("findByIds: no ids received, returning empty list");
            return Mono.just(List.of());
        }

        // Convertimos a set para buscar ids de forma eficiente.
        Set<Long> requestedIds = ids.stream().collect(Collectors.toSet());

        // Construimos el cliente apuntando a capability-api.
        WebClient webClient = webClientBuilder.baseUrl(capabilityApiBaseUrl).build();
        log.debug("Calling capability-api at '{}' for ids={}", capabilityApiBaseUrl, ids);

        // Hacemos una sola consulta paginada "grande" para leer capacidades disponibles.
        return webClient.get()
                .uri("/api/v1/capabilities?page=0&size=1000&sortBy=name&direction=asc")
                .retrieve()
                // Convertimos el JSON remoto al DTO local.
                .bodyToMono(CapabilityPageResponse.class)
                // Transformamos ese DTO a nuestros modelos de dominio.
                .map(response -> response.content().stream()
                        // Nos quedamos solo con las capacidades que el bootcamp necesita.
                        .filter(item -> requestedIds.contains(item.id()))
                        // Mapeamos a CapabilityItem del dominio de bootcamp-api.
                        .map(item -> new CapabilityItem(
                                item.id(),
                                item.name(),
                                item.technologies().stream()
                                        .map(technology -> new TechnologyItem(technology.id(), technology.name()))
                                        .toList()
                        ))
                        .toList())
                .doOnNext(resolved -> log.debug("Resolved capabilities from capability-api: {}", resolved.size()))
                // Si capability-api falla, no tumbamos HU5: respondemos "Unknown" por id.
                .onErrorResume(error -> {
                    log.warn("Unable to query capability-api: {}", error.getMessage());
                    return Mono.just(ids.stream()
                            .map(id -> new CapabilityItem(id, "Unknown", List.of()))
                            .toList());
                });
    }

    // DTO interno que representa la pagina de capability-api.
    private record CapabilityPageResponse(List<CapabilityResponseItem> content) {
    }

    // DTO interno para cada capacidad remota.
    private record CapabilityResponseItem(Long id, String name, List<TechnologyResponseItem> technologies) {
    }

    // DTO interno para cada tecnologia remota.
    private record TechnologyResponseItem(Long id, String name) {
    }

    @Override
    public Mono<Void> deleteByIds(List<Long> capabilityIds) {
        if (capabilityIds == null || capabilityIds.isEmpty()) {
            return Mono.empty();
        }

        WebClient webClient = webClientBuilder.baseUrl(capabilityApiBaseUrl).build();
        log.debug("Deleting orphan capabilities in capability-api. ids={}", capabilityIds);
        return reactor.core.publisher.Flux.fromIterable(capabilityIds)
                .flatMap(id -> webClient.delete()
                        .uri("/api/v1/capabilities/{id}", id)
                        .retrieve()
                        .toBodilessEntity()
                        .doOnNext(response -> log.info("Delete capability request completed for id={} status={}", id, response.getStatusCode()))
                        .onErrorResume(error -> {
                            log.warn("Unable to delete capability id={} in capability-api: {}", id, error.getMessage());
                            return Mono.empty();
                        }))
                .then();
    }
}
