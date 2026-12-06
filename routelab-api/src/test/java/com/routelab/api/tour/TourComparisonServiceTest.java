package com.routelab.api.tour;

import com.routelab.engine.tour.RouteOptimizer;
import com.routelab.engine.tour.Tour;
import com.routelab.engine.tour.TourInstance;
import com.routelab.engine.tour.TourLeg;
import com.routelab.engine.tour.TourResult;
import com.routelab.engine.tour.TourStatus;
import com.routelab.engine.tour.TourStrategy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T16: el comparador ejecuta las tres estrategias en orden fijo sobre la misma instancia,
 * cronometra cada llamada y redondea a microsegundos (RF-2, RNF-3, RNF-4).
 */
class TourComparisonServiceTest {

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

    /** Instancia válida de 11 destinos (12 nodos) con todas las distancias 1. */
    private static TourInstance elevenDestinationsInstance() {
        int size = 12;
        List<List<Double>> rows = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            List<Double> row = new ArrayList<>();
            for (int j = 0; j < size; j++) {
                row.add(i == j ? 0.0 : 1.0);
            }
            rows.add(row);
        }
        return TourInstance.fromRows("A",
                List.of("B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"), rows);
    }

    @Test
    void compare_runsTheThreeStrategiesInOrderOnTheSameInstance() {
        // RNF-3: una sola instancia y orden fijo BRUTE_FORCE → NEAREST_NEIGHBOR → TWO_OPT.
        TourInstance instance = referenceInstance();
        Tour tour = new Tour(List.of("A", "B", "A"),
                List.of(new TourLeg("A", "B", 10.0), new TourLeg("B", "A", 10.0)));
        RecordingOptimizer first = new RecordingOptimizer(TourStrategy.BRUTE_FORCE,
                TourResult.solved(TourStrategy.BRUTE_FORCE, tour));
        RecordingOptimizer second = new RecordingOptimizer(TourStrategy.NEAREST_NEIGHBOR,
                TourResult.solved(TourStrategy.NEAREST_NEIGHBOR, tour));
        RecordingOptimizer third = new RecordingOptimizer(TourStrategy.NEAREST_NEIGHBOR_TWO_OPT,
                TourResult.solved(TourStrategy.NEAREST_NEIGHBOR_TWO_OPT, tour));

        TourResponse response = new TourComparisonService(List.of(first, second, third))
                .compare(instance);

        assertAll(
                () -> assertSame(instance, first.received.get(0)),
                () -> assertSame(instance, second.received.get(0)),
                () -> assertSame(instance, third.received.get(0)),
                () -> assertEquals("A", response.depot()),
                () -> assertEquals(3, response.results().size()),
                () -> assertEquals(List.of(TourStrategy.BRUTE_FORCE, TourStrategy.NEAREST_NEIGHBOR,
                                TourStrategy.NEAREST_NEIGHBOR_TWO_OPT),
                        response.results().stream().map(TourResultResponse::strategy).toList()));
    }

    @Test
    void roundMillis_keepsThreeDecimals() {
        // RNF-4: microsegundos; el tiempo se informa con 3 decimales de milisegundo.
        assertAll(
                () -> assertEquals(0.123, TourComparisonService.roundMillis(0.123456)),
                () -> assertEquals(1.235, TourComparisonService.roundMillis(1.23456)),
                () -> assertEquals(3.0, TourComparisonService.roundMillis(2.9996)),
                () -> assertEquals(0.0, TourComparisonService.roundMillis(0.0004)));
    }

    @Test
    void compare_reportsFiniteNonNegativeElapsedRoundedToMicroseconds() {
        // RNF-4 / PA-6: el tiempo es orientativo, pero siempre finito, >= 0 y con 3 decimales.
        TourResponse response = new TourComparisonService().compare(referenceInstance());

        for (TourResultResponse result : response.results()) {
            double elapsed = result.elapsedMillis();
            assertTrue(Double.isFinite(elapsed) && elapsed >= 0.0, Double.toString(elapsed));
            assertEquals(TourComparisonService.roundMillis(elapsed), elapsed, 0.0);
        }
    }

    @Test
    void compare_keepsTheRejectedBruteForceRowAndSolvesTheHeuristics() {
        // CA-5 / PA-4: con 11 destinos solo la fuerza bruta se rechaza; las heurísticas responden.
        TourResponse response = new TourComparisonService().compare(elevenDestinationsInstance());

        assertAll(
                () -> assertEquals(3, response.results().size()),
                () -> assertEquals(TourStatus.REJECTED, response.results().get(0).status()),
                () -> assertEquals(11, response.results().get(0).details().get("destinations")),
                () -> assertEquals(10, response.results().get(0).details().get("limit")),
                () -> assertEquals(TourStatus.SOLVED, response.results().get(1).status()),
                () -> assertEquals(TourStatus.SOLVED, response.results().get(2).status()));
    }

    @Test
    void compare_preservesDecimalDistancesAndLegsSumToTheTotal() {
        // RNF-4: fuerza bruta 7.5, NN 8.25 y 2-opt 7.5; la suma de tramos explica cada total.
        TourResponse response = new TourComparisonService().compare(decimalInstance());

        assertAll(
                () -> assertEquals(7.5, response.results().get(0).totalDistance(), 1e-9),
                () -> assertEquals(8.25, response.results().get(1).totalDistance(), 1e-9),
                () -> assertEquals(7.5, response.results().get(2).totalDistance(), 1e-9),
                () -> assertEquals(response.results().get(0).totalDistance(),
                        sumLegs(response.results().get(0)), 1e-9),
                () -> assertEquals(response.results().get(1).totalDistance(),
                        sumLegs(response.results().get(1)), 1e-9),
                () -> assertEquals(response.results().get(2).totalDistance(),
                        sumLegs(response.results().get(2)), 1e-9));
    }

    private static double sumLegs(TourResultResponse result) {
        return result.legs().stream().mapToDouble(TourLegResponse::distance).sum();
    }

    /** Optimizador de prueba que registra la instancia recibida y devuelve un resultado fijo. */
    private static final class RecordingOptimizer implements RouteOptimizer {

        private final TourStrategy strategy;
        private final TourResult result;
        private final List<TourInstance> received = new ArrayList<>();

        private RecordingOptimizer(TourStrategy strategy, TourResult result) {
            this.strategy = strategy;
            this.result = result;
        }

        @Override
        public TourStrategy strategy() {
            return strategy;
        }

        @Override
        public TourResult optimize(TourInstance instance) {
            received.add(instance);
            return result;
        }
    }
}
