package com.routelab.api.tour;

import java.util.List;

/** Respuesta 200 de `POST /api/tour/compare`: el depósito y una fila por estrategia. */
public record TourResponse(String depot, List<TourResultResponse> results) {
}
