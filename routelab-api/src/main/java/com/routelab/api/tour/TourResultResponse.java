package com.routelab.api.tour;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.routelab.engine.tour.TourStatus;
import com.routelab.engine.tour.TourStrategy;

import java.util.List;
import java.util.Map;

/**
 * Fila de una estrategia en la comparación (RF-4, RF-5). `reason` y `details` solo aparecen
 * en `REJECTED`; en `SOLVED` se omiten del JSON (contrato §Reglas).
 */
public record TourResultResponse(
        TourStrategy strategy,
        TourStatus status,
        List<String> tour,
        double totalDistance,
        double elapsedMillis,
        List<TourLegResponse> legs,
        @JsonInclude(JsonInclude.Include.NON_NULL) String reason,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) Map<String, Object> details) {
}
