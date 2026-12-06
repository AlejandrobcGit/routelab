package com.routelab.api.tour;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T28: verificación automática de la §9 de la spec 002 contra el endpoint real.
 *
 * <p>Recorre el mismo guion que la comprobación manual: matriz de referencia, matriz de
 * comparación, instancia con 11 destinos, solo depósito y edición de una distancia. Cada fila
 * resuelta comprueba además CA-4 (ruta válida) y CA-8 (suma de tramos igual al total).</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TourAcceptanceTest {

    /** Matriz de referencia: A-B 10, A-C 15, A-D 20, B-C 35, B-D 25, C-D 30. */
    private static final String REFERENCE_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C", "D"],
              "distances": [
                [0,  10, 15, 20],
                [10, 0,  35, 25],
                [15, 35, 0,  30],
                [20, 25, 30, 0 ]
              ]
            }
            """;

    /** Matriz de comparación: A-B 6, A-C 2, A-D 1, B-C 9, B-D 7, C-D 5 (CA-3). */
    private static final String COMPARISON_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C", "D"],
              "distances": [
                [0, 6, 2, 1],
                [6, 0, 9, 7],
                [2, 9, 0, 5],
                [1, 7, 5, 0]
              ]
            }
            """;

    /** Paso 6 de la §9: la matriz de referencia con C-D editado de 30 a 5. */
    private static final String EDITED_REQUEST = """
            {
              "depot": "A",
              "destinations": ["B", "C", "D"],
              "distances": [
                [0,  10, 15, 20],
                [10, 0,  35, 25],
                [15, 35, 0,  5 ],
                [20, 25, 5,  0 ]
              ]
            }
            """;

    /** Paso 5 de la §9: solo depósito (CA-10). */
    private static final String DEPOT_ONLY_REQUEST = """
            {"depot": "A", "destinations": [], "distances": [[0]]}
            """;

    private static final List<String> REFERENCE_TOUR = List.of("A", "B", "D", "C", "A");
    private static final Set<String> REFERENCE_NODES = Set.of("A", "B", "C", "D");

    private static final List<String> ELEVEN_HEURISTIC_TOUR =
            List.of("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "A");
    private static final Set<String> ELEVEN_NODES =
            Set.of("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L");

    @LocalServerPort
    private int port;

    private final ObjectMapper json = new ObjectMapper();
    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void referenceMatrix_returns80ForAllStrategies() {
        // §9 paso 2 (CA-1, CA-2, CA-6): tres filas resueltas con 80/80/80.
        Map<?, ?> body = post(REFERENCE_REQUEST, 200);
        List<Map<?, ?>> results = results(body);

        assertAll(
                () -> assertEquals("A", body.get("depot")),
                () -> assertEquals(3, results.size()),
                () -> assertEquals(List.of("BRUTE_FORCE", "NEAREST_NEIGHBOR",
                                "NEAREST_NEIGHBOR_TWO_OPT"),
                        strategies(results)),
                () -> results.forEach(row ->
                        assertSolved(row, 80.0, REFERENCE_TOUR, REFERENCE_NODES)));
    }

    @Test
    void comparisonMatrix_matchesNN21AndTwoOpt19() {
        // §9 paso 3 (CA-3): fuerza bruta 19, NN 21 y 2-opt 19, cada uno con su ruta.
        List<Map<?, ?>> results = results(post(COMPARISON_REQUEST, 200));

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> assertSolved(results.get(0), 19.0,
                        List.of("A", "C", "B", "D", "A"), REFERENCE_NODES),
                () -> assertSolved(results.get(1), 21.0,
                        List.of("A", "D", "C", "B", "A"), REFERENCE_NODES),
                () -> assertSolved(results.get(2), 19.0,
                        List.of("A", "D", "B", "C", "A"), REFERENCE_NODES));
    }

    @Test
    void elevenDestinations_rejectsOnlyBruteForce() {
        // §9 paso 4 (CA-5): la fuerza bruta se rechaza y las heurísticas siguen disponibles.
        List<Map<?, ?>> results = results(post(elevenDestinationsRequest(), 200));
        Map<?, ?> bruteForce = results.get(0);

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> assertEquals("REJECTED", bruteForce.get("status")),
                () -> assertNull(bruteForce.get("tour")),
                () -> assertEquals(0.0, number(bruteForce, "totalDistance")),
                () -> assertEquals(List.of(), bruteForce.get("legs")),
                () -> assertEquals(Map.of("destinations", 11, "limit", 10),
                        bruteForce.get("details")),
                () -> assertTrue(((String) bruteForce.get("reason")).contains("10"),
                        bruteForce.toString()),
                () -> assertSolved(results.get(1), 12.0, ELEVEN_HEURISTIC_TOUR, ELEVEN_NODES),
                () -> assertSolved(results.get(2), 12.0, ELEVEN_HEURISTIC_TOUR, ELEVEN_NODES));
    }

    @Test
    void depotOnly_returnsDepotWithZero() {
        // §9 paso 5 (CA-10): las tres estrategias devuelven [A] con distancia 0.
        List<Map<?, ?>> results = results(post(DEPOT_ONLY_REQUEST, 200));

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> results.forEach(row ->
                        assertSolved(row, 0.0, List.of("A"), Set.of("A"))));
    }

    @Test
    void editingADistance_changesResultsCoherently() {
        // §9 paso 6 (CA-4, CA-8): con C-D = 5 la referencia pasa de 80 a 55.
        List<Map<?, ?>> results = results(post(EDITED_REQUEST, 200));
        List<String> editedTour = List.of("A", "B", "D", "C", "A");

        assertAll(
                () -> assertEquals(3, results.size()),
                () -> results.forEach(row ->
                        assertSolved(row, 55.0, editedTour, REFERENCE_NODES)));
    }

    /**
     * Una fila {@code SOLVED} debe ser explicable (CA-8) y su ruta válida (CA-4): empieza y
     * termina en el depósito y visita cada nodo esperado exactamente una vez.
     */
    private static void assertSolved(Map<?, ?> row, double total, List<?> expectedTour,
                                     Set<String> expectedNodes) {
        List<?> tour = (List<?>) row.get("tour");
        double elapsed = number(row, "elapsedMillis");

        assertAll(
                () -> assertEquals("SOLVED", row.get("status")),
                () -> assertEquals(expectedTour, tour),
                () -> assertEquals(total, number(row, "totalDistance"), 1e-9),
                () -> assertEquals(total, legsTotal(row), 1e-9),
                () -> assertEquals(expectedTour.get(0), tour.get(0)),
                () -> assertEquals(expectedTour.get(0), tour.get(tour.size() - 1)),
                () -> assertEquals(expectedNodes, new HashSet<>(tour)),
                () -> assertTrue(Double.isFinite(elapsed) && elapsed >= 0.0,
                        Double.toString(elapsed)),
                () -> assertFalse(row.containsKey("reason"), row.toString()),
                () -> assertFalse(row.containsKey("details"), row.toString()));
    }

    private static double number(Map<?, ?> body, String field) {
        return ((Number) body.get(field)).doubleValue();
    }

    private static double legsTotal(Map<?, ?> row) {
        return legs(row).stream()
                .mapToDouble(leg -> ((Number) leg.get("distance")).doubleValue())
                .sum();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<?, ?>> results(Map<?, ?> body) {
        return (List<Map<?, ?>>) body.get("results");
    }

    @SuppressWarnings("unchecked")
    private static List<Map<?, ?>> legs(Map<?, ?> row) {
        return (List<Map<?, ?>>) row.get("legs");
    }

    private static List<?> strategies(List<Map<?, ?>> results) {
        return results.stream().map(row -> row.get("strategy")).toList();
    }

    private String elevenDestinationsRequest() {
        int size = 12;
        List<List<Double>> distances = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            List<Double> row = new ArrayList<>();
            for (int j = 0; j < size; j++) {
                row.add(i == j ? 0.0 : 1.0);
            }
            distances.add(row);
        }
        return json.writeValueAsString(Map.of(
                "depot", "A",
                "destinations", List.of("B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"),
                "distances", distances));
    }

    private Map<?, ?> post(String payload, int expectedStatus) {
        return client.post()
                .uri("/api/tour/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(Map.class)
                .returnResult()
                .getResponseBody();
    }
}
