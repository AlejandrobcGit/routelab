package com.routelab.api.tour;

import com.routelab.api.error.InvalidRequestException;
import com.routelab.engine.tour.BruteForceOptimizer;
import com.routelab.engine.tour.InvalidTourException;
import com.routelab.engine.tour.NearestNeighborOptimizer;
import com.routelab.engine.tour.NearestNeighborTwoOptOptimizer;
import com.routelab.engine.tour.TourErrorCode;
import com.routelab.engine.tour.TourInstance;
import com.routelab.engine.tour.TourResult;
import com.routelab.engine.tour.TourStatus;
import com.routelab.engine.tour.TourStrategy;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T15: el mapper entrega el request al motor, que sigue siendo la fuente de verdad de la
 * validación, y traduce cada `TourResult` a su fila del contrato.
 */
class TourMapperTest {

    private final TourMapper mapper = new TourMapper();

    /** Matriz de referencia: A-B 10, A-C 15, A-D 20, B-C 35, B-D 25, C-D 30. */
    private static TourRequest referenceRequest() {
        return new TourRequest("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 10.0, 15.0, 20.0),
                List.of(10.0, 0.0, 35.0, 25.0),
                List.of(15.0, 35.0, 0.0, 30.0),
                List.of(20.0, 25.0, 30.0, 0.0)));
    }

    @Test
    void toInstance_delegatesToTheEngineAndKeepsTheReferenceMatrix() {
        TourInstance instance = mapper.toInstance(referenceRequest());

        assertAll(
                () -> assertEquals("A", instance.depot()),
                () -> assertEquals(List.of("B", "C", "D"), instance.destinations()),
                () -> assertEquals(3, instance.destinationCount()),
                () -> assertEquals(10.0, instance.distance("A", "B")),
                () -> assertEquals(30.0, instance.distance("C", "D")));
    }

    @Test
    void toInstance_normalizesNamesThroughTheEngine() {
        // " A " y " B " se guardan recortados: el motor es la fuente de verdad (plan §3).
        TourInstance instance = mapper.toInstance(new TourRequest(" A ", List.of(" B "),
                List.of(List.of(0.0, 10.0), List.of(10.0, 0.0))));

        assertAll(
                () -> assertEquals("A", instance.depot()),
                () -> assertEquals(List.of("B"), instance.destinations()),
                () -> assertEquals(10.0, instance.distance("B", "A")));
    }

    @Test
    void toInstance_rejectsNullDestinationsAsInvalidRequest() {
        // data-model.md paso 2: `destinations` nulo es un error de forma, no de dominio.
        TourRequest request = new TourRequest("A", null, List.of(List.of(0.0)));

        InvalidRequestException error = assertThrows(InvalidRequestException.class,
                () -> mapper.toInstance(request));

        assertAll(
                () -> assertEquals(Map.of("field", "destinations"), error.details()),
                () -> assertTrue(error.getMessage().contains("destinations"), error.getMessage()));
    }

    @Test
    void toInstance_rejectsNullDistancesAsInvalidRequest() {
        // data-model.md paso 2: `distances` nulo se detecta en la frontera de la API.
        TourRequest request = new TourRequest("A", List.of(), null);

        InvalidRequestException error = assertThrows(InvalidRequestException.class,
                () -> mapper.toInstance(request));

        assertAll(
                () -> assertEquals(Map.of("field", "distances"), error.details()),
                () -> assertTrue(error.getMessage().contains("distances"), error.getMessage()));
    }

    @Test
    void toInstance_propagatesDomainValidationWithoutRewritingIt() {
        // T15: la matriz la valida `TourInstance`; el mapper no la disfraza.
        TourRequest request = new TourRequest("A", List.of("B"),
                List.of(List.of(0.0, -1.0), List.of(-1.0, 0.0)));

        InvalidTourException error = assertThrows(InvalidTourException.class,
                () -> mapper.toInstance(request));

        assertAll(
                () -> assertEquals(TourErrorCode.NEGATIVE_DISTANCE, error.errorCode()),
                () -> assertEquals(Map.of("from", "A", "to", "B", "distance", -1.0), error.details()));
    }

    @Test
    void toInstance_propagatesMissingDistanceDetailsForNullCell() {
        // CA-9: una celda null en una matriz bien formada es MISSING_DISTANCE con el par ofensor.
        TourRequest request = new TourRequest("A", List.of("B", "C"), List.of(
                List.of(0.0, 10.0, 15.0),
                Arrays.asList(10.0, 0.0, null),
                Arrays.asList(15.0, null, 0.0)));

        InvalidTourException error = assertThrows(InvalidTourException.class,
                () -> mapper.toInstance(request));

        assertAll(
                () -> assertEquals(TourErrorCode.MISSING_DISTANCE, error.errorCode()),
                () -> assertEquals(Map.of("from", "B", "to", "C"), error.details()),
                () -> assertTrue(error.getMessage().contains("B-C"), error.getMessage()));
    }

    @Test
    void toResultResponse_keepsDecimalDistancesWithoutTruncating() {
        // RNF-4: la matriz decimal atraviesa el mapper sin redondear y la suma de tramos cuadra.
        TourRequest request = new TourRequest("A", List.of("B", "C", "D"), List.of(
                List.of(0.0, 1.5, 2.25, 3.75),
                List.of(1.5, 0.0, 0.5, 1.25),
                List.of(2.25, 0.5, 0.0, 2.5),
                List.of(3.75, 1.25, 2.5, 0.0)));

        TourInstance instance = mapper.toInstance(request);
        TourResultResponse response = mapper.toResultResponse(
                new BruteForceOptimizer().optimize(instance), 0.125);

        double legsTotal = response.legs().stream()
                .mapToDouble(TourLegResponse::distance)
                .sum();

        assertAll(
                () -> assertEquals(1.5, instance.distance("A", "B"), 0.0),
                () -> assertEquals(2.25, instance.distance("A", "C"), 0.0),
                () -> assertEquals(2.5, instance.distance("C", "D"), 0.0),
                () -> assertEquals(7.5, response.totalDistance(), 0.0),
                () -> assertEquals(response.totalDistance(), legsTotal, 1e-9),
                () -> assertEquals(0.125, response.elapsedMillis(), 0.0));
    }

    @Test
    void toResultResponse_mapsSolvedTourLegsAndElapsed() {
        TourResult result = new BruteForceOptimizer().optimize(mapper.toInstance(referenceRequest()));

        TourResultResponse response = mapper.toResultResponse(result, 0.125);

        assertAll(
                () -> assertEquals(TourStrategy.BRUTE_FORCE, response.strategy()),
                () -> assertEquals(TourStatus.SOLVED, response.status()),
                () -> assertEquals(List.of("A", "B", "D", "C", "A"), response.tour()),
                () -> assertEquals(80.0, response.totalDistance()),
                () -> assertEquals(0.125, response.elapsedMillis()),
                () -> assertEquals(4, response.legs().size()),
                () -> assertEquals(new TourLegResponse("A", "B", 10.0), response.legs().get(0)),
                () -> assertEquals(new TourLegResponse("C", "A", 15.0), response.legs().get(3)),
                () -> assertNull(response.reason()),
                () -> assertTrue(response.details().isEmpty()));
    }

    @Test
    void toResultResponse_keepsRejectionReasonDetailsAndEmptyTour() {
        TourResult result = TourResult.rejected(TourStrategy.BRUTE_FORCE,
                "La fuerza bruta admite como máximo 10 destinos; la instancia tiene 11.",
                Map.of("destinations", 11, "limit", 10));

        TourResultResponse response = mapper.toResultResponse(result, 0.0);

        assertAll(
                () -> assertEquals(TourStatus.REJECTED, response.status()),
                () -> assertNull(response.tour()),
                () -> assertEquals(0.0, response.totalDistance()),
                () -> assertTrue(response.legs().isEmpty()),
                () -> assertEquals("La fuerza bruta admite como máximo 10 destinos; la instancia tiene 11.",
                        response.reason()),
                () -> assertEquals(Map.of("destinations", 11, "limit", 10), response.details()));
    }

    @Test
    void toResponse_keepsDepotAndStrategyOrder() {
        TourInstance instance = mapper.toInstance(referenceRequest());
        List<TourResultResponse> results = List.of(
                mapper.toResultResponse(new BruteForceOptimizer().optimize(instance), 0.1),
                mapper.toResultResponse(new NearestNeighborOptimizer().optimize(instance), 0.2),
                mapper.toResultResponse(new NearestNeighborTwoOptOptimizer().optimize(instance), 0.3));

        TourResponse response = mapper.toResponse("A", results);

        assertAll(
                () -> assertEquals("A", response.depot()),
                () -> assertEquals(3, response.results().size()),
                () -> assertEquals(List.of(TourStrategy.BRUTE_FORCE, TourStrategy.NEAREST_NEIGHBOR,
                                TourStrategy.NEAREST_NEIGHBOR_TWO_OPT),
                        response.results().stream().map(TourResultResponse::strategy).toList()));
    }
}
