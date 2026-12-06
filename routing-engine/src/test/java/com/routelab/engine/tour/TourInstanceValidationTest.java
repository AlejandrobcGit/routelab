package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T02: rechazos de `TourInstance.fromRows(...)` con su código estable y sus `details`.
 * Se cubre el orden de validación de `data-model.md`: nombres → forma → celdas → valores.
 */
class TourInstanceValidationTest {

    private static List<List<Double>> oneDestinationRows() {
        // Caso mínimo válido: A-B 10; matriz 2x2 simétrica con diagonal 0.
        return List.of(
                new ArrayList<>(List.of(0.0, 10.0)),
                new ArrayList<>(List.of(10.0, 0.0)));
    }

    private static List<List<Double>> copyRows(List<List<Double>> rows) {
        List<List<Double>> copy = new ArrayList<>();
        for (List<Double> row : rows) {
            copy.add(row == null ? null : new ArrayList<>(row));
        }
        return copy;
    }

    private static List<List<Double>> withCell(List<List<Double>> rows, int row, int column, Double value) {
        List<List<Double>> copy = copyRows(rows);
        copy.get(row).set(column, value);
        return copy;
    }

    private static List<List<Double>> withNullRow(List<List<Double>> rows, int index) {
        List<List<Double>> copy = copyRows(rows);
        copy.set(index, null);
        return copy;
    }

    private static InvalidTourException errorFor(String depot, List<String> destinations,
                                                 List<List<Double>> rows) {
        return assertThrows(InvalidTourException.class,
                () -> TourInstance.fromRows(depot, destinations, rows));
    }

    @Test
    void fromRows_rejectsEmptyDepot() {
        assertAll(
                () -> assertEquals(TourErrorCode.EMPTY_DEPOT,
                        errorFor(null, List.of(), List.of(List.of(0.0))).errorCode()),
                () -> assertEquals(Map.of("field", "depot"),
                        errorFor(" ", List.of(), List.of(List.of(0.0))).details()));
    }

    @Test
    void fromRows_rejectsEmptyDestinationNameWithItsIndex() {
        InvalidTourException error = errorFor("A", List.of("B", "  "), List.of());

        assertAll(
                () -> assertEquals(TourErrorCode.EMPTY_DESTINATION_NAME, error.errorCode()),
                () -> assertEquals(Map.of("index", 1), error.details()));
    }

    @Test
    void fromRows_rejectsDuplicatedNamesIncludingTheDepot() {
        // " B " y "B" colisionan tras strip; el depósito " A " y el destino "A" también.
        assertAll(
                () -> assertEquals(Map.of("name", "B"),
                        errorFor("A", List.of("B", " B "), List.of()).details()),
                () -> assertEquals(Map.of("name", "A"),
                        errorFor(" A ", List.of("A"), List.of()).details()));
    }

    @Test
    void fromRows_rejectsWrongRowCountWithShapeDetails() {
        List<List<Double>> rows = List.of(new ArrayList<>(List.of(0.0, 10.0)));

        InvalidTourException error = errorFor("A", List.of("B"), rows);

        assertAll(
                () -> assertEquals(TourErrorCode.DISTANCE_MATRIX_SHAPE, error.errorCode()),
                () -> assertEquals(Map.of("expected", "2x2", "actual", "1x2"), error.details()));
    }

    @Test
    void fromRows_rejectsShortRowWithItsRowIndex() {
        List<List<Double>> rows = copyRows(oneDestinationRows());
        rows.get(1).remove(rows.get(1).size() - 1);

        InvalidTourException error = errorFor("A", List.of("B"), rows);

        assertAll(
                () -> assertEquals(TourErrorCode.DISTANCE_MATRIX_SHAPE, error.errorCode()),
                () -> assertEquals(Map.of("expected", "2x2", "actual", "2x1", "row", 1),
                        error.details()));
    }

    @Test
    void fromRows_rejectsNullRowWithItsRowIndex() {
        InvalidTourException error = errorFor("A", List.of("B"), withNullRow(oneDestinationRows(), 1));

        assertAll(
                () -> assertEquals(TourErrorCode.DISTANCE_MATRIX_SHAPE, error.errorCode()),
                () -> assertEquals(Map.of("expected", "2x2", "actual", "null", "row", 1),
                        error.details()));
    }

