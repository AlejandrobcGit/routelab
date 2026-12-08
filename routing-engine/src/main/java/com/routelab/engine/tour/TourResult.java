package com.routelab.engine.tour;

import java.util.List;
import java.util.Map;

/**
 * Resultado explicable de una estrategia. En `SOLVED` delega en el recorrido; en `REJECTED`
 * no hay recorrido y el motivo y los `details` explican el rechazo.
 */
public record TourResult(
        TourStrategy strategy,
        TourStatus status,
        Tour tour,
        String reason,
        Map<String, Object> details) {

    public TourResult {
        if (strategy == null) {
            throw new IllegalArgumentException("La estrategia del resultado es obligatoria.");
        }
        if (status == null) {
            throw new IllegalArgumentException("El estado del resultado es obligatorio.");
        }
        details = details == null ? Map.of() : Map.copyOf(details);

        if (status == TourStatus.SOLVED) {
            if (tour == null) {
                throw new IllegalArgumentException("Un resultado SOLVED debe contener un recorrido.");
            }
            if (!Double.isFinite(tour.totalDistance())) {
                throw new IllegalArgumentException(
                        "Un resultado SOLVED debe tener una distancia total finita.");
            }
            if (reason != null) {
                throw new IllegalArgumentException("Un resultado SOLVED no puede tener motivo.");
            }
            if (!details.isEmpty()) {
                throw new IllegalArgumentException("Un resultado SOLVED no puede tener details.");
            }
        } else {
            if (tour != null) {
                throw new IllegalArgumentException(
                        "Un resultado REJECTED no puede contener un recorrido.");
            }
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException(
                        "Un resultado REJECTED debe explicar el motivo.");
            }
            if (details.isEmpty()) {
                throw new IllegalArgumentException(
                        "Un resultado REJECTED debe incluir details.");
            }
        }
    }

    public static TourResult solved(TourStrategy strategy, Tour tour) {
        return new TourResult(strategy, TourStatus.SOLVED, tour, null, Map.of());
    }

    /**
     * Resultado de una estrategia para un recorrido ya construido. Si la suma de los tramos
     * desborda a `Infinity`, devuelve un rechazo explicable en lugar de un `SOLVED` que la API
     * no podría serializar (`CA-11`).
     */
    public static TourResult fromTour(TourStrategy strategy, Tour tour) {
        if (tour == null) {
            throw new IllegalArgumentException("El recorrido del resultado es obligatorio.");
        }
        if (!Double.isFinite(tour.totalDistance())) {
            return rejected(strategy,
                    "La distancia total del recorrido no es representable como número finito; "
                            + "reduce las distancias.",
                    Map.of("total", "Infinity", "limit", Double.MAX_VALUE));
        }
        return solved(strategy, tour);
    }

    public static TourResult rejected(TourStrategy strategy, String reason,
                                      Map<String, Object> details) {
        return new TourResult(strategy, TourStatus.REJECTED, null, reason, details);
    }

    /** Distancia total: 0 si no hay recorrido; si lo hay, delega en `Tour`. */
    public double totalDistance() {
        return tour == null ? 0.0 : tour.totalDistance();
    }

    /** Tramos: lista vacía si no hay recorrido; si lo hay, delega en `Tour`. */
    public List<TourLeg> legs() {
        return tour == null ? List.of() : tour.legs();
    }
}
