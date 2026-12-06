package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T03: invariantes estructurales del recorrido (CA-4) y distancia derivada de los tramos (CA-8).
 */
class TourTest {

    private static Tour referenceTour() {
        // Matriz de referencia: 10 + 25 + 30 + 15 = 80 (CA-8).
        return new Tour(List.of("A", "B", "D", "C", "A"), List.of(
                new TourLeg("A", "B", 10),
                new TourLeg("B", "D", 25),
                new TourLeg("D", "C", 30),
                new TourLeg("C", "A", 15)));
    }

    @Test
    void tour_withZeroDestinations_hasNoLegsAndZeroDistance() {
        // CA-10: sin destinos, el recorrido es [A] y no hay tramos.
        Tour tour = new Tour(List.of("A"), List.of());

        assertAll(
                () -> assertEquals(List.of("A"), tour.stops()),
                () -> assertEquals(List.of(), tour.legs()),
                () -> assertEquals(0.0, tour.totalDistance()));
    }

    @Test
    void tour_withOneDestination_goesAndReturns() {
        // CA-10: A -> B -> A con 2 x 10 = 20.
        Tour tour = new Tour(List.of("A", "B", "A"), List.of(
                new TourLeg("A", "B", 10),
                new TourLeg("B", "A", 10)));

        assertAll(
                () -> assertEquals(List.of("A", "B", "A"), tour.stops()),
                () -> assertEquals(2, tour.legs().size()),
                () -> assertEquals(20.0, tour.totalDistance()));
    }

    @Test
    void totalDistance_isTheSumOfLegs() {
        // CA-8: 10 + 25 + 30 + 15 = 80; no se almacena, se deriva.
        Tour tour = referenceTour();

        assertAll(
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), tour.stops()),
                () -> assertEquals(80.0, tour.totalDistance()));
    }

    @Test
    void tour_startsAndEndsAtDepotAndVisitsEachDestinationOnce() {
        // CA-4: la ruta de referencia empieza y acaba en A y contiene B, C y D una sola vez.
        List<String> stops = referenceTour().stops();
        List<String> interior = stops.subList(1, stops.size() - 1);

        assertAll(
                () -> assertEquals("A", stops.get(0)),
                () -> assertEquals(stops.get(0), stops.get(stops.size() - 1)),
                () -> assertEquals(3, interior.size()),
                () -> assertEquals(Set.of("B", "C", "D"), Set.copyOf(interior)));
    }

    @Test
    void totalDistance_matchesSumOfDecimalLegsWithinTolerance() {
        // CA-8 / RNF-4: 1.5 + 2.25 + 3.75 + 0.5 = 8.0, comparado con tolerancia 1e-9.
        Tour tour = new Tour(List.of("A", "B", "C", "D", "A"), List.of(
                new TourLeg("A", "B", 1.5),
                new TourLeg("B", "C", 2.25),
                new TourLeg("C", "D", 3.75),
                new TourLeg("D", "A", 0.5)));
        double sum = tour.legs().stream().mapToDouble(TourLeg::distance).sum();

        assertAll(
                () -> assertEquals(8.0, tour.totalDistance()),
                () -> assertEquals(sum, tour.totalDistance(), 1e-9));
    }

    @Test
    void tour_rejectsNullOrEmptyStopsAndNullLegs() {
        List<TourLeg> legsWithNull = new ArrayList<>();
        legsWithNull.add(null);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Tour(null, List.of())),
                () -> assertThrows(IllegalArgumentException.class, () -> new Tour(List.of(), List.of())),
                () -> assertThrows(IllegalArgumentException.class, () -> new Tour(List.of("A"), null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Tour(List.of("A"), legsWithNull)));
    }

    @Test
    void tour_rejectsRouteThatDoesNotReturnToTheDepot() {
        assertThrows(IllegalArgumentException.class, () -> new Tour(
                List.of("A", "B"), List.of(new TourLeg("A", "B", 10))));
    }

    @Test
    void tour_rejectsLegCountMismatch() {
        // [A, B, A] necesita 2 tramos; solo hay 1.
        assertThrows(IllegalArgumentException.class, () -> new Tour(
                List.of("A", "B", "A"), List.of(new TourLeg("A", "B", 10))));
    }

    @Test
    void tour_rejectsLegThatDoesNotMatchConsecutiveStops() {
        assertThrows(IllegalArgumentException.class, () -> new Tour(
                List.of("A", "B", "A"),
                List.of(new TourLeg("A", "B", 10), new TourLeg("C", "A", 10))));
    }

    @Test
    void tour_rejectsRepeatedInteriorStop() {
        // B aparece dos veces como destino.
        assertThrows(IllegalArgumentException.class, () -> new Tour(
                List.of("A", "B", "C", "B", "A"),
                List.of(new TourLeg("A", "B", 1), new TourLeg("B", "C", 1),
                        new TourLeg("C", "B", 1), new TourLeg("B", "A", 1))));
    }

    @Test
    void tour_rejectsDepotAsInteriorStop() {
        // A (el depósito) no puede aparecer como destino intermedio.
        assertThrows(IllegalArgumentException.class, () -> new Tour(
                List.of("A", "B", "A", "C", "A"),
                List.of(new TourLeg("A", "B", 1), new TourLeg("B", "A", 1),
                        new TourLeg("A", "C", 1), new TourLeg("C", "A", 1))));
    }

    @Test
    void tour_rejectsConsecutiveSameStop() {
        // [A, B, B, A] repite B de forma consecutiva aunque los tramos cuadren.
        assertThrows(IllegalArgumentException.class, () -> new Tour(
                List.of("A", "B", "B", "A"),
                List.of(new TourLeg("A", "B", 1), new TourLeg("B", "B", 0),
                        new TourLeg("B", "A", 1))));
    }

    @Test
    void stopsAndLegs_areImmutableSnapshots() {
        List<String> stops = new ArrayList<>(List.of("A", "B", "A"));
        List<TourLeg> legs = new ArrayList<>(List.of(
                new TourLeg("A", "B", 10), new TourLeg("B", "A", 10)));

        Tour tour = new Tour(stops, legs);
        stops.add("C");
        legs.clear();

        assertAll(
                () -> assertEquals(List.of("A", "B", "A"), tour.stops()),
                () -> assertEquals(2, tour.legs().size()),
                () -> assertThrows(UnsupportedOperationException.class, () -> tour.stops().add("C")),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> tour.legs().add(new TourLeg("A", "C", 1))));
    }
}
