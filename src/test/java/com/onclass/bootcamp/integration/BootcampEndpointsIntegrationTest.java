package com.onclass.bootcamp.integration;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.domain.model.BootcampListItem;
import com.onclass.bootcamp.domain.model.BootcampPage;
import com.onclass.bootcamp.domain.model.CapabilityItem;
import com.onclass.bootcamp.domain.model.TechnologyItem;
import com.onclass.bootcamp.domain.usecase.CreateBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.DeleteBootcampUseCase;
import com.onclass.bootcamp.domain.usecase.ListBootcampsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Pruebas de integracion HTTP para validar endpoints reales con WebFlux.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class BootcampEndpointsIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private CreateBootcampUseCase createBootcampUseCase;

    @MockBean
    private ListBootcampsUseCase listBootcampsUseCase;

    @MockBean
    private DeleteBootcampUseCase deleteBootcampUseCase;

    @Test
    void createBootcampShouldReturn201WhenPayloadIsValid() {
        Bootcamp savedBootcamp = Bootcamp.rehydrate(
                10L,
                "Backend Java Bootcamp",
                "Bootcamp for backend foundations",
                LocalDate.parse("2026-04-01"),
                8,
                List.of(1L, 2L)
        );

        when(createBootcampUseCase.createBootcamp(any(Bootcamp.class)))
                .thenReturn(Mono.just(savedBootcamp));

        String request = """
                {
                  "name": "Backend Java Bootcamp",
                  "description": "Bootcamp for backend foundations",
                  "launchDate": "2026-04-01",
                  "durationWeeks": 8,
                  "capabilityIds": [1, 2]
                }
                """;

        webTestClient.post()
                .uri("/api/v1/bootcamps")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(10)
                .jsonPath("$.name").isEqualTo("Backend Java Bootcamp")
                .jsonPath("$.durationWeeks").isEqualTo(8)
                .jsonPath("$.capabilityIds.length()").isEqualTo(2);

        verify(createBootcampUseCase).createBootcamp(any(Bootcamp.class));
    }

    @Test
    void createBootcampShouldReturn400WhenPayloadIsInvalid() {
        String request = """
                {
                  "name": "",
                  "description": "Bootcamp for backend foundations",
                  "launchDate": "2026-04-01",
                  "durationWeeks": 8,
                  "capabilityIds": [1]
                }
                """;

        webTestClient.post()
                .uri("/api/v1/bootcamps")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.code").isEqualTo("VALIDATION_ERROR");
    }

    @Test
    void listBootcampsShouldReturn200WithPagedPayload() {
        BootcampPage page = new BootcampPage(
                List.of(new BootcampListItem(
                        10L,
                        "Backend Java Bootcamp",
                        "Bootcamp for backend foundations",
                        LocalDate.parse("2026-04-01"),
                        8,
                        List.of(new CapabilityItem(
                                1L,
                                "Backend Developer",
                                List.of(new TechnologyItem(5L, "Java"))
                        ))
                )),
                0,
                5,
                1,
                1,
                "name",
                "asc"
        );

        when(listBootcampsUseCase.listBootcamps(eq(0), eq(5), eq("name"), eq("asc")))
                .thenReturn(Mono.just(page));

        webTestClient.get()
                .uri("/api/v1/bootcamps?page=0&size=5&sortBy=name&direction=asc")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.page").isEqualTo(0)
                .jsonPath("$.size").isEqualTo(5)
                .jsonPath("$.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].name").isEqualTo("Backend Java Bootcamp")
                .jsonPath("$.content[0].capabilities[0].name").isEqualTo("Backend Developer");
    }
}
