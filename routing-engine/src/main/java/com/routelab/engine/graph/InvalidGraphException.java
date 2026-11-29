package com.routelab.engine.graph;

import java.util.Map;

/**
 * Fallo de validación del dominio: lleva un código estable, un motivo legible, el elemento
 * ofensor y datos estructurados que explican qué debe cambiar (skill `explainable-results`).
 * La API reenvía `details` sin reinterpretar textos.
 */
public class InvalidGraphException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final GraphErrorCode errorCode;
    private final String reason;
    private final String offendingElement;
    private final Map<String, Object> details;

    public InvalidGraphException(GraphErrorCode errorCode, String reason, String offendingElement,
                                 Map<String, Object> details) {
        super(reason + (offendingElement == null || offendingElement.isBlank()
                ? ""
                : " Elemento ofensor: " + offendingElement + "."));
        this.errorCode = errorCode;
        this.reason = reason;
        this.offendingElement = offendingElement;
        this.details = details == null ? Map.of() : Map.copyOf(details);
    }

    public GraphErrorCode errorCode() {
        return errorCode;
    }

    public String reason() {
        return reason;
    }

    public String offendingElement() {
        return offendingElement;
    }

    /** Datos estructurados del rechazo: inmutables y serializables tal cual por la API. */
    public Map<String, Object> details() {
        return details;
    }
}
