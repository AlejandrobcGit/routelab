package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T06: 2-opt sobre la ruta de Nearest Neighbor, con mejor mejora por pasada, tolerancia
 * `EPS = 1e-9` y desempate lexicográfico (PA-5). Cada caso está calculado a mano.
 */
class NearestNeighborTwoOptOptimizerTest {

    private final NearestNeighborTwoOptOptimizer optimizer = new NearestNeighborTwoOptOptimizer();
    private final NearestNeighborOptimizer nearestNeighbor = new NearestNeighborOptimizer();

    /** Matriz de comparación: A-B 6, A-C 2, A-D 1, B-C 9, B-D 7, C-D 5. */
    private static TourInstance comparisonInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 6.0, 2.0, 1.0),
                List.of(6.0, 0.0, 9.0, 7.0),
                List.of(2.0, 9.0, 0.0, 5.0),
                List.of(1.0, 7.0, 5.0, 0.0)));
    }

    /** Matriz de referencia: A-B 10, A-C 15, A-D 20, B-C 35, B-D 25, C-D 30. */
    private static TourInstance referenceInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 10.0, 15.0, 20.0),
                List.of(10.0, 0.0, 35.0, 25.0),
                List.of(15.0, 35.0, 0.0, 30.0),
                List.of(20.0, 25.0, 30.0, 0.0)));
    }

    /** Matriz decimal: A-B 1.5, A-C 2.25, A-D 3.75, B-C 0.5, B-D 1.25, C-D 2.5. */
    private static TourInstance decimalInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 1.5, 2.25, 3.75),
                List.of(1.5, 0.0, 0.5, 1.25),
                List.of(2.25, 0.5, 0.0, 2.5),
                List.of(3.75, 1.25, 2.5, 0.0)));
    }

    @Test
    void strategyIsNearestNeighborTwoOpt() {
        assertEquals(TourStrategy.NEAREST_NEIGHBOR_TWO_OPT, optimizer.strategy());
    }

    @Test
    void comparisonMatrix_improvesNearestNeighborFromTwentyOneToNineteen() {
        // CA-3: NN da A→D→C→B→A (21); 2-opt aplica (2,3), con δ = −2, y llega a
        // A→D→B→C→A = 1 + 7 + 9 + 2 = 19. El óptimo también es 19.
        TourResult result = optimizer.optimize(comparisonInstance());

        assertAll(
                () -> assertEquals(TourStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A", "D", "B", "C", "A"), result.tour().stops()),
                () -> assertEquals(19.0, result.totalDistance()));
    }

    @Test
    void referenceMatrix_isAlreadyOptimalAndDoesNotChange() {
        // NN da A→B→D→C→A (80) y ningún movimiento mejora con δ < −EPS.
        TourResult result = optimizer.optimize(referenceInstance());

        assertAll(
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), result.tour().stops()),
                () -> assertEquals(80.0, result.totalDistance()));
    }

    @Test
    void decimalMatrix_improvesFromEightyTwoAndAHalfToSevenAndAHalf() {
        // RNF-4: NN da A→B→C→D→A (8.25); el mejor movimiento es (2,3) con δ = −0.75
        // y produce A→B→D→C→A = 1.5 + 1.25 + 2.5 + 2.25 = 7.5.
        TourResult result = optimizer.optimize(decimalInstance());

        assertAll(
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), result.tour().stops()),
                () -> assertEquals(7.5, result.totalDistance()));
    }

    @Test
    void tiedMoves_chooseTheLexicographicallySmallestResultingRoute() {
        // Ruta NN: A→B→C→D→A. Los movimientos (1,2) y (2,3) empatan con δ = −0.5.
        // (1,2) produce A→C→B→D→A; (2,3) produce A→B→D→C→A, que es menor en la posición 1.
        TourInstance instance = TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 3.5, 4.0, 5.5),
                List.of(3.5, 0.0, 1.0, 2.0),
                List.of(4.0, 1.0, 0.0, 3.0),
                List.of(5.5, 2.0, 3.0, 0.0)));

        TourResult result = optimizer.optimize(instance);

        assertAll(
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), result.tour().stops()),
                () -> assertEquals(12.5, result.totalDistance()));
    }

    /** Contraejemplo de two-opt §6: NN y 2-opt se quedan en 10; el óptimo real es 9. */
    private static TourInstance localOptimumInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D", "E"), List.of(
                List.of(0.0, 3.0, 1.0, 3.0, 3.0),
                List.of(3.0, 0.0, 1.0, 2.0, 2.0),
                List.of(1.0, 1.0, 0.0, 3.0, 1.0),
                List.of(3.0, 2.0, 3.0, 0.0, 3.0),
                List.of(3.0, 2.0, 1.0, 3.0, 0.0)));
    }

    @Test
    void localOptimum_stopsAtTenWhileTheRealOptimumIsNine() {
        // CA-3 / two-opt §6: desde A→C→B→D→E→A (10) ninguna inversión mejora con δ < −EPS.
        // La fuerza bruta demuestra que el óptimo es 9 en A→C→E→B→D→A.
        TourResult heuristic = optimizer.optimize(localOptimumInstance());
        TourResult optimal = new BruteForceOptimizer().optimize(localOptimumInstance());

        assertAll(
                () -> assertEquals(List.of("A", "C", "B", "D", "E", "A"),
                        heuristic.tour().stops()),
                () -> assertEquals(10.0, heuristic.totalDistance()),
                () -> assertEquals(9.0, optimal.totalDistance()));
    }

    @Test
    void neverWorsensTheNearestNeighborRoute() {
        // RNF-1 / doc §7: 2-opt solo aplica movimientos con δ < −EPS.
        for (TourInstance instance : List.of(comparisonInstance(), referenceInstance(), decimalInstance())) {
            TourResult initial = nearestNeighbor.optimize(instance);
            TourResult improved = optimizer.optimize(instance);

            assertTrue(improved.totalDistance() <= initial.totalDistance() + 1e-9);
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
        // CA-10: A→B→A con 10 + 10 = 20; no hay tramo interior que invertir.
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
        // CA-7: mejor mejora y desempate fijo hacen determinista el resultado.
        TourResult first = optimizer.optimize(comparisonInstance());
        TourResult second = optimizer.optimize(comparisonInstance());

        assertAll(
                () -> assertEquals(first.tour().stops(), second.tour().stops()),
                () -> assertEquals(first.totalDistance(), second.totalDistance()));
    }
}
