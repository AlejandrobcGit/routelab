package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T03: `TourResult` delega en el recorrido cuando hay solución y explica el rechazo cuando no.
 * `details` se copia para que nadie pueda mutarlo después.
 */
class TourResultTest {

    private static Tour referenceTour() {
        return new Tour(List.of("A", "B", "D", "C", "A"), List.of(
                new TourLeg("A", "B", 10),
                new TourLeg("B", "D", 25),
                new TourLeg("D", "C", 30),
                new TourLeg("C", "A", 15)));
    }

    @Test
    void solved_delegatesTourDistanceAndLegs() {
        TourResult result = TourResult.solved(TourStrategy.BRUTE_FORCE, referenceTour());

        assertAll(
                () -> assertEquals(TourStrategy.BRUTE_FORCE, result.strategy()),
                () -> assertEquals(TourStatus.SOLVED, result.status()),
                () -> assertEquals(referenceTour(), result.tour()),
                () -> assertNull(result.reason()),
                () -> assertTrue(result.details().isEmpty()),
                () -> assertEquals(80.0, result.totalDistance()),
                () -> assertEquals(referenceTour().legs(), result.legs()));
    }

    @Test
    void solved_legsFollowTheStopsInOrder() {
        // RF-5 / CA-8: cada tramo conecta dos paradas consecutivas del recorrido.
        TourResult result = TourResult.solved(TourStrategy.NEAREST_NEIGHBOR_TWO_OPT, referenceTour());
        List<String> stops = result.tour().stops();

        assertAll(
                () -> assertEquals(stops.size() - 1, result.legs().size()),
                () -> assertEquals(stops.subList(0, stops.size() - 1),
                        result.legs().stream().map(TourLeg::from).toList()),
                () -> assertEquals(stops.subList(1, stops.size()),
                        result.legs().stream().map(TourLeg::to).toList()));
    }

    private static Tour overflowingTour() {
        return new Tour(List.of("A", "B", "A"), List.of(
                new TourLeg("A", "B", 1e308),
                new TourLeg("B", "A", 1e308)));
    }

    @Test
    void fromTour_returnsRejected_whenTheTotalOverflows() {
        // CA-11: celdas finitas, pero 1e308 + 1e308 desborda a Infinity.
        TourResult result = TourResult.fromTour(TourStrategy.BRUTE_FORCE, overflowingTour());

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
    void solved_rejectsATourWhoseTotalIsNotFinite() {
        // El invariante SOLVED => total finito se comprueba también al construir el resultado,
        // no solo en fromTour: un SOLVED con Infinity nunca debe poder existir.
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TourResult.solved(TourStrategy.BRUTE_FORCE, overflowingTour())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, TourStatus.SOLVED,
                                overflowingTour(), null, Map.of())));
    }

    @Test
    void rejected_hasNoTourAndExplainsWithDetails() {
        Map<String, Object> details = Map.of("destinations", 11, "limit", 10);

        TourResult result = TourResult.rejected(
                TourStrategy.BRUTE_FORCE, "La fuerza bruta admite como máximo 10 destinos.", details);

        assertAll(
                () -> assertEquals(TourStatus.REJECTED, result.status()),
                () -> assertNull(result.tour()),
                () -> assertEquals("La fuerza bruta admite como máximo 10 destinos.", result.reason()),
                () -> assertEquals(details, result.details()),
                () -> assertEquals(0.0, result.totalDistance()),
                () -> assertTrue(result.legs().isEmpty()));
    }

    @Test
    void rejected_detailsIsAnImmutableSnapshot() {
        Map<String, Object> source = new HashMap<>();
        source.put("destinations", 11);

        TourResult result = TourResult.rejected(TourStrategy.BRUTE_FORCE, "Límite superado.", source);
        source.put("limit", 10);

        assertAll(
                () -> assertEquals(Map.of("destinations", 11), result.details()),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> result.details().put("limit", 10)));
    }

    @Test
    void solved_rejectsNullTourReasonOrDetails() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, TourStatus.SOLVED,
                                null, null, Map.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, TourStatus.SOLVED,
                                referenceTour(), "motivo", Map.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, TourStatus.SOLVED,
                                referenceTour(), null, Map.of("campo", "valor"))));
    }

    @Test
    void rejected_rejectsTourMissingReasonOrEmptyDetails() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, TourStatus.REJECTED,
                                referenceTour(), "motivo", Map.of("campo", "valor"))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, TourStatus.REJECTED,
                                null, "  ", Map.of("campo", "valor"))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, TourStatus.REJECTED,
                                null, "motivo", Map.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TourResult.rejected(TourStrategy.BRUTE_FORCE, "motivo", null)));
    }

    @Test
    void result_rejectsNullStrategyOrStatus() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(null, TourStatus.SOLVED, referenceTour(), null, Map.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TourResult(TourStrategy.BRUTE_FORCE, null,
                                referenceTour(), null, Map.of())));
    }
}
