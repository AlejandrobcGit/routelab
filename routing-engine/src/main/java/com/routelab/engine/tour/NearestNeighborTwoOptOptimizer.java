package com.routelab.engine.tour;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 2-opt sobre la ruta de Nearest Neighbor: en cada pasada aplica el movimiento con mayor
 * ganancia ({@code δ < −EPS}), desempatando por la ruta lexicográficamente menor y sin
 * materializar cada candidata. Ver `docs/algorithms/two-opt.md`.
 */
public final class NearestNeighborTwoOptOptimizer implements RouteOptimizer {

    /** Tolerancia de comparación: las distancias son `double` (RNF-4). */
    private static final double EPS = 1e-9;

    private final NearestNeighborOptimizer nearestNeighbor = new NearestNeighborOptimizer();

    @Override
    public TourStrategy strategy() {
        return TourStrategy.NEAREST_NEIGHBOR_TWO_OPT;
    }

    @Override
    public TourResult optimize(TourInstance instance) {
        Objects.requireNonNull(instance, "instance");

        TourResult initialResult = nearestNeighbor.optimize(instance);
        if (initialResult.status() == TourStatus.REJECTED) {
            // Si la ruta inicial no es representable, 2-opt tampoco puede comparar ganancias
            // de forma fiable: se propaga el rechazo explicable (CA-11).
            return TourResult.rejected(strategy(), initialResult.reason(),
                    initialResult.details());
        }
        Tour initial = initialResult.tour();
        List<String> initialStops = initial.stops();
        List<String> route = new ArrayList<>(initialStops.subList(0, initialStops.size() - 1));
        int size = route.size();

        // Sin destinos (m = 1), uno (m = 2) o dos (m = 3) no hay tramo interior que invertir.
        if (size <= 3) {
            return TourResult.fromTour(strategy(), initial);
        }

        boolean improved = true;
        while (improved) {
            double bestDelta = 0.0;
            int bestI = -1;
            int bestK = -1;

            for (int i = 1; i <= size - 2; i++) {
                for (int k = i + 1; k <= size - 1; k++) {
                    int next = (k + 1) % size;
                    // Matriz simétrica: invertir t[i..k] solo cambia estas dos aristas.
                    double delta = instance.distance(route.get(i - 1), route.get(k))
                            + instance.distance(route.get(i), route.get(next))
                            - instance.distance(route.get(i - 1), route.get(i))
                            - instance.distance(route.get(k), route.get(next));

                    if (delta >= -EPS) {
                        continue; // no es una mejora significativa
                    }
                    if (delta < bestDelta - EPS) {
                        bestDelta = delta;
                        bestI = i;
                        bestK = k;
                    } else if (Math.abs(delta - bestDelta) <= EPS
                            && isLexicographicallySmaller(route, i, k, bestI, bestK)) {
                        bestI = i;
                        bestK = k;
                    }
                }
            }

            improved = bestI >= 0;
            if (improved) {
                Collections.reverse(route.subList(bestI, bestK + 1));
            }
        }

        List<String> stops = new ArrayList<>(route.size() + 1);
        stops.addAll(route);
        stops.add(instance.depot());
        return TourResult.fromTour(strategy(), toTour(instance, stops));
    }

    /** Compara las rutas resultantes de invertir (i,k) y (bestI,bestK) sin copiarlas. */
    private static boolean isLexicographicallySmaller(List<String> route, int i, int k,
                                                      int bestI, int bestK) {
        for (int position = 0; position < route.size(); position++) {
            int comparison = valueAfterReverse(route, position, i, k)
                    .compareTo(valueAfterReverse(route, position, bestI, bestK));
            if (comparison != 0) {
                return comparison < 0;
            }
        }
        return false; // ambas inversiones producen la misma ruta
    }

    private static String valueAfterReverse(List<String> route, int position, int from, int to) {
        if (position < from || position > to) {
            return route.get(position);
        }
        return route.get(from + to - position);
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
