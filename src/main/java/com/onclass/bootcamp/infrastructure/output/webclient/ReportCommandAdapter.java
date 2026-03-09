package com.onclass.bootcamp.infrastructure.output.webclient;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.model.CapabilityItem;
import com.onclass.bootcamp.domain.model.TechnologyItem;
import com.onclass.bootcamp.domain.port.BootcampReportCommandPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReportCommandAdapter implements BootcampReportCommandPort {

    private final WebClient.Builder webClientBuilder;

    @Value("${report.api.base-url:http://localhost:8084}")
    private String reportApiBaseUrl;

    @Override
    public Mono<Void> publishBootcampCreated(Bootcamp bootcamp, List<CapabilityItem> capabilities) {
        // Construimos snapshot HU8: en creacion no hay inscritos, por eso participants va vacio.
        RegisterBootcampReportRequest request = new RegisterBootcampReportRequest(
                bootcamp.getId(),
                bootcamp.getName(),
                bootcamp.getLaunchDate(),
                bootcamp.getDurationWeeks(),
                List.of(),
                mapCapabilities(capabilities)
        );

        log.debug("Publishing HU8 report snapshot to report-api. bootcampId={}", bootcamp.getId());
        WebClient webClient = webClientBuilder.baseUrl(reportApiBaseUrl).build();

        return webClient.post()
                .uri("/api/v1/reports/bootcamps")
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .doOnNext(response -> log.info(
                        "HU8 report accepted by report-api for bootcampId={} status={}",
                        bootcamp.getId(),
                        response.getStatusCode()
                ))
                .then();
    }

    private List<CapabilityRequest> mapCapabilities(List<CapabilityItem> capabilities) {
        if (capabilities == null || capabilities.isEmpty()) {
            return List.of();
        }

        return capabilities.stream()
                .map(capability -> new CapabilityRequest(
                        capability.id(),
                        capability.name(),
                        mapTechnologies(capability.technologies())
                ))
                .toList();
    }

    private List<TechnologyRequest> mapTechnologies(List<TechnologyItem> technologies) {
        if (technologies == null || technologies.isEmpty()) {
            return List.of();
        }

        return technologies.stream()
                .map(technology -> new TechnologyRequest(technology.id(), technology.name()))
                .toList();
    }

    private record RegisterBootcampReportRequest(
            Long bootcampId,
            String bootcampName,
            LocalDate launchDate,
            Integer durationWeeks,
            List<ParticipantRequest> participants,
            List<CapabilityRequest> capabilities
    ) {
    }

    private record ParticipantRequest(Long id, String name, String email) {
    }

    private record CapabilityRequest(Long id, String name, List<TechnologyRequest> technologies) {
    }

    private record TechnologyRequest(Long id, String name) {
    }
}

