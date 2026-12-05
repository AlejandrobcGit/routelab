package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T01: la excepción conserva el código estable, el motivo, el elemento ofensor y unos
 * `details` inmutables. La API los reenvía sin reinterpretar textos (resultados explicables).
 */
class InvalidTourExceptionTest {

    @Test
    void exception_preservesCodeReasonOffendingElementAndDetails() {
        InvalidTourException error = new InvalidTourException(
                TourErrorCode.ASYMMETRIC_DISTANCE,
                "La distancia A-B es 10, pero B-A es 12.",
                "A-B",
                Map.of("from", "A", "to", "B", "forward", 10.0, "reverse", 12.0));

        assertAll(
                () -> assertEquals(TourErrorCode.ASYMMETRIC_DISTANCE, error.errorCode()),
                () -> assertEquals("La distancia A-B es 10, pero B-A es 12.", error.reason()),
                () -> assertEquals("A-B", error.offendingElement()),
                () -> assertEquals(Map.of("from", "A", "to", "B",
                        "forward", 10.0, "reverse", 12.0), error.details()),
                () -> assertTrue(error.getMessage().contains(error.reason())),
                () -> assertTrue(error.getMessage().contains("Elemento ofensor: A-B.")));
    }

    @Test
    void details_isAnImmutableSnapshot() {
        Map<String, Object> source = new HashMap<>();
        source.put("name", "B");

        InvalidTourException error = new InvalidTourException(TourErrorCode.DUPLICATE_NAME,
                "El nombre B está repetido.", "B", source);
        source.put("name", "C");

        assertAll(
                () -> assertEquals(Map.of("name", "B"), error.details()),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> error.details().put("otro", "valor")));
    }

    @Test
    void details_isEmptyAndImmutable_whenNull() {
        InvalidTourException error = new InvalidTourException(TourErrorCode.EMPTY_DEPOT,
                "El depósito está vacío.", null, null);

        assertAll(
                () -> assertEquals(Map.of(), error.details()),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> error.details().put("campo", "depot")));
    }

    @Test
    void message_omitsOffendingElement_whenItIsNull() {
        InvalidTourException error = new InvalidTourException(TourErrorCode.INVALID_DISTANCE,
                "La distancia no es finita.", null, Map.of("from", "A", "to", "B"));

        assertAll(
                () -> assertEquals("La distancia no es finita.", error.getMessage()),
                () -> assertFalse(error.getMessage().contains("Elemento ofensor")));
    }
}
