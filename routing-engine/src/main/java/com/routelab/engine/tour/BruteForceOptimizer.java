package com.routelab.engine.tour;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Fuerza bruta para el TSP: enumera las permutaciones de los destinos en orden lexicográfico
 * con `next_permutation` y conserva la primera que mejora estrictamente el coste, con
 * tolerancia {@code EPS} para los empates por redondeo. Ver `docs/algorithms/brute-force-tsp.md`.
 */
public final class BruteForceOptimizer implements RouteOptimizer {

    /** Límite de la fase; por encima se devuelve un rechazo explicativo (RF-3, PA-3). */
    public static final int MAX_DESTINATIONS = 10;

    /** Tolerancia de comparación: las distancias son `double` (RNF-4). */
    private static final double EPS = 1e-9;

    @Override
    public TourStrategy strategy() {
        return TourStrategy.BRUTE_FORCE;
    }

    @Override
    public TourResult optimize(TourInstance instance) {
        Objects.requireNonNull(instance, "instance");

        List<String> destinations = new ArrayList<>(instance.destinations());
        Collections.sort(destinations); // String.compareTo: determinista y sensible a mayúsculas

        int count = destinations.size();
        if (count > MAX_DESTINATIONS) {
            return TourResult.rejected(strategy(),
                    "La fuerza bruta admite como máximo " + MAX_DESTINATIONS
                            + " destinos; se recibieron " + count + ".",
                    Map.of("destinations", count, "limit", MAX_DESTINATIONS));
        }
        if (count == 0) {
            return TourResult.fromTour(strategy(),
                    new Tour(List.of(instance.depot()), List.of()));
        }

        String depot = instance.depot();
        List<String> bestStops = null;
        double bestCost = Double.POSITIVE_INFINITY;

        do {
            double cost = cost(instance, depot, destinations);
            // El primer candidato se acepta siempre, aunque su coste sea Infinity, para que un
            // desbordamiento acabe en un rechazo explicable y no en un recorrido nulo (CA-11).
            // Mejora estricta con tolerancia: en un empate se conserva el primero, que es el
            // lexicográficamente menor porque next_permutation enumera en ese orden (PA-5).
            if (bestStops == null || cost < bestCost - EPS) {
                bestCost = cost;
                bestStops = stopsFor(depot, destinations);
            }
        } while (nextPermutation(destinations));

        return TourResult.fromTour(strategy(), toTour(instance, bestStops));
    }

    private static double cost(TourInstance instance, String depot, List<String> order) {
        double total = 0.0;
        String previous = depot;
        for (String next : order) {
            total += instance.distance(previous, next);
            previous = next;
        }
        return total + instance.distance(previous, depot);
    }

    private static List<String> stopsFor(String depot, List<String> order) {
        List<String> stops = new ArrayList<>(order.size() + 2);
        stops.add(depot);
        stops.addAll(order);
        stops.add(depot);
        return stops;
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

    /** Siguiente permutación lexicográfica in situ; {@code false} tras la última. */
    private static boolean nextPermutation(List<String> values) {
        int pivot = values.size() - 2;
        while (pivot >= 0 && values.get(pivot).compareTo(values.get(pivot + 1)) >= 0) {
            pivot--;
        }
        if (pivot < 0) {
            return false;
        }
        int successor = values.size() - 1;
        while (values.get(successor).compareTo(values.get(pivot)) <= 0) {
            successor--;
        }
        Collections.swap(values, pivot, successor);
        Collections.reverse(values.subList(pivot + 1, values.size()));
        return true;
    }
}
