package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T05: Nearest Neighbor elige siempre el destino no visitado más cercano y rompe los empates
 * por nombre (PA-5). Cada caso está calculado a mano.
 */
class NearestNeighborOptimizerTest {

    private final NearestNeighborOptimizer optimizer = new NearestNeighborOptimizer();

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

    @Test
    void strategyIsNearestNeighbor() {
        assertEquals(TourStrategy.NEAREST_NEIGHBOR, optimizer.strategy());
    }

    @Test
    void referenceMatrix_matchesTheOptimum() {
        // CA-2: A→B (10) → D (25) → C (30) → A (15) = 80.
        TourResult result = optimizer.optimize(referenceInstance());

        assertAll(
                () -> assertEquals(TourStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), result.tour().stops()),
                () -> assertEquals(80.0, result.totalDistance()),
                () -> assertNull(result.reason()),
                () -> assertTrue(result.details().isEmpty()));
    }

    @Test
    void comparisonMatrix_isTwoUnitsAboveTheOptimum() {
        // CA-3: A→D (1) → C (5) → B (9) → A (6) = 21; el óptimo es 19.
        TourResult result = optimizer.optimize(comparisonInstance());

        assertAll(
                () -> assertEquals(List.of("A", "D", "C", "B", "A"), result.tour().stops()),
                () -> assertEquals(21.0, result.totalDistance()));
    }

    @Test
    void tiesAreBrokenByLexicographicName() {
        // A-B 1 y A-C 1: el primero en la lista ordenada es B, así que gana B (PA-5).
        TourInstance instance = TourInstance.fromRows("A", List.of("C", "B"), List.of(
                List.of(0.0, 1.0, 1.0),
                List.of(1.0, 0.0, 5.0),
                List.of(1.0, 5.0, 0.0)));

        TourResult result = optimizer.optimize(instance);

        assertAll(
                () -> assertEquals(List.of("A", "B", "C", "A"), result.tour().stops()),
                () -> assertEquals(7.0, result.totalDistance()));
    }

    @Test
    void decimalMatrix_returnsTheDocumentedRoute() {
        // RNF-4: A→B (1.5) → C (0.5) → D (2.5) → A (3.75) = 8.25.
        TourInstance instance = TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 1.5, 2.25, 3.75),
                List.of(1.5, 0.0, 0.5, 1.25),
                List.of(2.25, 0.5, 0.0, 2.5),
                List.of(3.75, 1.25, 2.5, 0.0)));

        TourResult result = optimizer.optimize(instance);

        assertAll(
                () -> assertEquals(List.of("A", "B", "C", "D", "A"), result.tour().stops()),
                () -> assertEquals(8.25, result.totalDistance()));
    }

    /** Contraejemplo de dos-opt §6: NN se queda en 10 y el óptimo es 9. */
    private static TourInstance localOptimumInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D", "E"), List.of(
                List.of(0.0, 3.0, 1.0, 3.0, 3.0),
                List.of(3.0, 0.0, 1.0, 2.0, 2.0),
                List.of(1.0, 1.0, 0.0, 3.0, 1.0),
                List.of(3.0, 2.0, 3.0, 0.0, 3.0),
                List.of(3.0, 2.0, 1.0, 3.0, 0.0)));
    }

    @Test
    void neverBeatsTheOptimumOnSmallInstances() {
        // routing-tests: en instancias de <= 8 nodos, coste(NN) >= coste(óptimo).
        BruteForceOptimizer bruteForce = new BruteForceOptimizer();

        for (TourInstance instance : List.of(referenceInstance(), comparisonInstance(),
                localOptimumInstance())) {
            TourResult heuristic = optimizer.optimize(instance);
            TourResult optimal = bruteForce.optimize(instance);

            assertTrue(heuristic.totalDistance() >= optimal.totalDistance() - 1e-9);
        }
    }

    @Test
    void withoutDestinations_returnsOnlyTheDepot() {
        // CA-10: [A], sin tramos y distancia 0.
        TourResult result = optimizer.optimize(
                TourInstance.fromRows("A", List.of(), List.of(List.of(0.0))));

        assertAll(
                () -> assertEquals(TourStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A"), result.tour().stops()),
                () -> assertTrue(result.legs().isEmpty()),
                () -> assertEquals(0.0, result.totalDistance()));
    }

    @Test
    void withOneDestination_goesAndReturns() {
        // CA-10: A→B→A con 10 + 10 = 20.
        TourResult result = optimizer.optimize(TourInstance.fromRows("A", List.of("B"), List.of(
                List.of(0.0, 10.0),
                List.of(10.0, 0.0))));

        assertAll(
                () -> assertEquals(List.of("A", "B", "A"), result.tour().stops()),
                () -> assertEquals(2, result.legs().size()),
                () -> assertEquals(20.0, result.totalDistance()));
    }

    @Test
    void legsSumToTotalDistance() {
        // CA-8: el detalle de tramos explica el total.
        TourResult result = optimizer.optimize(comparisonInstance());

        double sum = result.legs().stream().mapToDouble(TourLeg::distance).sum();

        assertEquals(result.totalDistance(), sum, 1e-9);
    }

    @Test
    void twoRunsReturnTheSameRouteAndDistance() {
        // CA-7: la lista ordenada y la comparación estricta hacen determinista el resultado.
        TourResult first = optimizer.optimize(comparisonInstance());
        TourResult second = optimizer.optimize(comparisonInstance());

        assertAll(
                () -> assertEquals(first.tour().stops(), second.tour().stops()),
                () -> assertEquals(first.totalDistance(), second.totalDistance()));
    }
}