    @Test
    void fromRows_rejectsMissingCellWithOffendingPair() {
        InvalidTourException error = errorFor("A", List.of("B"),
                withCell(oneDestinationRows(), 0, 1, null));

        assertAll(
                () -> assertEquals(TourErrorCode.MISSING_DISTANCE, error.errorCode()),
                () -> assertEquals(Map.of("from", "A", "to", "B"), error.details()));
    }

    @Test
    void fromRows_rejectsNonFiniteDistancesAsStrings() {
        List<List<Double>> withNan = withCell(withCell(oneDestinationRows(), 0, 1, Double.NaN),
                1, 0, Double.NaN);
        List<List<Double>> withInfinity = withCell(
                withCell(oneDestinationRows(), 0, 1, Double.POSITIVE_INFINITY),
                1, 0, Double.POSITIVE_INFINITY);

        assertAll(
                () -> assertEquals(Map.of("from", "A", "to", "B", "distance", "NaN"),
                        errorFor("A", List.of("B"), withNan).details()),
                () -> assertEquals(Map.of("from", "A", "to", "B", "distance", "Infinity"),
                        errorFor("A", List.of("B"), withInfinity).details()));
    }

    @Test
    void fromRows_rejectsNegativeDistance() {
        List<List<Double>> rows = withCell(withCell(oneDestinationRows(), 0, 1, -2.0), 1, 0, -2.0);

        InvalidTourException error = errorFor("A", List.of("B"), rows);

        assertAll(
                () -> assertEquals(TourErrorCode.NEGATIVE_DISTANCE, error.errorCode()),
                () -> assertEquals(Map.of("from", "A", "to", "B", "distance", -2.0),
                        error.details()));
    }

    @Test
    void fromRows_rejectsNonZeroDiagonal() {
        InvalidTourException error = errorFor("A", List.of("B"),
                withCell(oneDestinationRows(), 0, 0, 5.0));

        assertAll(
                () -> assertEquals(TourErrorCode.NON_ZERO_DIAGONAL, error.errorCode()),
                () -> assertEquals(Map.of("node", "A", "distance", 5.0), error.details()));
    }

    @Test
    void fromRows_rejectsAsymmetricDistanceWithBothDirections() {
        InvalidTourException error = errorFor("A", List.of("B"),
                withCell(oneDestinationRows(), 0, 1, 9.0));

        assertAll(
                () -> assertEquals(TourErrorCode.ASYMMETRIC_DISTANCE, error.errorCode()),
                () -> assertEquals(Map.of("from", "A", "to", "B", "forward", 9.0, "reverse", 10.0),
                        error.details()));
    }

    @Test
    void fromRows_appliesTheDocumentedValidationPrecedence() {
        // Nombres antes que matriz: el duplicado se informa aunque las filas sean null.
        assertEquals(TourErrorCode.DUPLICATE_NAME,
                errorFor("A", List.of("B", " B "), null).errorCode());

        // Forma antes que celda: una fila nula gana a una celda nula en otra fila.
        List<List<Double>> nullRowAndMissingCell =
                withCell(withNullRow(oneDestinationRows(), 1), 0, 1, null);
        assertEquals(TourErrorCode.DISTANCE_MATRIX_SHAPE,
                errorFor("A", List.of("B"), nullRowAndMissingCell).errorCode());

        // Fila corta antes que celda nula: la forma se informa aunque otra fila tenga un null.
        List<List<Double>> shortRowAndMissingCell = copyRows(oneDestinationRows());
        shortRowAndMissingCell.get(1).remove(1);
        shortRowAndMissingCell.get(0).set(1, null);
        assertEquals(TourErrorCode.DISTANCE_MATRIX_SHAPE,
                errorFor("A", List.of("B"), shortRowAndMissingCell).errorCode());

        // Celda ausente antes que valor no finito, aunque el NaN aparezca antes en la matriz.
        List<List<Double>> missingAndInvalid =
                withCell(withCell(oneDestinationRows(), 0, 1, Double.NaN), 1, 0, null);
        assertEquals(TourErrorCode.MISSING_DISTANCE,
                errorFor("A", List.of("B"), missingAndInvalid).errorCode());

        // Negativo antes que diagonal.
        assertEquals(TourErrorCode.NEGATIVE_DISTANCE,
                errorFor("A", List.of("B"), withCell(oneDestinationRows(), 0, 0, -1.0)).errorCode());

        // Diagonal antes que simetría.
        assertEquals(TourErrorCode.NON_ZERO_DIAGONAL,
                errorFor("A", List.of("B"),
                        withCell(withCell(oneDestinationRows(), 0, 0, 5.0), 0, 1, 9.0)).errorCode());
    }
}
