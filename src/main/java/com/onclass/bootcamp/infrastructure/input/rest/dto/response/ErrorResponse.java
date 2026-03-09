package com.onclass.bootcamp.infrastructure.input.rest.dto.response;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String code, String message, String path) {

}
