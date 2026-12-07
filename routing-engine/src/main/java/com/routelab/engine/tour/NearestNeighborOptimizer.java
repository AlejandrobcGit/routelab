package com.routelab.engine.tour;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Nearest Neighbor propio: desde el nodo actual elige siempre el destino no visitado más
 * cercano y, en caso de empate, el primero de la lista ordenada por nombre. Ver
 * `docs/algorithms/nearest-neighbor.md`.
 */
public final class NearestNeighborOptimizer implements RouteOptimizer {

    @Override
    public TourStrategy strategy() {
        return TourStrategy.NEAREST_NEIGHBOR;
    }

    @Override
    public TourResult optimize(TourInstance instance) {
        Objects.requireNonNull(instance, "instance");

        String depot = instance.depot();
        List<String> pending = new ArrayList<>(instance.destinations());
        Collections.sort(pending); // orden fijo: en un empate gana el menor nombre (PA-5)

        if (pending.isEmpty()) {
            return TourResult.fromTour(strategy(), new Tour(List.of(depot), List.of()));
        }

        List<String> stops = new ArrayList<>(pending.size() + 2);
        stops.add(depot);
        String current = depot;

        while (!pending.isEmpty()) {
            String chosen = null;
            double bestDistance = Double.POSITIVE_INFINITY;
            for (String candidate : pending) {
                double distance = instance.distance(current, candidate);
                // Estricto: con la lista ordenada, el primero de los empatados es el menor.
                if (distance < bestDistance) {
                    bestDistance = distance;
                    chosen = candidate;
                }
            }
            stops.add(chosen);
            pending.remove(chosen);
            current = chosen;
        }
        stops.add(depot);

        return TourResult.fromTour(strategy(), toTour(instance, stops));
    }

    private static Tour toTour(TourInstance instance, List<String> stops) {
        List<TourLeg> legs = new ArrayList<>(stops.size() - 1);
        for (int i = 0; i < stops.size() - 1; i++) {
            String from = stops.get(i);
            String to = stops.get(i + 1);
            legs.add(new TourLeg(from, to, instance.distance(from, to)));
        }
        return new Tour(stops, legs);
    }
}
