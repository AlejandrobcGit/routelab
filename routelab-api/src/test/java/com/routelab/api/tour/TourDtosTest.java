package com.routelab.api.tour;

import com.routelab.engine.tour.TourStatus;
import com.routelab.engine.tour.TourStrategy;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T14: forma JSON de los DTOs del contrato (`contracts/api.md`). El request conserva las celdas
 * anulables y el response omite `reason`/`details` vacíos (RF-4, RF-5, RNF-4).
 */
class TourDtosTest {

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void tourRequest_readsContractPayloadAndKeepsNullCells() throws Exception {
        // El contrato permite una celda null si la forma de la matriz es correcta.
        String payload = """
                {
                  "depot": "A",
                  "destinations": ["B", "C", "D"],
                  "distances": [
                    [0, 10, null, 20],
                    [10, 0, 35, 25],
                    [null, 35, 0, 30],
                    [20, 25, 30, 0]
                  ]
                }
                """;

        TourRequest request = json.readValue(payload, TourRequest.class);

        assertAll(
                () -> assertEquals("A", request.depot()),
                () -> assertEquals(List.of("B", "C", "D"), request.destinations()),
                () -> assertEquals(4, request.distances().size()),
                () -> assertEquals(0.0, request.distances().get(0).get(0)),
                () -> assertNull(request.distances().get(0).get(2)),
                () -> assertNull(request.distances().get(2).get(0)));
    }

    @Test
    void tourResultResponse_solvedOmitsReasonAndDetails() throws Exception {
        // En SOLVED el contrato no incluye `reason` ni `details`.
        TourResultResponse response = new TourResultResponse(
                TourStrategy.BRUTE_FORCE,
                TourStatus.SOLVED,
                List.of("A", "B", "A"),
                20.0,
                0.125,
                List.of(new TourLegResponse("A", "B", 10.0),
                        new TourLegResponse("B", "A", 10.0)),
                null,
                Map.of());

        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertFalse(body.containsKey("reason"), body.toString()),
                () -> assertFalse(body.containsKey("details"), body.toString()));
    }

    @Test
    void tourResultResponse_rejectedIncludesReasonAndDetails() throws Exception {
        // Una estrategia rechazada explica el límite en su propia fila.
        TourResultResponse response = new TourResultResponse(
                TourStrategy.BRUTE_FORCE,
                TourStatus.REJECTED,
                null,
                0.0,
                0.0,
                List.of(),
                "La fuerza bruta admite como máximo 10 destinos; la instancia tiene 11.",
                Map.of("destinations", 11, "limit", 10));

        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals("La fuerza bruta admite como máximo 10 destinos; la instancia tiene 11.",
                        body.get("reason")),
                () -> assertEquals(Map.of("destinations", 11, "limit", 10), body.get("details")),
                () -> assertTrue(body.containsKey("tour")),
                () -> assertNull(body.get("tour")));
    }

    @Test
    void tourResultResponse_rejectedWithEmptyDetailsOmitsTheField() throws Exception {
        // `details` es NON_EMPTY: un mapa vacío no se serializa aunque `reason` esté presente.
        TourResultResponse response = new TourResultResponse(
                TourStrategy.BRUTE_FORCE,
                TourStatus.REJECTED,
                null,
                0.0,
                0.0,
                List.of(),
                "Motivo sin datos estructurados.",
                Map.of());

        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertTrue(body.containsKey("reason")),
                () -> assertFalse(body.containsKey("details"), body.toString()));
    }

    @Test
    void tourResponse_serializesThreeStrategiesInContractOrderWithDecimals() throws Exception {
        // RNF-4: 7.5 y 8.25 no se truncan; el orden de `results` es el fijo del contrato.
        TourResponse response = new TourResponse("A", List.of(
                new TourResultResponse(TourStrategy.BRUTE_FORCE, TourStatus.SOLVED,
                        List.of("A", "B", "D", "C", "A"), 7.5, 0.5,
                        List.of(new TourLegResponse("A", "B", 1.5)), null, Map.of()),
                new TourResultResponse(TourStrategy.NEAREST_NEIGHBOR, TourStatus.SOLVED,
                        List.of("A", "B", "C", "D", "A"), 8.25, 0.03,
                        List.of(new TourLegResponse("A", "B", 1.5)), null, Map.of()),
                new TourResultResponse(TourStrategy.NEAREST_NEIGHBOR_TWO_OPT, TourStatus.SOLVED,
                        List.of("A", "B", "D", "C", "A"), 7.5, 0.05,
                        List.of(new TourLegResponse("A", "B", 1.5)), null, Map.of())));

        Map<?, ?> body = readBody(response);

        assertAll(
                () -> assertEquals("A", body.get("depot")),
                () -> assertEquals(3, ((List<?>) body.get("results")).size()),
                () -> assertEquals("BRUTE_FORCE", firstResult(body).get("strategy")),
                () -> assertEquals("NEAREST_NEIGHBOR", secondResult(body).get("strategy")),
                () -> assertEquals("NEAREST_NEIGHBOR_TWO_OPT", thirdResult(body).get("strategy")),
                () -> assertEquals(7.5,
                        ((Number) firstResult(body).get("totalDistance")).doubleValue()),
                () -> assertEquals(8.25,
                        ((Number) secondResult(body).get("totalDistance")).doubleValue()),
                () -> assertEquals(7.5,
                        ((Number) thirdResult(body).get("totalDistance")).doubleValue()),
                () -> assertEquals(1.5, legDistance(firstResult(body))));
    }

    private static Map<?, ?> firstResult(Map<?, ?> body) {
        return (Map<?, ?>) ((List<?>) body.get("results")).get(0);
    }

    private static Map<?, ?> secondResult(Map<?, ?> body) {
        return (Map<?, ?>) ((List<?>) body.get("results")).get(1);
    }

    private static Map<?, ?> thirdResult(Map<?, ?> body) {
        return (Map<?, ?>) ((List<?>) body.get("results")).get(2);
    }

    private static double legDistance(Map<?, ?> result) {
        Map<?, ?> leg = (Map<?, ?>) ((List<?>) result.get("legs")).get(0);
        return ((Number) leg.get("distance")).doubleValue();
    }

    private Map<?, ?> readBody(Object response) throws Exception {
        return json.readValue(json.writeValueAsString(response), Map.class);
    }
}
