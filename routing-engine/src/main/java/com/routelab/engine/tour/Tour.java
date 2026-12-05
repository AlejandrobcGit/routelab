package com.routelab.engine.tour;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Recorrido cerrado: paradas y tramos consecutivos. La distancia total se deriva de los
 * tramos para que `CA-8` se cumpla por construcción.
 */
public record Tour(List<String> stops, List<TourLeg> legs) {

    public Tour {
        if (stops == null) {
            throw new IllegalArgumentException("Las paradas del recorrido no pueden ser null.");
        }
        if (legs == null) {
            throw new IllegalArgumentException("Los tramos del recorrido no pueden ser null.");
        }
        if (stops.isEmpty()) {
            throw new IllegalArgumentException("El recorrido debe tener al menos una parada.");
        }
        for (String stop : stops) {
            if (stop == null || stop.isBlank()) {
                throw new IllegalArgumentException("El recorrido contiene una parada sin nombre.");
            }
        }
        for (TourLeg leg : legs) {
            if (leg == null) {
                throw new IllegalArgumentException("El recorrido contiene un tramo null.");
            }
        }

        stops = List.copyOf(stops);
        legs = List.copyOf(legs);

        if (!stops.get(0).equals(stops.get(stops.size() - 1))) {
            throw new IllegalArgumentException(
                    "El recorrido debe empezar y terminar en la misma parada.");
        }
        if (legs.size() != stops.size() - 1) {
            throw new IllegalArgumentException("Un recorrido de " + stops.size()
                    + " paradas debe tener " + (stops.size() - 1) + " tramos; se recibieron "
                    + legs.size() + ".");
        }
        for (int i = 0; i < legs.size(); i++) {
            TourLeg leg = legs.get(i);
            if (!leg.from().equals(stops.get(i)) || !leg.to().equals(stops.get(i + 1))) {
                throw new IllegalArgumentException("El tramo " + i + " no conecta las paradas "
                        + stops.get(i) + " y " + stops.get(i + 1) + ".");
            }
        }
        for (int i = 1; i < stops.size(); i++) {
            if (stops.get(i).equals(stops.get(i - 1))) {
                throw new IllegalArgumentException(
                        "El recorrido repite la parada " + stops.get(i) + " de forma consecutiva.");
            }
        }

        Set<String> visited = new HashSet<>();
        for (int i = 1; i < stops.size() - 1; i++) {
            String stop = stops.get(i);
            if (stop.equals(stops.get(0))) {
                throw new IllegalArgumentException("El depósito " + stop
                        + " no puede aparecer como destino intermedio.");
            }
            if (!visited.add(stop)) {
                throw new IllegalArgumentException(
                        "El destino " + stop + " aparece más de una vez.");
            }
        }
    }

    /** Suma de los tramos; no se almacena para que no pueda desincronizarse (CA-8). */
    public double totalDistance() {
        double total = 0.0;
        for (TourLeg leg : legs) {
            total += leg.distance();
        }
        return total;
    }
}
