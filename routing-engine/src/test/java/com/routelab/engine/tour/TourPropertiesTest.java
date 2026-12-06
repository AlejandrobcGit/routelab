package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T12: propiedades transversales de las tres estrategias y precisión decimal (RNF-4, CA-8).
 * Las instancias son pequeñas y sus costes están calculados a mano.
 */
class TourPropertiesTest {

    private static final double TOLERANCE = 1e-9;

    private final BruteForceOptimizer bruteForce = new BruteForceOptimizer();
    private final NearestNeighborOptimizer nearestNeighbor = new NearestNeighborOptimizer();
    private final NearestNeighborTwoOptOptimizer twoOpt = new NearestNeighborTwoOptOptimizer();

    /** Matriz de referencia: A-B 10, A-C 15, A-D 20, B-C 35, B-D 25, C-D 30. */
    private static TourInstance referenceInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 10.0, 15.0, 20.0),
                List.of(10.0, 0.0, 35.0, 25.0),
                List.of(15.0, 35.0, 0.0, 30.0),
                List.of(20.0, 25.0, 30.0, 0.0)));
    }

    /** Matriz de comparación: A-B 6, A-C 2, A-D 1, B-C 9, B-D 7, C-D 5. */
    private static TourInstance comparisonInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 6.0, 2.0, 1.0),
                List.of(6.0, 0.0, 9.0, 7.0),
                List.of(2.0, 9.0, 0.0, 5.0),
                List.of(1.0, 7.0, 5.0, 0.0)));
    }

    /** Matriz decimal: A-B 1.5, A-C 2.25, A-D 3.75, B-C 0.5, B-D 1.25, C-D 2.5. */
    private static TourInstance decimalInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 1.5, 2.25, 3.75),
                List.of(1.5, 0.0, 0.5, 1.25),
                List.of(2.25, 0.5, 0.0, 2.5),
                List.of(3.75, 1.25, 2.5, 0.0)));
    }

    /** Instancia de 8 nodos (depósito + 7 destinos) con todas las distancias 1: cualquier ruta cuesta 8. */
    private static TourInstance eightNodeUniformInstance() {
        int size = 8;
        List<List<Double>> rows = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            List<Double> row = new ArrayList<>();
            for (int j = 0; j < size; j++) {
                row.add(i == j ? 0.0 : 1.0);
            }
            rows.add(row);
        }
        return TourInstance.fromRows("A", List.of("B", "C", "D", "E", "F", "G", "H"), rows);
    }

    /** Instancias de referencia con ≤ 8 nodos para contrastar heurísticas con el óptimo. */
    private static List<TourInstance> smallInstances() {
        return List.of(referenceInstance(), comparisonInstance(), decimalInstance(),
                eightNodeUniformInstance());
    }

    @Test
    void decimalMatrix_matchesTheDocumentedCostForEachStrategy() {
        // RNF-4 / plan.md: fuerza bruta 7.5 (A→B→D→C→A), NN 8.25 (A→B→C→D→A),
        // 2-opt 7.5 (A→B→D→C→A).
        TourResult optimal = bruteForce.optimize(decimalInstance());
        TourResult greedy = nearestNeighbor.optimize(decimalInstance());
        TourResult improved = twoOpt.optimize(decimalInstance());

        assertAll(
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), optimal.tour().stops()),
                () -> assertEquals(7.5, optimal.totalDistance(), TOLERANCE),
                () -> assertEquals(List.of("A", "B", "C", "D", "A"), greedy.tour().stops()),
                () -> assertEquals(8.25, greedy.totalDistance(), TOLERANCE),
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), improved.tour().stops()),
                () -> assertEquals(7.5, improved.totalDistance(), TOLERANCE));
    }

    @Test
    void heuristicsNeverBeatTheOptimumUpToEightNodes() {
        // routing-tests: en instancias de ≤ 8 nodos, coste(heurística) ≥ coste(óptimo).
        for (TourInstance instance : smallInstances()) {
            double optimal = bruteForce.optimize(instance).totalDistance();
            double greedy = nearestNeighbor.optimize(instance).totalDistance();
            double improved = twoOpt.optimize(instance).totalDistance();

            assertTrue(greedy >= optimal - TOLERANCE, "NN mejora al óptimo");
            assertTrue(improved >= optimal - TOLERANCE, "2-opt mejora al óptimo");
        }
    }

    @Test
    void twoOptNeverWorsensTheNearestNeighborRoute() {
        // RNF-1: 2-opt solo aplica movimientos con δ < −EPS, así que no puede empeorar.
        for (TourInstance instance : smallInstances()) {
            double initial = nearestNeighbor.optimize(instance).totalDistance();
            double improved = twoOpt.optimize(instance).totalDistance();

            assertTrue(improved <= initial + TOLERANCE);
        }
    }

    @Test
    void legsSumToTotalDistanceWithToleranceForEveryStrategy() {
        // CA-8 / RNF-4: el detalle de tramos explica el total en las tres estrategias.
        for (TourInstance instance : smallInstances()) {
            for (TourResult result : List.of(
                    bruteForce.optimize(instance),
                    nearestNeighbor.optimize(instance),
                    twoOpt.optimize(instance))) {
                double sum = result.legs().stream().mapToDouble(TourLeg::distance).sum();

                assertEquals(result.totalDistance(), sum, TOLERANCE);
            }
        }
    }
}
