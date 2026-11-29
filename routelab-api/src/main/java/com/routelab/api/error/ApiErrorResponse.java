package com.routelab.api.error;

import java.util.Map;

/** Respuesta 400 del contrato: código estable, motivo legible y datos estructurados. */
public record ApiErrorResponse(String error, String message, Map<String, Object> details) {
}
