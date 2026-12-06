package com.routelab.api.tour;

import java.util.List;

/**
 * Cuerpo de `POST /api/tour/compare`. `distances` es una matriz `(N+1)×(N+1)` indexada por
 * `[depot, ...destinations]`; las celdas se dejan anulables para que el motor las valide.
 */
public record TourRequest(String depot, List<String> destinations, List<List<Double>> distances) {
}
