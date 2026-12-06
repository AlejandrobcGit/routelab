package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T02: construcción de una instancia válida a partir de las filas del DTO.
 * Los casos usan la matriz de referencia de la spec, calculada a mano.
 */
class TourInstanceTest {

    private static List<List<Double>> referenceRows() {
        // Matriz de referencia (spec §6):
        // A-B 10, A-C 15, A-D 20, B-C 35, B-D 25, C-D 30.
        return List.of(
                List.of(0.0, 10.0, 15.0, 20.0),
                List.of(10.0, 0.0, 35.0, 25.0),
                List.of(15.0, 35.0, 0.0, 30.0),
                List.of(20.0, 25.0, 30.0, 0.0));
    }

    @Test
    void fromRows_normalizesNamesButKeepsOrder() {
        TourInstance instance = TourInstance.fromRows(
                " A ", List.of(" B ", "C", "D"), referenceRows());

        assertAll(
                () -> assertEquals("A", instance.depot()),
                () -> assertEquals(List.of("B", "C", "D"), instance.destinations()),
                () -> assertEquals(List.of("A", "B", "C", "D"), instance.names()),
                () -> assertEquals(3, instance.destinationCount()));
    }

    @Test
    void fromRows_acceptsTheReferenceMatrixAndIndexesEveryPair() {
        // RF-1: la matriz de referencia es válida y cada par devuelve su distancia, en ambos sentidos.
        TourInstance instance = TourInstance.fromRows("A", List.of("B", "C", "D"), referenceRows());

        assertAll(
                () -> assertEquals(10.0, instance.distance("A", "B")),
                () -> assertEquals(15.0, instance.distance("A", "C")),
                () -> assertEquals(20.0, instance.distance("A", "D")),
                () -> assertEquals(35.0, instance.distance("B", "C")),
                () -> assertEquals(25.0, instance.distance("B", "D")),
                () -> assertEquals(30.0, instance.distance("C", "D")),
                () -> assertEquals(10.0, instance.distance("B", "A")),
                () -> assertEquals(3, instance.destinationCount()));
    }

    @Test
    void fromRows_indexesDistancesByNormalizedName() {
        TourInstance instance = TourInstance.fromRows(
                " A ", List.of(" B ", "C", "D"), referenceRows());

        assertAll(
                () -> assertEquals(0.0, instance.distance("A", "A")),
                () -> assertEquals(10.0, instance.distance("A", "B")),
                () -> assertEquals(25.0, instance.distance("B", "D")),
                () -> assertEquals(15.0, instance.distance("C", "A")));
    }

    @Test
    void fromRows_acceptsZeroDestinations() {
        // CA-10: sin destinos, la instancia solo contiene el depósito y su distancia es 0.
        TourInstance instance = TourInstance.fromRows("A", List.of(), List.of(List.of(0.0)));

        assertAll(
                () -> assertEquals(List.of("A"), instance.names()),
                () -> assertEquals(0, instance.destinationCount()),
                () -> assertEquals(0.0, instance.distance("A", "A")));
    }

    @Test
    void fromRows_preservesDecimalDistances() {
        // RNF-4: A-B 1.5, A-C 2.25, A-D 3.75, B-C 0.5, B-D 1.25, C-D 2.5.
        List<List<Double>> rows = List.of(
                List.of(0.0, 1.5, 2.25, 3.75),
                List.of(1.5, 0.0, 0.5, 1.25),
                List.of(2.25, 0.5, 0.0, 2.5),
                List.of(3.75, 1.25, 2.5, 0.0));

        TourInstance instance = TourInstance.fromRows("A", List.of("B", "C", "D"), rows);

        assertAll(
                () -> assertEquals(1.5, instance.distance("A", "B")),
                () -> assertEquals(2.25, instance.distance("A", "C")),
                () -> assertEquals(3.75, instance.distance("A", "D")),
                () -> assertEquals(2.5, instance.distance("C", "D")));
    }

    @Test
    void fromRows_isCaseSensitiveForNames() {
        // "A" y "a" son nombres distintos (PA-5 / data-model); un destino => matriz 2x2.
        List<List<Double>> rows = List.of(
                List.of(0.0, 1.0),
                List.of(1.0, 0.0));

        TourInstance instance = TourInstance.fromRows("A", List.of("a"), rows);

        assertAll(
                () -> assertEquals(List.of("A", "a"), instance.names()),
                () -> assertEquals(1.0, instance.distance("A", "a")));
    }

    @Test
    void destinationsAndNames_areImmutable() {
        TourInstance instance = TourInstance.fromRows("A", List.of("B"), List.of(
                List.of(0.0, 10.0),
                List.of(10.0, 0.0)));

        assertAll(
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> instance.destinations().add("C")),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> instance.names().add("C")));
    }
}
