package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T04: fuerza bruta con `next_permutation` lexicográfico (CA-1, CA-3), límite de 10 destinos
 * (CA-5) y recorridos triviales (CA-10). Cada caso está calculado a mano.
 */
class BruteForceOptimizerTest {

    private final BruteForceOptimizer optimizer = new BruteForceOptimizer();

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

    /** Instancia con `count` destinos y todas las distancias 1 salvo la diagonal. */
    private static TourInstance uniformInstance(int count) {
        List<String> destinations = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            destinations.add("D" + i);
        }
        int size = count + 1;
        double[][] matrix = new double[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                matrix[i][j] = i == j ? 0.0 : 1.0;
            }
        }
        List<List<Double>> rows = new ArrayList<>();
        for (double[] row : matrix) {
            List<Double> cells = new ArrayList<>();
            for (double value : row) {
                cells.add(value);
            }
            rows.add(cells);
        }
        return TourInstance.fromRows("A", destinations, rows);
    }

    @Test
    void strategyIsBruteForce() {
        assertEquals(TourStrategy.BRUTE_FORCE, optimizer.strategy());
    }

    @Test
    void referenceMatrix_returnsLexicographicallySmallestOptimum() {
        // CA-1: los óptimos son A→B→D→C→A y su inverso A→C→D→B→A, ambos 80.
        // La mejora estricta conserva el primero en orden lexicográfico.
        TourResult result = optimizer.optimize(referenceInstance());

        assertAll(
                () -> assertEquals(TourStatus.SOLVED, result.status()),
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), result.tour().stops()),
                () -> assertEquals(80.0, result.totalDistance()),
                () -> assertNull(result.reason()),
                () -> assertTrue(result.details().isEmpty()));
    }

    @Test
    void comparisonMatrix_returnsNineteenInLexicographicOrder() {
        // CA-3: A→C→B→D→A = 2 + 9 + 7 + 1 = 19; su inverso A→D→B→C→A también suma 19.
        TourResult result = optimizer.optimize(comparisonInstance());

        assertAll(
                () -> assertEquals(List.of("A", "C", "B", "D", "A"), result.tour().stops()),
                () -> assertEquals(19.0, result.totalDistance()));
    }

    @Test
    void fourDestinations_returnTheLexicographicallySmallestOptimum() {
        // Contraejemplo de docs/algorithms/brute-force-tsp.md §6: A-B 12, A-C 2, A-D 20,
        // A-E 8, B-C 4, B-D 13, B-E 6, C-D 1, C-E 20, D-E 9. Varias rutas suman 30;
        // la primera en orden lexicográfico es A→B→E→D→C→A (12+6+9+1+2).
        List<List<Double>> rows = List.of(
                List.of(0.0, 12.0, 2.0, 20.0, 8.0),
                List.of(12.0, 0.0, 4.0, 13.0, 6.0),
                List.of(2.0, 4.0, 0.0, 1.0, 20.0),
                List.of(20.0, 13.0, 1.0, 0.0, 9.0),
                List.of(8.0, 6.0, 20.0, 9.0, 0.0));

        TourResult result = optimizer.optimize(
                TourInstance.fromRows("A", List.of("B", "C", "D", "E"), rows));

        assertAll(
                () -> assertEquals(List.of("A", "B", "E", "D", "C", "A"), result.tour().stops()),
                () -> assertEquals(30.0, result.totalDistance()));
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
    void elevenDestinations_areRejectedWithTheLimit() {
        // CA-5: la instancia es válida; la fuerza bruta se rechaza de forma explicativa.
        TourResult result = optimizer.optimize(uniformInstance(11));

        assertAll(
                () -> assertEquals(TourStatus.REJECTED, result.status()),
                () -> assertTrue(result.tour() == null),
                () -> assertEquals(Map.of("destinations", 11, "limit", 10), result.details()),
                () -> assertTrue(result.reason() != null && !result.reason().isBlank()),
                () -> assertEquals(0.0, result.totalDistance()),
                () -> assertTrue(result.legs().isEmpty()));
    }

    @Test
    void tenDestinations_areStillSolved() {
        // CA-5: 10 destinos es el límite permitido; cualquier ruta uniforme cuesta 11.
        TourResult result = optimizer.optimize(uniformInstance(10));

        assertAll(
                () -> assertEquals(TourStatus.SOLVED, result.status()),
                () -> assertEquals(12, result.tour().stops().size()),
                () -> assertEquals(11.0, result.totalDistance()));
    }

    @Test
    void legsSumToTotalDistance() {
        // CA-8: el detalle de tramos explica el total.
        TourResult result = optimizer.optimize(referenceInstance());

        double sum = result.legs().stream().mapToDouble(TourLeg::distance).sum();

        assertEquals(result.totalDistance(), sum, 1e-9);
    }

    @Test
    void twoRunsReturnTheSameRouteAndDistance() {
        // CA-7: el orden lexicográfico hace determinista la enumeración.
        TourResult first = optimizer.optimize(referenceInstance());
        TourResult second = optimizer.optimize(referenceInstance());

        assertAll(
                () -> assertEquals(first.tour().stops(), second.tour().stops()),
                () -> assertEquals(first.totalDistance(), second.totalDistance()));
    }
}
