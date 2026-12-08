package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T29 / CA-11: una instancia válida (todas las celdas finitas) puede desbordar al sumar los
 * tramos. La estrategia afectada debe devolver un rechazo explicable, no lanzar una excepción
 * ni producir `Infinity`.
 */
class TourOverflowTest {

    private static final double HUGE = 1e308;

    private final BruteForceOptimizer bruteForce = new BruteForceOptimizer();
    private final NearestNeighborOptimizer nearestNeighbor = new NearestNeighborOptimizer();
    private final NearestNeighborTwoOptOptimizer twoOpt = new NearestNeighborTwoOptOptimizer();

    /** A→B→C→A suma 3 × 1e308 = Infinity; las celdas siguen siendo finitas (RF-1). */
    private static TourInstance overflowingInstance() {
        return TourInstance.fromRows("A", List.of("B", "C"), List.of(
                List.of(0.0, HUGE, HUGE),
                List.of(HUGE, 0.0, HUGE),
                List.of(HUGE, HUGE, 0.0)));
    }

    /** Un solo tramo de 1e308 y el resto 0: el total es finito y debe resolverse. */
    private static TourInstance finiteHugeInstance() {
        return TourInstance.fromRows("A", List.of("B", "C"), List.of(
                List.of(0.0, HUGE, 0.0),
                List.of(HUGE, 0.0, 0.0),
                List.of(0.0, 0.0, 0.0)));
    }

    /**
     * NN elige A-B-C-D-A (0 + 0 + 1e308 + 1e308 = Infinity); la fuerza bruta encuentra
     * A-B-D-C-A (0 + 10 + 1e308 + 0 = 1e308, finito).
     */
    private static TourInstance mixedInstance() {
        return TourInstance.fromRows("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 0.0, 0.0, HUGE),
                List.of(0.0, 0.0, 0.0, 10.0),
                List.of(0.0, 0.0, 0.0, HUGE),
                List.of(HUGE, 10.0, HUGE, 0.0)));
    }

    private static void assertOverflowRejected(TourResult result) {
        assertAll(
                () -> assertEquals(TourStatus.REJECTED, result.status()),
                () -> assertNull(result.tour()),
                () -> assertEquals(0.0, result.totalDistance()),
                () -> assertTrue(result.legs().isEmpty()),
                () -> assertTrue(result.reason().contains("no es representable"),
                        result.reason()),
                () -> assertEquals(Map.of("total", "Infinity", "limit", Double.MAX_VALUE),
                        result.details()));
    }

    @Test
    void bruteForce_returnsRejected_whenEveryTotalOverflows() {
        // Sin el primer candidato aceptado siempre, bestStops quedaría null y el motor
        // lanzaría una excepción en lugar de explicar el desbordamiento.
        assertOverflowRejected(bruteForce.optimize(overflowingInstance()));
    }

    @Test
    void nearestNeighbor_returnsRejected_whenTotalOverflows() {
        assertOverflowRejected(nearestNeighbor.optimize(overflowingInstance()));
    }

    @Test
    void twoOpt_returnsRejected_whenTheInitialRouteOverflows() {
        // 2-opt parte de Nearest Neighbor; si esa ruta ya desborda, propaga el rechazo.
        assertOverflowRejected(twoOpt.optimize(overflowingInstance()));
    }

    @Test
    void allStrategies_solve_whenOneHugeEdgeLeavesTheTotalFinite() {
        // A→B→C→A = 1e308 + 0 + 0 = 1e308; A→C→B→A = 0 + 0 + 1e308 = 1e308.
        List<RouteOptimizer> optimizers = List.of(bruteForce, nearestNeighbor, twoOpt);

        for (RouteOptimizer optimizer : optimizers) {
            TourResult result = optimizer.optimize(finiteHugeInstance());
            assertAll(
                    () -> assertEquals(optimizer.strategy(), result.strategy()),
                    () -> assertEquals(TourStatus.SOLVED, result.status()),
                    () -> assertTrue(Double.isFinite(result.totalDistance())),
                    () -> assertEquals(HUGE, result.totalDistance()),
                    () -> assertEquals(result.totalDistance(), result.legs().stream()
                            .mapToDouble(TourLeg::distance).sum()));
        }
    }

    @Test
    void mixedInstance_solvesBruteForceAndRejectsOnlyTheHeuristicsWhoseRouteOverflows() {
        // CA-11: la fila afectada se rechaza y las demás siguen disponibles.
        TourResult bruteForceResult = bruteForce.optimize(mixedInstance());

        assertAll(
                () -> assertEquals(TourStatus.SOLVED, bruteForceResult.status()),
                () -> assertEquals(HUGE, bruteForceResult.totalDistance()),
                () -> assertTrue(Double.isFinite(bruteForceResult.totalDistance())),
                () -> assertEquals(List.of("A", "B", "D", "C", "A"),
                        bruteForceResult.tour().stops()),
                () -> assertEquals(bruteForceResult.totalDistance(),
                        bruteForceResult.legs().stream()
                                .mapToDouble(TourLeg::distance).sum()),
                () -> assertOverflowRejected(nearestNeighbor.optimize(mixedInstance())),
                () -> assertOverflowRejected(twoOpt.optimize(mixedInstance())));
    }
}
