package com.routelab.engine.tour;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * T01: los enums base contienen exactamente los valores del contrato de la fase 2.
 * Un valor de más o de menos rompería la traducción de la API sin que falle la compilación.
 */
class TourBaseTypesTest {

    @Test
    void tourStatus_containsExactlySolvedAndRejected() {
        assertArrayEquals(new TourStatus[]{TourStatus.SOLVED, TourStatus.REJECTED},
                TourStatus.values());
    }

    @Test
    void tourStrategy_containsTheThreeContractStrategiesInOrder() {
        assertArrayEquals(new TourStrategy[]{
                        TourStrategy.BRUTE_FORCE,
                        TourStrategy.NEAREST_NEIGHBOR,
                        TourStrategy.NEAREST_NEIGHBOR_TWO_OPT},
                TourStrategy.values());
    }

    @Test
    void tourErrorCode_containsExactlyTheDomainCodes() {
        assertArrayEquals(new TourErrorCode[]{
                        TourErrorCode.EMPTY_DEPOT,
                        TourErrorCode.EMPTY_DESTINATION_NAME,
                        TourErrorCode.DUPLICATE_NAME,
                        TourErrorCode.DISTANCE_MATRIX_SHAPE,
                        TourErrorCode.MISSING_DISTANCE,
                        TourErrorCode.INVALID_DISTANCE,
                        TourErrorCode.NEGATIVE_DISTANCE,
                        TourErrorCode.NON_ZERO_DIAGONAL,
                        TourErrorCode.ASYMMETRIC_DISTANCE},
                TourErrorCode.values());
    }

    @Test
    void tourErrorCode_doesNotContainInvalidRequest() {
        // INVALID_REQUEST es un error de forma que genera la API, no el motor (igual que en la Fase 1).
        for (TourErrorCode code : TourErrorCode.values()) {
            assertFalse("INVALID_REQUEST".equals(code.name()),
                    "INVALID_REQUEST no debe formar parte del dominio del Tour");
        }
    }
}
