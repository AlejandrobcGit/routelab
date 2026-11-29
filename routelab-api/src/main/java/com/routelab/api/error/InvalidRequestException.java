package com.routelab.api.error;

import java.util.Map;

/**
 * Error de forma de la petición (JSON ausente o no parseable), no de dominio. El handler lo
 * traduce a `INVALID_REQUEST`; los errores del grafo siguen siendo `InvalidGraphException`.
 */
public final class InvalidRequestException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Map<String, Object> details;

    public InvalidRequestException(String message, String field) {
        super(message);
        this.details = Map.of("field", field);
    }

    public Map<String, Object> details() {
        return details;
    }
}
