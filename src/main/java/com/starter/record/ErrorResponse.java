package com.starter.record;

import java.util.Map;

/**
 * The one error format for every endpoint.
 * error:  short snake_case code the client can rely on, e.g. "order_not_found"
 * fields: field name -> message, for validation errors (empty otherwise)
 */
public record ErrorResponse(String error, Map<String, String> fields) {

    public static ErrorResponse of(String error) {
        return new ErrorResponse(error, Map.of());
    }
}
