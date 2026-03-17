package com.onclass.bootcamp.infrastructure.input.rest.router;

import com.onclass.bootcamp.infrastructure.input.rest.handler.BootcampHandler;
import com.onclass.bootcamp.infrastructure.input.rest.routes.BootcampRoutes;
import com.onclass.bootcamp.infrastructure.input.rest.dto.request.CreateBootcampRequest;
import com.onclass.bootcamp.infrastructure.input.rest.dto.response.ErrorResponse;
import com.onclass.bootcamp.infrastructure.input.rest.dto.response.BootcampResponse;
import com.onclass.bootcamp.domain.model.BootcampPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

// Configura rutas funcionales WebFlux del modulo de bootcamps.
/**
 * Configura las rutas funcionales y la documentacion OpenAPI del microservicio de bootcamps.
 */
@Configuration
public class BootcampRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = BootcampRoutes.BASE_PATH,
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "createBootcamp",
                            summary = "Register bootcamp",
                            description = "Registers a bootcamp with associated capabilities",
                            requestBody = @RequestBody(
                                    required = true,
                                    description = "Payload to create a bootcamp",
                                    content = @Content(schema = @Schema(implementation = CreateBootcampRequest.class))
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "201",
                                            description = "Bootcamp created",
                                            content = @Content(schema = @Schema(implementation = BootcampResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid payload",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "Bootcamp name already exists",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = BootcampRoutes.BASE_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "listBootcamps",
                            summary = "List bootcamps",
                            description = "Lists bootcamps paginated and sorted by name or capability count",
                            parameters = {
                                    @Parameter(name = "page", description = "Page index (starts at 0)"),
                                    @Parameter(name = "size", description = "Page size"),
                                    @Parameter(name = "sortBy", description = "name or capabilityCount"),
                                    @Parameter(name = "direction", description = "asc or desc")
                            },
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Bootcamp page returned",
                                            content = @Content(schema = @Schema(implementation = BootcampPage.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid query params",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = BootcampRoutes.BASE_PATH + "/{id}",
                    method = RequestMethod.DELETE,
                    operation = @Operation(
                            operationId = "deleteBootcampById",
                            summary = "Delete bootcamp by id",
                            description = "Deletes a bootcamp and orphan capabilities",
                            parameters = {
                                    @Parameter(name = "id", description = "Bootcamp id")
                            },
                            responses = {
                                    @ApiResponse(
                                            responseCode = "204",
                                            description = "Bootcamp deleted"
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid id",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "Bootcamp not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> bootcampRoutes(BootcampHandler bootcampHandler) {
        return RouterFunctions
                .route(POST(BootcampRoutes.BASE_PATH),
                        bootcampHandler::createBootcamp)
                .andRoute(GET(BootcampRoutes.BASE_PATH),
                        bootcampHandler::listBootcamps)
                .andRoute(DELETE(BootcampRoutes.BASE_PATH + "/{id}"),
                        bootcampHandler::deleteBootcampById);
    }
}
